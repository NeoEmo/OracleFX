package org.fxstudy.oraclefx.engine.scene;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import org.fxstudy.oraclefx.testing.JavaFxTestToolkit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SceneLayerStackTest {
    private static final SceneDrawable NO_OP_DRAWABLE = (graphics, frame) -> {};

    @BeforeAll
    static void startFxToolkit() {
        Assumptions.assumeTrue(JavaFxTestToolkit.startIfAvailable(), "JavaFX toolkit недоступен в headless-окружении");
    }

    @Test
    void layerValidatesMetadataAndSupportsImmutableToggles() {
        SceneLayer layer = SceneLayer.of("background", NO_OP_DRAWABLE);

        Assertions.assertEquals("background", layer.name());
        Assertions.assertTrue(layer.visible());
        Assertions.assertEquals(1.0, layer.opacity(), 1.0e-9);
        Assertions.assertTrue(layer.isParticipating());
        Assertions.assertSame(NO_OP_DRAWABLE, layer.drawable());

        SceneLayer hidden = layer.withVisible(false);
        SceneLayer translucent = layer.withOpacity(0.25);
        Assertions.assertFalse(hidden.visible());
        Assertions.assertEquals(layer.opacity(), hidden.opacity(), 1.0e-9);
        Assertions.assertTrue(layer.visible());
        Assertions.assertEquals(0.25, translucent.opacity(), 1.0e-9);
        Assertions.assertEquals(1.0, layer.opacity(), 1.0e-9);
        Assertions.assertFalse(translucent.withOpacity(0.0).isParticipating());
        Assertions.assertFalse(hidden.isParticipating());
    }

    @Test
    void layerRejectsInvalidMetadata() {
        Assertions.assertThrows(NullPointerException.class, () -> SceneLayer.of(null, NO_OP_DRAWABLE));
        Assertions.assertThrows(IllegalArgumentException.class, () -> SceneLayer.of("   ", NO_OP_DRAWABLE));
        Assertions.assertThrows(NullPointerException.class, () -> SceneLayer.of("layer", null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneLayer(
                "layer",
                true,
                -0.1,
                NO_OP_DRAWABLE
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneLayer("layer", true, 1.1, NO_OP_DRAWABLE));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneLayer(
                "layer",
                true,
                Double.NaN,
                NO_OP_DRAWABLE
        ));
        Assertions.assertDoesNotThrow(() -> new SceneLayer("layer", true, 0.0, NO_OP_DRAWABLE));
        Assertions.assertDoesNotThrow(() -> new SceneLayer("layer", true, 1.0, NO_OP_DRAWABLE));
    }

    @Test
    void stackKeepsBackToFrontOrderAndManagesLayersByName() {
        SceneDrawable firstDrawable = NO_OP_DRAWABLE;
        SceneDrawable secondDrawable = (graphics, frame) -> {};
        SceneLayer first = SceneLayer.of("first", firstDrawable);
        SceneLayer second = SceneLayer.of("second", secondDrawable);
        SceneLayer hidden = SceneLayer.of("hidden", NO_OP_DRAWABLE).withVisible(false);
        SceneLayer transparent = SceneLayer.of("transparent", NO_OP_DRAWABLE).withOpacity(0.0);
        SceneLayerStack stack = SceneLayerStack.of(first, second, hidden, transparent);

        Assertions.assertEquals(List.of(first, second, hidden, transparent), stack.layers());
        Assertions.assertEquals(List.of(first, second), stack.visibleLayers());
        Assertions.assertTrue(SceneLayerStack.empty().layers().isEmpty());

        SceneLayer replacement = SceneLayer.of("first", secondDrawable);
        SceneLayerStack replaced = stack.withLayer(replacement);
        Assertions.assertEquals(List.of(replacement, second, hidden, transparent), replaced.layers());
        Assertions.assertEquals(List.of(first, second, hidden, transparent), stack.layers());

        SceneLayer appended = SceneLayer.of("appended", NO_OP_DRAWABLE);
        Assertions.assertEquals(
                List.of(first, second, hidden, transparent, appended),
                stack.withLayer(appended).layers()
        );
        Assertions.assertEquals(List.of(first, second, transparent), stack.withoutLayer("hidden").layers());
        Assertions.assertSame(stack, stack.withoutLayer("missing"));
    }

    @Test
    void stackRejectsInvalidCollections() {
        Assertions.assertThrows(NullPointerException.class, () -> SceneLayerStack.of((SceneLayer[]) null));
        Assertions.assertThrows(NullPointerException.class, () -> SceneLayerStack.of((SceneLayer) null));
        Assertions.assertThrows(NullPointerException.class, () -> SceneLayerStack.of().withLayer(null));
        Assertions.assertThrows(NullPointerException.class, () -> SceneLayerStack.of().withoutLayer(null));
        SceneLayer duplicate = SceneLayer.of("duplicate", NO_OP_DRAWABLE);
        Assertions.assertThrows(IllegalArgumentException.class, () -> SceneLayerStack.of(
                duplicate,
                SceneLayer.of("duplicate", NO_OP_DRAWABLE)
        ));
    }

    @Test
    void renderDrawsVisibleLayersInOrderWithCombinedOpacityAndRestoresState() {
        Canvas canvas = new Canvas(120.0, 80.0);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        List<String> drawOrder = new ArrayList<>();
        List<Double> observedAlphas = new ArrayList<>();
        SceneLayer background = SceneLayer.of("background", (context, frame) -> {
            drawOrder.add("background");
            observedAlphas.add(context.getGlobalAlpha());
            context.setGlobalAlpha(0.1);
        });
        SceneLayer hidden = SceneLayer
            .of("hidden", (context, frame) -> drawOrder.add("hidden"))
            .withVisible(false);
        SceneLayer translucent = SceneLayer
            .of("translucent", (context, frame) -> {
                drawOrder.add("translucent");
                observedAlphas.add(context.getGlobalAlpha());
            })
            .withOpacity(0.5);
        SceneLayer transparent =
                SceneLayer
            .of("transparent", (context, frame) -> drawOrder.add("transparent"))
            .withOpacity(0.0);
        SceneLayer foreground = SceneLayer.of("foreground", (context, frame) -> {
            drawOrder.add("foreground");
            observedAlphas.add(context.getGlobalAlpha());
        });
        SceneLayerStack stack = SceneLayerStack.of(background, hidden, translucent, transparent, foreground);
        SceneFrame frame = new SceneFrame(120.0, 80.0, 2.5);

        stack.render(graphics, frame);

        Assertions.assertEquals(List.of("background", "translucent", "foreground"), drawOrder);
        Assertions.assertEquals(3, observedAlphas.size());
        Assertions.assertEquals(1.0, observedAlphas.get(0), 1.0e-9);
        Assertions.assertEquals(0.5, observedAlphas.get(1), 1.0e-9);
        Assertions.assertEquals(1.0, observedAlphas.get(2), 1.0e-9);
        Assertions.assertEquals(1.0, graphics.getGlobalAlpha(), 1.0e-9);
    }

    @Test
    void renderRestoresStateWhenLayerFailsAndRejectsNullArguments() {
        Canvas canvas = new Canvas(40.0, 40.0);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        SceneLayerStack stack = SceneLayerStack.of(SceneLayer.of("failing", (context, frame) -> {
            context.setGlobalAlpha(0.2);
            throw new IllegalStateException("boom");
        }));

        Assertions.assertThrows(IllegalStateException.class, () -> stack.render(graphics, SceneFrame.of(40.0, 40.0)));
        Assertions.assertEquals(1.0, graphics.getGlobalAlpha(), 1.0e-9);
        Assertions.assertThrows(NullPointerException.class, () -> stack.render(null, SceneFrame.of(40.0, 40.0)));
        Assertions.assertThrows(NullPointerException.class, () -> stack.render(graphics, null));
    }

    @Test
    void renderPropagatesFrameAndSkipsWorkForInvisibleLayers() {
        Canvas canvas = new Canvas(10.0, 10.0);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        AtomicBoolean hiddenCalled = new AtomicBoolean();
        List<SceneFrame> seenFrames = new ArrayList<>();
        SceneFrame frame = new SceneFrame(10.0, 10.0, 0.75);
        SceneLayerStack stack = SceneLayerStack.of(
                SceneLayer
                    .of("hidden", (context, currentFrame) -> hiddenCalled.set(true))
                    .withVisible(false),
                SceneLayer.of("visible", (context, currentFrame) -> seenFrames.add(currentFrame))
        );

        stack.render(graphics, frame);

        Assertions.assertFalse(hiddenCalled.get());
        Assertions.assertEquals(List.of(frame), seenFrames);
    }
}
