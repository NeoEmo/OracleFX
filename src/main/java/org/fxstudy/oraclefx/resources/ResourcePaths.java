package org.fxstudy.oraclefx.resources;

import java.util.Locale;
import java.util.Objects;

/**
 * Централизованные пути к classpath-ресурсам приложения.
 */
public final class ResourcePaths {
    private static final String RESOURCE_ROOT = "/org/fxstudy/oraclefx/";
    public static final String FXML_VIEW = RESOURCE_ROOT + "hello-view.fxml";
    public static final String STYLES_CSS = RESOURCE_ROOT + "styles/Styles.css";
    public static final String THEME_CSS = RESOURCE_ROOT + "styles/Theme.css";
    public static final String FIXTURES_DIRECTORY = RESOURCE_ROOT + "fixtures/";
    public static final String CONTENT_DIRECTORY = RESOURCE_ROOT + "content/";
    public static final String YES_NO_SEED = CONTENT_DIRECTORY + "yes_no_seed.json";
    public static final String FONTS_DIRECTORY = RESOURCE_ROOT + "fonts/";
    public static final String MUSIC_DIRECTORY = RESOURCE_ROOT + "music/";
    public static final String SFX_DIRECTORY = RESOURCE_ROOT + "sfx/";
    public static final String CURSORS_DIRECTORY = RESOURCE_ROOT + "cursors/";
    public static final String CARDS_DIRECTORY = RESOURCE_ROOT + "cards/";
    public static final String DEFAULT_CURSOR_FILE = "default.png";
    public static final String INTERACTIVE_CURSOR_FILE = "interactive.png";
    public static final String TEXT_CURSOR_FILE = "text.png";
    public static final String DEFAULT_CURSOR = CURSORS_DIRECTORY + DEFAULT_CURSOR_FILE;
    public static final String INTERACTIVE_CURSOR = CURSORS_DIRECTORY + INTERACTIVE_CURSOR_FILE;
    public static final String TEXT_CURSOR = CURSORS_DIRECTORY + TEXT_CURSOR_FILE;
    public static final String MESSAGES_BUNDLE = "org.fxstudy.oraclefx.messages";

    private ResourcePaths() {
    }

    public static String fixture(String languageCode, String relativePath) {
        Objects.requireNonNull(languageCode, "languageCode");
        Objects.requireNonNull(relativePath, "relativePath");
        if (languageCode.isBlank()) {
            throw new IllegalArgumentException("Код языка не должен быть пустым");
        }
        if (languageCode.contains("/") || languageCode.contains("\\") || languageCode.contains("..")) {
            throw new IllegalArgumentException("Код языка не должен содержать путь: " + languageCode);
        }
        if (relativePath.isBlank()
                || relativePath.startsWith("/")
                || relativePath.contains("\\")
                || relativePath.contains("..")) {
            throw new IllegalArgumentException("Относительный путь ресурса недопустим: " + relativePath);
        }
        return FIXTURES_DIRECTORY + languageCode + "/" + relativePath;
    }

    public static String font(String fileName) {
        return FONTS_DIRECTORY + fileName;
    }

    public static String music(String fileName) {
        return MUSIC_DIRECTORY + fileName;
    }

    public static String sfx(String relativePath) {
        return SFX_DIRECTORY + relativePath;
    }

    public static String cursor(String fileName) {
        return CURSORS_DIRECTORY + fileName;
    }

    public static String cardFace(int cardId) {
        return String.format(Locale.ROOT, "%scard-%02d.png", CARDS_DIRECTORY, cardId);
    }
}
