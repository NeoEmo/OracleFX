package org.fxstudy.oraclefx.ui;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelBuffer;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Иконка приложения OracleFX, нарисованная кодом на Canvas в палитре колоды:
 * хрустальный шар с золотой звездой на подставке, полумесяц, искры и двойная
 * золотая рамка на индиго-фоне. Внешние файлы не нужны.
 */
public final class AppIcon {
    private static final int[] ICON_SIZES = {16, 24, 32, 48, 64, 128, 256};
    /**
     * Логический размер холста иконки.
     */
    private static final double LOGICAL_SIZE = 256.0;
    private static final Color GOLD = Color.rgb(230, 195, 106);
    private static final Color TEAL = Color.web("#59e0d2");

    private AppIcon() {
    }

    /**
     * Возвращает набор иконок разных размеров для {@link javafx.stage.Stage#getIcons()}.
     */
    public static List<Image> createIcons() {
        List<Image> icons = new ArrayList<>(ICON_SIZES.length);
        for (int iconSize : ICON_SIZES) {
            icons.add(renderIcon(iconSize));
        }
        return icons;
    }

    private static Image renderIcon(int iconSize) {
        Canvas canvas = new Canvas(iconSize, iconSize);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.scale(iconSize / LOGICAL_SIZE, iconSize / LOGICAL_SIZE);
        // На маленьких размерах утолщаем тонкие линии, чтобы они не пропадали
        double lineBoost = iconSize <= 24 ? 1.7 : (iconSize <= 48 ? 1.35 : 1.0);
        drawIcon(graphics, iconSize <= 24, lineBoost);
        SnapshotParameters snapshotParameters = new SnapshotParameters();
        snapshotParameters.setFill(Color.TRANSPARENT);
        WritableImage snapshot = canvas.snapshot(snapshotParameters, null);
        return convertToByteImage(snapshot, iconSize);
    }

    /**
     * Снимок Canvas имеет формат INT_ARGB_PRE, а JavaFX на Windows принимает для
     * иконки окна только байтовые форматы (BYTE_BGRA_PRE и др.) — иначе
     * WindowStage.setIcons молча ничего не устанавливает. Поэтому копируем
     * пиксели в изображение с байтовым форматом.
     */
    private static Image convertToByteImage(WritableImage snapshot, int iconSize) {
        int[] pixelValues = new int[iconSize * iconSize];
        snapshot
            .getPixelReader()
            .getPixels(0, 0, iconSize, iconSize, PixelFormat.getIntArgbInstance(), pixelValues, 0, iconSize);
        // BYTE_BGRA_PRE: байты в памяти идут в порядке B, G, R, A (с предумножением)
        ByteBuffer pixelBytes = ByteBuffer.allocate(iconSize * iconSize * 4);
        for (int pixel : pixelValues) {
            int alphaChannel = pixel >>> 24;
            int redChannel = (pixel >> 16) & 0xFF;
            int greenChannel = (pixel >> 8) & 0xFF;
            int blueChannel = pixel & 0xFF;
            pixelBytes.put((byte) ((blueChannel * alphaChannel + 127) / 255));
            pixelBytes.put((byte) ((greenChannel * alphaChannel + 127) / 255));
            pixelBytes.put((byte) ((redChannel * alphaChannel + 127) / 255));
            pixelBytes.put((byte) alphaChannel);
        }
        pixelBytes.flip();
        PixelBuffer<ByteBuffer> pixelBuffer =
                new PixelBuffer<>(iconSize, iconSize, pixelBytes, PixelFormat.getByteBgraPreInstance());
        return new WritableImage(pixelBuffer);
    }

    private static void drawIcon(GraphicsContext graphics, boolean isCompact, double lineBoost) {
        // Фон: скруглённый квадрат с градиентом индиго
        roundRectPath(graphics, 4, 4, 248, 248, 56);
        graphics.setFill(
                new LinearGradient(
                        0,
                        0,
                        0,
                        LOGICAL_SIZE,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#311f70")),
                        new Stop(0.5, Color.web("#1a0f40")),
                        new Stop(1, Color.web("#0a061a"))
                )
        );
        graphics.fill();

        graphics.save();
        roundRectPath(graphics, 4, 4, 248, 248, 56);
        graphics.clip();
        // Свечение позади шара
        drawGlow(graphics, 128, 128, 124, "#59e0d2", 0.24);
        drawGlow(graphics, 128, 126, 96, "#8b6bff", 0.12);
        // Полумесяц и звёзды-искры
        drawCrescent(graphics, 72, 66, isCompact ? 23 : 19, goldColor(0.94));
        drawSparkle(graphics, 196, 60, isCompact ? 13 : 11, goldColor(0.92));
        drawSparkle(graphics, 212, 186, isCompact ? 10 : 8, goldColor(0.78));
        drawSparkle(graphics, 46, 186, isCompact ? 10 : 8, goldColor(0.78));
        if (!isCompact) {
            drawSparkle(graphics, 126, 38, 5.5, goldColor(0.70));
            drawSparkle(graphics, 208, 112, 4.5, withAlpha(TEAL, 0.85));
            drawDot(graphics, 36, 116, 2.4, goldColor(0.70));
            drawDot(graphics, 222, 148, 2.2, withAlpha(TEAL, 0.85));
            drawDot(graphics, 52, 152, 1.8, withAlpha(TEAL, 0.65));
            drawDot(graphics, 98, 36, 1.8, goldColor(0.65));
        }
        // Подставка: шейка и основание
        graphics.setFill(
                new LinearGradient(
                        0,
                        188,
                        0,
                        226,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#b8893c")),
                        new Stop(0.45, Color.web("#ffe6a6")),
                        new Stop(1, Color.web("#8c6428"))
                )
        );
        graphics.fillRoundRect(110, 188, 36, 24, 10, 10);
        graphics.fillRoundRect(64, 204, 128, 20, 10, 10);
        if (!isCompact) {
            graphics.setStroke(Color.rgb(255, 244, 200, 0.72));
            graphics.setLineWidth(2.2);
            graphics.strokeLine(84, 209, 172, 209);
        }
        // Свечение и хрустальный шар
        drawGlow(graphics, 128, 132, 114, "#59e0d2", 0.46);
        double ballRadius = 64;
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        128 - 22,
                        132 - 26,
                        106,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#f2fffd")),
                        new Stop(0.22, Color.web("#b7f5ee")),
                        new Stop(0.50, Color.web("#59e0d2")),
                        new Stop(0.78, Color.web("#2389a8")),
                        new Stop(1, Color.web("#123a72"))
                )
        );
        graphics.fillOval(128 - ballRadius, 132 - ballRadius, ballRadius * 2, ballRadius * 2);
        // Блики на стекле
        graphics.save();
        graphics.translate(100, 100);
        graphics.rotate(-32);
        graphics.setFill(rgbaColor(255, 255, 255, isCompact ? 0.62 : 0.50));
        graphics.fillOval(-25, -8.5, 50, 17);
        graphics.restore();
        graphics.setFill(rgbaColor(255, 255, 255, 0.62));
        graphics.fillOval(84, 82, 9, 9);
        // Золотая звезда внутри шара
        double starRadius = 34;
        double[] starXCoordinates = starCoordinates(128, 8, starRadius, starRadius * 0.34, true);
        double[] starYCoordinates = starCoordinates(132, 8, starRadius, starRadius * 0.34, false);
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        128 - 8,
                        132 - 10,
                        starRadius * 1.3,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fff7d6")),
                        new Stop(0.55, Color.web("#f0cf7a")),
                        new Stop(1, Color.web("#b8893c"))
                )
        );
        graphics.fillPolygon(starXCoordinates, starYCoordinates, starXCoordinates.length);
        graphics.setStroke(rgbaColor(110, 72, 20, 0.55));
        graphics.setLineWidth(1.6);
        graphics.strokePolygon(starXCoordinates, starYCoordinates, starXCoordinates.length);
        // Центр звезды — бирюзовая точка с ободком
        drawDot(graphics, 128, 132, 6.2, rgbaColor(120, 84, 28, 0.75));
        drawDot(graphics, 128, 132, 4.6, TEAL);
        if (!isCompact) {
            drawDot(graphics, 126.8, 130.8, 1.6, rgbaColor(255, 255, 255, 0.92));
        }
        // Золотой обод шара
        graphics.setStroke(GOLD);
        graphics.setLineWidth(5.2 * Math.min(lineBoost, 1.35));
        graphics.strokeOval(128 - ballRadius, 132 - ballRadius, ballRadius * 2, ballRadius * 2);
        // Золотая «люлька», охватывающая шар снизу
        graphics.setStroke(
                new LinearGradient(
                        62,
                        0,
                        194,
                        0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9d7333")),
                        new Stop(0.35, Color.web("#ffe6a6")),
                        new Stop(0.65, Color.web("#e6c36a")),
                        new Stop(1, Color.web("#8c6428"))
                )
        );
        graphics.setLineWidth(7.0 * Math.min(lineBoost, 1.2));
        graphics.strokeArc(128.0 - 70.0, 132.0 - 70.0, 140, 140, 198, 144, ArcType.OPEN);

        graphics.restore();
        // Двойная золотая рамка
        roundRectPath(graphics, 10, 10, 236, 236, 48);
        graphics.setStroke(goldColor(0.92));
        graphics.setLineWidth(4.2 * lineBoost);
        graphics.stroke();
        roundRectPath(graphics, 19, 19, 218, 218, 41);
        graphics.setStroke(goldColor(0.34));
        graphics.setLineWidth(1.5 * lineBoost);
        graphics.stroke();
    }

    // ---------------------------------------------------------------- примитивы
    private static void roundRectPath(
            GraphicsContext graphics,
            double left,
            double top,
            double width,
            double height,
            double cornerRadius
    ) {
        graphics.beginPath();
        graphics.moveTo(left + cornerRadius, top);
        graphics.lineTo(left + width - cornerRadius, top);
        graphics.quadraticCurveTo(left + width, top, left + width, top + cornerRadius);
        graphics.lineTo(left + width, top + height - cornerRadius);
        graphics.quadraticCurveTo(left + width, top + height, left + width - cornerRadius, top + height);
        graphics.lineTo(left + cornerRadius, top + height);
        graphics.quadraticCurveTo(left, top + height, left, top + height - cornerRadius);
        graphics.lineTo(left, top + cornerRadius);
        graphics.quadraticCurveTo(left, top, left + cornerRadius, top);
        graphics.closePath();
    }

    private static void drawGlow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            String colorHex,
            double alphaValue
    ) {
        Color color = Color.web(colorHex);
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, withAlpha(color, alphaValue)),
                        new Stop(0.5, withAlpha(color, alphaValue * 0.35)),
                        new Stop(1, withAlpha(color, 0.0))
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
    }

    /**
     * ?????????: ??????? ???? ????? ????????? ?????????? (Even-Odd).
     */
    private static void drawCrescent(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        double innerRadius = radius * 0.66;
        double innerCenterX = centerX + radius * 0.30;
        double innerCenterY = centerY - radius * 0.10;
        graphics.setFillRule(FillRule.EVEN_ODD);
        graphics.beginPath();
        graphics.arc(centerX - radius, centerY - radius, radius * 2, radius * 2, 0, 360);
        graphics.closePath();
        graphics.arc(innerCenterX - innerRadius, innerCenterY - innerRadius, innerRadius * 2, innerRadius * 2, 0, 360);
        graphics.closePath();
        graphics.setFill(color);
        graphics.fill();
        graphics.setFillRule(FillRule.NON_ZERO);
    }

    /**
     * ??????????????? ????? ? ????????? ??????.
     */
    private static void drawSparkle(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        double innerRadius = radius * 0.24;
        graphics.setFill(color);
        graphics.beginPath();
        graphics.moveTo(centerX, centerY - radius);
        graphics.quadraticCurveTo(centerX + innerRadius * 0.55, centerY - innerRadius * 0.55, centerX + radius, centerY);
        graphics.quadraticCurveTo(centerX + innerRadius * 0.55, centerY + innerRadius * 0.55, centerX, centerY
                + radius);
        graphics.quadraticCurveTo(centerX - innerRadius * 0.55, centerY + innerRadius * 0.55, centerX - radius, centerY);
        graphics.quadraticCurveTo(centerX - innerRadius * 0.55, centerY - innerRadius * 0.55, centerX, centerY - radius);
        graphics.closePath();
        graphics.fill();
    }

    private static double[] starCoordinates(
            double centerCoordinate,
            int pointCount,
            double outerRadius,
            double innerRadius,
            boolean horizontalAxis
    ) {
        int coordinateCount = pointCount * 2;
        double[] coordinates = new double[coordinateCount];
        for (int index = 0; index < coordinateCount; index++) {
            double radius = (index % 2 == 0) ? outerRadius : innerRadius;
            double angle = Math.toRadians(-90 + index * 180.0 / pointCount);
            coordinates[index] = centerCoordinate + (horizontalAxis ? Math.cos(angle) : Math.sin(angle)) * radius;
        }
        return coordinates;
    }

    private static void drawDot(GraphicsContext graphics, double centerX, double centerY, double radius, Color color) {
        graphics.setFill(color);
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
    }

    private static Color goldColor(double alphaValue) {
        return Color.color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), alphaValue);
    }

    private static Color withAlpha(Color color, double alphaValue) {
        return Color.color(color.getRed(), color.getGreen(), color.getBlue(), alphaValue);
    }

    private static Color rgbaColor(int red, int green, int blue, double alphaValue) {
        return Color.rgb(red, green, blue, alphaValue);
    }
}
