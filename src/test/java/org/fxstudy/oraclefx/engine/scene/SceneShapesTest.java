package org.fxstudy.oraclefx.engine.scene;

import java.util.List;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.RadialGradient;
import javafx.scene.shape.FillRule;
import org.fxstudy.oraclefx.testing.JavaFxTestToolkit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SceneShapesTest {
    @BeforeAll
    static void startFxToolkit() {
        Assumptions.assumeTrue(JavaFxTestToolkit.startIfAvailable(), "JavaFX toolkit недоступен в headless-окружении");
    }

    @Test
    void starVerticesAlternateOuterAndInnerRadiiAroundCenter() {
        List<ScenePoint> vertices = SceneShapes.starVertices(10.0, 20.0, 4, 10.0, 4.0, 0.0);

        Assertions.assertEquals(8, vertices.size());
        Assertions.assertEquals(10.0, vertices.get(0).pointX(), 1.0e-9);
        Assertions.assertEquals(10.0, vertices.get(0).pointY(), 1.0e-9);
        Assertions.assertEquals(10.0 + 4.0 * Math.sqrt(0.5), vertices.get(1).pointX(), 1.0e-9);
        Assertions.assertEquals(20.0 - 4.0 * Math.sqrt(0.5), vertices.get(1).pointY(), 1.0e-9);
        Assertions.assertEquals(20.0, vertices.get(2).pointX(), 1.0e-9);
        Assertions.assertEquals(20.0, vertices.get(2).pointY(), 1.0e-9);
        for (int vertexIndex = 0; vertexIndex < vertices.size(); vertexIndex++) {
            double expectedRadius = vertexIndex % 2 == 0 ? 10.0 : 4.0;
            Assertions.assertEquals(
                    expectedRadius,
                    new ScenePoint(10.0, 20.0).distanceTo(vertices.get(vertexIndex)),
                    1.0e-9
            );
        }
        Assertions.assertEquals(vertices, SceneShapes.starVertices(10.0, 20.0, 4, 10.0, 4.0, 0.0));
    }

    @Test
    void starRotationTurnsFirstOuterPointAroundCenter() {
        List<ScenePoint> rotated = SceneShapes.starVertices(0.0, 0.0, 5, 8.0, 3.0, 90.0);

        Assertions.assertEquals(10, rotated.size());
        Assertions.assertEquals(8.0, rotated.get(0).pointX(), 1.0e-9);
        Assertions.assertEquals(0.0, rotated.get(0).pointY(), 1.0e-9);
        Assertions.assertThrows(IllegalArgumentException.class, () -> SceneShapes.starVertices(
                0.0,
                0.0,
                0,
                8.0,
                3.0,
                0.0
        ));
    }

    @Test
    void diamondVerticesFollowTopRightBottomLeftOrder() {
        List<ScenePoint> vertices = SceneShapes.diamondVertices(10.0, 20.0, 4.0, 6.0);

        Assertions.assertEquals(
                List.of(
                        new ScenePoint(10.0, 14.0),
                        new ScenePoint(14.0, 20.0),
                        new ScenePoint(10.0, 26.0),
                        new ScenePoint(6.0, 20.0)
                ),
                vertices
        );
    }

    @Test
    void drawsAllBasicShapesOnCanvasWithoutLeakingState() {
        Canvas canvas = new Canvas(120.0, 120.0);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        Color color = ScenePalette.GOLD;

        SceneShapes.drawLine(graphics, 0.0, 0.0, 100.0, 100.0, 3.0, color);
        Assertions.assertEquals(color, graphics.getStroke());
        Assertions.assertEquals(3.0, graphics.getLineWidth(), 1.0e-9);

        SceneShapes.drawDot(graphics, 40.0, 50.0, 6.0, color);
        Assertions.assertEquals(color, graphics.getFill());

        SceneShapes.drawRing(graphics, 40.0, 50.0, 12.0, color, 2.5);
        Assertions.assertEquals(color, graphics.getStroke());
        Assertions.assertEquals(2.5, graphics.getLineWidth(), 1.0e-9);

        SceneShapes.drawDiamond(graphics, 60.0, 60.0, 8.0, 12.0, color);
        SceneShapes.drawStar(graphics, 60.0, 60.0, 5, 20.0, 8.0, -90.0, color);
        SceneShapes.drawFourPointStar(graphics, 30.0, 30.0, 10.0, color);
        SceneShapes.fillTriangle(graphics, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0);

        SceneShapes.drawCrescent(graphics, 50.0, 50.0, 15.0, color);
        Assertions.assertEquals(FillRule.NON_ZERO, graphics.getFillRule());
        SceneShapes.drawCrescent(graphics, 50.0, 50.0, 15.0, 35.0, color);
        Assertions.assertEquals(FillRule.NON_ZERO, graphics.getFillRule());

        SceneShapes.drawGlow(graphics, 50.0, 50.0, 30.0, ScenePalette.TEAL, 0.6);
        Assertions.assertInstanceOf(RadialGradient.class, graphics.getFill());

        graphics.beginPath();
        SceneShapes.traceRoundRectPath(graphics, 10.0, 10.0, 80.0, 40.0, 8.0);
        SceneShapes.strokeRoundRect(graphics, 10.0, 10.0, 80.0, 40.0, 8.0, 8.0, color, 2.0);
        Assertions.assertEquals(color, graphics.getStroke());
        Assertions.assertEquals(2.0, graphics.getLineWidth(), 1.0e-9);
        Assertions.assertEquals(1.0, graphics.getGlobalAlpha(), 1.0e-9);
    }
}
