package org.fxstudy.oraclefx.engine.scene;

import java.util.Objects;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/**
 * Фабрики градиентных кистей для Canvas-сцены: линейные и радиальные
 * градиенты в абсолютных координатах и мягкое круглое свечение.
 */
public final class SceneBrushes {
    private static final double GLOW_MIDDLE_STOP = 0.5;
    private static final double GLOW_MIDDLE_ALPHA_RATIO = 0.35;
    private static final double TRANSPARENT_ALPHA = 0.0;

    private SceneBrushes() {
    }

    public static LinearGradient linearGradient(double startX, double startY, double endX, double endY, Stop... stops) {
        return new LinearGradient(startX, startY, endX, endY, false, CycleMethod.NO_CYCLE, requireStops(stops));
    }

    public static LinearGradient verticalGradient(double topY, double bottomY, Stop... stops) {
        return linearGradient(0.0, topY, 0.0, bottomY, stops);
    }

    public static RadialGradient radialGradient(double centerX, double centerY, double radius, Stop... stops) {
        return new RadialGradient(0.0, 0.0, centerX, centerY, radius, false, CycleMethod.NO_CYCLE, requireStops(stops));
    }

    public static RadialGradient glow(double centerX, double centerY, double radius, Color color, double alpha) {
        Objects.requireNonNull(color, "color");
        return radialGradient(
                centerX,
                centerY,
                radius,
                new Stop(0.0, ScenePalette.withAlpha(color, alpha)),
                new Stop(GLOW_MIDDLE_STOP, ScenePalette.withAlpha(color, alpha * GLOW_MIDDLE_ALPHA_RATIO)),
                new Stop(1.0, ScenePalette.withAlpha(color, TRANSPARENT_ALPHA))
        );
    }

    private static Stop[] requireStops(Stop... stops) {
        Objects.requireNonNull(stops, "stops");
        if (stops.length == 0) {
            throw new IllegalArgumentException("Градиент должен содержать хотя бы одну остановку цвета");
        }
        for (Stop stop : stops) {
            Objects.requireNonNull(stop, "stop");
        }
        return stops;
    }
}
