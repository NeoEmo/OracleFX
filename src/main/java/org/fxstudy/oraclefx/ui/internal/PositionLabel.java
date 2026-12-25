package org.fxstudy.oraclefx.ui.internal;

import java.util.Objects;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.util.Duration;

/**
 * Парящая подпись позиции над раскрытой картой: отдельный JavaFX-узел
 * с появлением и медленным покачиванием вверх-вниз.
 */
public final class PositionLabel {
    private static final double FLOAT_AMPLITUDE_PIXELS = 5.0;
    private static final double FLOAT_HALF_PERIOD_SECONDS = 1.8;
    private static final double APPEAR_DURATION_SECONDS = 0.25;
    private static final double APPEAR_START_SCALE = 0.82;
    private static final double GAP_PIXELS = 10.0;
    private static final String STYLE_CLASS = "position-label";
    private final Label label;
    private final Timeline appearTimeline;
    private final Timeline floatTimeline;

    public PositionLabel(String text) {
        label = new Label(text);
        label.getStyleClass().add(STYLE_CLASS);
        label.setMouseTransparent(true);
        label.setPickOnBounds(false);
        label.setFocusTraversable(false);
        label.setManaged(false);
        label.setMinWidth(Region.USE_PREF_SIZE);
        label.setMaxWidth(Region.USE_PREF_SIZE);
        label.setOpacity(0.0);
        label.setScaleX(APPEAR_START_SCALE);
        label.setScaleY(APPEAR_START_SCALE);
        appearTimeline = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(label.opacityProperty(), 0.0),
                        new KeyValue(label.scaleXProperty(), APPEAR_START_SCALE),
                        new KeyValue(label.scaleYProperty(), APPEAR_START_SCALE)
                ),
                new KeyFrame(
                        Duration.seconds(APPEAR_DURATION_SECONDS),
                        new KeyValue(label.opacityProperty(), 1.0),
                        new KeyValue(label.scaleXProperty(), 1.0),
                        new KeyValue(label.scaleYProperty(), 1.0)
                )
        );
        floatTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(label.translateYProperty(), 0.0)),
                new KeyFrame(
                        Duration.seconds(FLOAT_HALF_PERIOD_SECONDS),
                        new KeyValue(label.translateYProperty(), -FLOAT_AMPLITUDE_PIXELS)
                )
        );
        floatTimeline.setAutoReverse(true);
        floatTimeline.setCycleCount(Animation.INDEFINITE);
    }

    public Label node() {
        return label;
    }

    /**
     * Меняет подпись позиции без пересоздания узла и перезапуска анимации.
     */
    public void setText(String text) {
        label.setText(Objects.requireNonNull(text, "text"));
    }

    public void play() {
        appearTimeline.playFromStart();
        floatTimeline.playFromStart();
    }

    /**
     * Размещает подпись по центру над верхней гранью карты с учётом её поворота.
     */
    public void positionAbove(Slot slot) {
        double rotationRadians = Math.toRadians(slot.rotationDegrees());
        double halfHeight = slot.height() * 0.5;
        double topCenterX = slot.centerX() + halfHeight * Math.sin(rotationRadians);
        double topCenterY = slot.centerY() - halfHeight * Math.cos(rotationRadians);
        label.applyCss();
        double labelWidth = label.prefWidth(-1);
        double labelHeight = label.prefHeight(labelWidth);
        if (labelWidth <= 0.0) {
            labelWidth = label.getWidth();
        }
        if (labelHeight <= 0.0) {
            labelHeight = label.getHeight();
        }
        label.resize(labelWidth, labelHeight);
        label.setLayoutX(topCenterX - labelWidth * 0.5);
        label.setLayoutY(topCenterY - GAP_PIXELS - labelHeight);
    }

    public void dispose() {
        appearTimeline.stop();
        floatTimeline.stop();
        label.setOpacity(1.0);
    }
}
