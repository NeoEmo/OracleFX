package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.Optional;
import javafx.geometry.Point2D;
import org.fxstudy.oraclefx.logic.service.i18n.OracleInteractionSubject;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleMetrics;

/**
 * Чистая геометрия попадания по интерактивным объектам сцены Оракула в
 * логических координатах 760x900. Не зависит от пиксельной реализации Canvas.
 */
public final class OracleHitTester {
    private static final double ORACLE_MIN_X = 190.0;
    private static final double ORACLE_MAX_X = 570.0;
    private static final double ORACLE_MIN_Y = 205.0;
    private static final double ORACLE_MAX_Y = 735.0;
    private static final double BALL_CENTER_X = 380.0;
    private static final double BALL_CENTER_Y = 618.0;
    private static final double BALL_HIT_RADIUS = 66.0;
    private static final double BALL_STAND_MIN_X = 332.0;
    private static final double BALL_STAND_MAX_X = 428.0;
    private static final double BALL_STAND_MIN_Y = 666.0;
    private static final double BALL_STAND_MAX_Y = 696.0;
    private static final double TABLE_MIN_X = 132.0;
    private static final double TABLE_MAX_X = 628.0;
    private static final double TABLE_MIN_Y = 630.0;
    private static final double TABLE_MAX_Y = 852.0;
    private static final double CANDLE_LEFT_OUTER_X = 188.0;
    private static final double CANDLE_LEFT_INNER_X = 230.0;
    private static final double CANDLE_RIGHT_INNER_X = 530.0;
    private static final double CANDLE_RIGHT_OUTER_X = 572.0;
    private static final double TALL_CANDLE_FLAME_Y = 616.0;
    private static final double SHORT_CANDLE_FLAME_Y = 633.0;
    private static final double CANDLE_FLAME_HIT_RADIUS = 18.0;

    private OracleHitTester() {
    }

    public static boolean isInsideLogicalScene(double logicalX, double logicalY) {
        return Double.isFinite(logicalX)
                && Double.isFinite(logicalY)
                && logicalX >= 0.0
                && logicalX <= OracleMetrics.LOGICAL_WIDTH
                && logicalY >= 0.0
                && logicalY <= OracleMetrics.LOGICAL_HEIGHT;
    }

    public static Optional<OracleInteractionSubject> targetAtLogical(double logicalX, double logicalY) {
        if (!isInsideLogicalScene(logicalX, logicalY)) {
            return Optional.empty();
        }
        if (isInsideBall(logicalX, logicalY)) {
            return Optional.of(OracleInteractionSubject.CRYSTAL_BALL);
        }
        if (isInsideCandleFlame(logicalX, logicalY)) {
            return Optional.of(OracleInteractionSubject.CANDLES_TABLE);
        }
        if (isInsideTable(logicalX, logicalY)) {
            return Optional.of(OracleInteractionSubject.CANDLES_TABLE);
        }
        if (isInsideOracle(logicalX, logicalY)) {
            return Optional.of(OracleInteractionSubject.ORACLE);
        }
        return Optional.empty();
    }

    /**
     * Переводит локальные координаты {@code OracleView} в логическую сцену
     * 760×900 с учётом масштаба и сдвига {@link OracleMetrics}.
     */
    public static Optional<Point2D> logicalAtLocal(double localX, double localY, double viewWidth, double viewHeight) {
        if (!Double.isFinite(localX)
                || !Double.isFinite(localY)
                || !Double.isFinite(viewWidth)
                || !Double.isFinite(viewHeight)
                || viewWidth <= 1.0
                || viewHeight <= 1.0) {
            return Optional.empty();
        }
        double scale = OracleMetrics.scale(viewHeight);
        double translateX = OracleMetrics.translateX(viewWidth, viewHeight);
        return Optional.of(new Point2D((localX - translateX) / scale, localY / scale));
    }

    /**
     * Переводит локальные координаты {@code OracleView} в логическую сцену
     * и определяет интерактивный объект под точкой.
     */
    public static Optional<OracleInteractionSubject> targetAtLocal(
            double localX,
            double localY,
            double viewWidth,
            double viewHeight
    ) {
        return logicalAtLocal(localX, localY, viewWidth, viewHeight)
            .flatMap(logicalPoint -> targetAtLogical(logicalPoint.getX(), logicalPoint.getY()));
    }

    private static boolean isInsideBall(double pointX, double pointY) {
        return isInsideCircle(pointX, pointY, BALL_CENTER_X, BALL_CENTER_Y, BALL_HIT_RADIUS)
                || isInsideRectangle(
                        pointX,
                        pointY,
                        BALL_STAND_MIN_X,
                        BALL_STAND_MAX_X,
                        BALL_STAND_MIN_Y,
                        BALL_STAND_MAX_Y
        );
    }

    private static boolean isInsideCandleFlame(double pointX, double pointY) {
        return isInsideCircle(pointX, pointY, CANDLE_LEFT_OUTER_X, TALL_CANDLE_FLAME_Y, CANDLE_FLAME_HIT_RADIUS)
                || isInsideCircle(pointX, pointY, CANDLE_LEFT_INNER_X, SHORT_CANDLE_FLAME_Y, CANDLE_FLAME_HIT_RADIUS)
                || isInsideCircle(pointX, pointY, CANDLE_RIGHT_INNER_X, SHORT_CANDLE_FLAME_Y, CANDLE_FLAME_HIT_RADIUS)
                || isInsideCircle(pointX, pointY, CANDLE_RIGHT_OUTER_X, TALL_CANDLE_FLAME_Y, CANDLE_FLAME_HIT_RADIUS);
    }

    private static boolean isInsideTable(double pointX, double pointY) {
        return isInsideRectangle(pointX, pointY, TABLE_MIN_X, TABLE_MAX_X, TABLE_MIN_Y, TABLE_MAX_Y);
    }

    private static boolean isInsideOracle(double pointX, double pointY) {
        return isInsideRectangle(pointX, pointY, ORACLE_MIN_X, ORACLE_MAX_X, ORACLE_MIN_Y, ORACLE_MAX_Y);
    }

    private static boolean isInsideCircle(double pointX, double pointY, double centerX, double centerY, double radius) {
        double deltaX = pointX - centerX;
        double deltaY = pointY - centerY;
        return deltaX * deltaX + deltaY * deltaY <= radius * radius;
    }

    private static boolean isInsideRectangle(
            double pointX,
            double pointY,
            double minX,
            double maxX,
            double minY,
            double maxY
    ) {
        return pointX >= minX && pointX <= maxX && pointY >= minY && pointY <= maxY;
    }
}
