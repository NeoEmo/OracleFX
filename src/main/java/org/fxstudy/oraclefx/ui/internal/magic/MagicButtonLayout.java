package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.Objects;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;

/**
 * Чистая геометрия магических кнопок: позиция относительно цели, ограничение
 * координатами сцены и проверка попадания в круглый хитбокс с учётом масштаба.
 */
public final class MagicButtonLayout {
    public static final double BUTTON_RADIUS = 18.0;
    public static final double HIT_RADIUS = 20.0;
    public static final double EDGE_MARGIN = 6.0;
    public static final double ABOVE_GAP = 6.0;
    public static final double BELOW_GAP = 6.0;
    public static final double LEFT_GAP = 10.0;
    public static final double BOB_AMPLITUDE = 2.5;
    public static final double DEFAULT_SCALE = 1.0;

    private MagicButtonLayout() {
    }

    public static double buttonRadius(double scale) {
        return BUTTON_RADIUS * requirePositiveScale(scale);
    }

    public static double hitRadius(double scale) {
        return HIT_RADIUS * requirePositiveScale(scale);
    }

    public static double bobAmplitude(double scale) {
        return BOB_AMPLITUDE * requirePositiveScale(scale);
    }

    public static Point2D centerFor(
            Bounds targetBounds,
            MagicPlacement placement,
            double sceneWidth,
            double sceneHeight
    ) {
        return centerFor(targetBounds, placement, sceneWidth, sceneHeight, DEFAULT_SCALE);
    }

    public static Point2D centerFor(
            Bounds targetBounds,
            MagicPlacement placement,
            double sceneWidth,
            double sceneHeight,
            double scale
    ) {
        Objects.requireNonNull(targetBounds, "targetBounds");
        Objects.requireNonNull(placement, "placement");
        double radius = buttonRadius(scale);
        double targetCenterX = targetBounds.getMinX() + targetBounds.getWidth() * 0.5;
        double targetCenterY = targetBounds.getMinY() + targetBounds.getHeight() * 0.5;
        return switch (placement) {
            case ABOVE -> clampCenter(
                    targetCenterX,
                    targetBounds.getMinY() - ABOVE_GAP - radius,
                    sceneWidth,
                    sceneHeight,
                    scale
            );
            case ABOVE_RIGHT -> clampCenter(
                    targetBounds.getMaxX() - radius - EDGE_MARGIN,
                    targetBounds.getMinY() - ABOVE_GAP - radius,
                    sceneWidth,
                    sceneHeight,
                    scale
            );
            case BELOW -> clampCenter(
                    targetCenterX,
                    targetBounds.getMaxY() + BELOW_GAP + radius,
                    sceneWidth,
                    sceneHeight,
                    scale
            );
            case LEFT -> clampCenter(
                    targetBounds.getMinX() - LEFT_GAP - radius,
                    targetCenterY,
                    sceneWidth,
                    sceneHeight,
                    scale
            );
        };
    }

    public static Point2D clampCenter(double centerX, double centerY, double sceneWidth, double sceneHeight) {
        return clampCenter(centerX, centerY, sceneWidth, sceneHeight, DEFAULT_SCALE);
    }

    public static Point2D clampCenter(
            double centerX,
            double centerY,
            double sceneWidth,
            double sceneHeight,
            double scale
    ) {
        double radius = buttonRadius(scale);
        double minimumX = radius + EDGE_MARGIN;
        double maximumX = sceneWidth - radius - EDGE_MARGIN;
        double clampedX = maximumX < minimumX ? sceneWidth * 0.5 : Math.clamp(centerX, minimumX, maximumX);
        double minimumY = radius + EDGE_MARGIN;
        double maximumY = sceneHeight - radius - EDGE_MARGIN;
        double clampedY = maximumY < minimumY ? sceneHeight * 0.5 : Math.clamp(centerY, minimumY, maximumY);
        return new Point2D(clampedX, clampedY);
    }

    public static boolean contains(Point2D center, double sceneX, double sceneY) {
        return contains(center, sceneX, sceneY, DEFAULT_SCALE);
    }

    public static boolean contains(Point2D center, double sceneX, double sceneY, double scale) {
        Objects.requireNonNull(center, "center");
        double offsetX = sceneX - center.getX();
        double offsetY = sceneY - center.getY();
        double radius = hitRadius(scale);
        return offsetX * offsetX + offsetY * offsetY <= radius * radius;
    }

    private static double requirePositiveScale(double scale) {
        if (scale <= 0.0 || Double.isNaN(scale) || Double.isInfinite(scale)) {
            throw new IllegalArgumentException("Масштаб магической кнопки должен быть положительным: " + scale);
        }
        return scale;
    }
}
