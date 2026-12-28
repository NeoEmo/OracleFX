package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.engine.scene.SceneBrushes;
import org.fxstudy.oraclefx.engine.scene.SceneEngine;
import org.fxstudy.oraclefx.engine.scene.SceneFrame;
import org.fxstudy.oraclefx.engine.scene.SceneLayer;
import org.fxstudy.oraclefx.engine.scene.SceneLayerStack;
import org.fxstudy.oraclefx.engine.scene.ScenePalette;
import org.fxstudy.oraclefx.engine.scene.SceneShapes;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Контрольный кадр рантайм-слоя {@code engine.scene}: детерминированная
 * процедурная сцена из фона, свечения, фигур и полупрозрачного акцента, а
 * также проверка, что скрытие слоя меняет кадр.
 */
public final class EngineSceneScenario {
    private static final int CANVAS_WIDTH = 160;
    private static final int CANVAS_HEIGHT = 96;
    private static final String FRAME_NAME = "22-engine-scene.png";

    private EngineSceneScenario() {
    }

    public static void run(Path outputDirectory) throws Exception {
        WritableImage firstFrame = FxDriver.onFxThread(() -> renderFrame(true));
        WritableImage repeatedFrame = FxDriver.onFxThread(() -> renderFrame(true));
        WritableImage hiddenVeilFrame = FxDriver.onFxThread(() -> renderFrame(false));

        FxDriver.save(firstFrame, outputDirectory.resolve(FRAME_NAME));
        UiSmokeAssert.assertHasContent(firstFrame, "кадр engine.scene");
        assertFramesEqual(firstFrame, repeatedFrame, "повторная отрисовка engine.scene");
        UiSmokeAssert.assertFramesDiffer(firstFrame, hiddenVeilFrame, "скрытие слоя engine.scene");
    }

    private static WritableImage renderFrame(boolean showVeil) {
        Canvas canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        SceneLayer background = SceneLayer.of("background", (context, frame) -> {
            context.setFill(SceneBrushes.verticalGradient(
                    0.0,
                    CANVAS_HEIGHT,
                    new Stop(0.0, Color.web("#191033")),
                    new Stop(1.0, Color.web("#070411"))
            ));
            context.fillRect(0.0, 0.0, CANVAS_WIDTH, CANVAS_HEIGHT);
        });
        SceneLayer aura = SceneLayer.of("aura", (context, frame) -> SceneShapes.drawGlow(
                context,
                80.0,
                48.0,
                52.0,
                ScenePalette.VIOLET,
                0.55
        ));
        SceneLayer emblem = SceneLayer.of("emblem", (context, frame) -> {
            SceneShapes.drawRing(context, 80.0, 48.0, 30.0, ScenePalette.goldColor(0.8), 2.0);
            SceneShapes.drawCrescent(context, 60.0, 30.0, 10.0, 25.0, ScenePalette.SOFT_GOLD);
            SceneShapes.drawStar(context, 80.0, 48.0, 5, 22.0, 9.0, -90.0, ScenePalette.GOLD);
            SceneShapes.drawFourPointStar(context, 132.0, 24.0, 6.0, ScenePalette.TEAL);
        });
        SceneLayer veil = SceneLayer
            .of("veil", (context, frame) -> {
                context.setFill(ScenePalette.TEAL);
                context.fillRect(0.0, 0.0, CANVAS_WIDTH, CANVAS_HEIGHT);
            })
            .withOpacity(0.2)
            .withVisible(showVeil);
        SceneEngine engine = new SceneEngine(SceneLayerStack.of(background, aura, emblem, veil));
        engine.render(graphics, SceneFrame.of(CANVAS_WIDTH, CANVAS_HEIGHT));
        return canvas.snapshot(null, null);
    }

    private static void assertFramesEqual(WritableImage first, WritableImage second, String description) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) {
            throw new IllegalStateException(description + ": размеры кадров не совпадают");
        }
        PixelReader firstPixels = first.getPixelReader();
        PixelReader secondPixels = second.getPixelReader();
        int width = (int) first.getWidth();
        int height = (int) first.getHeight();
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                if (firstPixels.getArgb(columnIndex, rowIndex) != secondPixels.getArgb(columnIndex, rowIndex)) {
                    throw new IllegalStateException(
                            description + ": пиксель (" + columnIndex + ", " + rowIndex + ") отличается"
                    );
                }
            }
        }
    }
}
