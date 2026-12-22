package org.fxstudy.oraclefx.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import org.fxstudy.oraclefx.ui.internal.Mote;
import org.fxstudy.oraclefx.ui.internal.Star;

/**
 * Анимированная сцена Оракула: шатёр, свечи, хрустальный шар и сам Оракул.
 * Рисуется на Canvas в логическом пространстве 760x900 и масштабируется под размер панели.
 */
public class OracleView extends Region {
    private static final double LOGICAL_W = 760.0;
    private static final double LOGICAL_H = 900.0;
    private static final double FOOTER_H = 74.0;
    private static final double BLINK_DURATION = 0.16;
    // ~40 fps
    private static final long FRAME_INTERVAL_NANOS = 25_000_000L;
    // ~14 fps для мерцания звёзд
    private static final long STAR_INTERVAL_NANOS = 70_000_000L;
    private final Canvas background = new Canvas(760, 900);
    private final Canvas starsCanvas = new Canvas(760, 900);
    private final Canvas canvas = new Canvas(760, 900);
    private final AnimationTimer timer;
    private long startNanos = 0L;
    private long lastFrameNanos = 0L;
    private long lastStarNanos = 0L;
    private boolean staticDirty = true;
    private boolean starDirty = true;
    private double time = 0.0;
    private double talkUntil = -1.0;
    private double visionAt = -1.0;
    private double nextBlinkAt = 1.8;
    private double blinkAt = -1.0;
    private final Random rng = new Random(1337);
    private final List<Star> stars = new ArrayList<>();
    private final List<Mote> motes = new ArrayList<>();
    // ---- палитра и градиенты ----
    private final Paint bgPaint = new LinearGradient(
            0,
            0,
            0,
            1,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#191033")),
            new Stop(0.55, Color.web("#0e0922")),
            new Stop(1, Color.web("#070411"))
    );
    private final Paint vignettePaint = new RadialGradient(
            0,
            0,
            0.5,
            0.5,
            0.86,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(4, 2, 12, 0.0)),
            new Stop(0.62, Color.rgb(4, 2, 12, 0.0)),
            new Stop(1, Color.rgb(4, 2, 12, 0.62))
    );
    private final Paint haloPaint = new RadialGradient(
            0,
            0,
            380,
            330,
            360,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(151, 92, 255, 0.34)),
            new Stop(0.45, Color.rgb(92, 61, 190, 0.16)),
            new Stop(1, Color.rgb(30, 15, 70, 0.0))
    );
    private final Paint canopyPaint = new LinearGradient(
            0,
            -10,
            0,
            170,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#32115f")),
            new Stop(0.6, Color.web("#230b49")),
            new Stop(1, Color.web("#170733"))
    );
    private final Paint curtainPaint = new LinearGradient(
            -260,
            0,
            160,
            0,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#0d0420")),
            new Stop(0.55, Color.web("#1b0838")),
            new Stop(0.8, Color.web("#3d1a72")),
            new Stop(0.93, Color.web("#2a0f55")),
            new Stop(1, Color.web("#15062f"))
    );
    private final Paint robePaint = new LinearGradient(
            0,
            436,
            0,
            780,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#512291")),
            new Stop(0.5, Color.web("#371468")),
            new Stop(1, Color.web("#1c093e"))
    );
    private final Paint robeSleevePaint = new LinearGradient(
            0,
            495,
            0,
            625,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#4c1f86")),
            new Stop(1, Color.web("#2a0f52"))
    );
    private final Paint neckPaint = new LinearGradient(
            0,
            382,
            0,
            465,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#d79b75")),
            new Stop(0.55, Color.web("#e9b68f")),
            new Stop(1, Color.web("#d0946d"))
    );
    private final Paint hoodPaint = new LinearGradient(
            0,
            214,
            0,
            434,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#5d2c9e")),
            new Stop(0.55, Color.web("#3d1876")),
            new Stop(1, Color.web("#260c50"))
    );
    private final Paint facePaint = new RadialGradient(
            0,
            0,
            362,
            310,
            100,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#fbe3c8")),
            new Stop(0.55, Color.web("#f1c8a3")),
            new Stop(1, Color.web("#d79b75"))
    );
    private final Paint scarfFrontPaint = new LinearGradient(
            286,
            394,
            474,
            510,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#5a2a99")),
            new Stop(0.5, Color.web("#401a7c")),
            new Stop(1, Color.web("#2b0e5c"))
    );
    private final Paint clothPaint = new LinearGradient(
            0,
            700,
            0,
            850,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#4a2284")),
            new Stop(0.45, Color.web("#331460")),
            new Stop(1, Color.web("#190a36"))
    );
    private final Paint tableTopPaint = new LinearGradient(
            0,
            674,
            0,
            726,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#4e2a8a")),
            new Stop(0.5, Color.web("#2a1352")),
            new Stop(1, Color.web("#180a33"))
    );
    private final Paint ballFillPaint = new RadialGradient(
            0,
            0,
            350,
            592,
            100,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#e8fffb")),
            new Stop(0.16, Color.web("#8df3e6")),
            new Stop(0.45, Color.web("#2e9fae")),
            new Stop(0.75, Color.web("#1b4a8a")),
            new Stop(1, Color.web("#101342"))
    );
    private final Paint ballGlowPaint = new RadialGradient(
            0,
            0,
            380,
            620,
            150,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(130, 255, 240, 0.8)),
            new Stop(0.35, Color.rgb(75, 205, 220, 0.36)),
            new Stop(1, Color.rgb(40, 90, 200, 0.0))
    );
    private final Paint candlePaint = new LinearGradient(
            0,
            0,
            1,
            0,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f7ead0")),
            new Stop(0.35, Color.web("#fff4dd")),
            new Stop(0.7, Color.web("#d2b07a")),
            new Stop(1, Color.web("#a8844f"))
    );
    private final Paint goldSaucerPaint = new LinearGradient(
            0,
            0,
            0,
            1,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f3d78b")),
            new Stop(0.55, Color.web("#c59a45")),
            new Stop(1, Color.web("#8a6428"))
    );
    private final Paint flamePaint = new RadialGradient(
            0,
            0,
            0,
            16,
            24,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#fffce0")),
            new Stop(0.3, Color.web("#ffe066")),
            new Stop(0.7, Color.web("#ff9a2e")),
            new Stop(1, Color.rgb(255, 90, 20, 0.85))
    );
    private final Paint flameGlowPaint = new RadialGradient(
            0,
            0,
            0,
            0,
            50,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(255, 190, 80, 0.55)),
            new Stop(0.45, Color.rgb(255, 130, 45, 0.2)),
            new Stop(1, Color.rgb(255, 100, 30, 0.0))
    );
    private final Paint standTopPaint = new LinearGradient(
            0,
            670,
            0,
            694,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f3d78b")),
            new Stop(0.5, Color.web("#c79a45")),
            new Stop(1, Color.web("#7e5a22"))
    );

    public OracleView() {
        // Полноэкранный фоновый слой: растягивается на всё окно
        setMinSize(0, 0);
        setPrefSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setFocusTraversable(false);
        background.setMouseTransparent(true);
        starsCanvas.setMouseTransparent(true);
        canvas.setMouseTransparent(true);
        getChildren().addAll(background, starsCanvas, canvas);
        seedStars();
        seedMotes();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (startNanos == 0L) {
                    startNanos = now;
                }
                if (lastFrameNanos != 0L && now - lastFrameNanos < FRAME_INTERVAL_NANOS) {
                    return;
                }
                lastFrameNanos = now;
                time = (now - startNanos) / 1_000_000_000.0;
                if (staticDirty) {
                    staticDirty = false;
                    renderStatic();
                    starDirty = true;
                }
                render();
                // Звёзды мерцают медленнее Оракула — так меньше нагрузка на CPU
                if (starDirty || lastStarNanos == 0L || now - lastStarNanos >= STAR_INTERVAL_NANOS) {
                    starDirty = false;
                    lastStarNanos = now;
                    renderStars();
                }
            }
        };
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                startNanos = 0L;
                lastFrameNanos = 0L;
                lastStarNanos = 0L;
                timer.start();
            } else {
                timer.stop();
            }
        });
    }

    /**
     * Оракул начинает «говорить» (шевелить губами). Вызывается при печати текста в чате/предсказании.
     */
    public void speak() {
        talkUntil = Math.max(talkUntil, time + 0.55);
    }

    /**
     * Вспышка и волна в хрустальном шаре — реакция на появление карт.
     */
    public void vision() {
        if (visionAt >= 0 && time - visionAt < 0.3) {
            return;
        }
        visionAt = time;
    }

    @Override
    protected void layoutChildren() {
        double w = Math.max(1, getWidth());
        double h = Math.max(1, getHeight());
        double oracleW = Math.min(w, Math.ceil(oracleCenterX(w) + 400.0 * oracleScale(h)));
        if (background.getWidth() != w || background.getHeight() != h) {
            background.setWidth(w);
            background.setHeight(h);
            starsCanvas.setWidth(w);
            starsCanvas.setHeight(h);
            staticDirty = true;
            starDirty = true;
        }
        if (canvas.getWidth() != oracleW || canvas.getHeight() != h) {
            canvas.setWidth(oracleW);
            canvas.setHeight(h);
        }
        background.relocate(0, 0);
        starsCanvas.relocate(0, 0);
        canvas.relocate(0, 0);
        if (staticDirty) {
            staticDirty = false;
            renderStatic();
        }
        render();
        renderStars();
    }

    private static double oracleScale(double h) {
        return Math.max(200.0, h - FOOTER_H) / LOGICAL_H;
    }

    private static double oracleCenterX(double w) {
        return Math.min(260.0, w * 0.34);
    }

    private static double oracleTx(double w, double h) {
        return oracleCenterX(w) - 380.0 * oracleScale(h);
    }

    // =====================================================================
    //  Данные для фоновых звёзд и парящих искр
    // =====================================================================
    private void seedStars() {
        Random r = new Random(42);
        for (int i = 0; i < 220; i++) {
            double rad = 0.45 + r.nextDouble() * r.nextDouble() * 2.3;
            stars.add(
                    new Star(
                            r.nextDouble(),
                            r.nextDouble(),
                            rad,
                            r.nextDouble() * Math.PI * 2,
                            0.5 + r.nextDouble() * 2.0,
                            rad > 1.6 && r.nextDouble() < 0.75,
                            r.nextInt(3)
                    )
            );
        }
    }

    private void seedMotes() {
        Random r = new Random(11);
        for (int i = 0; i < 28; i++) {
            motes.add(
                    new Mote(
                            60 + r.nextDouble() * 640,
                            r.nextDouble() * 720,
                            10 + r.nextDouble() * 22,
                            1.4 + r.nextDouble() * 2.2,
                            r.nextBoolean()
                    )
            );
        }
    }

    // =====================================================================
    //  Главный рендер
    // =====================================================================
    /**
     * Статичный слой: фон, шатёр на всё окно и виньетка. Перерисовывается только при изменении размера.
     */
    private void renderStatic() {
        double w = background.getWidth();
        double h = background.getHeight();
        if (w <= 1 || h <= 1) {
            return;
        }
        GraphicsContext gc = background.getGraphicsContext2D();
        gc.setFillRule(FillRule.NON_ZERO);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.setGlobalAlpha(1.0);

        gc.setFill(bgPaint);
        gc.fillRect(0, 0, w, h);

        double scale = oracleScale(h);
        double tx = oracleTx(w, h);
        // Ореол за Оракулом
        gc.save();
        gc.translate(tx, 0);
        gc.scale(scale, scale);
        gc.setGlobalAlpha(0.85);
        gc.setFill(haloPaint);
        gc.fillOval(20, -30, 720, 720);
        gc.restore();
        // Шатёр во всю ширину окна
        gc.save();
        gc.scale(scale, scale);
        drawCurtains(gc, w / scale);
        gc.restore();
        // Виньетка по краям окна
        gc.setGlobalAlpha(1.0);
        gc.setFill(vignettePaint);
        gc.fillRect(0, 0, w, h);
        // Затемнённая «сцена» под нижней панелью кнопок
        double footerH = Math.min(130.0, Math.max(88.0, FOOTER_H + 28.0));
        gc.setFill(
                new LinearGradient(
                        0,
                        h - footerH,
                        0,
                        h,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.rgb(7, 4, 16, 0.0)),
                        new Stop(0.55, Color.rgb(7, 4, 16, 0.62)),
                        new Stop(1.0, Color.rgb(7, 4, 16, 0.96))
                )
        );
        gc.fillRect(0, h - footerH, w, footerH);
    }

    /**
     * Слой мерцающих звёзд по всей площади окна (обновляется реже Оракула).
     */
    private void renderStars() {
        double w = starsCanvas.getWidth();
        double h = starsCanvas.getHeight();
        if (w <= 1 || h <= 1) {
            return;
        }
        GraphicsContext gc = starsCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setGlobalAlpha(1.0);

        double rs = Math.max(0.75, Math.min(1.7, h / 900.0));
        for (Star st : stars) {
            double tw = 0.45 + 0.55 * (0.5 + 0.5 * Math.sin(time * st.speed + st.phase));
            Color c = switch (st.tint) {
                case 0 -> Color.web("#fff1c9");
                case 1 -> Color.web("#b8f4ff");
                default -> Color.web("#e9d5ff");
            };
            double x = st.nx * w;
            double y = st.ny * h;
            double r = st.r * rs;
            gc.setGlobalAlpha(tw * 0.8);
            gc.setFill(c);
            gc.fillOval(x - r, y - r, r * 2, r * 2);
            if (st.sparkle) {
                gc.setGlobalAlpha(tw * 0.5);
                gc.setStroke(c);
                gc.setLineWidth(0.9 * rs);
                gc.strokeLine(x - r * 2.8, y, x + r * 2.8, y);
                gc.strokeLine(x, y - r * 2.8, x, y + r * 2.8);
            }
        }
        gc.setGlobalAlpha(1.0);
    }

    private void render() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 1 || h <= 1) {
            return;
        }
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFillRule(FillRule.NON_ZERO);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.setGlobalAlpha(1.0);
        gc.clearRect(0, 0, w, h);
        // Оракул со столом и шаром живёт в левом краю окна
        double scale = oracleScale(h);
        double tx = oracleTx(Math.max(1.0, getWidth()), h);
        double ty = 0.0;
        // --- моргание ---
        double blink = 0.0;
        if (blinkAt >= 0) {
            double u = (time - blinkAt) / BLINK_DURATION;
            if (u >= 1.0) {
                blinkAt = -1;
            } else {
                blink = Math.sin(Math.PI * u);
            }
        } else if (time >= nextBlinkAt) {
            blinkAt = time;
            nextBlinkAt = time + 2.4 + rng.nextDouble() * 2.6;
        }
        // --- речь ---
        boolean talking = time < talkUntil;
        double mouthOpen = 0.0;
        if (talking) {
            double m = 0.5 + 0.5 * Math.sin(time * 18.5);
            mouthOpen = 0.12 + 0.78 * m * (0.65 + 0.35 * Math.sin(time * 7.1 + 0.7));
            double fade = Math.min(1.0, Math.max(0.0, (talkUntil - time) / 0.2));
            mouthOpen *= fade;
        }
        // --- видение ---
        double ve = visionAt >= 0 ? time - visionAt : 99.0;
        double visionEnv = ve < 1.9 ? Math.min(1.0, ve / 0.14) * Math.exp(-ve * 1.9) : 0.0;
        mouthOpen = Math.max(mouthOpen, visionEnv * 0.22);
        // --- дыхание и покачивание ---
        double breath = Math.sin(time * 1.45);
        double bodyX = Math.sin(time * 0.62) * 3.0;
        double bodyY = breath * 2.2 - visionEnv * 2.0;
        double headX = bodyX * 0.55 + Math.sin(time * 0.87 + 0.6) * 3.2;
        double headY = bodyY + Math.sin(time * 1.26 + 0.3) * 2.0;
        double headTilt = Math.sin(time * 0.74 + 0.4) * 1.9 + visionEnv * Math.sin(time * 3.0) * 4.0;

        gc.save();
        gc.translate(tx, ty);
        gc.scale(scale, scale);

        gc.save();
        gc.translate(bodyX, bodyY);
        drawRobe(gc, visionEnv);
        drawNeck(gc);
        gc.restore();

        drawHead(gc, headX, headY, headTilt, blink, mouthOpen, visionEnv, time, talking);

        gc.save();
        gc.translate(bodyX, bodyY);
        drawMonista(gc);
        drawArms(gc, time, visionEnv);
        gc.restore();

        drawTable(gc);
        drawBall(gc, time, visionEnv, ve);
        drawCandles(gc, time);
        drawMotes(gc, time);

        gc.restore();
    }

    // =====================================================================
    //  Шатёр: балдахин и шторы
    // =====================================================================
    private void drawCurtains(GraphicsContext gc, double logicalWidth) {
        double xRight = logicalWidth + 240;
        double xLeft = -240;
        double bottom = 112;
        int scallops = Math.max(4, (int) Math.round((xRight - xLeft) / 170.0));
        double step = (xRight - xLeft) / scallops;

        gc.save();
        // Балдахин
        gc.setFill(canopyPaint);
        gc.beginPath();
        gc.moveTo(xLeft, -20);
        gc.lineTo(xRight, -20);
        gc.lineTo(xRight, bottom);
        for (int i = 0; i < scallops; i++) {
            double xs = xRight - i * step;
            double xe = xs - step;
            gc.bezierCurveTo(xs - step * 0.25, bottom + 62, xe + step * 0.25, bottom + 62, xe, bottom);
        }
        gc.closePath();
        gc.fill();
        // Золотая кайма по фестонам
        gc.setStroke(gold(0.72));
        gc.setLineWidth(2.6);
        gc.beginPath();
        gc.moveTo(xLeft, bottom);
        for (int i = 0; i < scallops; i++) {
            double xs = xLeft + i * step;
            double xe = xs + step;
            gc.bezierCurveTo(xs + step * 0.25, bottom + 62, xe - step * 0.25, bottom + 62, xe, bottom);
        }
        gc.stroke();
        // Тонкая декоративная линия повыше
        gc.setStroke(gold(0.16));
        gc.setLineWidth(1.2);
        gc.beginPath();
        gc.moveTo(xLeft, bottom - 10);
        gc.bezierCurveTo(logicalWidth * 0.25, bottom + 18, logicalWidth * 0.75, bottom + 18, xRight, bottom - 10);
        gc.stroke();
        // Кисти на стыках фестонов
        for (int i = 1; i < scallops; i++) {
            double x = xLeft + i * step;
            drawTassel(gc, x, bottom + 1, 22, 1.0);
        }
        gc.restore();
        // Боковые шторы (левая и зеркальная правая)
        drawLeftCurtain(gc);
        gc.save();
        gc.translate(logicalWidth, 0);
        gc.scale(-1, 1);
        drawLeftCurtain(gc);
        gc.restore();
    }

    private void drawLeftCurtain(GraphicsContext gc) {
        gc.save();
        gc.setFill(curtainPaint);
        gc.beginPath();
        gc.moveTo(-260, 60);
        gc.lineTo(158, 96);
        gc.bezierCurveTo(168, 220, 108, 332, 100, 430);
        gc.bezierCurveTo(124, 528, 74, 660, 14, 800);
        gc.lineTo(-260, 830);
        gc.closePath();
        gc.fill();
        // Складки
        gc.setLineWidth(3.0);
        gc.setStroke(Color.rgb(8, 3, 22, 0.38));
        gc.beginPath();
        gc.moveTo(-170, 74);
        gc.bezierCurveTo(-150, 260, -80, 520, -260, 700);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(20, 88);
        gc.bezierCurveTo(36, 220, 62, 330, 96, 426);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(104, 440);
        gc.bezierCurveTo(84, 540, 48, 660, 4, 774);
        gc.stroke();

        gc.setStroke(Color.rgb(220, 170, 255, 0.10));
        gc.beginPath();
        gc.moveTo(-80, 80);
        gc.bezierCurveTo(-60, 260, 0, 540, -140, 760);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(78, 92);
        gc.bezierCurveTo(86, 225, 92, 330, 99, 424);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(112, 446);
        gc.bezierCurveTo(104, 548, 76, 668, 32, 784);
        gc.stroke();
        // Золотая окантовка внутреннего края
        gc.setStroke(gold(0.6));
        gc.setLineWidth(2.2);
        gc.beginPath();
        gc.moveTo(158, 96);
        gc.bezierCurveTo(168, 220, 108, 332, 100, 430);
        gc.bezierCurveTo(124, 528, 74, 660, 14, 800);
        gc.stroke();
        // Подхват с кистью
        gc.setStroke(Color.rgb(8, 3, 22, 0.45));
        gc.setLineWidth(8);
        gc.beginPath();
        gc.moveTo(-26, 432);
        gc.quadraticCurveTo(40, 452, 102, 430);
        gc.stroke();
        gc.setStroke(gold(0.9));
        gc.setLineWidth(5);
        gc.beginPath();
        gc.moveTo(-26, 430);
        gc.quadraticCurveTo(40, 450, 102, 428);
        gc.stroke();
        drawTassel(gc, 96, 434, 42, 1.0);
        gc.restore();
    }

    private void drawTassel(GraphicsContext gc, double x, double y, double len, double sc) {
        gc.save();
        gc.setStroke(gold(0.8));
        gc.setLineWidth(2.2 * sc);
        gc.beginPath();
        gc.moveTo(x, y);
        gc.lineTo(x, y + len * 0.55);
        gc.stroke();
        gc.setFill(gold(0.92));
        gc.fillOval(x - 4.5 * sc, y + len * 0.45, 9 * sc, 9 * sc);
        gc.setFill(gold(0.55));
        gc.fillOval(x - 3.2 * sc, y + len * 0.78, 6.4 * sc, 10 * sc);
        gc.restore();
    }

    // =====================================================================
    //  Оракул: одежда, руки, голова
    // =====================================================================
    private void drawRobe(GraphicsContext gc, double v) {
        gc.save();
        gc.setFill(robePaint);
        gc.beginPath();
        gc.moveTo(380, 436);
        gc.bezierCurveTo(330, 436, 298, 462, 258, 506);
        gc.bezierCurveTo(224, 546, 208, 620, 212, 780);
        gc.lineTo(548, 780);
        gc.bezierCurveTo(552, 620, 536, 546, 502, 506);
        gc.bezierCurveTo(462, 462, 430, 436, 380, 436);
        gc.closePath();
        gc.fill();
        // Золотая отделка по вороту/плечам
        gc.setStroke(gold(0.42));
        gc.setLineWidth(2.4);
        gc.beginPath();
        gc.moveTo(258, 506);
        gc.bezierCurveTo(292, 468, 332, 448, 380, 444);
        gc.bezierCurveTo(428, 448, 468, 468, 502, 506);
        gc.stroke();
        // Складки ткани
        gc.setStroke(Color.rgb(10, 4, 24, 0.35));
        gc.setLineWidth(2.2);
        gc.beginPath();
        gc.moveTo(330, 520);
        gc.bezierCurveTo(318, 590, 314, 660, 318, 760);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(430, 520);
        gc.bezierCurveTo(442, 590, 446, 660, 442, 760);
        gc.stroke();

        gc.setStroke(Color.rgb(200, 150, 255, 0.10));
        gc.setLineWidth(2.4);
        gc.beginPath();
        gc.moveTo(352, 520);
        gc.bezierCurveTo(346, 600, 346, 670, 352, 760);
        gc.stroke();
        // Звёзды на одежде
        drawStar4(gc, 292, 566, 7, gold(0.5));
        drawStar4(gc, 468, 566, 7, gold(0.5));
        drawStar4(gc, 268, 630, 5, gold(0.35));
        drawStar4(gc, 492, 630, 5, gold(0.35));
        drawStar4(gc, 314, 640, 4, gold(0.3));
        drawStar4(gc, 446, 640, 4, gold(0.3));

        if (v > 0.02) {
            gc.setGlobalAlpha(Math.min(0.25, v * 0.25));
            gc.setFill(Color.web("#9ff7ee"));
            gc.fillOval(275, 480, 210, 200);
        }
        gc.restore();
    }

    private void drawNeck(GraphicsContext gc) {
        gc.save();
        gc.setFill(neckPaint);
        gc.fillRoundRect(358, 382, 44, 84, 20, 20);
        gc.setFill(Color.rgb(140, 84, 60, 0.35));
        gc.fillOval(358, 386, 44, 22);
        gc.restore();
    }

    private void drawHead(
            GraphicsContext gc,
            double hx,
            double hy,
            double tiltDeg,
            double blink,
            double mouthOpen,
            double v,
            double t,
            boolean talking
    ) {
        gc.save();
        gc.translate(380 + hx, 342 + hy);
        gc.rotate(tiltDeg);
        gc.translate(-380, -342);
        // Внешняя часть платка/капюшона
        gc.setFill(hoodPaint);
        gc.beginPath();
        gc.moveTo(380, 214);
        gc.bezierCurveTo(310, 214, 280, 268, 284, 340);
        gc.bezierCurveTo(286, 382, 302, 412, 330, 434);
        gc.lineTo(430, 434);
        gc.bezierCurveTo(458, 412, 474, 382, 476, 340);
        gc.bezierCurveTo(480, 268, 450, 214, 380, 214);
        gc.closePath();
        gc.fill();
        // Узор на платке: звёзды и полумесяц
        drawStar4(gc, 302, 300, 6.5, gold(0.55));
        drawStar4(gc, 458, 300, 6.5, gold(0.55));
        drawStar4(gc, 294, 356, 4.5, gold(0.4));
        drawStar4(gc, 466, 356, 4.5, gold(0.4));
        drawStar4(gc, 318, 262, 4.0, gold(0.4));
        drawStar4(gc, 442, 262, 4.0, gold(0.4));
        drawStar4(gc, 316, 402, 3.5, gold(0.35));
        drawStar4(gc, 444, 402, 3.5, gold(0.35));
        drawCrescent(gc, 380, 238, 8.5, gold(0.62));
        // Золотой ободок вокруг лица
        gc.setStroke(gold(0.75));
        gc.setLineWidth(3.0);
        gc.strokeOval(318, 262, 124, 144);
        // Лицо
        gc.setFill(facePaint);
        gc.fillOval(327, 271, 106, 126);
        // Румянец
        gc.setFill(Color.rgb(232, 120, 128, 0.16));
        gc.fillOval(336, 348, 28, 16);
        gc.fillOval(396, 348, 28, 16);
        // Волосы у висков
        gc.setFill(Color.web("#2b1223"));
        gc.beginPath();
        gc.moveTo(337, 282);
        gc.bezierCurveTo(321, 305, 321, 337, 334, 361);
        gc.bezierCurveTo(328, 336, 331, 308, 347, 288);
        gc.closePath();
        gc.fill();
        gc.beginPath();
        gc.moveTo(423, 282);
        gc.bezierCurveTo(439, 305, 439, 337, 426, 361);
        gc.bezierCurveTo(432, 336, 429, 308, 413, 288);
        gc.closePath();
        gc.fill();
        // Брови
        double browLift = 1.8 * v + (talking ? 0.9 : 0.0) + (blink > 0.3 ? -0.6 : 0.0);
        gc.setStroke(Color.web("#3a1b2d"));
        gc.setLineWidth(2.8);
        gc.beginPath();
        gc.moveTo(344, 315);
        gc.quadraticCurveTo(356, 306 - browLift, 369, 312);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(391, 312);
        gc.quadraticCurveTo(404, 306 - browLift, 416, 315);
        gc.stroke();
        // Глаза
        double eyeOpen = Math.max(0.0, 1.0 - blink) * (1.0 - 0.10 * v);
        double lookX = Math.sin(t * 0.65) * 1.5;
        double lookY = Math.cos(t * 0.83) * 0.5 - v * 0.8;
        drawEye(gc, 356, 331, eyeOpen, false, lookX, lookY, v);
        drawEye(gc, 404, 331, eyeOpen, true, lookX, lookY, v);
        // Нос
        gc.setStroke(Color.rgb(176, 110, 82, 0.85));
        gc.setLineWidth(1.8);
        gc.beginPath();
        gc.moveTo(381, 337);
        gc.quadraticCurveTo(378, 347, 376, 352);
        gc.quadraticCurveTo(380, 355, 384, 352);
        gc.stroke();
        // Губы
        drawLips(gc, 380, 368, mouthOpen);
        // Передняя драпировка платка на плечи
        gc.setFill(scarfFrontPaint);
        gc.beginPath();
        gc.moveTo(326, 394);
        gc.bezierCurveTo(300, 412, 276, 438, 286, 470);
        gc.bezierCurveTo(320, 512, 440, 512, 474, 470);
        gc.bezierCurveTo(484, 438, 460, 412, 434, 394);
        gc.closePath();
        gc.fill();

        gc.setStroke(gold(0.6));
        gc.setLineWidth(2.4);
        gc.beginPath();
        gc.moveTo(286, 470);
        gc.bezierCurveTo(320, 512, 440, 512, 474, 470);
        gc.stroke();
        drawStar4(gc, 326, 446, 5, gold(0.45));
        drawStar4(gc, 434, 446, 5, gold(0.45));

        gc.restore();
        // Серьги-полумесяцы (качаются относительно головы)
        double sway = Math.sin(t * 1.55) * 9.0 + Math.sin(t * 2.3 + 1.0) * 4.0 + v * Math.sin(t * 5.0) * 10.0;
        drawEarring(gc, 314 + hx, 372 + hy, sway);
        drawEarring(gc, 446 + hx, 372 + hy, -sway);
    }

    private void drawEye(
            GraphicsContext gc,
            double ex,
            double ey,
            double open,
            boolean right,
            double lookX,
            double lookY,
            double visionGlow
    ) {
        gc.save();
        double w = 12.5;
        if (open < 0.12) {
            // Закрытый глаз — изогнутая линия с ресницей
            gc.setStroke(Color.web("#33152a"));
            gc.setLineWidth(2.4);
            gc.beginPath();
            gc.moveTo(ex - w, ey);
            gc.quadraticCurveTo(ex, ey + 4.5, ex + w, ey);
            gc.stroke();
            double dir = right ? 1 : -1;
            gc.beginPath();
            gc.moveTo(ex + dir * w, ey);
            gc.lineTo(ex + dir * (w + 4), ey - 2.5);
            gc.stroke();
            gc.restore();
            return;
        }

        double h = 8.5 * open;
        // Белок
        gc.beginPath();
        gc.moveTo(ex - w, ey);
        gc.quadraticCurveTo(ex, ey - h, ex + w, ey);
        gc.quadraticCurveTo(ex, ey + h * 0.85, ex - w, ey);
        gc.closePath();
        gc.setFill(Color.web("#fff8ef"));
        gc.fill();
        // Радужка/зрачок под клипом по форме глаза
        gc.save();
        gc.beginPath();
        gc.moveTo(ex - w, ey);
        gc.quadraticCurveTo(ex, ey - h, ex + w, ey);
        gc.quadraticCurveTo(ex, ey + h * 0.85, ex - w, ey);
        gc.closePath();
        gc.clip();

        double ix = ex + lookX;
        double iy = ey + lookY;

        if (visionGlow > 0.02) {
            gc.setGlobalAlpha(Math.min(0.55, visionGlow * 0.7));
            gc.setFill(Color.web("#7ff6ea"));
            gc.fillOval(ix - 10, iy - 10, 20, 20);
            gc.setGlobalAlpha(1.0);
        }
        gc.setFill(Color.web("#1f8088"));
        gc.fillOval(ix - 6.3, iy - 6.3, 12.6, 12.6);
        gc.setFill(Color.web("#45d6c9"));
        gc.fillOval(ix - 5.2, iy - 5.2, 10.4, 10.4);
        gc.setFill(Color.web("#190d2b"));
        gc.fillOval(ix - 2.7, iy - 2.7, 5.4, 5.4);
        gc.setFill(Color.rgb(255, 255, 255, 0.92));
        gc.fillOval(ix - 3.6, iy - 3.6, 2.8, 2.8);
        gc.restore();
        // Верхнее веко с подводкой
        gc.setStroke(Color.web("#2b1224"));
        gc.setLineWidth(2.3);
        gc.beginPath();
        gc.moveTo(ex - w, ey);
        gc.quadraticCurveTo(ex, ey - h, ex + w, ey);
        gc.stroke();
        // Стрелка
        double dir = right ? 1 : -1;
        gc.setLineWidth(2.0);
        gc.beginPath();
        gc.moveTo(ex + dir * w, ey);
        gc.lineTo(ex + dir * (w + 4.5), ey - 2.8);
        gc.stroke();

        gc.restore();
    }

    private void drawLips(GraphicsContext gc, double cx, double cy, double open) {
        gc.save();
        double shift = open * 9.0;
        if (open > 0.08) {
            gc.setFill(Color.web("#3a1225"));
            gc.fillOval(cx - 10, cy - 2, 20, 6 + shift * 0.9);
        }
        // Верхняя губа
        gc.beginPath();
        gc.moveTo(cx - 14, cy);
        gc.bezierCurveTo(cx - 9, cy - 6, cx - 3, cy - 4, cx, cy - 3);
        gc.bezierCurveTo(cx + 3, cy - 4, cx + 9, cy - 6, cx + 14, cy);
        gc.bezierCurveTo(cx + 8, cy + 1.5, cx + 4, cy + 1.5, cx, cy + 1);
        gc.bezierCurveTo(cx - 4, cy + 1.5, cx - 8, cy + 1.5, cx - 14, cy);
        gc.closePath();
        gc.setFill(Color.web("#b24a6b"));
        gc.fill();
        // Нижняя губа (опускается при открытом рте)
        gc.beginPath();
        gc.moveTo(cx - 13, cy + 1.8);
        gc.bezierCurveTo(cx - 8, cy + 9 + shift, cx + 8, cy + 9 + shift, cx + 13, cy + 1.8);
        gc.bezierCurveTo(cx + 6, cy + 2.6 + shift * 0.85, cx - 6, cy + 2.6 + shift * 0.85, cx - 13, cy + 1.8);
        gc.closePath();
        gc.setFill(Color.web("#d45d82"));
        gc.fill();
        // Блик на нижней губе
        gc.setStroke(Color.rgb(255, 190, 205, 0.5));
        gc.setLineWidth(1.2);
        gc.beginPath();
        gc.moveTo(cx - 5, cy + 4.6 + shift * 0.72);
        gc.quadraticCurveTo(cx, cy + 5.8 + shift * 0.8, cx + 5, cy + 4.6 + shift * 0.72);
        gc.stroke();
        gc.restore();
    }

    private void drawEarring(GraphicsContext gc, double ax, double ay, double swayDeg) {
        gc.save();
        gc.translate(ax, ay);
        gc.rotate(swayDeg);
        gc.setStroke(gold(0.85));
        gc.setLineWidth(1.6);
        gc.beginPath();
        gc.moveTo(0, 0);
        gc.lineTo(0, 13);
        gc.stroke();
        gc.setFill(gold(0.95));
        gc.fillOval(-2.6, 10, 5.2, 5.2);
        drawCrescent(gc, 0, 23, 8.0, gold(0.95));
        gc.restore();
    }

    private void drawMonista(GraphicsContext gc) {
        gc.save();
        double x0 = 336, y0 = 458, cx = 380, cy = 532, x1 = 424, y1 = 458;
        gc.setStroke(gold(0.75));
        gc.setLineWidth(1.8);
        gc.beginPath();
        gc.moveTo(x0, y0);
        gc.quadraticCurveTo(cx, cy, x1, y1);
        gc.stroke();

        for (int i = 1; i <= 8; i++) {
            double u = i / 9.0;
            double inv = 1 - u;
            double x = inv * inv * x0 + 2 * inv * u * cx + u * u * x1;
            double y = inv * inv * y0 + 2 * inv * u * cy + u * u * y1;
            gc.setFill(gold(0.95));
            gc.fillOval(x - 4.2, y - 4.2, 8.4, 8.4);
            gc.setStroke(Color.rgb(130, 90, 30, 0.75));
            gc.setLineWidth(1.0);
            gc.strokeOval(x - 4.2, y - 4.2, 8.4, 8.4);
            gc.setFill(Color.rgb(255, 240, 190, 0.75));
            gc.fillOval(x - 1.8, y - 2.2, 2.2, 2.2);
        }
        // Центральный самоцвет
        double px = 380, py = 498;
        gc.setFill(gold(0.95));
        gc.fillOval(px - 8.5, py - 8.5, 17, 17);
        gc.setFill(Color.web("#59e0d2"));
        gc.fillOval(px - 4.8, py - 4.8, 9.6, 9.6);
        gc.setFill(Color.rgb(255, 255, 255, 0.8));
        gc.fillOval(px - 2.6, py - 3.0, 2.8, 2.8);
        gc.restore();
    }

    private void drawArms(GraphicsContext gc, double t, double v) {
        double hover = Math.sin(t * 1.7) * 4.0 + Math.sin(t * 0.9 + 1.0) * 2.0;
        double lift = v * 17.0;
        double inward = v * 7.0;
        double palmX = 290 - inward;
        double palmY = 594 - hover - lift;

        drawLeftArm(gc, palmX, palmY, t, v);
        gc.save();
        gc.translate(LOGICAL_W, 0);
        gc.scale(-1, 1);
        drawLeftArm(gc, palmX, palmY, t, v);
        gc.restore();
    }

    private void drawLeftArm(GraphicsContext gc, double wx, double wy, double t, double v) {
        gc.save();
        // Рукав
        gc.setFill(robeSleevePaint);
        gc.beginPath();
        gc.moveTo(258, 500);
        gc.quadraticCurveTo(232, 560, wx - 20, wy + 8);
        gc.lineTo(wx + 15, wy - 4);
        gc.quadraticCurveTo(wx - 6, wy - 44, 294, 512);
        gc.closePath();
        gc.fill();
        // Золотая манжета
        gc.setStroke(gold(0.6));
        gc.setLineWidth(3.4);
        gc.beginPath();
        gc.moveTo(wx - 20, wy + 8);
        gc.lineTo(wx + 15, wy - 4);
        gc.stroke();
        // Ладонь
        gc.save();
        gc.translate(wx, wy);
        gc.rotate(-8 + Math.sin(t * 1.3) * 3);
        Color skin = Color.web("#efc29b");
        Color skinShade = Color.rgb(196, 139, 102, 0.7);

        gc.setStroke(skin);
        gc.setLineWidth(6.6);
        // Четыре пальца
        double[][] fingers =
                {{-10, -8, -13, -33}, {-3.5, -10, -5.5, -39}, {3.5, -10, 3, -38}, {10, -8, 11, -33}};
        for (double[] f : fingers) {
            gc.beginPath();
            gc.moveTo(f[0], f[1]);
            gc.lineTo(f[2], f[3]);
            gc.stroke();
        }
        // Большой палец (тянется к шару)
        gc.beginPath();
        gc.moveTo(10, 2);
        gc.quadraticCurveTo(18, -4, 21, -12);
        gc.stroke();
        // Ладонь поверх оснований пальцев
        gc.setFill(skin);
        gc.fillOval(-16, -15, 32, 36);
        // Лёгкая тень у большого пальца
        gc.setStroke(skinShade);
        gc.setLineWidth(1.4);
        gc.beginPath();
        gc.moveTo(8, -2);
        gc.quadraticCurveTo(13, -4, 16, -10);
        gc.stroke();
        // Браслеты
        gc.setStroke(gold(0.9));
        gc.setLineWidth(3.4);
        gc.beginPath();
        gc.moveTo(-14, 14);
        gc.quadraticCurveTo(0, 21, 14, 14);
        gc.stroke();
        gc.setStroke(gold(0.55));
        gc.setLineWidth(2.4);
        gc.beginPath();
        gc.moveTo(-15, 19);
        gc.quadraticCurveTo(0, 26, 15, 19);
        gc.stroke();

        if (v > 0.02) {
            gc.setGlobalAlpha(Math.min(0.35, v * 0.4));
            gc.setFill(Color.web("#9ff7ee"));
            gc.fillOval(2, -18, 30, 30);
        }
        gc.restore();
        gc.restore();
    }

    // =====================================================================
    //  Стол, хрустальный шар, свечи
    // =====================================================================
    private void drawTable(GraphicsContext gc) {
        gc.save();
        // Скатерть
        gc.setFill(clothPaint);
        gc.beginPath();
        gc.moveTo(140, 700);
        gc.bezierCurveTo(140, 726, 620, 726, 620, 700);
        gc.lineTo(620, 818);
        gc.bezierCurveTo(592, 842, 560, 818, 530, 832);
        gc.bezierCurveTo(495, 848, 470, 822, 434, 834);
        gc.bezierCurveTo(400, 848, 360, 848, 326, 834);
        gc.bezierCurveTo(290, 822, 265, 848, 230, 832);
        gc.bezierCurveTo(200, 820, 168, 844, 140, 818);
        gc.closePath();
        gc.fill();
        // Складки скатерти
        gc.setStroke(Color.rgb(8, 3, 22, 0.30));
        gc.setLineWidth(3);
        gc.beginPath();
        gc.moveTo(236, 724);
        gc.bezierCurveTo(228, 760, 224, 790, 220, 812);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(524, 724);
        gc.bezierCurveTo(532, 760, 536, 790, 540, 812);
        gc.stroke();
        gc.setStroke(Color.rgb(200, 150, 255, 0.10));
        gc.beginPath();
        gc.moveTo(304, 724);
        gc.bezierCurveTo(300, 765, 300, 800, 302, 830);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(456, 724);
        gc.bezierCurveTo(460, 765, 460, 800, 458, 830);
        gc.stroke();
        // Золотая вышивка на скатерти
        drawCrescent(gc, 380, 776, 16, gold(0.55));
        drawStar4(gc, 346, 760, 5, gold(0.45));
        drawStar4(gc, 414, 760, 5, gold(0.45));
        drawStar4(gc, 360, 794, 3.5, gold(0.35));
        drawStar4(gc, 400, 794, 3.5, gold(0.35));
        // Золотая кайма по нижнему краю скатерти
        gc.setStroke(gold(0.55));
        gc.setLineWidth(2.0);
        gc.beginPath();
        gc.moveTo(140, 818);
        gc.bezierCurveTo(168, 844, 200, 820, 230, 832);
        gc.bezierCurveTo(265, 848, 290, 822, 326, 834);
        gc.bezierCurveTo(360, 848, 400, 848, 434, 834);
        gc.bezierCurveTo(470, 822, 495, 848, 530, 832);
        gc.bezierCurveTo(560, 818, 592, 842, 620, 818);
        gc.stroke();

        drawTassel(gc, 230, 836, 24, 0.7);
        drawTassel(gc, 380, 845, 26, 0.75);
        drawTassel(gc, 530, 836, 24, 0.7);
        // Столешница
        gc.setFill(tableTopPaint);
        gc.fillOval(140, 674, 480, 52);
        gc.setStroke(gold(0.7));
        gc.setLineWidth(2.4);
        gc.strokeOval(140, 674, 480, 52);
        gc.setStroke(gold(0.25));
        gc.setLineWidth(1.2);
        gc.strokeOval(152, 680, 456, 40);
        gc.restore();
    }

    private void drawBall(GraphicsContext gc, double t, double v, double ve) {
        double cx = 380, cy = 618, r = 58;
        double pulse = 0.5 + 0.5 * Math.sin(t * 2.2);

        gc.save();
        // Свечение вокруг шара
        gc.setGlobalAlpha(Math.min(1.0, 0.42 + 0.18 * pulse + 0.55 * v));
        gc.setFill(ballGlowPaint);
        gc.fillOval(cx - 150, cy - 150, 300, 300);
        gc.setGlobalAlpha(1.0);
        // Подставка
        gc.setFill(standTopPaint);
        gc.fillOval(332, 680, 96, 14);
        gc.setStroke(gold(0.75));
        gc.setLineWidth(1.8);
        gc.strokeOval(332, 680, 96, 14);
        gc.setFill(Color.web("#d9b45c"));
        gc.fillOval(352, 672, 56, 12);
        gc.setFill(Color.web("#f0d488"));
        gc.fillOval(362, 667, 36, 8);
        // Стекло шара под клипом
        gc.save();
        gc.beginPath();
        gc.arc(cx, cy, r, r, 0, 360);
        gc.closePath();
        gc.clip();

        gc.setFill(ballFillPaint);
        gc.fillRect(cx - r, cy - r, 2 * r, 2 * r);
        // Туманности внутри
        gc.save();
        gc.setGlobalAlpha(0.32 + 0.10 * pulse + 0.25 * v);
        gc.setFill(Color.web("#7b6cff"));
        double nx = cx + Math.sin(t * 0.8) * 10;
        double ny = cy + Math.cos(t * 0.6) * 6;
        gc.fillOval(nx - 32, ny - 18, 64, 36);
        gc.setFill(Color.web("#8ff7ec"));
        gc.fillOval(cx - 34 + Math.cos(t * 0.7 + 1) * 12, cy - 8 + Math.sin(t * 0.9) * 8, 44, 28);
        gc.restore();
        // Закрученные вихри
        gc.save();
        gc.setGlobalAlpha(0.42 + 0.12 * pulse + 0.3 * v);
        gc.setStroke(Color.web("#b9fff5"));
        gc.setLineWidth(4.0);
        gc.beginPath();
        gc.arc(cx - 4, cy + 2, 34, 21, (t * 70) % 360, 135);
        gc.stroke();
        gc.setStroke(Color.web("#ffe39a"));
        gc.setLineWidth(3.0);
        gc.beginPath();
        gc.arc(cx + 7, cy - 8, 26, 15, (-t * 52 + 40) % 360, 110);
        gc.stroke();
        gc.setStroke(Color.web("#c9a8ff"));
        gc.setLineWidth(3.0);
        gc.beginPath();
        gc.arc(cx - 2, cy + 16, 40, 13, (t * 38 + 200) % 360, 95);
        gc.stroke();
        gc.restore();
        // Искры, вращающиеся внутри
        for (int i = 0; i < 6; i++) {
            double a = t * 0.9 + i * Math.PI / 3.0;
            double rr = 18 + (i % 3) * 12;
            double sx = cx + Math.cos(a) * rr;
            double sy = cy + Math.sin(a) * rr * 0.75;
            double sa = 0.35 + 0.35 * Math.sin(t * 3.0 + i);
            gc.setGlobalAlpha(sa * (0.7 + 0.3 * pulse));
            gc.setFill(i % 2 == 0 ? Color.web("#d6fff9") : Color.web("#ffe6a6"));
            gc.fillOval(sx - 1.8, sy - 1.8, 3.6, 3.6);
        }
        gc.setGlobalAlpha(1.0);
        // Вспышка видения внутри шара
        if (v > 0.01) {
            gc.setGlobalAlpha(Math.min(0.8, v * 0.85));
            gc.setFill(Color.web("#d9fffa"));
            gc.fillRect(cx - r, cy - r, 2 * r, 2 * r);
        }
        gc.restore();
        // Ободок стекла
        gc.setStroke(Color.rgb(190, 250, 240, 0.55));
        gc.setLineWidth(2.0);
        gc.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
        // Блики
        gc.save();
        gc.translate(361, 597);
        gc.rotate(-28);
        gc.setGlobalAlpha(0.50 + 0.10 * Math.sin(t * 2.0));
        gc.setFill(Color.WHITE);
        gc.fillOval(-17, -7, 34, 14);
        gc.restore();
        gc.setFill(Color.rgb(255, 255, 255, 0.45));
        gc.fillOval(347, 606, 6, 6);
        // Кольца видения, расходящиеся от шара
        for (int k = 0; k < 3; k++) {
            double dt = ve - k * 0.16;
            if (dt >= 0 && dt <= 0.95) {
                double u = dt / 0.95;
                double rr = r + 6 + u * 118;
                gc.save();
                gc.setGlobalAlpha(Math.pow(1 - u, 2) * 0.8);
                gc.setStroke(k == 1 ? gold(0.9) : Color.web("#8ff7ec"));
                gc.setLineWidth(3.2 - 2.0 * u);
                gc.strokeOval(cx - rr, cy - rr * 0.94, rr * 2, rr * 1.88);
                gc.restore();
            }
        }
        // Лучи при вспышке
        if (ve >= 0 && ve < 0.75) {
            double u = ve / 0.75;
            double env = Math.pow(1 - u, 1.6) * v + Math.pow(1 - u, 2) * 0.5;
            if (env > 0.01) {
                gc.save();
                gc.setGlobalAlpha(Math.min(0.85, env));
                gc.setStroke(Color.web("#fff2c4"));
                gc.setLineWidth(2.2);
                for (int i = 0; i < 18; i++) {
                    double a = i * Math.PI * 2 / 18 + ve * 1.2;
                    double r1 = r + 10 + u * 22;
                    double r2 = r1 + 14 + u * 26 * (i % 2 == 0 ? 1 : 0.55);
                    gc.strokeLine(
                            cx + Math.cos(a) * r1,
                            cy + Math.sin(a) * r1,
                            cx + Math.cos(a) * r2,
                            cy + Math.sin(a) * r2
                    );
                }
                gc.restore();
            }
        }
        gc.restore();
    }

    private void drawCandles(GraphicsContext gc, double t) {
        drawCandle(gc, 188, 692, 62, 22, t, 0.4);
        drawCandle(gc, 230, 686, 38, 17, t, 2.1);
        drawCandle(gc, 572, 692, 62, 22, t, 4.0);
        drawCandle(gc, 530, 686, 38, 17, t, 5.7);
    }

    private void drawCandle(GraphicsContext gc, double x, double baseY, double h, double w, double t, double seed) {
        double flick = 0.84 + 0.14 * Math.sin(t * 11.0 + seed) + 0.08 * Math.sin(t * 23.7 + seed * 1.7);
        double sway = Math.sin(t * 3.4 + seed * 0.8) * 2.2 + Math.sin(t * 5.1 + seed) * 0.9;
        double top = baseY - h;

        gc.save();
        // Тень и блюдце
        gc.setFill(Color.rgb(8, 3, 20, 0.35));
        gc.fillOval(x - w * 1.15 + 2, baseY - 1, w * 2.3, 10);
        gc.setFill(goldSaucerPaint);
        gc.fillOval(x - w * 1.15, baseY - 5, w * 2.3, 10);
        gc.setStroke(gold(0.7));
        gc.setLineWidth(1.3);
        gc.strokeOval(x - w * 1.15, baseY - 5, w * 2.3, 10);
        // Тело свечи
        gc.setFill(candlePaint);
        gc.fillRoundRect(x - w / 2, top, w, h, 7, 7);
        gc.setFill(Color.rgb(80, 50, 20, 0.22));
        gc.fillRoundRect(x + w * 0.18, top + 2, w * 0.32, h - 4, 5, 5);
        // Потёки воска
        gc.setFill(Color.web("#f8ecd4"));
        gc.fillOval(x - w / 2 - 1, top - 3, w * 0.5, 12);
        gc.fillOval(x + w * 0.02, top, w * 0.44, 8);
        gc.setFill(Color.web("#fff7e6"));
        gc.fillOval(x - w / 2 + 1, top - 2, w * 0.2, 7);
        // Фитиль
        gc.setStroke(Color.web("#3b2512"));
        gc.setLineWidth(1.8);
        gc.beginPath();
        gc.moveTo(x, top - 1);
        gc.lineTo(x + sway * 0.15, top - 7);
        gc.stroke();
        // Пламя и его свечение
        double fx = x + sway;
        double fyTop = top - 8 - 21 * flick;
        double fh = 29 * flick;

        gc.save();
        gc.translate(fx, fyTop + fh * 0.55);
        gc.setGlobalAlpha(Math.min(0.6, 0.26 * flick + 0.2));
        gc.setFill(flameGlowPaint);
        gc.fillOval(-50, -50, 100, 100);
        gc.restore();

        gc.save();
        gc.translate(fx, fyTop);
        gc.beginPath();
        gc.moveTo(0, 0);
        gc.bezierCurveTo(8, fh * 0.35, 7, fh * 0.82, 0, fh);
        gc.bezierCurveTo(-7, fh * 0.82, -8, fh * 0.35, 0, 0);
        gc.closePath();
        gc.setFill(flamePaint);
        gc.fill();
        gc.setFill(Color.rgb(255, 253, 232, 0.88));
        gc.fillOval(-2.8, fh * 0.46, 5.6, fh * 0.42);
        gc.restore();

        gc.restore();
    }

    private void drawMotes(GraphicsContext gc, double t) {
        gc.save();
        for (Mote m : motes) {
            double y = 870 - ((m.phase + t * m.speed) % 720);
            double x = m.x + Math.sin(t * 0.5 + m.phase * 0.05) * 22;
            double a = 0.22 + 0.36 * (0.5 + 0.5 * Math.sin(t * 1.1 + m.phase));
            gc.setGlobalAlpha(a);
            gc.setFill(m.warm ? Color.web("#ffd98a") : Color.web("#8ff7ec"));
            gc.fillOval(x - m.size / 2, y - m.size / 2, m.size, m.size);
        }
        gc.restore();
    }

    // =====================================================================
    //  Мелкие декоративные примитивы
    // =====================================================================
    private static Color gold(double alpha) {
        return Color.rgb(230, 195, 106, Math.max(0.0, Math.min(1.0, alpha)));
    }

    private static void drawStar4(GraphicsContext gc, double cx, double cy, double r, Color color) {
        gc.setFill(color);
        gc.beginPath();
        gc.moveTo(cx, cy - r);
        gc.quadraticCurveTo(cx + r * 0.18, cy - r * 0.18, cx + r, cy);
        gc.quadraticCurveTo(cx + r * 0.18, cy + r * 0.18, cx, cy + r);
        gc.quadraticCurveTo(cx - r * 0.18, cy + r * 0.18, cx - r, cy);
        gc.quadraticCurveTo(cx - r * 0.18, cy - r * 0.18, cx, cy - r);
        gc.closePath();
        gc.fill();
    }

    private static void drawCrescent(GraphicsContext gc, double cx, double cy, double r, Color color) {
        gc.save();
        gc.setFillRule(FillRule.EVEN_ODD);
        gc.beginPath();
        gc.arc(cx, cy, r, r, 0, 360);
        gc.closePath();
        gc.arc(cx + r * 0.42, cy - r * 0.12, r * 0.86, r * 0.86, 0, 360);
        gc.closePath();
        gc.setFill(color);
        gc.fill();
        gc.setFillRule(FillRule.NON_ZERO);
        gc.restore();
    }
}
