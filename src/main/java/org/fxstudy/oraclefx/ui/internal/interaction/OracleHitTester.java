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
    private static final double TABLE_MIN_X = 132.0;
    private static final double TABLE_MAX_X = 628.0;
    private static final double TABLE_MIN_Y = 630.0;
    private static final double TABLE_MAX_Y = 852.0;

    private OracleHitTester() {
    }

    public static Optional<OracleInteractionSubject> targetAtLogical(double logicalX, double logicalY) {
        if (!Double.isFinite(logicalX) || !Double.isFinite(logicalY)) {
            return Optional.empty();
        }
        if (isInsideBall(logicalX, logicalY)) {
            return Optional.of(OracleInteractionSubject.CRYSTAL_BALL);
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
            .flatMap(point -> targetAtLogical(point.getX(), point.getY()));
    }

    private static boolean isInsideBall(double x, double y) {
        double dx = x - BALL_CENTER_X;
        double dy = y - BALL_CENTER_Y;
        return dx * dx + dy * dy <= BALL_HIT_RADIUS * BALL_HIT_RADIUS;
    }

    private static boolean isInsideTable(double x, double y) {
        return x >= TABLE_MIN_X && x <= TABLE_MAX_X && y >= TABLE_MIN_Y && y <= TABLE_MAX_Y;
    }

    private static boolean isInsideOracle(double x, double y) {
        return x >= ORACLE_MIN_X && x <= ORACLE_MAX_X && y >= ORACLE_MIN_Y && y <= ORACLE_MAX_Y;
    }
}
