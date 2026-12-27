package org.fxstudy.oraclefx.logic.service.history;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;

/**
 * Сервис истории гаданий: хранит последние {@value #MAX_ENTRIES} завершённых
 * гаданий, добавляет запись один раз на гадание, очищает историю и
 * восстанавливает предсказание на текущем языке с fallback на снимок.
 */
public final class ReadingHistoryService {
    public static final int MAX_ENTRIES = 100;
    public static final String FILE_OVERRIDE_PROPERTY = "oraclefx.history.file";
    private static final String WINDOWS_APP_DIRECTORY = "OracleFX";
    private static final String LINUX_APP_DIRECTORY = "oraclefx";
    private static final String FALLBACK_APP_DIRECTORY = ".oraclefx";
    private final Path filePath;
    private final Clock clock;
    private final ReadingHistoryStore store;
    private final List<ReadingHistoryEntry> entries;

    public ReadingHistoryService(Path filePath, Clock clock) {
        this.filePath = Objects.requireNonNull(filePath, "filePath");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.store = new ReadingHistoryStore(filePath);
        List<ReadingHistoryEntry> loaded = new ArrayList<>(store.load());
        if (loaded.size() > MAX_ENTRIES) {
            loaded = new ArrayList<>(loaded.subList(loaded.size() - MAX_ENTRIES, loaded.size()));
        }
        this.entries = loaded;
    }

    public ReadingHistoryService(Path filePath) {
        this(filePath, Clock.systemUTC());
    }

    /**
     * История в папке данных текущего пользователя с возможностью подменить
     * путь системным свойством {@value #FILE_OVERRIDE_PROPERTY} для UI-smoke.
     */
    public static ReadingHistoryService applicationDefaults() {
        return new ReadingHistoryService(defaultFilePath(), Clock.systemUTC());
    }

    public static Path defaultFilePath() {
        return resolveDefaultPath(
                System.getProperty(FILE_OVERRIDE_PROPERTY),
                System.getProperty("os.name", ""),
                System.getenv("APPDATA"),
                System.getenv("XDG_DATA_HOME"),
                System.getProperty("user.home")
        );
    }

    static Path resolveDefaultPath(
            String propertyOverride,
            String osName,
            String appData,
            String xdgDataHome,
            String userHome
    ) {
        if (propertyOverride != null && !propertyOverride.isBlank()) {
            return Path.of(propertyOverride.trim());
        }
        String normalizedOs = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        boolean windows = normalizedOs.contains("win");
        if (windows) {
            if (appData != null && !appData.isBlank()) {
                return Path.of(appData.trim(), WINDOWS_APP_DIRECTORY, ReadingHistoryStore.HISTORY_FILE_NAME);
            }
        } else if (xdgDataHome != null && !xdgDataHome.isBlank()) {
            return Path.of(xdgDataHome.trim(), LINUX_APP_DIRECTORY, ReadingHistoryStore.HISTORY_FILE_NAME);
        }
        if (userHome != null && !userHome.isBlank()) {
            Path home = Path.of(userHome.trim());
            if (!windows && !normalizedOs.contains("mac")) {
                return home
                    .resolve(".local")
                    .resolve("share")
                    .resolve(LINUX_APP_DIRECTORY)
                    .resolve(ReadingHistoryStore.HISTORY_FILE_NAME);
            }
            return home.resolve(FALLBACK_APP_DIRECTORY).resolve(ReadingHistoryStore.HISTORY_FILE_NAME);
        }
        return Path.of(FALLBACK_APP_DIRECTORY, ReadingHistoryStore.HISTORY_FILE_NAME);
    }

    public Path filePath() {
        return filePath;
    }

    /**
     * Записи истории в порядке показа: новые сверху.
     */
    public synchronized List<ReadingHistoryEntry> entries() {
        List<ReadingHistoryEntry> newestFirst = new ArrayList<>(entries);
        Collections.reverse(newestFirst);
        return List.copyOf(newestFirst);
    }

    public synchronized int size() {
        return entries.size();
    }

    /**
     * Добавляет запись, вытесняет самые старые сверх лимита и сохраняет файл.
     * Ошибка записи файла не прерывает работу с историей в памяти.
     */
    public synchronized void add(ReadingHistoryEntry entry) {
        Objects.requireNonNull(entry, "entry");
        entries.add(entry);
        while (entries.size() > MAX_ENTRIES) {
            entries.removeFirst();
        }
        persist();
    }

    /**
     * Создаёт запись завершённого гадания с меткой времени внедрённых часов.
     */
    public synchronized ReadingHistoryEntry recordCompletedReading(
            ReadingKind kind,
            DeckKind deckKind,
            SpreadSize spreadSize,
            Optional<String> question,
            Reading reading,
            InterfaceLanguage snapshotLanguage
    ) {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(deckKind, "deckKind");
        Objects.requireNonNull(spreadSize, "spreadSize");
        Objects.requireNonNull(question, "question");
        Objects.requireNonNull(reading, "reading");
        Objects.requireNonNull(snapshotLanguage, "snapshotLanguage");
        Optional<ReadingId> readingId = kind == ReadingKind.QUESTION
                ? Optional.empty()
                : Optional.of(spreadSize == SpreadSize.THREE ? ReadingId.THREE_CARD : ReadingId.DAILY);
        return recordCompletedReading(kind, readingId, deckKind, spreadSize, question, reading, snapshotLanguage);
    }

    /**
     * Создаёт запись завершённого гадания с явным идентификатором из реестра
     * (для новых записей; legacy-записи могут не иметь его).
     */
    public synchronized ReadingHistoryEntry recordCompletedReading(
            ReadingKind kind,
            Optional<ReadingId> readingId,
            DeckKind deckKind,
            SpreadSize spreadSize,
            Optional<String> question,
            Reading reading,
            InterfaceLanguage snapshotLanguage
    ) {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(readingId, "readingId");
        Objects.requireNonNull(deckKind, "deckKind");
        Objects.requireNonNull(spreadSize, "spreadSize");
        Objects.requireNonNull(question, "question");
        Objects.requireNonNull(reading, "reading");
        Objects.requireNonNull(snapshotLanguage, "snapshotLanguage");
        List<Integer> cardIds = reading.cards().stream().map(Card::id).toList();
        ReadingHistoryEntry entry = new ReadingHistoryEntry(
                Instant.now(clock),
                kind,
                readingId,
                deckKind,
                spreadSize,
                question,
                cardIds,
                reading.variantIndices(),
                reading.prediction(),
                snapshotLanguage
        );
        add(entry);
        return entry;
    }

    public synchronized void clear() {
        entries.clear();
        persist();
    }

    /**
     * Восстанавливает текст записи на языке сообщений через доменный сервис;
     * новые расклады восстанавливаются по {@code readingId}, legacy-расклады
     * без него показываются из сохранённого снимка, а вопросы — по тексту
     * вопроса. При несовместимых данных или ошибке возвращает снимок.
     */
    public ReadingHistoryView viewOf(ReadingHistoryEntry entry, TarotService tarotService, Messages messages) {
        Objects.requireNonNull(entry, "entry");
        Objects.requireNonNull(tarotService, "tarotService");
        Objects.requireNonNull(messages, "messages");
        if (entry.kind() == ReadingKind.SPREAD && entry.readingId().isEmpty()) {
            return snapshotView(entry, tarotService, messages);
        }
        try {
            Reading restored = entry.readingId().isPresent()
                    ? tarotService.restoreReading(
                            entry.readingId().get(),
                            entry.deckKind(),
                            entry.cardIds(),
                            entry.variantIndices(),
                            messages
            )
                    : tarotService.restoreReading(
                            entry.deckKind(),
                            entry.spreadSize(),
                            entry.question(),
                            entry.cardIds(),
                            entry.variantIndices(),
                            messages
            );
            return new ReadingHistoryView(entry, restored.cardsText(), restored.prediction(), false);
        } catch (RuntimeException exception) {
            return snapshotView(entry, tarotService, messages);
        }
    }

    private static ReadingHistoryView snapshotView(
            ReadingHistoryEntry entry,
            TarotService tarotService,
            Messages messages
    ) {
        return new ReadingHistoryView(
                entry,
                fallbackCardsText(entry.cardIds(), tarotService, messages),
                entry.predictionSnapshot(),
                true
        );
    }

    private void persist() {
        try {
            store.save(List.copyOf(entries));
        } catch (IOException | RuntimeException ignored) {
            // Ошибка файла истории не должна ломать гадание и интерфейс.
        }
    }

    private static String fallbackCardsText(List<Integer> cardIds, TarotService tarotService, Messages messages) {
        try {
            return tarotService.cardsText(cardIds, messages.language());
        } catch (RuntimeException exception) {
            return cardIds.stream().map(String::valueOf).collect(Collectors.joining(", "));
        }
    }
}
