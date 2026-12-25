package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.Objects;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;

/**
 * Чистая геометрия магических кнопок: позиция относительно цели, ограничение
 * координатами сцены и проверка попадания в круглый хитбокс.
 */
public final class MagicButtonLayout {
    public static final double BUTTON_RADIUS = 18.0;
    public static final double HIT_RADIUS = 20.0;
    public static final double EDGE_MARGIN = 6.0;
    public static final double ABOVE_GAP = 6.0;
    public static final double LEFT_GAP = 10.0;
    public static final double BOB_AMPLITUDE = 2.5;

    private MagicButtonLayout() {
    }

    public static Point2D centerFor(
            Bounds targetBounds,
            MagicPlacement placement,
            double sceneWidth,
            double sceneHeight
    ) {
        Objects.requireNonNull(targetBounds, "targetBounds");
        Objects.requireNonNull(placement, "placement");
        double targetCenterX = targetBounds.getMinX() + targetBounds.getWidth() * 0.5;
        double targetCenterY = targetBounds.getMinY() + targetBounds.getHeight() * 0.5;
        return switch (placement) {
            case ABOVE -> clampCenter(
                    targetCenterX,
                    targetBounds.getMinY() - ABOVE_GAP - BUTTON_RADIUS,
                    sceneWidth,
                    sceneHeight
            );
            case LEFT -> clampCenter(
                    targetBounds.getMinX() - LEFT_GAP - BUTTON_RADIUS,
                    targetCenterY,
                    sceneWidth,
                    sceneHeight
            );
        };
    }

    public static Point2D clampCenter(double centerX, double centerY, double sceneWidth, double sceneHeight) {
        double minimumX = BUTTON_RADIUS + EDGE_MARGIN;
        double maximumX = sceneWidth - BUTTON_RADIUS - EDGE_MARGIN;
        double clampedX = maximumX < minimumX ? sceneWidth * 0.5 : Math.clamp(centerX, minimumX, maximumX);
        double minimumY = BUTTON_RADIUS + EDGE_MARGIN;
        double maximumY = sceneHeight - BUTTON_RADIUS - EDGE_MARGIN;
        double clampedY = maximumY < minimumY ? sceneHeight * 0.5 : Math.clamp(centerY, minimumY, maximumY);
        return new Point2D(clampedX, clampedY);
    }

    public static boolean contains(Point2D center, double sceneX, double sceneY) {
        Objects.requireNonNull(center, "center");
        double offsetX = sceneX - center.getX();
        double offsetY = sceneY - center.getY();
        return offsetX * offsetX + offsetY * offsetY <= HIT_RADIUS * HIT_RADIUS;
    }
}
