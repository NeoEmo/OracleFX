package org.fxstudy.oraclefx.utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.FontWeight;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardFaceLabels;
import org.fxstudy.oraclefx.ui.internal.art.CardGeometry;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;
import org.fxstudy.oraclefx.ui.internal.art.CardVisuals;

/**
 * Собирает mockup-карты из сгенерированных иллюстраций и утверждённой рамки:
 * скруглённое внутреннее окно, виньетка, золотой кант, ранг и подпись.
 * Инструмент используется только для подготовки ассетов и не входит в рантайм.
 */
public final class CardMockupGenerator {
    private static final Path DEFAULT_ROOT = Path.of("tarot-preview", "cards-pilot");
    private static final double CARD_WIDTH = CardGeometry.CARD_WIDTH;
    private static final double CARD_HEIGHT = CardGeometry.CARD_HEIGHT;
    private static final int OUTPUT_SCALE = 3;
    private static final double INNER_LEFT = 22.0;
    private static final double INNER_TOP = 76.0;
    private static final double INNER_WIDTH = 256.0;
    private static final double INNER_HEIGHT = 388.0;
    private static final double INNER_CORNER_RADIUS = 14.0;
    private static final double INNER_BORDER_WIDTH = 1.2;
    private static final double WINDOW_VIGNETTE_START = 0.58;
    private static final double WINDOW_VIGNETTE_MAX_ALPHA = 0.72;
    private static final double WINDOW_SHADE_HEIGHT = 64.0;
    private static final double WINDOW_SHADE_ALPHA = 0.35;
    private static final int OVERVIEW_COLUMNS = 3;
    private static final int OVERVIEW_ROWS = 3;
    private static final int OVERVIEW_CARDS_PER_SHEET = OVERVIEW_COLUMNS * OVERVIEW_ROWS;
    private static final double OVERVIEW_CARD_WIDTH = 300.0;
    private static final double OVERVIEW_CARD_HEIGHT = 520.0;
    private static final double OVERVIEW_MARGIN = 36.0;
    private static final double OVERVIEW_GAP = 28.0;
    private static final double OVERVIEW_HEADER_HEIGHT = 64.0;
    private static final double OVERVIEW_LABEL_HEIGHT = 30.0;
    private static final Color OVERVIEW_BACKGROUND = Color.web("#0B0620");
    private static final Color OVERVIEW_TEXT = CardPalette.goldColor(0.92);
    private static final Color OVERVIEW_SUBTEXT = CardPalette.goldColor(0.68);
    private static final System.Logger LOGGER = System.getLogger(CardMockupGenerator.class.getName());
    private static final String[] ILLUSTRATION_EXTENSIONS = {".png", ".jpg", ".jpeg", ".bmp", ".gif"};

    private CardMockupGenerator() {
    }

    public static void main(String[] arguments) throws Exception {
        CardMockupOptions options = parseOptions(arguments);
        AtomicReference<Exception> failure = new AtomicReference<>();
        CountDownLatch completionLatch = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                renderAll(options);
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

    private static void renderAll(CardMockupOptions options) throws Exception {
        Path outputDirectory = options.outputDirectory();
        Files.createDirectories(outputDirectory);
        Map<Integer, Card> cardsById = new HashMap<>();
        for (Card card : DeckKind.FULL.buildCards()) {
            Card previous = cardsById.put(card.id(), card);
            if (previous != null) {
                throw new IllegalStateException("Дублируется id карты: " + card.id());
            }
        }
        if (cardsById.size() != DeckKind.FULL.size()) {
            throw new IllegalStateException("Ожидалось "
                    + DeckKind.FULL.size()
                    + " карт, найдено "
                    + cardsById.size());
        }
        TarotCatalog catalog = TarotCatalog.standard(InterfaceLanguage.RU);
        int generatedCount = 0;
        int skippedCount = 0;
        for (int cardId = 0; cardId < DeckKind.FULL.size(); cardId++) {
            if (!options.cardIds().contains(cardId)) {
                continue;
            }
            Card card = cardsById.get(cardId);
            if (card == null || card.id() != cardId) {
                throw new IllegalStateException("Не найдена карта с id " + cardId);
            }
            Path outputPath = outputDirectory.resolve(cardFileName(cardId));
            if (Files.exists(outputPath) && !options.overwrite()) {
                skippedCount++;
                continue;
            }
            Path illustrationPath = findIllustration(options.inputDirectory(), cardId);
            Image illustration = loadImage(illustrationPath);
            Image renderedImage = renderCard(card, illustration, options.textless());
            PngWriter.write(outputPath, renderedImage);
            LOGGER.log(
                    System.Logger.Level.INFO,
                    "карта: {0} <- {1} ({2})",
                    outputPath,
                    illustrationPath,
                    catalog.cardName(card.id())
            );
            generatedCount++;
        }
        LOGGER.log(System.Logger.Level.INFO, "карты: generated={0}, skipped={1}", generatedCount, skippedCount);
        if (options.renderOverview()) {
            renderOverview(outputDirectory, outputDirectory.resolve("overview"), catalog);
        }
    }

    private static Path findIllustration(Path inputDirectory, int cardId) {
        String fileStem = cardFileName(cardId).replace(".png", "");
        for (String extension : ILLUSTRATION_EXTENSIONS) {
            Path candidate = inputDirectory.resolve(fileStem + extension);
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException(
                "Не найдена иллюстрация для "
                + fileStem
                + " в "
                + inputDirectory.toAbsolutePath()
                + " (поддерживаются png/jpg/jpeg/bmp/gif; webp нужно сконвертировать в png)"
        );
    }

    private static Image loadImage(Path path) {
        Image image = new Image(path.toUri().toString());
        if (image.isError() || image.getWidth() <= 0.0 || image.getHeight() <= 0.0) {
            throw new IllegalStateException("Не удалось загрузить изображение: " + path.toAbsolutePath());
        }
        return image;
    }

    private static Image renderCard(Card card, Image illustration, boolean textless) {
        Canvas canvas = new Canvas(CARD_WIDTH * OUTPUT_SCALE, CARD_HEIGHT * OUTPUT_SCALE);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        graphics.scale(OUTPUT_SCALE, OUTPUT_SCALE);

        Color accent = CardVisuals.accentColor(card);
        drawCardBase(graphics, accent);
        drawIllustration(graphics, illustration);
        drawFrameDecorations(graphics);
        drawInnerWindowBorder(graphics);
        if (!textless) {
            CardFaceLabels.draw(graphics, card, InterfaceLanguage.RU);
        }

        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return canvas.snapshot(parameters, null);
    }

    private static void drawCardBase(GraphicsContext graphics, Color accent) {
        Paint basePaint = new LinearGradient(
                0,
                0,
                0,
                CARD_HEIGHT,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#241750")),
                new Stop(0.45, Color.web("#160e36")),
                new Stop(1, Color.web("#0a061a"))
        );
        graphics.setFill(basePaint);
        graphics.fillRoundRect(0, 0, CARD_WIDTH, CARD_HEIGHT, 22, 22);

        graphics.save();
        graphics.beginPath();
        CardDrawingPrimitives.traceRoundRectPath(graphics, 1, 1, CARD_WIDTH - 2, CARD_HEIGHT - 2, 21);
        graphics.closePath();
        graphics.clip();
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        150,
                        250,
                        230,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardPalette.withAlpha(accent, 0.30)),
                        new Stop(0.55, CardPalette.withAlpha(accent, 0.10)),
                        new Stop(1, CardPalette.withAlpha(accent, 0.0))
                )
        );
        graphics.fillRect(0, 0, CARD_WIDTH, CARD_HEIGHT);
        for (int dustIndex = 0; dustIndex < 26; dustIndex++) {
            double dustX = 16.0 + (dustIndex * 97 % 268);
            double dustY = 18.0 + (dustIndex * 53 % 484);
            CardDrawingPrimitives.drawDot(
                    graphics,
                    dustX,
                    dustY,
                    0.7 + (dustIndex % 3) * 0.35,
                    CardPalette.withAlpha(accent, 0.16 + 0.04 * (dustIndex % 4))
            );
        }
        graphics.restore();
    }

    private static void drawIllustration(GraphicsContext graphics, Image illustration) {
        double illustrationWidth = illustration.getWidth();
        double illustrationHeight = illustration.getHeight();
        double coverScale = Math.max(INNER_WIDTH / illustrationWidth, INNER_HEIGHT / illustrationHeight);
        double drawWidth = illustrationWidth * coverScale;
        double drawHeight = illustrationHeight * coverScale;
        double drawX = INNER_LEFT + (INNER_WIDTH - drawWidth) / 2.0;
        double drawY = INNER_TOP + (INNER_HEIGHT - drawHeight) / 2.0;

        graphics.save();
        graphics.beginPath();
        CardDrawingPrimitives.traceRoundRectPath(
                graphics,
                INNER_LEFT,
                INNER_TOP,
                INNER_WIDTH,
                INNER_HEIGHT,
                INNER_CORNER_RADIUS
        );
        graphics.closePath();
        graphics.clip();
        graphics.drawImage(illustration, drawX, drawY, drawWidth, drawHeight);

        double centerX = INNER_LEFT + INNER_WIDTH / 2.0;
        double centerY = INNER_TOP + INNER_HEIGHT / 2.0;
        double radius = Math.max(INNER_WIDTH, INNER_HEIGHT) * 0.62;
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.color(4 / 255.0, 2 / 255.0, 12 / 255.0, 0.0)),
                        new Stop(WINDOW_VIGNETTE_START, Color.color(4 / 255.0, 2 / 255.0, 12 / 255.0, 0.0)),
                        new Stop(1.0, Color.color(4 / 255.0, 2 / 255.0, 12 / 255.0, WINDOW_VIGNETTE_MAX_ALPHA))
                )
        );
        graphics.fillRect(INNER_LEFT, INNER_TOP, INNER_WIDTH, INNER_HEIGHT);

        graphics.setFill(
                new LinearGradient(
                        0,
                        INNER_TOP,
                        0,
                        INNER_TOP + WINDOW_SHADE_HEIGHT,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.color(4 / 255.0, 2 / 255.0, 12 / 255.0, WINDOW_SHADE_ALPHA)),
                        new Stop(1.0, Color.color(4 / 255.0, 2 / 255.0, 12 / 255.0, 0.0))
                )
        );
        graphics.fillRect(INNER_LEFT, INNER_TOP, INNER_WIDTH, WINDOW_SHADE_HEIGHT);

        graphics.setFill(
                new LinearGradient(
                        0,
                        INNER_TOP + INNER_HEIGHT - WINDOW_SHADE_HEIGHT,
                        0,
                        INNER_TOP + INNER_HEIGHT,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.color(4 / 255.0, 2 / 255.0, 12 / 255.0, 0.0)),
                        new Stop(1.0, Color.color(4 / 255.0, 2 / 255.0, 12 / 255.0, WINDOW_SHADE_ALPHA))
                )
        );
        graphics.fillRect(INNER_LEFT, INNER_TOP + INNER_HEIGHT - WINDOW_SHADE_HEIGHT, INNER_WIDTH, WINDOW_SHADE_HEIGHT);
        graphics.restore();
    }

    private static void drawInnerWindowBorder(GraphicsContext graphics) {
        CardDrawingPrimitives.strokeRoundRect(
                graphics,
                INNER_LEFT,
                INNER_TOP,
                INNER_WIDTH,
                INNER_HEIGHT,
                INNER_CORNER_RADIUS * 2.0,
                INNER_CORNER_RADIUS * 2.0,
                CardPalette.goldColor(0.62),
                INNER_BORDER_WIDTH
        );
    }

    private static void drawFrameDecorations(GraphicsContext graphics) {
        graphics.setFill(
                new LinearGradient(
                        0,
                        0,
                        0,
                        80,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(9, 5, 22, 0.92)),
                        new Stop(1, Color.rgb(9, 5, 22, 0.0))
                )
        );
        graphics.fillRect(12, 12, 276, 68);
        graphics.setFill(
                new LinearGradient(
                        0,
                        450,
                        0,
                        508,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(9, 5, 22, 0.0)),
                        new Stop(1, Color.rgb(9, 5, 22, 0.94))
                )
        );
        graphics.fillRect(12, 450, 276, 60);

        CardDrawingPrimitives.strokeRoundRect(
                graphics,
                7,
                7,
                CARD_WIDTH - 14,
                CARD_HEIGHT - 14,
                18,
                18,
                CardPalette.goldColor(0.9),
                2.0
        );
        CardDrawingPrimitives.strokeRoundRect(
                graphics,
                14,
                14,
                CARD_WIDTH - 28,
                CARD_HEIGHT - 28,
                12,
                12,
                CardPalette.goldColor(0.36),
                1.0
        );
        CardDrawingPrimitives.drawStar(graphics, 159, 28, 4, 5.2, 1.3, 0, CardPalette.goldColor(0.8));
        CardDrawingPrimitives.drawStar(graphics, CARD_WIDTH - 159, 28, 4, 5.2, 1.3, 0, CardPalette.goldColor(0.8));
        CardDrawingPrimitives.drawStar(graphics, 30, 491, 4, 4.5, 1.15, 0, CardPalette.goldColor(0.8));
        CardDrawingPrimitives.drawStar(graphics, CARD_WIDTH - 30, 491, 4, 4.5, 1.15, 0, CardPalette.goldColor(0.8));
        CardDrawingPrimitives.drawDiamond(graphics, 15, 180, 4, 8, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawDiamond(graphics, 15, 340, 4, 8, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawDiamond(graphics, CARD_WIDTH - 15, 180, 4, 8, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawDiamond(graphics, CARD_WIDTH - 15, 340, 4, 8, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawLine(graphics, 44, 68, 118, 68, 1.0, CardPalette.goldColor(0.45));
        CardDrawingPrimitives.drawLine(graphics, 182, 68, 256, 68, 1.0, CardPalette.goldColor(0.45));
        CardDrawingPrimitives.drawStar(graphics, 150, 68, 4, 5.0, 1.2, 0, CardPalette.goldColor(0.85));
        CardDrawingPrimitives.drawLine(graphics, 44, 470, 118, 470, 1.0, CardPalette.goldColor(0.45));
        CardDrawingPrimitives.drawLine(graphics, 182, 470, 256, 470, 1.0, CardPalette.goldColor(0.45));
        CardDrawingPrimitives.drawStar(graphics, 150, 470, 4, 5.0, 1.2, 0, CardPalette.goldColor(0.85));
    }

    private static void renderOverview(Path mockupsDirectory, Path overviewDirectory, TarotCatalog catalog)
            throws Exception {
        List<Path> mockupPaths = new ArrayList<>();
        try (var stream = Files.list(mockupsDirectory)) {
            stream
                .filter(path -> path.getFileName().toString().matches("card-\\d{2}\\.png"))
                .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                .forEach(mockupPaths::add);
        }
        if (mockupPaths.isEmpty()) {
            LOGGER.log(System.Logger.Level.WARNING, "Нет mockups для контактных листов");
            return;
        }
        Files.createDirectories(overviewDirectory);
        int sheetCount = (mockupPaths.size() + OVERVIEW_CARDS_PER_SHEET - 1) / OVERVIEW_CARDS_PER_SHEET;
        for (int sheetIndex = 0; sheetIndex < sheetCount; sheetIndex++) {
            int firstCardIndex = sheetIndex * OVERVIEW_CARDS_PER_SHEET;
            int lastCardIndex = Math.min(mockupPaths.size(), firstCardIndex + OVERVIEW_CARDS_PER_SHEET);
            List<Path> sheetPaths = mockupPaths.subList(firstCardIndex, lastCardIndex);
            WritableImage sheet = renderOverviewSheet(sheetPaths, catalog, sheetIndex, sheetCount);
            Path outputPath = overviewDirectory.resolve(String.format(Locale.ROOT, "contact-%02d.png", sheetIndex + 1));
            PngWriter.write(outputPath, sheet);
            LOGGER.log(System.Logger.Level.INFO, "overview: {0}", outputPath);
        }
    }

    private static WritableImage renderOverviewSheet(
            List<Path> cardPaths,
            TarotCatalog catalog,
            int sheetIndex,
            int sheetCount
    ) {
        double sheetWidth =
                OVERVIEW_MARGIN * 2 + OVERVIEW_COLUMNS * OVERVIEW_CARD_WIDTH + (OVERVIEW_COLUMNS - 1) * OVERVIEW_GAP;
        double sheetHeight = OVERVIEW_MARGIN * 2
                + OVERVIEW_HEADER_HEIGHT
                + OVERVIEW_ROWS * (OVERVIEW_CARD_HEIGHT + OVERVIEW_LABEL_HEIGHT)
                + (OVERVIEW_ROWS - 1) * OVERVIEW_GAP;
        Canvas canvas = new Canvas(sheetWidth, sheetHeight);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(OVERVIEW_BACKGROUND);
        graphics.fillRect(0, 0, sheetWidth, sheetHeight);

        int firstId = cardIdFromPath(cardPaths.get(0));
        int lastId = cardIdFromPath(cardPaths.get(cardPaths.size() - 1));
        String title = String.format(
                Locale.ROOT,
                "OracleFX · карты · %02d–%02d · лист %d/%d",
                firstId,
                lastId,
                sheetIndex + 1,
                sheetCount
        );
        CardDrawingPrimitives.drawText(
                graphics,
                title,
                sheetWidth / 2.0,
                OVERVIEW_MARGIN + OVERVIEW_HEADER_HEIGHT / 2.0,
                22.0,
                FontWeight.BOLD,
                OVERVIEW_TEXT,
                0.04
        );

        double gridTop = OVERVIEW_MARGIN + OVERVIEW_HEADER_HEIGHT;
        for (int cardIndex = 0; cardIndex < cardPaths.size(); cardIndex++) {
            int columnIndex = cardIndex % OVERVIEW_COLUMNS;
            int rowIndex = cardIndex / OVERVIEW_COLUMNS;
            double cardLeft = OVERVIEW_MARGIN + columnIndex * (OVERVIEW_CARD_WIDTH + OVERVIEW_GAP);
            double cardTop = gridTop + rowIndex * (OVERVIEW_CARD_HEIGHT + OVERVIEW_LABEL_HEIGHT + OVERVIEW_GAP);
            Image cardImage = loadImage(cardPaths.get(cardIndex));
            graphics.drawImage(cardImage, cardLeft, cardTop, OVERVIEW_CARD_WIDTH, OVERVIEW_CARD_HEIGHT);
            int cardId = cardIdFromPath(cardPaths.get(cardIndex));
            String label = String.format(Locale.ROOT, "card-%02d · %s", cardId, catalog.cardName(cardId));
            CardDrawingPrimitives.drawText(
                    graphics,
                    label,
                    cardLeft + OVERVIEW_CARD_WIDTH / 2.0,
                    cardTop + OVERVIEW_CARD_HEIGHT + OVERVIEW_LABEL_HEIGHT / 2.0,
                    15.0,
                    FontWeight.NORMAL,
                    OVERVIEW_SUBTEXT,
                    0.02
            );
        }
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return canvas.snapshot(parameters, null);
    }

    private static int cardIdFromPath(Path path) {
        String fileName = path.getFileName().toString();
        return Integer.parseInt(fileName.substring("card-".length(), "card-".length() + 2));
    }

    private static String cardFileName(int cardId) {
        return String.format(Locale.ROOT, "card-%02d.png", cardId);
    }

    private static CardMockupOptions parseOptions(String[] arguments) {
        Path root = DEFAULT_ROOT;
        Path input = null;
        Path output = null;
        boolean overwrite = false;
        boolean textless = false;
        Boolean explicitOverview = null;
        List<Integer> ids = null;
        for (String argument : arguments) {
            if (argument.startsWith("--root=")) {
                root = Path.of(argument.substring("--root=".length()));
            } else if (argument.startsWith("--input=")) {
                input = Path.of(argument.substring("--input=".length()));
            } else if (argument.startsWith("--output=")) {
                output = Path.of(argument.substring("--output=".length()));
            } else if (argument.startsWith("--ids=")) {
                ids = parseIds(argument.substring("--ids=".length()));
            } else if ("--overwrite".equals(argument)) {
                overwrite = true;
            } else if ("--textless".equals(argument)) {
                textless = true;
            } else if ("--no-overview".equals(argument)) {
                if (Boolean.TRUE.equals(explicitOverview)) {
                    throw new IllegalArgumentException("Конфликт флагов: --overview и --no-overview");
                }
                explicitOverview = false;
            } else if ("--overview".equals(argument)) {
                if (Boolean.FALSE.equals(explicitOverview)) {
                    throw new IllegalArgumentException("Конфликт флагов: --overview и --no-overview");
                }
                explicitOverview = true;
            } else if (!argument.startsWith("--")) {
                root = Path.of(argument);
            } else {
                throw new IllegalArgumentException("Неизвестный аргумент: " + argument);
            }
        }
        if (input == null) {
            input = root.resolve("generated");
        }
        if (output == null) {
            output = root.resolve("mockups");
        }
        if (ids == null) {
            ids = new ArrayList<>();
            for (int cardId = 0; cardId < DeckKind.FULL.size(); cardId++) {
                ids.add(cardId);
            }
        }
        boolean renderOverview = explicitOverview != null ? explicitOverview : !textless;
        return new CardMockupOptions(input, output, overwrite, textless, renderOverview, ids);
    }

    private static List<Integer> parseIds(String value) {
        List<Integer> ids = new ArrayList<>();
        Set<Integer> seenIds = new HashSet<>();
        for (String part : value.split(",", -1)) {
            String trimmedPart = part.trim();
            if (trimmedPart.isEmpty()) {
                throw new IllegalArgumentException("Пустой id карты в --ids: " + value);
            }
            int cardId;
            try {
                cardId = Integer.parseInt(trimmedPart);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Некорректный id карты в --ids: " + trimmedPart, exception);
            }
            if (cardId < 0 || cardId >= DeckKind.FULL.size()) {
                throw new IllegalArgumentException(
                        "id карты вне диапазона 0.." + (DeckKind.FULL.size() - 1) + ": " + cardId
                );
            }
            if (!seenIds.add(cardId)) {
                throw new IllegalArgumentException("Дублируется id карты в --ids: " + cardId);
            }
            ids.add(cardId);
        }
        return ids;
    }
}
