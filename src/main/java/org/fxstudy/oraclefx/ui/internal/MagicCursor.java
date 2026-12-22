package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Процедурно рисует статичный магический курсор средствами JavaFX Canvas
 * и превращает его в {@link ImageCursor}. При любой ошибке возвращает
 * стандартный {@link Cursor#HAND}.
 */
public final class MagicCursor {
    public static final double IMAGE_SIZE_PIXELS = 36.0;
    public static final double HOTSPOT_X_PIXELS = 4.0;
    public static final double HOTSPOT_Y_PIXELS = 4.0;
    private static final Color POINTER_TIP_COLOR = Color.web("#fff3c4");
    private static final Color POINTER_MIDDLE_COLOR = Color.web("#f6dfa0");
    private static final Color POINTER_TAIL_COLOR = Color.web("#9b7bff");
    private static final Color SPELL_CYAN_COLOR = Color.web("#59e0d2");
    private static final Color OUTLINE_COLOR = Color.web("#fff8e1");

    private MagicCursor() {
    }

    /**
     * Создаёт курсор на FX-потоке; при недоступности изображения или
     * платформенной ошибке безопасно откатывается на руку.
     */
    public static Cursor createCursor() {
        try {
            Image cursorImage = renderCursorImage();
            if (cursorImage == null || cursorImage.isError() || cursorImage.getWidth() <= 0.0) {
                return Cursor.HAND;
            }
            return new ImageCursor(cursorImage, HOTSPOT_X_PIXELS, HOTSPOT_Y_PIXELS);
        } catch (RuntimeException | LinkageError failure) {
            return Cursor.HAND;
        }
    }

    private static Image renderCursorImage() {
        Canvas canvas = new Canvas(IMAGE_SIZE_PIXELS, IMAGE_SIZE_PIXELS);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        drawAura(graphics);
        drawPointer(graphics);
        drawSparkle(graphics, 28.0, 9.0, 6.0, POINTER_TIP_COLOR);
        drawSparkle(graphics, 9.0, 31.0, 3.5, SPELL_CYAN_COLOR);
        drawSparkle(graphics, 31.0, 23.0, 2.5, SPELL_CYAN_COLOR);
        WritableImage cursorImage = canvas.snapshot(null, null);
        return cursorImage;
    }

    private static void drawAura(GraphicsContext graphics) {
        double centerX = 10.0;
        double centerY = 10.0;
        double radius = 22.0;
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(
                                0.0,
                                Color.color(
                                        SPELL_CYAN_COLOR.getRed(),
                                        SPELL_CYAN_COLOR.getGreen(),
                                        SPELL_CYAN_COLOR.getBlue(),
                                        0.55
                                )
                        ),
                        new Stop(
                                0.45,
                                Color.color(
                                        POINTER_TAIL_COLOR.getRed(),
                                        POINTER_TAIL_COLOR.getGreen(),
                                        POINTER_TAIL_COLOR.getBlue(),
                                        0.32
                                )
                        ),
                        new Stop(
                                1.0,
                                Color.color(
                                        POINTER_TAIL_COLOR.getRed(),
                                        POINTER_TAIL_COLOR.getGreen(),
                                        POINTER_TAIL_COLOR.getBlue(),
                                        0.0
                                )
                        )
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);
    }

    private static void drawPointer(GraphicsContext graphics) {
        double[] pointX = {4.0, 4.0, 10.8, 15.9, 20.4, 15.1, 24.2};
        double[] pointY = {4.0, 27.0, 20.8, 32.4, 30.6, 19.0, 19.0};
        graphics.setFill(
                new LinearGradient(
                        4.0,
                        4.0,
                        24.2,
                        32.4,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, POINTER_TIP_COLOR),
                        new Stop(0.42, POINTER_MIDDLE_COLOR),
                        new Stop(1.0, POINTER_TAIL_COLOR)
                )
        );
        graphics.fillPolygon(pointX, pointY, pointX.length);
        graphics.setStroke(OUTLINE_COLOR);
        graphics.setLineWidth(1.4);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        graphics.strokePolygon(pointX, pointY, pointX.length);
        graphics.setStroke(Color.color(1.0, 1.0, 1.0, 0.55));
        graphics.setLineWidth(1.0);
        graphics.strokeLine(8.0, 8.0, 17.5, 20.0);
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
