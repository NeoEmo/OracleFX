package org.fxstudy.oraclefx.ui;

import java.util.Objects;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.shape.Polygon;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.ui.internal.Typewriter;
import org.fxstudy.oraclefx.ui.internal.speech.DetailedSpeechBubbleRenderer;
import org.fxstudy.oraclefx.ui.internal.speech.SpeechBubbleVisibility;

/**
 * Речевое облако Оракула в верхней левой области сцены: показывает печатаемую
 * реплику, не перехватывает клики и скрывается через 4 секунды после окончания
 * печати. Быстрый вариант — лёгкое CSS/Region-облако с хвостиком к Оракулу;
 * детальный вариант использует тот же контейнер как точку расширения для Canvas.
 */
public final class OracleSpeechBubble extends Region implements Typewriter.TextTarget {
    public static final String ID = "oracleSpeechBubble";
    public static final String DETAILED_CANVAS_ID = "oracleSpeechDetailedCanvas";
    public static final long DEFAULT_HIDE_DELAY_MILLIS = SpeechBubbleVisibility.DEFAULT_HIDE_DELAY_MILLIS;
    private static final double ADAPTIVE_WIDTH_RATIO = 0.25;
    private static final double MIN_PREF_WIDTH = 240.0;
    private static final double MAX_PREF_WIDTH = 340.0;
    private static final double PADDING_HORIZONTAL = 18.0;
    private static final double PADDING_TOP = 13.0;
    private static final double PADDING_BOTTOM = 9.0;
    private static final double TAIL_HEIGHT = 22.0;
    private static final double TAIL_WIDTH = 38.0;
    private static final double TAIL_APEX_INSET = 8.0;
    private static final double TAIL_RIGHT_INSET = 64.0;
    private static final Duration FADE_DURATION = Duration.millis(180.0);
    private static final String STYLE_BASE = "oracle-speech-bubble";
    private static final String STYLE_FAST = "oracle-speech-bubble-fast";
    private static final String STYLE_DETAILED = "oracle-speech-bubble-detailed";
    private final Region body = new Region();
    private final Label textLabel = new Label();
    private final Polygon tail = new Polygon();
    private final Canvas detailedCanvas = new Canvas();
    private final SpeechBubbleVisibility visibility;
    private OracleVariant styleVariant = OracleVariant.FAST;
    private FadeTransition activeFade;
    private boolean fadeTargetVisible;
    private boolean particlesEnabled = true;
    private AnimationTimer twinkleTimer;
    private long twinkleStartNanos;

    public OracleSpeechBubble() {
        setMinWidth(0.0);
        setPrefWidth(MAX_PREF_WIDTH);
        setMaxWidth(MAX_PREF_WIDTH);
        setMinHeight(USE_PREF_SIZE);
        setMaxHeight(USE_PREF_SIZE);
        setMouseTransparent(true);
        setFocusTraversable(false);
        getStyleClass().addAll(STYLE_BASE, STYLE_FAST);
        body.getStyleClass().add("oracle-speech-bubble-body");
        body.setMouseTransparent(true);
        textLabel.getStyleClass().add("oracle-speech-text");
        textLabel.setWrapText(true);
        textLabel.setMouseTransparent(true);
        textLabel.setTextAlignment(TextAlignment.LEFT);
        textLabel.setAlignment(Pos.TOP_LEFT);
        textLabel.setContentDisplay(ContentDisplay.LEFT);
        textLabel.setMinHeight(USE_PREF_SIZE);
        tail.getStyleClass().add("oracle-speech-tail");
        tail.setMouseTransparent(true);
        detailedCanvas.setId(DETAILED_CANVAS_ID);
        detailedCanvas.getStyleClass().add("oracle-speech-detailed-canvas");
        detailedCanvas.setMouseTransparent(true);
        detailedCanvas.setFocusTraversable(false);
        detailedCanvas.setVisible(false);
        getChildren().addAll(detailedCanvas, body, textLabel, tail);
        setVisible(false);
        setOpacity(1.0);
        visibility = new SpeechBubbleVisibility(
                OracleSpeechBubble::scheduleHide,
                DEFAULT_HIDE_DELAY_MILLIS,
                this::applyVisibility
        );
        applyStyleVariant();
        sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                newScene
                    .widthProperty()
                    .addListener((widthObservable, oldWidth, newWidth) -> updateAdaptiveWidth());
                updateAdaptiveWidth();
            }
            updateTwinkleAnimation();
        });
    }

    /**
     * Начинает новую реплику: сразу возвращает облако и отменяет таймер скрытия.
     * Пустая реплика облако не показывает.
     */
    public void beginSpeech(String text) {
        visibility.speechStarted(text);
    }

    /**
     * Завершает печать реплики (обычным ходом или пропуском) и запускает таймер скрытия.
     */
    public void completeSpeech() {
        visibility.speechCompleted();
    }

    /**
     * Немедленно скрывает облако без анимации: сброс, отмена, новый расклад.
     */
    public void hideImmediately() {
        visibility.hideImmediately();
    }

    public boolean isSpeechVisible() {
        return visibility.isVisible();
    }

    public void setAnimationsEnabled(boolean enabled) {
        visibility.setAnimationsEnabled(enabled);
        if (!enabled && activeFade != null) {
            FadeTransition fade = activeFade;
            activeFade = null;
            fade.stop();
            if (fadeTargetVisible) {
                setVisible(true);
                setOpacity(1.0);
            } else {
                setVisible(false);
                setOpacity(1.0);
            }
        }
        updateTwinkleAnimation();
    }

    public boolean isAnimationsEnabled() {
        return visibility.isAnimationsEnabled();
    }

    /**
     * Включает/выключает декоративные искры детального облака. Фон, орнамент
     * и хвост остаются, а при выключенных частицах мерцание не запускается.
     */
    public void setParticlesEnabled(boolean enabled) {
        if (particlesEnabled == enabled) {
            return;
        }
        particlesEnabled = enabled;
        redrawDetailedLayer();
        updateTwinkleAnimation();
    }

    public boolean isParticlesEnabled() {
        return particlesEnabled;
    }

    /**
     * Количество декоративных искр, которые сейчас рисует детальный слой
     * (0 для быстрого варианта и при выключенных частицах).
     */
    public int activeSparkCount() {
        if (styleVariant != OracleVariant.DETAILED || !particlesEnabled) {
            return 0;
        }
        return DetailedSpeechBubbleRenderer.sparkCount(true);
    }

    public boolean isDetailedLayerActive() {
        return styleVariant == OracleVariant.DETAILED && detailedCanvas.isVisible();
    }

    public boolean isFastLayerActive() {
        return styleVariant == OracleVariant.FAST
                && body.isVisible()
                && tail.isVisible()
                && !detailedCanvas.isVisible();
    }

    /**
     * Запущено ли мерцание звёздных искр (только DETAILED, видимое облако,
     * включённые частицы и анимация Оракула).
     */
    public boolean isTwinkleAnimationRunning() {
        return twinkleTimer != null;
    }

    public void setStyleVariant(OracleVariant variant) {
        OracleVariant updatedVariant = Objects.requireNonNull(variant, "variant");
        if (styleVariant == updatedVariant) {
            return;
        }
        styleVariant = updatedVariant;
        applyStyleVariant();
    }

    public OracleVariant styleVariant() {
        return styleVariant;
    }

    public void setHideDelayMillis(long hideDelayMillis) {
        visibility.setHideDelayMillis(hideDelayMillis);
    }

    public long hideDelayMillis() {
        return visibility.hideDelayMillis();
    }

    @Override
    public String getText() {
        String text = textLabel.getText();
        return text == null ? "" : text;
    }

    @Override
    public void setText(String text) {
        String safeText = text == null ? "" : text;
        if (!safeText.equals(getText())) {
            textLabel.setText(safeText);
            requestLayout();
        }
    }

    @Override
    public void clear() {
        setText("");
    }

    @Override
    public void scrollToBottom() {
        // Облако целиком влезает в сцену, прокрутка не требуется.
    }

    @Override
    protected double computePrefHeight(double width) {
        double effectiveWidth = width > 0.0 && Double.isFinite(width) ? Math.min(width, getPrefWidth()) : getPrefWidth();
        double textWidth = Math.max(1.0, effectiveWidth - PADDING_HORIZONTAL * 2.0);
        double textHeight = Math.max(0.0, textLabel.prefHeight(textWidth));
        return PADDING_TOP + textHeight + PADDING_BOTTOM + TAIL_HEIGHT;
    }

    @Override
    protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }

    @Override
    protected void layoutChildren() {
        double width = Math.max(0.0, getWidth());
        double height = Math.max(0.0, getHeight());
        double bodyHeight = Math.max(0.0, height - TAIL_HEIGHT);
        body.resizeRelocate(0.0, 0.0, width, bodyHeight);
        double textWidth = Math.max(0.0, width - PADDING_HORIZONTAL * 2.0);
        double availableTextHeight = Math.max(0.0, bodyHeight - PADDING_TOP - PADDING_BOTTOM);
        double textHeight = Math.min(availableTextHeight, Math.max(0.0, textLabel.prefHeight(textWidth)));
        textLabel.resizeRelocate(PADDING_HORIZONTAL, PADDING_TOP, textWidth, textHeight);
        double tailX = Math.max(0.0, width - TAIL_RIGHT_INSET - TAIL_WIDTH);
        double baseY = Math.min(height, bodyHeight + 1.0);
        tail.getPoints().setAll(tailX, baseY, tailX + TAIL_WIDTH, baseY, tailX + TAIL_APEX_INSET, height);
        if (detailedCanvas.getWidth() != width || detailedCanvas.getHeight() != height) {
            detailedCanvas.setWidth(width);
            detailedCanvas.setHeight(height);
        }
        redrawDetailedLayer();
    }

    private void applyStyleVariant() {
        boolean detailed = styleVariant == OracleVariant.DETAILED;
        getStyleClass().removeAll(STYLE_FAST, STYLE_DETAILED);
        getStyleClass().add(detailed ? STYLE_DETAILED : STYLE_FAST);
        body.setVisible(!detailed);
        tail.setVisible(!detailed);
        detailedCanvas.setVisible(detailed);
        requestLayout();
        redrawDetailedLayer();
        updateTwinkleAnimation();
    }

    private void redrawDetailedLayer() {
        double width = detailedCanvas.getWidth();
        double height = detailedCanvas.getHeight();
        GraphicsContext graphics = detailedCanvas.getGraphicsContext2D();
        graphics.clearRect(0.0, 0.0, width, height);
        if (styleVariant != OracleVariant.DETAILED || width <= 0.0 || height <= 0.0) {
            return;
        }
        double bodyHeight = Math.max(0.0, height - TAIL_HEIGHT);
        double tailX = Math.max(0.0, width - TAIL_RIGHT_INSET - TAIL_WIDTH);
        boolean animate = twinkleTimer != null && visibility.isAnimationsEnabled();
        double elapsedSeconds = animate ? (System.nanoTime() - twinkleStartNanos) / 1_000_000_000.0 : 0.0;
        DetailedSpeechBubbleRenderer.draw(
                graphics,
                width,
                height,
                bodyHeight,
                tailX,
                TAIL_WIDTH,
                TAIL_APEX_INSET,
                particlesEnabled,
                elapsedSeconds
        );
    }

    private void updateTwinkleAnimation() {
        if (shouldAnimateTwinkle()) {
            if (twinkleTimer == null) {
                twinkleStartNanos = System.nanoTime();
                twinkleTimer = new AnimationTimer() {
                    @Override
                    public void handle(long now) {
                        if (!shouldAnimateTwinkle()) {
                            stopTwinkleTimer();
                            redrawDetailedLayer();
                            return;
                        }
                        redrawDetailedLayer();
                    }
                };
                twinkleTimer.start();
            }
            return;
        }
        boolean hadTimer = twinkleTimer != null;
        stopTwinkleTimer();
        if (hadTimer) {
            redrawDetailedLayer();
        }
    }

    private boolean shouldAnimateTwinkle() {
        return styleVariant == OracleVariant.DETAILED
                && isVisible()
                && particlesEnabled
                && visibility.isAnimationsEnabled()
                && getScene() != null;
    }

    private void stopTwinkleTimer() {
        if (twinkleTimer != null) {
            twinkleTimer.stop();
            twinkleTimer = null;
        }
    }

    private void updateAdaptiveWidth() {
        Scene scene = getScene();
        if (scene == null || scene.getWidth() <= 0.0) {
            return;
        }
        double adaptiveWidth = Math.clamp(scene.getWidth() * ADAPTIVE_WIDTH_RATIO, MIN_PREF_WIDTH, MAX_PREF_WIDTH);
        if (Math.abs(getPrefWidth() - adaptiveWidth) > 0.5) {
            setPrefWidth(adaptiveWidth);
            setMaxWidth(adaptiveWidth);
            requestLayout();
        }
    }

    private void applyVisibility(boolean visible, boolean animated) {
        if (activeFade != null) {
            activeFade.stop();
            activeFade = null;
        }
        fadeTargetVisible = visible;
        if (!animated) {
            setVisible(visible);
            setOpacity(1.0);
            updateTwinkleAnimation();
            return;
        }
        if (visible) {
            if (!isVisible()) {
                setVisible(true);
                setOpacity(0.0);
            }
            if (getOpacity() >= 1.0) {
                updateTwinkleAnimation();
                return;
            }
            FadeTransition fade = new FadeTransition(FADE_DURATION, this);
            fade.setFromValue(getOpacity());
            fade.setToValue(1.0);
            fade.setOnFinished(event -> finishFade(fade, true));
            activeFade = fade;
            fade.play();
            updateTwinkleAnimation();
            return;
        }
        if (!isVisible()) {
            setOpacity(1.0);
            updateTwinkleAnimation();
            return;
        }
        FadeTransition fade = new FadeTransition(FADE_DURATION, this);
        fade.setFromValue(getOpacity());
        fade.setToValue(0.0);
        fade.setOnFinished(event -> finishFade(fade, false));
        activeFade = fade;
        fade.play();
        updateTwinkleAnimation();
    }

    private void finishFade(FadeTransition fade, boolean shown) {
        if (activeFade != fade) {
            return;
        }
        activeFade = null;
        if (shown) {
            setOpacity(1.0);
        } else {
            setVisible(false);
            setOpacity(1.0);
        }
        updateTwinkleAnimation();
    }

    private static SpeechBubbleVisibility.TimerHandle scheduleHide(long delayMillis, Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.millis((double) delayMillis));
        pause.setOnFinished(event -> action.run());
        pause.play();
        return pause::stop;
    }
}
