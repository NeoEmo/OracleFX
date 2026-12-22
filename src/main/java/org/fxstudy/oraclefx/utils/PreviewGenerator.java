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
import org.fxstudy.oraclefx.logic.service.TarotCatalog;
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
    private static final Color CAPTION_COLOR = Color.web("#E6C36A");
    private static final int BACK_WIDTH = 660;
    private static final int BACK_HEIGHT = 1100;
    private static final System.Logger LOGGER = System.getLogger(PreviewGenerator.class.getName());

    private PreviewGenerator() {
    }

    public static void main(String[] args) throws Exception {
        Path outputDirectory = Path.of(args.length > 0 ? args[0] : "tarot-preview");
        AtomicReference<Exception> failure = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                render(outputDirectory);
            } catch (Exception e) {
                failure.set(e);
            } finally {
                done.countDown();
            }
        });
        done.await();
        Platform.exit();
        if (failure.get() != null) {
            throw failure.get();
        }
        System.exit(0);
    }

    private static void render(Path outputDirectory) throws IOException {
        Files.createDirectories(outputDirectory);
        List<Card> cards = DeckKind.FULL.buildCards();
        TarotCatalog catalog = TarotCatalog.standard();
        Font captionFont = loadCaptionFont();
        int sheetCount = (cards.size() + CARDS_PER_SHEET - 1) / CARDS_PER_SHEET;
        for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {
            renderSheet(outputDirectory, cards, catalog, captionFont, sheetIndex);
        }
        renderBack(outputDirectory);
    }

    private static Font loadCaptionFont() throws IOException {
        try (InputStream stream =
                PreviewGenerator.class.getResourceAsStream("/org/fxstudy/oraclefx/fonts/PT_Serif-Web-Regular.ttf")) {
            if (stream == null) {
                throw new IllegalStateException("Не найден шрифт PT Serif");
            }
            Font font = Font.loadFont(stream, 18.0);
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
        for (int slot = 0; slot < CARDS_PER_SHEET; slot++) {
            int index = sheetIndex * CARDS_PER_SHEET + slot;
            if (index >= cards.size()) {
                break;
            }
            Card card = cards.get(index);
            Image cardImage = TarotCardRenderer.render(card, CARD_WIDTH, CARD_HEIGHT);
            int column = slot % COLUMN_COUNT;
            int row = slot / COLUMN_COUNT;
            int cardX = column * cellWidth + (cellWidth - CARD_WIDTH) / 2;
            int cardY = row * cellHeight + 24;
            graphics.drawImage(cardImage, cardX, cardY, CARD_WIDTH, CARD_HEIGHT);
            String caption = catalog.cardName(card.id());
            Text text = new Text(caption);
            text.setFont(captionFont);
            double textWidth = text.getLayoutBounds().getWidth();
            double textX = column * cellWidth + (cellWidth - textWidth) / 2;
            double textY = cardY + CARD_HEIGHT + 30.0;
            graphics.setFill(CAPTION_COLOR);
            graphics.fillText(caption, textX, textY);
        }
        Path target = outputDirectory.resolve("contact-" + sheetIndex + ".png");
        WritableImage snapshot = canvas.snapshot(null, null);
        PngWriter.write(target, snapshot);
        LOGGER.log(System.Logger.Level.INFO, "Wrote {0}", target);
    }

    private static void renderBack(Path outputDirectory) throws IOException {
        Image image = TarotCardRenderer.renderBack(BACK_WIDTH, BACK_HEIGHT);
        Path target = outputDirectory.resolve("back.png");
        PngWriter.write(target, image);
        LOGGER.log(System.Logger.Level.INFO, "Wrote {0}", target);
    }
}
