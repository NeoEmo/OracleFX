package org.fxstudy.oraclefx.tools;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javax.imageio.ImageIO;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.service.TarotCatalog;
import org.fxstudy.oraclefx.ui.internal.TarotCardRenderer;

/**
 * Генерирует контактные листы карт для визуального ревью рендера.
 */
public final class PreviewGenerator {
    private static final int SHEET_W = 1920;
    private static final int SHEET_H = 2568;
    private static final int CARD_W = 450;
    private static final int CARD_H = 780;
    private static final int COLS = 4;
    private static final int ROWS = 3;
    private static final int PER_SHEET = COLS * ROWS;
    private static final Color BG = new Color(0x0B, 0x06, 0x20);
    private static final Color CAPTION = new Color(0xE6, 0xC3, 0x6A);
    private static final int BACK_W = 660;
    private static final int BACK_H = 1100;
    private static final System.Logger LOGGER = System.getLogger(PreviewGenerator.class.getName());

    private PreviewGenerator() {
    }

    public static void main(String[] args) throws Exception {
        Path outDir = Path.of(args.length > 0 ? args[0] : "tarot-preview");
        AtomicReference<Exception> failure = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                render(outDir);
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

    private static void render(Path outDir) throws IOException {
        Files.createDirectories(outDir);
        List<Card> cards = DeckKind.FULL.buildCards();
        TarotCatalog catalog = TarotCatalog.standard();
        Font captionFont = loadCaptionFont();
        int sheetCount = (cards.size() + PER_SHEET - 1) / PER_SHEET;
        for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {
            renderSheet(outDir, cards, catalog, captionFont, sheetIndex);
        }
        renderBack(outDir);
    }

    private static Font loadCaptionFont() throws IOException {
        try (InputStream stream =
                PreviewGenerator.class.getResourceAsStream("/org/fxstudy/oraclefx/fonts/PT_Serif-Web-Regular.ttf")) {
            if (stream == null) {
                throw new IllegalStateException("Не найден шрифт PT Serif");
            }
            Font base = Font.createFont(Font.TRUETYPE_FONT, stream);
            return base.deriveFont(18f);
        } catch (FontFormatException e) {
            throw new IllegalStateException("Некорректный шрифт PT Serif", e);
        }
    }

    private static void renderSheet(
            Path outDir,
            List<Card> cards,
            TarotCatalog catalog,
            Font captionFont,
            int sheetIndex
    ) throws IOException {
        BufferedImage sheet = new BufferedImage(SHEET_W, SHEET_H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(BG);
        g.fillRect(0, 0, SHEET_W, SHEET_H);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(captionFont);
        FontMetrics fm = g.getFontMetrics();
        int cellW = SHEET_W / COLS;
        int cellH = SHEET_H / ROWS;
        for (int slot = 0; slot < PER_SHEET; slot++) {
            int index = sheetIndex * PER_SHEET + slot;
            if (index >= cards.size()) {
                break;
            }
            Card card = cards.get(index);
            Image fxImage = TarotCardRenderer.render(card, CARD_W, CARD_H);
            BufferedImage cardImage = toBufferedImage(fxImage);
            int col = slot % COLS;
            int row = slot / COLS;
            int cardX = col * cellW + (cellW - CARD_W) / 2;
            int cardY = row * cellH + 24;
            g.drawImage(cardImage, cardX, cardY, null);
            String caption = catalog.cardName(card.id());
            int textX = col * cellW + (cellW - fm.stringWidth(caption)) / 2;
            int textY = cardY + CARD_H + fm.getAscent() + 12;
            g.setColor(CAPTION);
            g.drawString(caption, textX, textY);
        }
        g.dispose();
        Path target = outDir.resolve("contact-" + sheetIndex + ".png");
        ImageIO.write(sheet, "png", target.toFile());
        LOGGER.log(System.Logger.Level.INFO, "Wrote {0}", target);
    }

    private static void renderBack(Path outDir) throws IOException {
        Image fxImage = TarotCardRenderer.renderBack(BACK_W, BACK_H);
        Path target = outDir.resolve("back.png");
        ImageIO.write(toBufferedImage(fxImage), "png", target.toFile());
        LOGGER.log(System.Logger.Level.INFO, "Wrote {0}", target);
    }

    private static BufferedImage toBufferedImage(Image image) {
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();
        int[] pixels = new int[w * h];
        image.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        result.setRGB(0, 0, w, h, pixels, 0, w);
        return result;
    }
}
