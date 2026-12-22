package org.fxstudy.oraclefx.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.ui.internal.Slot;
import org.fxstudy.oraclefx.ui.internal.art.TarotCardRenderer;

/**
 * Сцена с картами Таро в центре окна: рисует одну или три карты (веером)
 * в области справа от Оракула. Карты выезжают из колоды с переворотом и
 * мягким свечением; в покое остаётся только лёгкое «дыхание» ауры (12 к/с).
 */
public class TarotView extends Region {
    private static final double CARD_ASPECT_RATIO = TarotCardRenderer.CARD_ASPECT_RATIO;
    private static final double SUPERSAMPLE_FACTOR = 1.5;
    private static final double DEAL_DURATION_SECONDS = 0.62;
    private static final double DEAL_STAGGER_SECONDS = 0.11;
    private static final double DEAL_FINISH_PADDING_SECONDS = 0.12;
    private static final double AURA_STEP_SECONDS = 0.085;
    // ~12 к/с
    private static final long AURA_INTERVAL_NANOS = 80_000_000L;
    private static final int MAX_CARD_COUNT = 3;
    private static final int IMAGE_CACHE_LIMIT = 12;
    private final Canvas canvas = new Canvas(900, 700);
    private final AnimationTimer timer;
    private final List<Slot> slots = new ArrayList<>();
    private final Map<Long, Image> imageCache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Image> eldest) {
            return size() > IMAGE_CACHE_LIMIT;
        }
    };
    private long backImageKey = -1L;
    private Image backImage;
    private boolean isDealing = false;
    private boolean isRunning = false;
    private long dealStartNanos = 0L;
    private long lastPaintNanos = 0L;
    private double dealEndSeconds = 0.0;
    private double auraSeconds = 0.0;

    public TarotView() {
        // Слой декоративный: не перехватывает клики/фокус и растягивается на всю ячейку
        setMinSize(0, 0);
        setPrefSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setFocusTraversable(false);
        setMouseTransparent(true);
        canvas.setMouseTransparent(true);
        getChildren().add(canvas);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (isDealing) {
                    if (dealStartNanos == 0L) {
                        dealStartNanos = now;
                    }
                    double elapsedSeconds = (now - dealStartNanos) / 1_000_000_000.0;
                    paint(elapsedSeconds, false);
                    lastPaintNanos = now;
                    if (elapsedSeconds >= dealEndSeconds) {
                        isDealing = false;
                        auraSeconds = 0.0;
                        paint(auraSeconds, true);
                    }
                    return;
                }
                if (slots.isEmpty()) {
                    updateTimer();
                    return;
                }
                if (lastPaintNanos == 0L || now - lastPaintNanos >= AURA_INTERVAL_NANOS) {
                    lastPaintNanos = now;
                    auraSeconds += AURA_STEP_SECONDS;
                    paint(auraSeconds, true);
                }
            }
        };
        sceneProperty().addListener((observable, oldScene, newScene) -> updateTimer());
    }

    // =====================================================================
    //  Публичный API
    // =====================================================================
    /**
     * Показывает 1–3 карты; пустой список — очистить сцену.
     */
    public void show(List<Card> cards) {
        Objects.requireNonNull(cards, "cards");
        List<Card> validCards = List.copyOf(cards);
        if (validCards.size() > MAX_CARD_COUNT) {
            throw new IllegalArgumentException("В раскладе не может быть больше " + MAX_CARD_COUNT + " карт");
        }
        if (new HashSet<>(validCards).size() != validCards.size()) {
            throw new IllegalArgumentException("Карты в раскладе не должны повторяться");
        }
        if (validCards.isEmpty()) {
            clear();
            return;
        }
        slots.clear();
        for (int index = 0; index < validCards.size(); index++) {
            Card card = validCards.get(index);
            slots.add(new Slot(card, index, TarotCardRenderer.accentColor(card)));
        }
        layoutSlots();
        ensureImages();

        isDealing = true;
        dealStartNanos = 0L;
        lastPaintNanos = 0L;
        auraSeconds = 0.0;
        dealEndSeconds = DEAL_STAGGER_SECONDS * (slots.size() - 1)
                + DEAL_DURATION_SECONDS
                + DEAL_FINISH_PADDING_SECONDS;

        paint(0.0, false);
        updateTimer();
    }

    /**
     * Убирает карты и возвращает на сцену закрытую колоду.
     */
    public void clear() {
        if (slots.isEmpty() && !isDealing) {
            paint(auraSeconds, true);
            return;
        }
        slots.clear();
        isDealing = false;
        auraSeconds = 0.0;
        updateTimer();
        paint(auraSeconds, true);
    }

    // =====================================================================
    //  Компоновка
    // =====================================================================
    @Override
    protected void layoutChildren() {
        double width = Math.max(1.0, getWidth());
        double height = Math.max(1.0, getHeight());
        if (canvas.getWidth() != width || canvas.getHeight() != height) {
            canvas.setWidth(width);
            canvas.setHeight(height);
            canvas.relocate(0, 0);
        }
        if (!slots.isEmpty()) {
            layoutSlots();
            ensureImages();
        }
        if (isDealing) {
            // Анимация сама перерисует кадр на следующем тике
            if (!isRunning) {
                updateTimer();
            }
        } else {
            paint(auraSeconds, true);
        }
    }

    private void layoutSlots() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        if (width <= 1.0 || height <= 1.0 || slots.isEmpty()) {
            return;
        }
        // Слева оставляем место Оракулу, карты живут в оставшейся части окна
        double leftInset = Math.min(470.0, width * 0.44);
        double zoneWidth = Math.max(80.0, width - leftInset - 10.0);
        double zoneCenterX = leftInset + zoneWidth * 0.5;
        double availableHeight = Math.max(140.0, height - 64.0);
        double centerY = height * 0.47;

        int cardCount = slots.size();
        double cardWidth;
        if (cardCount == 1) {
            cardWidth = Math.min(zoneWidth * 0.72, availableHeight * 0.76 * CARD_ASPECT_RATIO);
            cardWidth = Math.max(90.0, Math.min(cardWidth, 330.0));
            slots.get(0).place(zoneCenterX, centerY, cardWidth, cardWidth / CARD_ASPECT_RATIO, -2.5, 1, 0.0);
        } else if (cardCount == 2) {
            cardWidth = Math.min((zoneWidth - 26.0) / 2.16, availableHeight * 0.72 * CARD_ASPECT_RATIO);
            cardWidth = Math.max(80.0, Math.min(cardWidth, 285.0));
            double cardHeight = cardWidth / CARD_ASPECT_RATIO;
            double cardStep = cardWidth * 0.56;
            double[] offsetsX = {-cardStep, cardStep};
            double[] rotations = {-4.5, 4.5};
            for (int index = 0; index < 2; index++) {
                slots
                    .get(index)
                    .place(
                            zoneCenterX + offsetsX[index],
                            centerY + 6.0,
                            cardWidth,
                            cardHeight,
                            rotations[index],
                            index + 1,
                            index * DEAL_STAGGER_SECONDS
                    );
            }
        } else {
            cardWidth = Math.min((zoneWidth - 14.0) / 2.84, availableHeight * 0.66 * CARD_ASPECT_RATIO);
            cardWidth = Math.max(74.0, Math.min(cardWidth, 208.0));
            double cardHeight = cardWidth / CARD_ASPECT_RATIO;
            double cardStep = cardWidth * 0.94;
            double[] offsetsX = {-cardStep, 0.0, cardStep};
            double[] offsetsY = {14.0, -10.0, 14.0};
            double[] rotations = {-7.0, 0.0, 7.0};
            int[] zOrders = {1, 3, 2};
            for (int index = 0; index < 3; index++) {
                slots
                    .get(index)
                    .place(
                            zoneCenterX + offsetsX[index],
                            centerY + offsetsY[index],
                            cardWidth,
                            cardHeight,
                            rotations[index],
                            zOrders[index],
                            index * DEAL_STAGGER_SECONDS
                    );
            }
        }
    }

    private void ensureImages() {
        for (Slot slot : slots) {
            int pixelWidth = Math.max(8, (int) Math.round(slot.width() * SUPERSAMPLE_FACTOR));
            int pixelHeight = Math.max(8, (int) Math.round(slot.height() * SUPERSAMPLE_FACTOR));
            long imageKey = ((long) slot.card().id() << 42) | ((long) pixelWidth << 21) | pixelHeight;
            Image faceImage = imageCache.computeIfAbsent(imageKey, ignored -> TarotCardRenderer.render(
                    slot.card(),
                    pixelWidth,
                    pixelHeight
            ));
            slot.faceImage(faceImage);
        }
        int pixelWidth = Math.max(8, (int) Math.round(defaultDeckWidth() * SUPERSAMPLE_FACTOR));
        int pixelHeight = Math.max(8, (int) Math.round(defaultDeckWidth() / CARD_ASPECT_RATIO * SUPERSAMPLE_FACTOR));
        long imageKey = ((long) pixelWidth << 21) | pixelHeight;
        if (imageKey != backImageKey || backImage == null) {
            backImageKey = imageKey;
            backImage = TarotCardRenderer.renderBack(pixelWidth, pixelHeight);
        }
    }

    private double defaultDeckWidth() {
        double width = Math.max(1.0, canvas.getWidth());
        double height = Math.max(1.0, canvas.getHeight());
        double zoneWidth = Math.max(80.0, width - Math.min(470.0, width * 0.44) - 10.0);
        double availableHeight = Math.max(140.0, height - 64.0);
        double cardWidth = Math.min(zoneWidth * 0.5, availableHeight * 0.48 * CARD_ASPECT_RATIO);
        return Math.max(84.0, Math.min(cardWidth, 230.0));
    }

    // =====================================================================
    //  Отрисовка
    // =====================================================================
    private void paint(double seconds, boolean isSettled) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        if (width <= 1.0 || height <= 1.0) {
            return;
        }
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, width, height);

        double leftInset = Math.min(470.0, width * 0.44);
        double zoneWidth = Math.max(80.0, width - leftInset - 10.0);
        double centerX = leftInset + zoneWidth * 0.5;
        double centerY = height * 0.47;
        double pulse = isSettled ? 0.72 + 0.28 * Math.sin(auraSeconds * 0.55) : Math.min(1.0, 0.35 + seconds * 1.2);
        drawAura(
                graphics,
                centerX,
                centerY,
                Math.max(zoneWidth * 0.62, height * 0.42),
                Math.min(1.0, pulse),
                isSettled ? 0.16 : 0.20
        );

        if (slots.isEmpty()) {
            drawDeck(graphics, centerX, centerY, defaultDeckWidth(), -3.0, 0.62, 0.5);
            return;
        }
        if (isDealing && !isSettled) {
            drawDeck(
                    graphics,
                    centerX,
                    centerY,
                    defaultDeckWidth(),
                    -3.0,
                    0.8,
                    0.38 * Math.max(0.0, 1.0 - seconds / 0.35)
            );
        }

        List<Slot> orderedSlots = new ArrayList<>(slots);
        orderedSlots.sort(Comparator.comparingInt(Slot::zOrder));

        for (Slot slot : orderedSlots) {
            double progress = isSettled ? 1.0 : clamp((seconds - slot.delaySeconds()) / DEAL_DURATION_SECONDS);
            if (progress <= 0.0) {
                continue;
            }
            double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
            double startCenterX = centerX;
            double startCenterY = centerY + 120.0;
            double startRotation = slot.rotationDegrees() - 16.0;
            double startScale = 0.66;

            double cardCenterX = startCenterX + (slot.centerX() - startCenterX) * eased;
            double cardCenterY = startCenterY + (slot.centerY() - startCenterY) * eased;
            double cardRotation = startRotation + (slot.rotationDegrees() - startRotation) * eased;
            double cardScale = startScale + (1.0 - startScale) * eased;
            // Переворот: 0..pi. До середины видна обложка, после — лицо.
            double flipAngle = Math.PI * clamp((progress - 0.30) / 0.46);
            boolean isFaceUp = flipAngle > Math.PI * 0.5;
            double flipScale = Math.max(0.045, Math.abs(Math.cos(flipAngle)));
            // Свечение: разгорается при появлении, вспыхивает на перевороте, гаснет в покое до мягкой ауры
            double twinkle = isSettled ? 0.55 + 0.35 * Math.sin(auraSeconds * 0.8 + slot.dealOrder() * 1.7) : 1.0;
            double glowStrength;
            if (isSettled) {
                glowStrength = twinkle;
            } else {
                double appear = Math.min(1.0, progress / 0.25);
                double burst = Math.exp(-Math.pow((progress - 0.55) / 0.16, 2.0));
                double glowFade = 1.0 - 0.45 * clamp((progress - 0.80) / 0.20);
                glowStrength = Math.min(1.3, (appear * 0.55 + burst * 0.9) * glowFade);
            }

            drawCardShadow(
                    graphics,
                    cardCenterX,
                    cardCenterY,
                    slot.width() * cardScale,
                    slot.height() * cardScale,
                    Math.min(1.0, progress * 1.4)
            );
            drawCardGlow(
                    graphics,
                    cardCenterX,
                    cardCenterY,
                    slot.width() * cardScale,
                    slot.height() * cardScale,
                    slot.accent(),
                    glowStrength
            );

            Image cardImage = isFaceUp ? slot.faceImage() : backImage;
            if (cardImage == null) {
                continue;
            }
            graphics.save();
            graphics.translate(cardCenterX, cardCenterY);
            graphics.rotate(cardRotation);
            graphics.scale(cardScale * flipScale, cardScale);
            graphics.drawImage(cardImage, -slot.width() * 0.5, -slot.height() * 0.5, slot.width(), slot.height());
            graphics.restore();
            // Искры в момент переворота
            if (!isSettled && progress > 0.48 && progress < 0.92) {
                drawSparkles(
                        graphics,
                        cardCenterX,
                        cardCenterY,
                        slot.width() * cardScale,
                        slot.height() * cardScale,
                        slot.accent(),
                        (progress - 0.48) / 0.44,
                        slot.dealOrder()
                );
            }
        }
    }

    private void drawAura(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            double strength,
            double alphaMax
    ) {
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.rgb(89, 224, 210, alphaMax * 0.55 * strength)),
                        new Stop(0.45, Color.rgb(110, 80, 210, alphaMax * 0.75 * strength)),
                        new Stop(0.78, Color.rgb(44, 24, 96, alphaMax * 0.45 * strength)),
                        new Stop(1.0, Color.rgb(10, 6, 24, 0.0))
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius * 0.92, radius * 2, radius * 1.84);
    }

    private void drawDeck(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double cardWidth,
            double rotationDegrees,
            double alpha,
            double glowAlpha
    ) {
        if (backImage == null) {
            // Картинка обложки ещё не готова — подготовим по текущему размеру
            int pixelWidth = Math.max(8, (int) Math.round(defaultDeckWidth() * SUPERSAMPLE_FACTOR));
            int pixelHeight =
                    Math.max(8, (int) Math.round(defaultDeckWidth() / CARD_ASPECT_RATIO * SUPERSAMPLE_FACTOR));
            backImageKey = ((long) pixelWidth << 21) | pixelHeight;
            backImage = TarotCardRenderer.renderBack(pixelWidth, pixelHeight);
        }
        double cardHeight = cardWidth / CARD_ASPECT_RATIO;
        double previousAlpha = graphics.getGlobalAlpha();
        // Стопка из трёх рубашек
        for (int index = 2; index >= 0; index--) {
            double offset = index * 5.0;
            double layerAlpha = alpha * (index == 0 ? 1.0 : 0.55);
            graphics.save();
            graphics.setGlobalAlpha(layerAlpha);
            graphics.translate(centerX + offset * 0.9, centerY + offset * 0.6);
            graphics.rotate(rotationDegrees + index * 1.2);
            if (index == 0) {
                drawCardGlow(graphics, 0, 0, cardWidth, cardHeight, Color.web("#9b7bff"), glowAlpha);
            }
            graphics.drawImage(backImage, -cardWidth * 0.5, -cardHeight * 0.5, cardWidth, cardHeight);
            graphics.restore();
        }
        graphics.setGlobalAlpha(previousAlpha);
    }

    private static void drawCardShadow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            double alphaValue
    ) {
        graphics.setFill(Color.rgb(3, 1, 10, clamp(0.42 * alphaValue)));
        graphics.fillOval(centerX - width * 0.50, centerY + height * 0.36, width * 1.0, height * 0.24);
    }

    private static void drawCardGlow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            Color accent,
            double glowAlpha
    ) {
        if (glowAlpha <= 0.01) {
            return;
        }
        double radius = Math.max(width, height) * 0.86;
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, alpha(accent, 0.32 * glowAlpha)),
                        new Stop(0.42, alpha(accent, 0.16 * glowAlpha)),
                        new Stop(0.75, alpha(accent, 0.05 * glowAlpha)),
                        new Stop(1.0, alpha(accent, 0.0))
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius * 0.95, radius * 2, radius * 1.9);
    }

    private static void drawSparkles(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            Color accent,
            double progress,
            int cardOrder
    ) {
        double sparkleFade = Math.sin(Math.PI * clamp(progress));
        if (sparkleFade <= 0.02) {
            return;
        }
        int sparkleCount = 7;
        for (int index = 0; index < sparkleCount; index++) {
            double angle = (index * 51.4 + cardOrder * 37.0) * Math.PI / 180.0;
            double distance =
                    (0.58 + 0.18 * ((index * 7 + cardOrder) % 3)) * Math.max(width, height) * (0.72 + 0.28 * progress);
            double sparkX = centerX + Math.cos(angle) * distance * 0.82;
            double sparkY = centerY + Math.sin(angle) * distance;
            double sparkRadius = (2.0 + (index % 3) * 1.3) * (0.6 + 0.6 * sparkleFade);
            graphics.setFill(alpha(accent, 0.85 * sparkleFade));
            graphics.fillOval(sparkX - sparkRadius, sparkY - sparkRadius, sparkRadius * 2, sparkRadius * 2);
            if (index % 2 == 0) {
                graphics.setStroke(alpha(Color.web("#fff3d6"), 0.75 * sparkleFade));
                graphics.setLineWidth(1.2);
                double rayLength = sparkRadius * 3.0;
                graphics.strokeLine(sparkX - rayLength, sparkY, sparkX + rayLength, sparkY);
                graphics.strokeLine(sparkX, sparkY - rayLength, sparkX, sparkY + rayLength);
            }
        }
    }

    private void updateTimer() {
        boolean shouldRun = getScene() != null && !slots.isEmpty();
        if (shouldRun && !isRunning) {
            isRunning = true;
            dealStartNanos = 0L;
            lastPaintNanos = 0L;
            timer.start();
        } else if (!shouldRun && isRunning) {
            isRunning = false;
            timer.stop();
        }
    }

    private static Color alpha(Color color, double alphaValue) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0.0, Math.min(1.0, alphaValue)));
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
