package org.fxstudy.oraclefx.logic.service.settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.prefs.Preferences;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;

/**
 * Сохраняет настройки приложения в пользовательских настройках через {@link Preferences}
 * под отдельными ключами. Отсутствующие, повреждённые или недоступные значения
 * откатываются к значениям по умолчанию и не затрагивают остальные хранилища настроек.
 */
public final class ApplicationSettingsPreferences {
    public static final String TYPING_FRAME_MILLIS_KEY = "application.typing.frameMillis";
    public static final String BUTTON_READING_KEY_PREFIX = "application.button.reading.";
    public static final String BUTTON_DECK_KEY_PREFIX = "application.button.deck.";
    public static final String USER_NAME_KEY = "application.user.name";
    public static final String ACTIVE_DECK_KEY = "application.active.deck";
    private final Preferences preferences;
    private final ApplicationSettings fixedSettings;

    public ApplicationSettingsPreferences(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.fixedSettings = null;
    }

    private ApplicationSettingsPreferences(ApplicationSettings fixedSettings) {
        this.preferences = null;
        this.fixedSettings = Objects.requireNonNull(fixedSettings, "fixedSettings");
    }

    public static ApplicationSettingsPreferences applicationDefaults() {
        return new ApplicationSettingsPreferences(Preferences.userNodeForPackage(ApplicationSettingsPreferences.class));
    }

    /**
     * Непостоянные фиксированные настройки для старых конструкторов и тестовых швов:
     * чтение и запись не обращаются к системным {@link Preferences}.
     */
    public static ApplicationSettingsPreferences fixed(ApplicationSettings settings) {
        return new ApplicationSettingsPreferences(settings);
    }

    public boolean isFixed() {
        return fixedSettings != null;
    }

    public ApplicationSettings load() {
        if (fixedSettings != null) {
            return fixedSettings;
        }
        ApplicationSettings defaults = ApplicationSettings.defaults();
        try {
            int typingFrameMillis = PreferenceValues.loadInt(
                    preferences,
                    TYPING_FRAME_MILLIS_KEY,
                    defaults.typingFrameMillis(),
                    ApplicationSettings.MIN_TYPING_FRAME_MILLIS,
                    ApplicationSettings.MAX_TYPING_FRAME_MILLIS
            );
            return new ApplicationSettings(
                    typingFrameMillis,
                    loadButtonBindings(defaults.buttonBindings()),
                    loadUserName(),
                    loadActiveDeck(defaults.activeDeck())
            );
        } catch (IllegalStateException | IllegalArgumentException | SecurityException _) {
            return defaults;
        }
    }

    public void save(ApplicationSettings settings) {
        Objects.requireNonNull(settings, "settings");
        if (fixedSettings != null) {
            return;
        }
        PreferenceValues.saveSafely(() -> {
            PreferenceValues.putInt(preferences, TYPING_FRAME_MILLIS_KEY, settings.typingFrameMillis());
            ReadingButtonBindings bindings = settings.buttonBindings();
            for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
                ReadingButtonBinding binding = bindings.binding(slotIndex);
                preferences.put(BUTTON_READING_KEY_PREFIX + slotIndex, binding.readingId().code());
                preferences.put(BUTTON_DECK_KEY_PREFIX + slotIndex, binding.deckKind().name());
            }
            if (settings.userName().isPresent()) {
                preferences.put(USER_NAME_KEY, settings.userName().get());
            } else {
                preferences.remove(USER_NAME_KEY);
            }
            preferences.put(ACTIVE_DECK_KEY, settings.activeDeck().name());
        });
    }

    private DeckKind loadActiveDeck(DeckKind fallback) {
        return parseDeck(preferences.get(ACTIVE_DECK_KEY, null)).orElse(fallback);
    }

    private static Optional<DeckKind> parseDeck(String storedDeck) {
        if (storedDeck == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(DeckKind.valueOf(storedDeck.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException _) {
            return Optional.empty();
        }
    }

    private Optional<String> loadUserName() {
        String storedName = preferences.get(USER_NAME_KEY, null);
        if (storedName == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UserName.normalize(storedName));
        } catch (IllegalArgumentException _) {
            return Optional.empty();
        }
    }

    private ReadingButtonBindings loadButtonBindings(ReadingButtonBindings defaults) {
        ReadingRegistry registry = ReadingRegistry.standard();
        List<ReadingButtonBinding> loaded = new ArrayList<>(ReadingButtonBindings.SLOT_COUNT);
        for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
            String storedReading = preferences.get(BUTTON_READING_KEY_PREFIX + slotIndex, null);
            String storedDeck = preferences.get(BUTTON_DECK_KEY_PREFIX + slotIndex, null);
            if (storedReading == null && storedDeck == null) {
                loaded.add(defaults.binding(slotIndex));
                continue;
            }
            if (storedReading == null || storedDeck == null) {
                return defaults;
            }
            Optional<DeckKind> parsedDeck = parseDeck(storedDeck);
            if (parsedDeck.isEmpty()) {
                return defaults;
            }
            try {
                ReadingId readingId = ReadingId.fromCode(storedReading);
                registry.require(readingId);
                loaded.add(new ReadingButtonBinding(readingId, parsedDeck.get()));
            } catch (IllegalArgumentException _) {
                return defaults;
            }
        }
        try {
            return new ReadingButtonBindings(loaded);
        } catch (IllegalArgumentException _) {
            return defaults;
        }
    }
}
