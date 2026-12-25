package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppPalette;
import org.fxstudy.oraclefx.ui.internal.art.TarotCardRenderer;

/**
 * Генерирует контактные листы карт для визуального ревью рендера.
 */
public final class PreviewGenerator {
    private static final int SHEET_WIDTH = 1920;
    private static final int SHEET_HEIGHT = 2568;
    private static final int CARD_WIDTH = 450;
    private static final int CARD_HEIGHT = 780;
    private static final int COLUMN_COUNT = 4;
    private static final int ROW_COUNT = 3;
    private static final int CARDS_PER_SHEET = COLUMN_COUNT * ROW_COUNT;
    private static final Color BACKGROUND_COLOR = Color.web("#0B0620");
    private static final Color CAPTION_COLOR = AppPalette.GOLD;
    private static final int BACK_WIDTH = 660;
    private static final int BACK_HEIGHT = 1100;
    private static final int CARD_TOP_PADDING = 24;
    private static final double CAPTION_GAP = 30.0;
    private static final double CAPTION_FONT_SIZE = 18.0;
    private static final String CAPTION_FONT_FILE = "PT_Serif-Web-Regular.ttf";
    private static final System.Logger LOGGER = System.getLogger(PreviewGenerator.class.getName());

    private PreviewGenerator() {
    }

    public static void main(String[] arguments) throws Exception {
        Path outputDirectory = Path.of(arguments.length > 0 ? arguments[0] : "tarot-preview");
        AtomicReference<Exception> failure = new AtomicReference<>();
        CountDownLatch completionLatch = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                render(outputDirectory);
            } catch (Exception exception) {
                failure.set(exception);
            } finally {
                completionLatch.countDown();
            }
        });
        completionLatch.await();
        Platform.exit();
        if (failure.get() != null) {
            throw failure.get();
        }
        System.exit(0);
    }

    private static void render(Path outputDirectory) throws IOException {
        Files.createDirectories(outputDirectory);
        List<Card> cards = DeckKind.FULL.buildCards();
        TarotCatalog catalog = TarotCatalog.standard(InterfaceLanguage.RU);
        Font captionFont = loadCaptionFont();
        int sheetCount = (cards.size() + CARDS_PER_SHEET - 1) / CARDS_PER_SHEET;
        for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {
            renderSheet(outputDirectory, cards, catalog, captionFont, sheetIndex);
        }
        renderBack(outputDirectory);
    }

    private static Font loadCaptionFont() throws IOException {
        try (InputStream stream = PreviewGenerator.class.getResourceAsStream(ResourcePaths.font(CAPTION_FONT_FILE))) {
            if (stream == null) {
                throw new IllegalStateException("Не найден шрифт PT Serif");
            }
            Font font = Font.loadFont(stream, CAPTION_FONT_SIZE);
            if (font == null) {
                throw new IllegalStateException("Не удалось загрузить шрифт PT Serif");
            }
            return font;
        }
    }

    private static void renderSheet(
            Path outputDirectory,
            List<Card> cards,
            TarotCatalog catalog,
            Font captionFont,
            int sheetIndex
    ) throws IOException {
        Canvas canvas = new Canvas(SHEET_WIDTH, SHEET_HEIGHT);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(BACKGROUND_COLOR);
        graphics.fillRect(0, 0, SHEET_WIDTH, SHEET_HEIGHT);
        graphics.setFont(captionFont);
        int cellWidth = SHEET_WIDTH / COLUMN_COUNT;
        int cellHeight = SHEET_HEIGHT / ROW_COUNT;
        for (int cellIndex = 0; cellIndex < CARDS_PER_SHEET; cellIndex++) {
            int cardIndex = sheetIndex * CARDS_PER_SHEET + cellIndex;
            if (cardIndex >= cards.size()) {
                break;
            }
            Card card = cards.get(cardIndex);
            Image cardImage = TarotCardRenderer.render(card, CARD_WIDTH, CARD_HEIGHT, InterfaceLanguage.RU);
            int column = cellIndex % COLUMN_COUNT;
            int rowIndex = cellIndex / COLUMN_COUNT;
            int cardLeft = column * cellWidth + (cellWidth - CARD_WIDTH) / 2;
            int cardTop = rowIndex * cellHeight + CARD_TOP_PADDING;
            graphics.drawImage(cardImage, cardLeft, cardTop, CARD_WIDTH, CARD_HEIGHT);
            String captionText = catalog.cardName(card.id());
            Text captionNode = new Text(captionText);
            captionNode.setFont(captionFont);
            double captionWidth = captionNode.getLayoutBounds().getWidth();
            double captionX = column * cellWidth + (cellWidth - captionWidth) / 2;
            double captionY = cardTop + CARD_HEIGHT + CAPTION_GAP;
            graphics.setFill(CAPTION_COLOR);
            graphics.fillText(captionText, captionX, captionY);
        }
        Path outputPath = outputDirectory.resolve("contact-" + sheetIndex + ".png");
        WritableImage snapshot = canvas.snapshot(null, null);
        PngWriter.write(outputPath, snapshot);
        LOGGER.log(System.Logger.Level.INFO, "Wrote {0}", outputPath);
    }

    private static void renderBack(Path outputDirectory) throws IOException {
        Image backImage = TarotCardRenderer.renderBack(BACK_WIDTH, BACK_HEIGHT);
        Path outputPath = outputDirectory.resolve("back.png");
        PngWriter.write(outputPath, backImage);
        LOGGER.log(System.Logger.Level.INFO, "Wrote {0}", outputPath);
    }
}
