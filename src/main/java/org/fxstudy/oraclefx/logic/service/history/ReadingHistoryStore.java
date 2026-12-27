package org.fxstudy.oraclefx.logic.service.history;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.prediction.VariantIndices;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Версионированное JSON-хранилище истории гаданий в пользовательской папке
 * данных приложения. Чтение повреждённого или отсутствующего файла даёт пустую
 * историю, запись атомарная через временный файл в той же папке.
 */
public final class ReadingHistoryStore {
    public static final String HISTORY_FILE_NAME = "history.json";
    public static final int FORMAT_VERSION = 1;
    private static final String VERSION_FIELD = "version";
    private static final String ENTRIES_FIELD = "entries";
    private static final String TIMESTAMP_FIELD = "timestamp";
    private static final String KIND_FIELD = "kind";
    private static final String DECK_KIND_FIELD = "deckKind";
    private static final String SPREAD_SIZE_FIELD = "spreadSize";
    private static final String QUESTION_FIELD = "question";
    private static final String CARD_IDS_FIELD = "cardIds";
    private static final String VARIANT_INDICES_FIELD = "variantIndices";
    private static final String PREDICTION_FIELD = "prediction";
    private static final String SNAPSHOT_LANGUAGE_FIELD = "snapshotLanguage";
    private static final String READING_ID_FIELD = "readingId";
    private static final String TEMP_FILE_PREFIX = "history-";
    private static final String TEMP_FILE_SUFFIX = ".tmp";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Path filePath;

    public ReadingHistoryStore(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "filePath");
    }

    public Path filePath() {
        return filePath;
    }

    /**
     * Читает историю из файла; отсутствие файла, пустой или повреждённый JSON
     * и неизвестная версия формата трактуются как пустая история.
     */
    public List<ReadingHistoryEntry> load() {
        try {
            if (!Files.isRegularFile(filePath)) {
                return List.of();
            }
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            if (content.isBlank()) {
                return List.of();
            }
            return parse(content);
        } catch (IOException | RuntimeException exception) {
            return List.of();
        }
    }

    /**
     * Атомарно сохраняет историю в JSON-файл: сначала временный файл рядом,
     * затем перемещение с заменой.
     */
    public void save(List<ReadingHistoryEntry> entries) throws IOException {
        Objects.requireNonNull(entries, "entries");
        Path absoluteFile = filePath.toAbsolutePath();
        Path parent = absoluteFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tempFile = Files.createTempFile(parent, TEMP_FILE_PREFIX, TEMP_FILE_SUFFIX);
        try {
            Files.writeString(tempFile, serialize(entries), StandardCharsets.UTF_8);
            try {
                Files.move(tempFile, absoluteFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(tempFile, absoluteFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static List<ReadingHistoryEntry> parse(String content) {
        JsonElement rootElement = JsonParser.parseString(content);
        if (!rootElement.isJsonObject()) {
            return List.of();
        }
        JsonObject root = rootElement.getAsJsonObject();
        if (requireInt(root, VERSION_FIELD) != FORMAT_VERSION) {
            return List.of();
        }
        JsonElement entriesElement = root.get(ENTRIES_FIELD);
        if (entriesElement == null || !entriesElement.isJsonArray()) {
            return List.of();
        }
        List<ReadingHistoryEntry> entries = new ArrayList<>();
        for (JsonElement entryElement : entriesElement.getAsJsonArray()) {
            if (!entryElement.isJsonObject()) {
                throw new IllegalArgumentException("Запись истории должна быть JSON-объектом");
            }
            entries.add(parseEntry(entryElement.getAsJsonObject()));
        }
        return List.copyOf(entries);
    }

    private static ReadingHistoryEntry parseEntry(JsonObject object) {
        Instant timestamp = Instant.parse(requireString(object, TIMESTAMP_FIELD));
        ReadingKind kind = ReadingKind.valueOf(requireString(object, KIND_FIELD));
        DeckKind deckKind = DeckKind.valueOf(requireString(object, DECK_KIND_FIELD));
        SpreadSize spreadSize = SpreadSize.valueOf(requireString(object, SPREAD_SIZE_FIELD));
        Optional<String> question = optionalString(object, QUESTION_FIELD);
        List<Integer> cardIds = intList(object, CARD_IDS_FIELD);
        VariantIndices variantIndices = new VariantIndices(intList(object, VARIANT_INDICES_FIELD));
        String prediction = requireString(object, PREDICTION_FIELD);
        InterfaceLanguage snapshotLanguage = InterfaceLanguage.valueOf(requireString(object, SNAPSHOT_LANGUAGE_FIELD));
        Optional<ReadingId> readingId = optionalReadingId(object);
        return new ReadingHistoryEntry(
                timestamp,
                kind,
                deckKind,
                spreadSize,
                question,
                cardIds,
                variantIndices,
                prediction,
                snapshotLanguage,
                readingId
        );
    }

    private static Optional<ReadingId> optionalReadingId(JsonObject object) {
        Optional<String> storedCode = optionalString(object, READING_ID_FIELD);
        if (storedCode.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(ReadingId.fromCode(storedCode.get()));
    }

    private static String serialize(List<ReadingHistoryEntry> entries) {
        JsonObject root = new JsonObject();
        root.addProperty(VERSION_FIELD, FORMAT_VERSION);
        JsonArray entriesArray = new JsonArray();
        for (ReadingHistoryEntry entry : entries) {
            JsonObject object = new JsonObject();
            object.addProperty(TIMESTAMP_FIELD, entry.timestamp().toString());
            object.addProperty(KIND_FIELD, entry.kind().name());
            object.addProperty(DECK_KIND_FIELD, entry.deckKind().name());
            object.addProperty(SPREAD_SIZE_FIELD, entry.spreadSize().name());
            if (entry.question().isPresent()) {
                object.addProperty(QUESTION_FIELD, entry.question().get());
            } else {
                object.add(QUESTION_FIELD, JsonNull.INSTANCE);
            }
            object.add(CARD_IDS_FIELD, intArray(entry.cardIds()));
            object.add(VARIANT_INDICES_FIELD, intArray(entry.variantIndices().indices()));
            object.addProperty(PREDICTION_FIELD, entry.predictionSnapshot());
            object.addProperty(SNAPSHOT_LANGUAGE_FIELD, entry.snapshotLanguage().name());
            if (entry.readingId().isPresent()) {
                object.addProperty(READING_ID_FIELD, entry.readingId().get().code());
            } else {
                object.add(READING_ID_FIELD, JsonNull.INSTANCE);
            }
            entriesArray.add(object);
        }
        root.add(ENTRIES_FIELD, entriesArray);
        return GSON.toJson(root);
    }

    private static JsonArray intArray(List<Integer> values) {
        JsonArray array = new JsonArray();
        for (int value : values) {
            array.add(value);
        }
        return array;
    }

    private static Optional<String> optionalString(JsonObject object, String field) {
        JsonElement element = object.get(field);
        if (element == null || element.isJsonNull()) {
            return Optional.empty();
        }
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Ожидалась строка в поле " + field);
        }
        return Optional.of(element.getAsString());
    }

    private static String requireString(JsonObject object, String field) {
        JsonElement element = object.get(field);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Ожидалась строка в поле " + field);
        }
        return element.getAsString();
    }

    private static int requireInt(JsonObject object, String field) {
        JsonElement element = object.get(field);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Ожидалось число в поле " + field);
        }
        return element.getAsInt();
    }

    private static List<Integer> intList(JsonObject object, String field) {
        JsonElement element = object.get(field);
        if (element == null || !element.isJsonArray()) {
            throw new IllegalArgumentException("Ожидался массив в поле " + field);
        }
        JsonArray array = element.getAsJsonArray();
        List<Integer> values = new ArrayList<>(array.size());
        for (JsonElement candidate : array) {
            if (!candidate.isJsonPrimitive() || !candidate.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException("Ожидалось число в массиве " + field);
            }
            values.add(candidate.getAsInt());
        }
        return List.copyOf(values);
    }
}
