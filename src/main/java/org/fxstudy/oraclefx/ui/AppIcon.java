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
    private static final int[] SIZES = {16, 24, 32, 48, 64, 128, 256};
    /**
     * Логический размер холста иконки.
     */
    private static final double L = 256.0;
    private static final Color GOLD = Color.rgb(230, 195, 106);
    private static final Color TEAL = Color.web("#59e0d2");

    private AppIcon() {
    }

    /**
     * Возвращает набор иконок разных размеров для {@link javafx.stage.Stage#getIcons()}.
     */
    public static List<Image> create() {
        List<Image> icons = new ArrayList<>(SIZES.length);
        for (int size : SIZES) {
            icons.add(render(size));
        }
        return icons;
    }

    private static Image render(int size) {
        Canvas canvas = new Canvas(size, size);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.setFillRule(FillRule.NON_ZERO);
        gc.scale(size / L, size / L);
        // На маленьких размерах утолщаем тонкие линии, чтобы они не пропадали
        double boost = size <= 24 ? 1.7 : (size <= 48 ? 1.35 : 1.0);
        draw(gc, size <= 24, boost);
        SnapshotParameters sp = new SnapshotParameters();
        sp.setFill(Color.TRANSPARENT);
        WritableImage snap = canvas.snapshot(sp, null);
        return toByteImage(snap, size);
    }

    /**
     * Снимок Canvas имеет формат INT_ARGB_PRE, а JavaFX на Windows принимает для
     * иконки окна только байтовые форматы (BYTE_BGRA_PRE и др.) — иначе
     * WindowStage.setIcons молча ничего не устанавливает. Поэтому копируем
     * пиксели в изображение с байтовым форматом.
     */
    private static Image toByteImage(WritableImage snap, int size) {
        int[] argb = new int[size * size];
        snap.getPixelReader().getPixels(0, 0, size, size, PixelFormat.getIntArgbInstance(), argb, 0, size);
        // BYTE_BGRA_PRE: байты в памяти идут в порядке B, G, R, A (с предумножением)
        ByteBuffer bytes = ByteBuffer.allocate(size * size * 4);
        for (int c : argb) {
            int a = c >>> 24;
            int r = (c >> 16) & 0xFF;
            int g = (c >> 8) & 0xFF;
            int b = c & 0xFF;
            bytes.put((byte) ((b * a + 127) / 255));
            bytes.put((byte) ((g * a + 127) / 255));
            bytes.put((byte) ((r * a + 127) / 255));
            bytes.put((byte) a);
        }
        bytes.flip();
        PixelBuffer<ByteBuffer> buffer = new PixelBuffer<>(size, size, bytes, PixelFormat.getByteBgraPreInstance());
        return new WritableImage(buffer);
    }

    private static void draw(GraphicsContext gc, boolean tiny, double boost) {
        // Фон: скруглённый квадрат с градиентом индиго
        roundRectPath(gc, 4, 4, 248, 248, 56);
        gc.setFill(
                new LinearGradient(
                        0,
                        0,
                        0,
                        L,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#311f70")),
                        new Stop(0.5, Color.web("#1a0f40")),
                        new Stop(1, Color.web("#0a061a"))
                )
        );
        gc.fill();

        gc.save();
        roundRectPath(gc, 4, 4, 248, 248, 56);
        gc.clip();
        // Свечение позади шара
        glow(gc, 128, 128, 124, "#59e0d2", 0.24);
        glow(gc, 128, 126, 96, "#8b6bff", 0.12);
        // Полумесяц и звёзды-искры
        crescent(gc, 72, 66, tiny ? 23 : 19, gold(0.94));
        sparkle(gc, 196, 60, tiny ? 13 : 11, gold(0.92));
        sparkle(gc, 212, 186, tiny ? 10 : 8, gold(0.78));
        sparkle(gc, 46, 186, tiny ? 10 : 8, gold(0.78));
        if (!tiny) {
            sparkle(gc, 126, 38, 5.5, gold(0.70));
            sparkle(gc, 208, 112, 4.5, alpha(TEAL, 0.85));
            dot(gc, 36, 116, 2.4, gold(0.70));
            dot(gc, 222, 148, 2.2, alpha(TEAL, 0.85));
            dot(gc, 52, 152, 1.8, alpha(TEAL, 0.65));
            dot(gc, 98, 36, 1.8, gold(0.65));
        }
        // Подставка: шейка и основание
        gc.setFill(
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
        gc.fillRoundRect(110, 188, 36, 24, 10, 10);
        gc.fillRoundRect(64, 204, 128, 20, 10, 10);
        if (!tiny) {
            gc.setStroke(Color.rgb(255, 244, 200, 0.72));
            gc.setLineWidth(2.2);
            gc.strokeLine(84, 209, 172, 209);
        }
        // Свечение и хрустальный шар
        glow(gc, 128, 132, 114, "#59e0d2", 0.46);
        double r = 64;
        gc.setFill(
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
        gc.fillOval(128 - r, 132 - r, r * 2, r * 2);
        // Блики на стекле
        gc.save();
        gc.translate(100, 100);
        gc.rotate(-32);
        gc.setFill(rgba(255, 255, 255, tiny ? 0.62 : 0.50));
        gc.fillOval(-25, -8.5, 50, 17);
        gc.restore();
        gc.setFill(rgba(255, 255, 255, 0.62));
        gc.fillOval(84, 82, 9, 9);
        // Золотая звезда внутри шара
        double sr = 34;
        double[] xs = starX(128, 132, 8, sr, sr * 0.34, 0);
        double[] ys = starY(128, 132, 8, sr, sr * 0.34, 0);
        gc.setFill(
                new RadialGradient(
                        0,
                        0,
                        128 - 8,
                        132 - 10,
                        sr * 1.3,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fff7d6")),
                        new Stop(0.55, Color.web("#f0cf7a")),
                        new Stop(1, Color.web("#b8893c"))
                )
        );
        gc.fillPolygon(xs, ys, xs.length);
        gc.setStroke(rgba(110, 72, 20, 0.55));
        gc.setLineWidth(1.6);
        gc.strokePolygon(xs, ys, xs.length);
        // Центр звезды — бирюзовая точка с ободком
        dot(gc, 128, 132, 6.2, rgba(120, 84, 28, 0.75));
        dot(gc, 128, 132, 4.6, TEAL);
        if (!tiny) {
            dot(gc, 126.8, 130.8, 1.6, rgba(255, 255, 255, 0.92));
        }
        // Золотой обод шара
        gc.setStroke(GOLD);
        gc.setLineWidth(5.2 * Math.min(boost, 1.35));
        gc.strokeOval(128 - r, 132 - r, r * 2, r * 2);
        // Золотая «люлька», охватывающая шар снизу
        gc.setStroke(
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
        gc.setLineWidth(7.0 * Math.min(boost, 1.2));
        gc.strokeArc(128.0 - 70.0, 132.0 - 70.0, 140, 140, 198, 144, ArcType.OPEN);

        gc.restore();
        // Двойная золотая рамка
        roundRectPath(gc, 10, 10, 236, 236, 48);
        gc.setStroke(gold(0.92));
        gc.setLineWidth(4.2 * boost);
        gc.stroke();
        roundRectPath(gc, 19, 19, 218, 218, 41);
        gc.setStroke(gold(0.34));
        gc.setLineWidth(1.5 * boost);
        gc.stroke();
    }

    // ---------------------------------------------------------------- примитивы
    private static void roundRectPath(GraphicsContext gc, double x, double y, double w, double h, double arc) {
        gc.beginPath();
        gc.moveTo(x + arc, y);
        gc.lineTo(x + w - arc, y);
        gc.quadraticCurveTo(x + w, y, x + w, y + arc);
        gc.lineTo(x + w, y + h - arc);
        gc.quadraticCurveTo(x + w, y + h, x + w - arc, y + h);
        gc.lineTo(x + arc, y + h);
        gc.quadraticCurveTo(x, y + h, x, y + h - arc);
        gc.lineTo(x, y + arc);
        gc.quadraticCurveTo(x, y, x + arc, y);
        gc.closePath();
    }

    private static void glow(GraphicsContext gc, double cx, double cy, double r, String hex, double a) {
        Color c = Color.web(hex);
        gc.setFill(
                new RadialGradient(
                        0,
                        0,
                        cx,
                        cy,
                        r,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, alpha(c, a)),
                        new Stop(0.5, alpha(c, a * 0.35)),
                        new Stop(1, alpha(c, 0.0))
                )
        );
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    /**
     * Полумесяц: внешний круг минус смещённый внутренний (Even-Odd).
     */
    private static void crescent(GraphicsContext gc, double cx, double cy, double r, Color color) {
        double ir = r * 0.66;
        double ix = cx + r * 0.30;
        double iy = cy - r * 0.10;
        gc.setFillRule(FillRule.EVEN_ODD);
        gc.beginPath();
        gc.arc(cx - r, cy - r, r * 2, r * 2, 0, 360);
        gc.closePath();
        gc.arc(ix - ir, iy - ir, ir * 2, ir * 2, 0, 360);
        gc.closePath();
        gc.setFill(color);
        gc.fill();
        gc.setFillRule(FillRule.NON_ZERO);
    }

    /**
     * Четырёхконечная искра с вогнутыми лучами.
     */
    private static void sparkle(GraphicsContext gc, double cx, double cy, double r, Color color) {
        double in = r * 0.24;
        gc.setFill(color);
        gc.beginPath();
        gc.moveTo(cx, cy - r);
        gc.quadraticCurveTo(cx + in * 0.55, cy - in * 0.55, cx + r, cy);
        gc.quadraticCurveTo(cx + in * 0.55, cy + in * 0.55, cx, cy + r);
        gc.quadraticCurveTo(cx - in * 0.55, cy + in * 0.55, cx - r, cy);
        gc.quadraticCurveTo(cx - in * 0.55, cy - in * 0.55, cx, cy - r);
        gc.closePath();
        gc.fill();
    }

    private static double[] starX(double cx, double cy, int points, double rOuter, double rInner, double rotDeg) {
        return starCoords(cx, points, rOuter, rInner, rotDeg, true);
    }

    private static double[] starY(double cx, double cy, int points, double rOuter, double rInner, double rotDeg) {
        return starCoords(cy, points, rOuter, rInner, rotDeg, false);
    }

    private static double[] starCoords(
            double center,
            int points,
            double rOuter,
            double rInner,
            double rotDeg,
            boolean xAxis
    ) {
        int n = points * 2;
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            double rr = (i % 2 == 0) ? rOuter : rInner;
            double a = Math.toRadians(rotDeg - 90 + i * 180.0 / points);
            out[i] = center + (xAxis ? Math.cos(a) : Math.sin(a)) * rr;
        }
        return out;
    }

    private static void dot(GraphicsContext gc, double cx, double cy, double r, Color color) {
        gc.setFill(color);
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    private static Color gold(double a) {
        return Color.color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), a);
    }

    private static Color alpha(Color c, double a) {
        return Color.color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    private static Color rgba(int r, int g, int b, double a) {
        return Color.rgb(r, g, b, a);
    }
}
