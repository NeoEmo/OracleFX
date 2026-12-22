package org.fxstudy.oraclefx.ui.internal.art;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.text.Font;

/**
 * Загрузка и имена шрифтов, используемых при отрисовке карт.
 */
final class CardFonts {
    private static final String FONT_RESOURCE_DIRECTORY = "/org/fxstudy/oraclefx/fonts/";
    private static final List<String> FONT_FILES = List.of(
            "PT_Serif-Web-Regular.ttf",
            "PT_Serif-Web-Bold.ttf",
            "PT_Serif-Web-Italic.ttf",
            "PT_Serif-Web-BoldItalic.ttf"
    );
    private static final List<Font> LOADED_FONTS = new ArrayList<>();
    public static final String CARD_FONT_FAMILY = loadFonts();

    private CardFonts() {
    }

    private static String loadFonts() {
        for (String fileName : FONT_FILES) {
            try (InputStream stream = CardFonts.class.getResourceAsStream(FONT_RESOURCE_DIRECTORY + fileName)) {
                if (stream != null) {
                    LOADED_FONTS.add(Font.loadFont(stream, 12.0));
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Не удалось загрузить шрифт " + fileName, exception);
            }
        }
        return "PT Serif";
    }
}
