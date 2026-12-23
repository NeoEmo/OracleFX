package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineJoin;
import org.fxstudy.oraclefx.ui.internal.AppPalette;

/**
 * Генерирует PNG-ассеты курсоров 32×32 с прозрачным фоном без AWT:
 * спокойный default и более яркий interactive с дополнительным свечением,
 * искрами и бирюзовым акцентом.
 */
public final class CursorAssetGenerator {
    private static final int IMAGE_SIZE_PIXELS = 32;
    private static final Path DEFAULT_OUTPUT_DIRECTORY = Path.of("src/main/resources/org/fxstudy/oraclefx/cursors");
    private static final String DEFAULT_FILE_NAME = "default.png";
    private static final String INTERACTIVE_FILE_NAME = "interactive.png";
    private static final Color OUTLINE_COLOR = Color.web("#fff8e1");
    private static final Color INTERACTIVE_TAIL_COLOR = AppPalette.TEAL;
    private static final Color DEFAULT_TAIL_COLOR = AppPalette.VIOLET;
    private static final double DEFAULT_AURA_CYAN_ALPHA = 0.42;
    private static final double DEFAULT_AURA_VIOLET_ALPHA = 0.24;
    private static final double INTERACTIVE_AURA_CYAN_ALPHA = 0.82;
    private static final double INTERACTIVE_AURA_VIOLET_ALPHA = 0.50;
    private static final double DEFAULT_OUTLINE_WIDTH = 1.3;
    private static final double INTERACTIVE_OUTLINE_WIDTH = 1.7;
    private static final double DEFAULT_INNER_LINE_WIDTH = 0.9;
    private static final double INTERACTIVE_INNER_LINE_WIDTH = 1.1;
    private static final double INNER_OUTLINE_ALPHA = 0.55;

    private CursorAssetGenerator() {
    }

    public static void main(String[] arguments) throws Exception {
        Path outputDirectory = Path.of(arguments.length > 0 ? arguments[0] : DEFAULT_OUTPUT_DIRECTORY.toString());
        AtomicReference<Exception> failure = new AtomicReference<>();
        CountDownLatch completionLatch = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                render(outputDirectory);
            } catch (Exception exception) {
                failure.set(exception);
            } finally {
                completionLatch.countDown();
            }
        });
        completionLatch.await();
        Platform.exit();
        if (failure.get() != null) {
            throw failure.get();
        }
        System.exit(0);
    }

    private static void render(Path outputDirectory) throws IOException {
        Files.createDirectories(outputDirectory);
        PngWriter.write(outputDirectory.resolve(DEFAULT_FILE_NAME), renderDefaultCursor());
        PngWriter.write(outputDirectory.resolve(INTERACTIVE_FILE_NAME), renderInteractiveCursor());
    }

    private static WritableImage renderDefaultCursor() {
        Canvas canvas = new Canvas(IMAGE_SIZE_PIXELS, IMAGE_SIZE_PIXELS);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        drawAura(graphics, 10.0, 10.0, 12.0, DEFAULT_AURA_CYAN_ALPHA, DEFAULT_AURA_VIOLET_ALPHA);
        drawPointer(graphics, false);
        drawSparkle(graphics, 26.5, 8.5, 5.0, AppPalette.PALE_CREAM);
        drawSparkle(graphics, 9.0, 29.0, 3.0, AppPalette.TEAL);
        drawSparkle(graphics, 29.0, 22.0, 2.1, AppPalette.TEAL);
        return snapshot(canvas);
    }

    private static WritableImage renderInteractiveCursor() {
        Canvas canvas = new Canvas(IMAGE_SIZE_PIXELS, IMAGE_SIZE_PIXELS);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        drawAura(graphics, 11.0, 11.0, 13.0, INTERACTIVE_AURA_CYAN_ALPHA, INTERACTIVE_AURA_VIOLET_ALPHA);
        drawPointer(graphics, true);
        drawSparkle(graphics, 27.0, 7.0, 6.0, AppPalette.PALE_CREAM);
        drawSparkle(graphics, 7.0, 29.5, 4.0, AppPalette.TEAL);
        drawSparkle(graphics, 29.0, 21.5, 3.2, AppPalette.GOLD);
        drawSparkle(graphics, 17.0, 29.0, 2.2, AppPalette.TEAL);
        drawSparkle(graphics, 25.0, 14.0, 1.8, AppPalette.PALE_CREAM);
        return snapshot(canvas);
    }

    private static WritableImage snapshot(Canvas canvas) {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return canvas.snapshot(parameters, null);
    }

    private static void drawAura(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            double cyanAlpha,
            double violetAlpha
    ) {
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, AppPalette.withAlpha(AppPalette.TEAL, cyanAlpha)),
                        new Stop(0.45, AppPalette.withAlpha(AppPalette.VIOLET, violetAlpha)),
                        new Stop(1.0, AppPalette.withAlpha(AppPalette.VIOLET, 0.0))
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);
    }

    private static void drawPointer(GraphicsContext graphics, boolean isInteractive) {
        double[] pointX = {4.0, 4.0, 10.5, 15.4, 19.8, 14.8, 23.0};
        double[] pointY = {4.0, 26.0, 20.0, 31.0, 29.4, 18.4, 18.4};
        Color middleColor = isInteractive ? AppPalette.GOLD : AppPalette.TEXT_GOLD;
        Color tailColor = isInteractive ? INTERACTIVE_TAIL_COLOR : DEFAULT_TAIL_COLOR;
        graphics.setFill(
                new LinearGradient(
                        4.0,
                        4.0,
                        23.0,
                        31.0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, AppPalette.PALE_CREAM),
                        new Stop(0.42, middleColor),
                        new Stop(1.0, tailColor)
                )
        );
        graphics.fillPolygon(pointX, pointY, pointX.length);
        graphics.setStroke(OUTLINE_COLOR);
        graphics.setLineWidth(isInteractive ? INTERACTIVE_OUTLINE_WIDTH : DEFAULT_OUTLINE_WIDTH);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        graphics.strokePolygon(pointX, pointY, pointX.length);
        Color innerColor = isInteractive ? AppPalette.TEAL : Color.WHITE;
        graphics.setStroke(AppPalette.withAlpha(innerColor, INNER_OUTLINE_ALPHA));
        graphics.setLineWidth(isInteractive ? INTERACTIVE_INNER_LINE_WIDTH : DEFAULT_INNER_LINE_WIDTH);
        graphics.strokeLine(7.8, 8.0, 16.8, 19.4);
    }

    private static void drawSparkle(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        double innerRadius = radius * 0.30;
        double[] pointX = new double[8];
        double[] pointY = new double[8];
        for (int pointIndex = 0; pointIndex < 8; pointIndex++) {
            double angleRadians = pointIndex * Math.PI / 4.0 - Math.PI / 2.0;
            double pointRadius = pointIndex % 2 == 0 ? radius : innerRadius;
            pointX[pointIndex] = centerX + Math.cos(angleRadians) * pointRadius;
            pointY[pointIndex] = centerY + Math.sin(angleRadians) * pointRadius;
        }
        graphics.setFill(color);
        graphics.fillPolygon(pointX, pointY, pointX.length);
    }
}
