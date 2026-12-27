package org.fxstudy.oraclefx.engine.scene;

import java.util.List;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SceneBrushesTest {
    @Test
    void buildsNonProportionalLinearGradient() {
        Stop first = new Stop(0.0, Color.BLACK);
        Stop second = new Stop(1.0, Color.WHITE);

        LinearGradient gradient = SceneBrushes.linearGradient(1.0, 2.0, 3.0, 4.0, first, second);

        Assertions.assertEquals(1.0, gradient.getStartX(), 1.0e-9);
        Assertions.assertEquals(2.0, gradient.getStartY(), 1.0e-9);
        Assertions.assertEquals(3.0, gradient.getEndX(), 1.0e-9);
        Assertions.assertEquals(4.0, gradient.getEndY(), 1.0e-9);
        Assertions.assertEquals(CycleMethod.NO_CYCLE, gradient.getCycleMethod());
        Assertions.assertFalse(gradient.isProportional());
        Assertions.assertEquals(List.of(first, second), gradient.getStops());
    }

    @Test
    void buildsVerticalGradientAlongYAxis() {
        Stop first = new Stop(0.0, Color.RED);
        Stop second = new Stop(1.0, Color.BLUE);
        LinearGradient gradient = SceneBrushes.verticalGradient(10.0, 90.0, first, second);

        Assertions.assertEquals(0.0, gradient.getStartX(), 1.0e-9);
        Assertions.assertEquals(10.0, gradient.getStartY(), 1.0e-9);
        Assertions.assertEquals(0.0, gradient.getEndX(), 1.0e-9);
        Assertions.assertEquals(90.0, gradient.getEndY(), 1.0e-9);
        Assertions.assertEquals(List.of(first, second), gradient.getStops());
    }

    @Test
    void buildsRadialGradientAroundCenter() {
        Stop first = new Stop(0.0, Color.WHITE);
        Stop second = new Stop(1.0, Color.BLACK);

        RadialGradient gradient = SceneBrushes.radialGradient(10.0, 20.0, 30.0, first, second);

        Assertions.assertEquals(0.0, gradient.getFocusAngle(), 1.0e-9);
        Assertions.assertEquals(0.0, gradient.getFocusDistance(), 1.0e-9);
        Assertions.assertEquals(10.0, gradient.getCenterX(), 1.0e-9);
        Assertions.assertEquals(20.0, gradient.getCenterY(), 1.0e-9);
        Assertions.assertEquals(30.0, gradient.getRadius(), 1.0e-9);
        Assertions.assertFalse(gradient.isProportional());
        Assertions.assertEquals(CycleMethod.NO_CYCLE, gradient.getCycleMethod());
        Assertions.assertEquals(List.of(first, second), gradient.getStops());
    }

    @Test
    void glowFadesFromColorCenterToTransparentEdge() {
        RadialGradient glow = SceneBrushes.glow(5.0, 6.0, 40.0, ScenePalette.TEAL, 0.8);

        Assertions.assertEquals(5.0, glow.getCenterX(), 1.0e-9);
        Assertions.assertEquals(6.0, glow.getCenterY(), 1.0e-9);
        Assertions.assertEquals(40.0, glow.getRadius(), 1.0e-9);
        List<Stop> stops = glow.getStops();
        Assertions.assertEquals(3, stops.size());
        Assertions.assertEquals(0.0, stops.get(0).getOffset(), 1.0e-9);
        Assertions.assertEquals(0.8, stops.get(0).getColor().getOpacity(), 1.0e-6);
        Assertions.assertEquals(0.5, stops.get(1).getOffset(), 1.0e-9);
        Assertions.assertEquals(0.8 * 0.35, stops.get(1).getColor().getOpacity(), 1.0e-6);
        Assertions.assertEquals(1.0, stops.get(2).getOffset(), 1.0e-9);
        Assertions.assertEquals(0.0, stops.get(2).getColor().getOpacity(), 1.0e-9);
        Assertions.assertEquals(ScenePalette.TEAL.getRed(), stops.get(0).getColor().getRed());
        Assertions.assertEquals(ScenePalette.TEAL.getBlue(), stops.get(2).getColor().getBlue());
    }

    @Test
    void rejectsMissingStopsAndNullColors() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> SceneBrushes.linearGradient(
                0.0,
                0.0,
                1.0,
                1.0,
                new Stop[0]
        ));
        Assertions.assertThrows(NullPointerException.class, () -> SceneBrushes.linearGradient(
                0.0,
                0.0,
                1.0,
                1.0,
                (Stop[]) null
        ));
        Assertions.assertThrows(NullPointerException.class, () -> SceneBrushes.verticalGradient(0.0, 1.0, (Stop) null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> SceneBrushes.radialGradient(0.0, 0.0, 1.0));
        Assertions.assertThrows(NullPointerException.class, () -> SceneBrushes.glow(0.0, 0.0, 1.0, null, 0.5));
    }
}
