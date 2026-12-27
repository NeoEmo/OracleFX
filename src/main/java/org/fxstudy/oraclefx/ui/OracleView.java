package org.fxstudy.oraclefx.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import java.util.random.RandomGenerator;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleCometAnimation;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleCometRenderer;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleSpiderLogic;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleSpiderRenderer;
import org.fxstudy.oraclefx.ui.internal.oracle.Mote;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleAnimationState;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleBackdropRenderer;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleMetrics;
import org.fxstudy.oraclefx.ui.internal.oracle.OraclePose;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleRenderStrategy;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleStaticLayerState;
import org.fxstudy.oraclefx.ui.internal.oracle.Star;

/**
 * Анимированная сцена Оракула: шатёр, свечи, хрустальный шар и сам Оракул.
 * Рисуется на Canvas в логическом пространстве 760x900 и масштабируется под размер панели.
 * Быстрый вариант сохраняет базовую отрисовку, детальный добавляет процедурные слои
 * и кеширует статичный фон сцены.
 */
public class OracleView extends Region {
    // ~40 fps
    private static final long FRAME_INTERVAL_NANOS = 25_000_000L;
    // ~14 fps для мерцания звёзд
    private static final long STAR_INTERVAL_NANOS = 70_000_000L;
    private static final int STAR_COUNT = 220;
    private static final int MOTE_COUNT = 28;
    private static final int STAR_SEED = 42;
    private static final int MOTE_SEED = 11;
    private final Canvas backgroundCanvas = new Canvas(OracleMetrics.LOGICAL_WIDTH, OracleMetrics.LOGICAL_HEIGHT);
    private final Canvas starsCanvas = new Canvas(OracleMetrics.LOGICAL_WIDTH, OracleMetrics.LOGICAL_HEIGHT);
    // Слой фоновых событий: комета и ambient-паук детального варианта.
    private final Canvas eventCanvas = new Canvas(OracleMetrics.LOGICAL_WIDTH, OracleMetrics.LOGICAL_HEIGHT);
    private final Canvas oracleCanvas = new Canvas(OracleMetrics.LOGICAL_WIDTH, OracleMetrics.LOGICAL_HEIGHT);
    private final AnimationTimer animationTimer;
    private final OracleStaticLayerState staticLayerState = new OracleStaticLayerState();
    private OracleRenderStrategy renderStrategy = OracleRenderStrategy.forVariant(OracleVariant.FAST);
    private OracleVariant oracleVariant = OracleVariant.FAST;
    private long animationStartNanos;
    private long lastFrameNanos;
    private long lastStarRenderNanos;
    private boolean staticLayerDirty = true;
    private boolean starLayerDirty = true;
    private boolean oracleLayerDirty;
    private boolean particlesEnabled = true;
    private boolean oracleAnimationsEnabled = true;
    private boolean interactiveObjectsEnabled = true;
    private boolean backgroundEventsEnabled = true;
    private final OracleCometAnimation cometAnimation = new OracleCometAnimation();
    private final RandomGenerator cometRandom = RandomGenerator.getDefault();
    private LongSupplier ambientClockMillis = System::currentTimeMillis;
    private RandomGenerator ambientRandom = RandomGenerator.getDefault();
    private OracleSpiderLogic spiderLogic = new OracleSpiderLogic(ambientClockMillis, ambientRandom);
    private BooleanSupplier ambientBlockedCheck = () -> false;
    private boolean cometDrawn;
    private boolean spiderDrawn;
    private double elapsedSeconds;
    private final OracleAnimationState animationState = new OracleAnimationState();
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
        eventCanvas.setMouseTransparent(true);
        oracleCanvas.setMouseTransparent(true);
        getChildren().addAll(backgroundCanvas, starsCanvas, eventCanvas, oracleCanvas);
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
                updateEventLayer(elapsedSeconds);
                if (!oracleAnimationsEnabled
                        && !particlesEnabled
                        && !cometAnimation.isActive()
                        && !spiderLogic.isVisible()
                        && !isStaticLayerDirty()
                        && !oracleLayerDirty) {
                    return;
                }
                if (isStaticLayerDirty()) {
                    staticLayerDirty = false;
                    renderStatic();
                    starLayerDirty = true;
                    oracleLayerDirty = true;
                }
                if (oracleAnimationsEnabled || particlesEnabled || oracleLayerDirty) {
                    oracleLayerDirty = false;
                    render();
                }
                // Звёзды мерцают медленнее Оракула — так меньше нагрузка на CPU
                if (particlesEnabled && isStarRenderDue(now)) {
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
        if (!oracleAnimationsEnabled) {
            return;
        }
        animationState.speak(elapsedSeconds);
    }

    /**
     * Вспышка и волна в хрустальном шаре — реакция на появление карт.
     */
    public void vision() {
        if (!oracleAnimationsEnabled) {
            return;
        }
        animationState.vision(elapsedSeconds);
    }

    /**
     * Возвращает Оракула в спокойное состояние, отменяя речь и видение.
     */
    public void reset() {
        animationState.reset(elapsedSeconds);
    }

    /**
     * Сообщает, что Оракул спокоен: не говорит и не показывает видение.
     */
    public boolean isCalm() {
        if (!oracleAnimationsEnabled) {
            return true;
        }
        OraclePose pose = animationState.poseAt(elapsedSeconds);
        return !pose.isTalking() && pose.visionEnvelope() <= 0.0;
    }

    /**
     * Включает или отключает декоративную анимацию Оракула: дыхание, речь,
     * видение, моргание и мерцание свечей/шара. При выключении сцена
     * фиксируется в спокойной статичной позе, а частицы продолжают работать
     * по своему тумблеру.
     */
    public void setOracleAnimationsEnabled(boolean oracleAnimationsEnabled) {
        if (this.oracleAnimationsEnabled == oracleAnimationsEnabled) {
            return;
        }
        this.oracleAnimationsEnabled = oracleAnimationsEnabled;
        if (animationStartNanos != 0L) {
            elapsedSeconds = (System.nanoTime() - animationStartNanos) / 1_000_000_000.0;
        }
        animationState.reset(elapsedSeconds);
        oracleLayerDirty = true;
        if (getWidth() > 1.0 && getHeight() > 1.0) {
            oracleLayerDirty = false;
            render();
        }
    }

    public boolean isOracleAnimationsEnabled() {
        return oracleAnimationsEnabled;
    }

    /**
     * Переключает вариант отрисовки Оракула без перезапуска: сохраняет текущее
     * состояние анимации, частиц и гадания, инвалидирует кеш статичного слоя.
     */
    public void setOracleVariant(OracleVariant oracleVariant) {
        OracleVariant updatedVariant = Objects.requireNonNull(oracleVariant, "oracleVariant");
        if (this.oracleVariant == updatedVariant) {
            return;
        }
        this.oracleVariant = updatedVariant;
        this.renderStrategy = OracleRenderStrategy.forVariant(updatedVariant);
        if (updatedVariant != OracleVariant.DETAILED) {
            spiderLogic.cancel();
        }
        invalidateStaticLayer();
        oracleLayerDirty = true;
        if (getWidth() > 1.0 && getHeight() > 1.0) {
            renderStaticIfDirty();
            oracleLayerDirty = false;
            render();
        }
        updateEventLayer(elapsedSeconds);
    }

    public OracleVariant oracleVariant() {
        return oracleVariant;
    }

    public OracleVariant getOracleVariant() {
        return oracleVariant;
    }

    /**
     * Прогревает отрисовку статичного слоя сцены выбранного варианта Оракула
     * на offscreen-Canvas до показа главного окна. Вызывается на FX-потоке;
     * результат не добавляется в граф сцены.
     */
    public static void warmUpStaticLayer(OracleVariant variant, double width, double height, boolean particlesEnabled) {
        Objects.requireNonNull(variant, "variant");
        double safeWidth = Double.isFinite(width) && width > 1.0 ? width : OracleMetrics.LOGICAL_WIDTH;
        double safeHeight = Double.isFinite(height) && height > 1.0 ? height : OracleMetrics.LOGICAL_HEIGHT;
        Canvas warmupCanvas = new Canvas(safeWidth, safeHeight);
        GraphicsContext graphics = warmupCanvas.getGraphicsContext2D();
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        graphics.setGlobalAlpha(1.0);
        OracleRenderStrategy.forVariant(variant).renderStaticBackdrop(graphics, safeWidth, safeHeight, particlesEnabled);
    }

    /**
     * Включает или отключает декоративные частицы: мерцающий слой звёзд и
     * фоновые моты. Оракул, свечи, хрустальный шар и их анимации остаются.
     */
    public void setParticlesEnabled(boolean particlesEnabled) {
        if (this.particlesEnabled == particlesEnabled) {
            return;
        }
        this.particlesEnabled = particlesEnabled;
        if (particlesEnabled) {
            starLayerDirty = true;
            lastStarRenderNanos = 0L;
        } else {
            starLayerDirty = false;
            clearStars();
        }
        if (renderStrategy.staticBackdropDependsOnParticles()) {
            invalidateStaticLayer();
        }
        if (getWidth() > 1.0 && getHeight() > 1.0) {
            renderStaticIfDirty();
            render();
            if (particlesEnabled) {
                starLayerDirty = false;
                renderStars();
            }
        }
    }

    public boolean isParticlesEnabled() {
        return particlesEnabled;
    }

    private boolean isStarRenderDue(long now) {
        return starLayerDirty || lastStarRenderNanos == 0L || now - lastStarRenderNanos >= STAR_INTERVAL_NANOS;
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
            eventCanvas.setWidth(width);
            eventCanvas.setHeight(height);
            invalidateStaticLayer();
            starLayerDirty = true;
            cometDrawn = false;
            spiderDrawn = false;
        }
        if (oracleCanvas.getWidth() != oracleWidth || oracleCanvas.getHeight() != height) {
            oracleCanvas.setWidth(oracleWidth);
            oracleCanvas.setHeight(height);
        }
        backgroundCanvas.relocate(0, 0);
        starsCanvas.relocate(0, 0);
        eventCanvas.relocate(0, 0);
        oracleCanvas.relocate(0, 0);
        renderStaticIfDirty();
        render();
        if (particlesEnabled) {
            renderStars();
        } else {
            clearStars();
        }
        updateEventLayer(elapsedSeconds);
    }

    /**
     * Запускает одиночную комету по случайной траектории на заднем плане.
     * Возвращает false, если фоновые события выключены.
     */
    public boolean launchComet() {
        return launchComet(cometRandom);
    }

    public boolean launchComet(RandomGenerator random) {
        Objects.requireNonNull(random, "random");
        if (!backgroundEventsEnabled) {
            return false;
        }
        cometAnimation.launch(elapsedSeconds, random);
        lastFrameNanos = 0L;
        updateEventLayer(elapsedSeconds);
        return true;
    }

    public void cancelComet() {
        cometAnimation.cancel();
        updateEventLayer(elapsedSeconds);
    }

    public boolean isCometActive() {
        return cometAnimation.isActive();
    }

    public int activeCometCount() {
        return cometAnimation.isActive() ? 1 : 0;
    }

    /**
     * Включает или отключает кликабельность объектов сцены Оракула.
     */
    public void setInteractiveObjectsEnabled(boolean interactiveObjectsEnabled) {
        this.interactiveObjectsEnabled = interactiveObjectsEnabled;
    }

    public boolean isInteractiveObjectsEnabled() {
        return interactiveObjectsEnabled;
    }

    /**
     * Включает или отключает фоновые события сцены: комету и ambient-паука
     * детального варианта. При выключении активные события сразу гасятся.
     */
    public void setBackgroundEventsEnabled(boolean backgroundEventsEnabled) {
        if (this.backgroundEventsEnabled == backgroundEventsEnabled) {
            return;
        }
        this.backgroundEventsEnabled = backgroundEventsEnabled;
        if (!backgroundEventsEnabled) {
            cometAnimation.cancel();
            spiderLogic.cancel();
        }
        updateEventLayer(elapsedSeconds);
    }

    public boolean isBackgroundEventsEnabled() {
        return backgroundEventsEnabled;
    }

    /**
     * Задаёт внедряемые часы и случайность для ambient-событий сцены (паука).
     * Вызывается до начала активной работы сцены; тесты и UI-smoke подменяют
     * время, не дожидаясь реальных 30–90 секунд.
     */
    public void configureAmbientEventDependencies(LongSupplier clockMillis, RandomGenerator random) {
        Objects.requireNonNull(clockMillis, "clockMillis");
        Objects.requireNonNull(random, "random");
        this.ambientClockMillis = clockMillis;
        this.ambientRandom = random;
        this.spiderLogic = new OracleSpiderLogic(clockMillis, random);
        spiderDrawn = false;
        clearEventCanvas();
    }

    /**
     * Задаёт проверку блокировки ambient-событий (активное гадание/печать,
     * открытое меню или модальные окна). Проверка спрашивается на каждом кадре.
     */
    public void setAmbientBlockedCheck(BooleanSupplier ambientBlockedCheck) {
        this.ambientBlockedCheck = Objects.requireNonNull(ambientBlockedCheck, "ambientBlockedCheck");
    }

    /**
     * Пытается запустить убегание паука по клику в его область в логических
     * координатах сцены. Клик вне области не перехватывается.
     */
    public boolean tryRunSpiderAway(double logicalX, double logicalY) {
        boolean started = spiderLogic.tryRunAway(logicalX, logicalY);
        if (started) {
            lastFrameNanos = 0L;
            updateEventLayer(elapsedSeconds);
        }
        return started;
    }

    public boolean isSpiderVisible() {
        return spiderLogic.isVisible();
    }

    public boolean isSpiderRunningAway() {
        return spiderLogic.isRunningAway();
    }

    public int activeSpiderCount() {
        return spiderLogic.isVisible() ? 1 : 0;
    }

    public double spiderLogicalX() {
        return spiderLogic.x();
    }

    public double spiderLogicalY() {
        return spiderLogic.y();
    }

    private void updateEventLayer(double sceneSeconds) {
        boolean cometActive = cometAnimation.update(sceneSeconds);
        spiderLogic.update(oracleVariant, backgroundEventsEnabled, ambientBlockedCheck.getAsBoolean());
        boolean spiderVisible = spiderLogic.isVisible();
        if (!cometActive && !spiderVisible) {
            if (cometDrawn || spiderDrawn) {
                clearEventCanvas();
            }
            return;
        }
        if (eventCanvas.getWidth() <= 1.0 || eventCanvas.getHeight() <= 1.0) {
            return;
        }
        GraphicsContext graphics = eventCanvas.getGraphicsContext2D();
        graphics.clearRect(0.0, 0.0, eventCanvas.getWidth(), eventCanvas.getHeight());
        if (cometActive) {
            OracleCometRenderer.draw(
                    graphics,
                    eventCanvas.getWidth(),
                    eventCanvas.getHeight(),
                    sceneSeconds,
                    cometAnimation
            );
        }
        if (spiderVisible) {
            OracleSpiderRenderer.draw(
                    graphics,
                    eventCanvas.getWidth(),
                    eventCanvas.getHeight(),
                    elapsedSeconds,
                    spiderLogic
            );
        }
        cometDrawn = cometActive;
        spiderDrawn = spiderVisible;
    }

    private void clearEventCanvas() {
        GraphicsContext graphics = eventCanvas.getGraphicsContext2D();
        graphics.clearRect(0.0, 0.0, eventCanvas.getWidth(), eventCanvas.getHeight());
        cometDrawn = false;
        spiderDrawn = false;
    }

    private void seedStars() {
        Random starRandom = new Random(STAR_SEED);
        for (int starIndex = 0; starIndex < STAR_COUNT; starIndex++) {
            double radius = 0.45 + starRandom.nextDouble() * starRandom.nextDouble() * 2.3;
            stars.add(
                    new Star(
                            starRandom.nextDouble(),
                            starRandom.nextDouble(),
                            radius,
                            starRandom.nextDouble() * Math.PI * 2,
                            0.5 + starRandom.nextDouble() * 2.0,
                            radius > 1.6 && starRandom.nextDouble() < 0.75,
                            starRandom.nextInt(3)
                    )
            );
        }
    }

    private void seedMotes() {
        Random moteRandom = new Random(MOTE_SEED);
        for (int moteIndex = 0; moteIndex < MOTE_COUNT; moteIndex++) {
            motes.add(
                    new Mote(
                            60 + moteRandom.nextDouble() * 640,
                            moteRandom.nextDouble() * 720,
                            10 + moteRandom.nextDouble() * 22,
                            1.4 + moteRandom.nextDouble() * 2.2,
                            moteRandom.nextBoolean()
                    )
            );
        }
    }

    private boolean staticParticlesForCache() {
        return renderStrategy.staticBackdropDependsOnParticles() && particlesEnabled;
    }

    private boolean isStaticLayerDirty() {
        return staticLayerDirty
                || staticLayerState.isDirty(
                        oracleVariant,
                        backgroundCanvas.getWidth(),
                        backgroundCanvas.getHeight(),
                        staticParticlesForCache()
                );
    }

    private void invalidateStaticLayer() {
        staticLayerState.invalidate();
        staticLayerDirty = true;
    }

    private void renderStaticIfDirty() {
        if (!isStaticLayerDirty()) {
            return;
        }
        staticLayerDirty = false;
        renderStatic();
    }

    /**
     * Статичный слой: фон, шатёр на всё окно и виньетка (в детальном варианте
     * также астролябия, фонарики, ковёр и статичная пыль). Перерисовывается
     * только при изменении размера, варианта или настроек частиц.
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
        renderStrategy.renderStaticBackdrop(graphics, width, height, particlesEnabled);
        staticLayerState.markRendered(oracleVariant, width, height, staticParticlesForCache());
    }

    /**
     * Слой мерцающих звёзд по всей площади окна (обновляется реже Оракула).
     */
    private void renderStars() {
        if (!particlesEnabled) {
            clearStars();
            return;
        }
        double width = starsCanvas.getWidth();
        double height = starsCanvas.getHeight();
        if (width <= 1 || height <= 1) {
            return;
        }
        GraphicsContext graphics = starsCanvas.getGraphicsContext2D();
        OracleBackdropRenderer.renderStars(graphics, width, height, stars, elapsedSeconds);
    }

    private void clearStars() {
        starsCanvas.getGraphicsContext2D().clearRect(0, 0, starsCanvas.getWidth(), starsCanvas.getHeight());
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
        double sceneSeconds = oracleAnimationsEnabled ? elapsedSeconds : 0.0;
        OraclePose pose =
                oracleAnimationsEnabled ? animationState.poseAt(sceneSeconds) : OracleAnimationState.staticPose();

        graphics.save();
        graphics.translate(translateX, 0.0);
        graphics.scale(sceneScale, sceneScale);
        renderStrategy.renderScene(graphics, pose, sceneSeconds, elapsedSeconds, motes, particlesEnabled);
        graphics.restore();
    }
}
