package org.fxstudy.oraclefx.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import org.fxstudy.oraclefx.ui.internal.oracle.Mote;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleBackdropRenderer;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleFigureRenderer;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleMetrics;
import org.fxstudy.oraclefx.ui.internal.oracle.OraclePropsRenderer;
import org.fxstudy.oraclefx.ui.internal.oracle.Star;

/**
 * Анимированная сцена Оракула: шатёр, свечи, хрустальный шар и сам Оракул.
 * Рисуется на Canvas в логическом пространстве 760x900 и масштабируется под размер панели.
 */
public class OracleView extends Region {
    private static final double BLINK_DURATION_SECONDS = 0.16;
    private static final double BLINK_MIN_DELAY_SECONDS = 2.4;
    private static final double BLINK_DELAY_RANGE_SECONDS = 2.6;
    // ~40 fps
    private static final long FRAME_INTERVAL_NANOS = 25_000_000L;
    // ~14 fps для мерцания звёзд
    private static final long STAR_INTERVAL_NANOS = 70_000_000L;
    private static final int STAR_COUNT = 220;
    private static final int MOTE_COUNT = 28;
    private static final double TALK_DURATION_SECONDS = 0.55;
    private static final double VISION_BURST_DURATION_SECONDS = 0.3;
    private static final double VISION_EFFECT_DURATION_SECONDS = 1.9;
    private final Canvas backgroundCanvas = new Canvas(OracleMetrics.LOGICAL_WIDTH, OracleMetrics.LOGICAL_HEIGHT);
    private final Canvas starsCanvas = new Canvas(OracleMetrics.LOGICAL_WIDTH, OracleMetrics.LOGICAL_HEIGHT);
    private final Canvas oracleCanvas = new Canvas(OracleMetrics.LOGICAL_WIDTH, OracleMetrics.LOGICAL_HEIGHT);
    private final AnimationTimer animationTimer;
    private long animationStartNanos;
    private long lastFrameNanos;
    private long lastStarRenderNanos;
    private boolean staticLayerDirty = true;
    private boolean starLayerDirty = true;
    private double elapsedSeconds;
    private double talkingUntil = -1.0;
    private double visionStartedAt = -1.0;
    private double nextBlinkAt = 1.8;
    private double blinkStartedAt = -1.0;
    private final Random random = new Random(1337);
    private final List<Star> stars = new ArrayList<>();
    private final List<Mote> motes = new ArrayList<>();

    public OracleView() {
        // Полноэкранный фоновый слой: растягивается на всё окно
        setMinSize(0, 0);
        setPrefSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setFocusTraversable(false);
        backgroundCanvas.setMouseTransparent(true);
        starsCanvas.setMouseTransparent(true);
        oracleCanvas.setMouseTransparent(true);
        getChildren().addAll(backgroundCanvas, starsCanvas, oracleCanvas);
        seedStars();
        seedMotes();

        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (animationStartNanos == 0L) {
                    animationStartNanos = now;
                }
                if (lastFrameNanos != 0L && now - lastFrameNanos < FRAME_INTERVAL_NANOS) {
                    return;
                }
                lastFrameNanos = now;
                elapsedSeconds = (now - animationStartNanos) / 1_000_000_000.0;
                if (staticLayerDirty) {
                    staticLayerDirty = false;
                    renderStatic();
                    starLayerDirty = true;
                }
                render();
                // Звёзды мерцают медленнее Оракула — так меньше нагрузка на CPU
                if (starLayerDirty || lastStarRenderNanos == 0L || now - lastStarRenderNanos >= STAR_INTERVAL_NANOS) {
                    starLayerDirty = false;
                    lastStarRenderNanos = now;
                    renderStars();
                }
            }
        };
        sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                animationStartNanos = 0L;
                lastFrameNanos = 0L;
                lastStarRenderNanos = 0L;
                animationTimer.start();
            } else {
                animationTimer.stop();
            }
        });
    }

    /**
     * Оракул начинает «говорить» (шевелить губами). Вызывается при печати текста в чате/предсказании.
     */
    public void speak() {
        talkingUntil = Math.max(talkingUntil, elapsedSeconds + TALK_DURATION_SECONDS);
    }

    /**
     * Вспышка и волна в хрустальном шаре — реакция на появление карт.
     */
    public void vision() {
        if (visionStartedAt >= 0 && elapsedSeconds - visionStartedAt < VISION_BURST_DURATION_SECONDS) {
            return;
        }
        visionStartedAt = elapsedSeconds;
    }

    @Override
    protected void layoutChildren() {
        double width = Math.max(1, getWidth());
        double height = Math.max(1, getHeight());
        double oracleWidth = Math.max(1, OracleMetrics.canvasWidth(width, height));
        if (backgroundCanvas.getWidth() != width || backgroundCanvas.getHeight() != height) {
            backgroundCanvas.setWidth(width);
            backgroundCanvas.setHeight(height);
            starsCanvas.setWidth(width);
            starsCanvas.setHeight(height);
            staticLayerDirty = true;
            starLayerDirty = true;
        }
        if (oracleCanvas.getWidth() != oracleWidth || oracleCanvas.getHeight() != height) {
            oracleCanvas.setWidth(oracleWidth);
            oracleCanvas.setHeight(height);
        }
        backgroundCanvas.relocate(0, 0);
        starsCanvas.relocate(0, 0);
        oracleCanvas.relocate(0, 0);
        if (staticLayerDirty) {
            staticLayerDirty = false;
            renderStatic();
        }
        render();
        renderStars();
    }

    private void seedStars() {
        Random seedRandom = new Random(42);
        for (int i = 0; i < STAR_COUNT; i++) {
            double radius = 0.45 + seedRandom.nextDouble() * seedRandom.nextDouble() * 2.3;
            stars.add(
                    new Star(
                            seedRandom.nextDouble(),
                            seedRandom.nextDouble(),
                            radius,
                            seedRandom.nextDouble() * Math.PI * 2,
                            0.5 + seedRandom.nextDouble() * 2.0,
                            radius > 1.6 && seedRandom.nextDouble() < 0.75,
                            seedRandom.nextInt(3)
                    )
            );
        }
    }

    private void seedMotes() {
        Random seedRandom = new Random(11);
        for (int i = 0; i < MOTE_COUNT; i++) {
            motes.add(
                    new Mote(
                            60 + seedRandom.nextDouble() * 640,
                            seedRandom.nextDouble() * 720,
                            10 + seedRandom.nextDouble() * 22,
                            1.4 + seedRandom.nextDouble() * 2.2,
                            seedRandom.nextBoolean()
                    )
            );
        }
    }

    /**
     * Статичный слой: фон, шатёр на всё окно и виньетка. Перерисовывается только при изменении размера.
     */
    private void renderStatic() {
        double width = backgroundCanvas.getWidth();
        double height = backgroundCanvas.getHeight();
        if (width <= 1 || height <= 1) {
            return;
        }
        GraphicsContext graphics = backgroundCanvas.getGraphicsContext2D();
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        graphics.setGlobalAlpha(1.0);
        OracleBackdropRenderer.renderStatic(graphics, width, height);
    }

    /**
     * Слой мерцающих звёзд по всей площади окна (обновляется реже Оракула).
     */
    private void renderStars() {
        double width = starsCanvas.getWidth();
        double height = starsCanvas.getHeight();
        if (width <= 1 || height <= 1) {
            return;
        }
        GraphicsContext graphics = starsCanvas.getGraphicsContext2D();
        OracleBackdropRenderer.renderStars(graphics, width, height, stars, elapsedSeconds);
    }

    private void render() {
        double width = oracleCanvas.getWidth();
        double height = oracleCanvas.getHeight();
        if (width <= 1 || height <= 1) {
            return;
        }
        GraphicsContext graphics = oracleCanvas.getGraphicsContext2D();
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        graphics.setGlobalAlpha(1.0);
        graphics.clearRect(0, 0, width, height);
        // Оракул со столом и шаром живёт в левом краю окна
        double sceneScale = OracleMetrics.scale(height);
        double translateX = OracleMetrics.translateX(Math.max(1.0, getWidth()), height);
        // --- моргание ---
        double blink = 0.0;
        if (blinkStartedAt >= 0) {
            double blinkProgress = (elapsedSeconds - blinkStartedAt) / BLINK_DURATION_SECONDS;
            if (blinkProgress >= 1.0) {
                blinkStartedAt = -1;
            } else {
                blink = Math.sin(Math.PI * blinkProgress);
            }
        } else if (elapsedSeconds >= nextBlinkAt) {
            blinkStartedAt = elapsedSeconds;
            nextBlinkAt = elapsedSeconds + BLINK_MIN_DELAY_SECONDS + random.nextDouble() * BLINK_DELAY_RANGE_SECONDS;
        }
        // --- речь ---
        boolean talking = elapsedSeconds < talkingUntil;
        double mouthOpen = 0.0;
        if (talking) {
            double mouthPhase = 0.5 + 0.5 * Math.sin(elapsedSeconds * 18.5);
            mouthOpen = 0.12 + 0.78 * mouthPhase * (0.65 + 0.35 * Math.sin(elapsedSeconds * 7.1 + 0.7));
            double speechFade = Math.min(1.0, Math.max(0.0, (talkingUntil - elapsedSeconds) / 0.2));
            mouthOpen *= speechFade;
        }
        // --- видение ---
        double visionElapsed = visionStartedAt >= 0 ? elapsedSeconds - visionStartedAt : VISION_EFFECT_DURATION_SECONDS;
        double visionEnvelope = visionElapsed < VISION_EFFECT_DURATION_SECONDS
                ? Math.min(1.0, visionElapsed / 0.14) * Math.exp(-visionElapsed * 1.9)
                : 0.0;
        mouthOpen = Math.max(mouthOpen, visionEnvelope * 0.22);
        // --- дыхание и покачивание ---
        double breath = Math.sin(elapsedSeconds * 1.45);
        double bodyOffsetX = Math.sin(elapsedSeconds * 0.62) * 3.0;
        double bodyOffsetY = breath * 2.2 - visionEnvelope * 2.0;
        double headOffsetX = bodyOffsetX * 0.55 + Math.sin(elapsedSeconds * 0.87 + 0.6) * 3.2;
        double headOffsetY = bodyOffsetY + Math.sin(elapsedSeconds * 1.26 + 0.3) * 2.0;
        double headTilt =
                Math.sin(elapsedSeconds * 0.74 + 0.4) * 1.9 + visionEnvelope * Math.sin(elapsedSeconds * 3.0) * 4.0;

        graphics.save();
        graphics.translate(translateX, 0.0);
        graphics.scale(sceneScale, sceneScale);

        graphics.save();
        graphics.translate(bodyOffsetX, bodyOffsetY);
        OracleFigureRenderer.drawRobe(graphics, visionEnvelope);
        OracleFigureRenderer.drawNeck(graphics);
        graphics.restore();

        OracleFigureRenderer.drawHead(
                graphics,
                headOffsetX,
                headOffsetY,
                headTilt,
                blink,
                mouthOpen,
                visionEnvelope,
                elapsedSeconds,
                talking
        );

        graphics.save();
        graphics.translate(bodyOffsetX, bodyOffsetY);
        OracleFigureRenderer.drawNecklace(graphics);
        OracleFigureRenderer.drawArms(graphics, elapsedSeconds, visionEnvelope);
        graphics.restore();

        OraclePropsRenderer.drawTable(graphics);
        OraclePropsRenderer.drawCrystalBall(graphics, elapsedSeconds, visionEnvelope, visionElapsed);
        OraclePropsRenderer.drawCandles(graphics, elapsedSeconds);
        OraclePropsRenderer.drawMotes(graphics, elapsedSeconds, motes);

        graphics.restore();
    }
}
