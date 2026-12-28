package org.fxstudy.oraclefx.engine.scene;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.testing.JavaFxTestToolkit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SceneEngineTest {
    @BeforeAll
    static void startFxToolkit() {
        Assumptions.assumeTrue(JavaFxTestToolkit.startIfAvailable(), "JavaFX toolkit недоступен в headless-окружении");
    }

    @Test
    void startsEmptyAndReplacesLayerStackImmutably() {
        SceneEngine empty = new SceneEngine();
        Assertions.assertTrue(empty.layers().layers().isEmpty());

        SceneLayerStack stack = SceneLayerStack.of(SceneLayer.of("background", (graphics, frame) -> {}));
        SceneEngine engine = empty.withLayers(stack);
        Assertions.assertSame(stack, engine.layers());
        Assertions.assertTrue(empty.layers().layers().isEmpty());
        Assertions.assertThrows(NullPointerException.class, () -> new SceneEngine(null));
        Assertions.assertThrows(NullPointerException.class, () -> empty.withLayers(null));
    }

    @Test
    void renderClearsCanvasAndDrawsLayersWithFrame() {
        Canvas canvas = new Canvas(64.0, 48.0);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        List<SceneFrame> frames = new ArrayList<>();
        SceneFrame frame = new SceneFrame(64.0, 48.0, 1.5);
        SceneEngine engine = new SceneEngine(SceneLayerStack.of(SceneLayer.of("layer", (context, currentFrame) -> {
            frames.add(currentFrame);
            Assertions.assertSame(graphics, context);
            Assertions.assertEquals(1.0, context.getGlobalAlpha(), 1.0e-9);
        })));

        engine.render(graphics, frame);

        Assertions.assertEquals(List.of(frame), frames);
        Assertions.assertEquals(1.0, graphics.getGlobalAlpha(), 1.0e-9);
    }

    @Test
    void renderRejectsNullArgumentsAndAllowsEmptyFrame() {
        SceneEngine engine = new SceneEngine();
        Canvas canvas = new Canvas(16.0, 16.0);
        GraphicsContext graphics = canvas.getGraphicsContext2D();

        Assertions.assertDoesNotThrow(() -> engine.render(graphics, SceneFrame.of(0.0, 0.0)));
        Assertions.assertDoesNotThrow(() -> engine.render(graphics, SceneFrame.of(16.0, 16.0)));
        Assertions.assertThrows(NullPointerException.class, () -> engine.render(null, SceneFrame.of(16.0, 16.0)));
        Assertions.assertThrows(NullPointerException.class, () -> engine.render(graphics, null));
    }

    @Test
    void renderAppliesLayerOpacityAndVisibilityThroughStack() {
        Canvas canvas = new Canvas(32.0, 16.0);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        List<Double> observedAlphas = new ArrayList<>();
        SceneEngine engine = new SceneEngine(SceneLayerStack.of(
                SceneLayer
                    .of("half", (context, frame) -> {
                        observedAlphas.add(context.getGlobalAlpha());
                        context.setFill(Color.RED);
                        context.fillRect(0.0, 0.0, 16.0, 16.0);
                    })
                    .withOpacity(0.5),
                SceneLayer
                    .of("hidden", (context, frame) -> observedAlphas.add(-1.0))
                    .withVisible(false)
        ));

        engine.render(graphics, SceneFrame.of(32.0, 16.0));

        Assertions.assertEquals(List.of(0.5), observedAlphas);
        Assertions.assertEquals(1.0, graphics.getGlobalAlpha(), 1.0e-9);
    }
}
