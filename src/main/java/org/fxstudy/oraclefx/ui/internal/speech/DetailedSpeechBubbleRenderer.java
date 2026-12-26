package org.fxstudy.oraclefx.ui.internal.speech;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.ui.internal.AppPalette;
import org.fxstudy.oraclefx.ui.internal.oracle.OraclePrimitives;

/**
 * Canvas-отрисовка детального речевого облака Оракула в палитре детального
 * Оракула: наложенные скруглённые облачные формы, золотой орнамент и кант,
 * мягкое свечение и тень, выразительный изогнутый хвост к Оракулу и
 * декоративные звёздные искры. Рисуется под текстом и не перехватывает клики.
 */
public final class DetailedSpeechBubbleRenderer {
    private static final double BODY_LEFT = 5.0;
    private static final double BODY_TOP = 6.0;
    private static final double BODY_CORNER = 26.0;
    private static final double TAIL_BASE_INSET = 6.0;
    private static final double MIN_RENDER_SIZE = 4.0;
    private static final double[][] SPARK_ANCHORS = {
            {0.04, 0.16, 2.4, 0.3, 1.0},
            {0.14, 0.07, 1.8, 1.2, 0.0},
            {0.31, 0.09, 1.5, 2.4, 0.0},
            {0.50, 0.06, 2.8, 0.8, 1.0},
            {0.69, 0.09, 1.6, 1.9, 0.0},
            {0.86, 0.07, 1.9, 2.9, 0.0},
            {0.96, 0.16, 2.4, 0.5, 1.0},
            {0.12, 0.94, 2.0, 1.4, 0.0},
            {0.35, 0.96, 1.6, 2.2, 0.0},
            {0.52, 0.94, 2.4, 0.9, 1.0},
            {0.72, 0.96, 1.7, 2.7, 0.0},
            {0.90, 0.94, 2.0, 1.6, 0.0},
    };

    private DetailedSpeechBubbleRenderer() {
    }

    /**
     * Декоративная искра облака: координаты и радиус в пикселях Canvas,
     * фаза мерцания и признак четырёхлучевой звезды.
     */
    public record Spark(double x, double y, double radius, double phase, boolean cross) {}

    /**
     * Возвращает золотой цвет палитры с ограниченной прозрачностью.
     */
    public static Color gold(double alpha) {
        return AppPalette.withAlpha(AppPalette.GOLD, alpha);
    }

    /**
     * Количество декоративных искр при включённых/выключенных частицах.
     */
    public static int sparkCount(boolean particlesEnabled) {
        return particlesEnabled ? SPARK_ANCHORS.length : 0;
    }

    /**
     * Детерминированный список искр для заданных размеров облака.
     * При выключенных частицах искр нет; фон и орнамент остаются.
     */
    public static List<Spark> sparks(double width, double bodyHeight, boolean particlesEnabled) {
        if (!particlesEnabled || width <= MIN_RENDER_SIZE || bodyHeight <= MIN_RENDER_SIZE) {
            return List.of();
        }
        List<Spark> result = new ArrayList<>(SPARK_ANCHORS.length);
        for (double[] anchor : SPARK_ANCHORS) {
            double radius = anchor[2];
            double margin = radius + 1.0;
            double x = clamp(anchor[0] * width, margin, Math.max(margin, width - margin));
            double y = clamp(anchor[1] * bodyHeight, margin, Math.max(margin, bodyHeight - margin));
            result.add(new Spark(x, y, radius, anchor[3], anchor[4] > 0.5));
        }
        return List.copyOf(result);
    }

    /**
     * Рисует детальное облако на Canvas под текстом реплики.
     *
     * @param width ширина Canvas (равна ширине облака)
     * @param height полная высота Canvas с хвостом
     * @param bodyHeight высота тела облака без хвоста
     * @param tailX левая граница основания хвоста
     * @param tailWidth ширина основания хвоста
     * @param tailApexInset смещение вершины хвоста от его левой границы
     * @param particlesEnabled показывать ли звёздные искры
     * @param elapsedSeconds фаза мерцания (0 при выключенной анимации)
     */
    public static void draw(
            GraphicsContext graphics,
            double width,
            double height,
            double bodyHeight,
            double tailX,
            double tailWidth,
            double tailApexInset,
            boolean particlesEnabled,
            double elapsedSeconds
    ) {
        if (width <= MIN_RENDER_SIZE || height <= MIN_RENDER_SIZE || bodyHeight <= MIN_RENDER_SIZE) {
            return;
        }
        graphics.save();
        drawGlow(graphics, width, height, bodyHeight);
        drawTail(graphics, height, bodyHeight, tailX, tailWidth, tailApexInset);
        drawBody(graphics, width, bodyHeight);
        drawOrnaments(graphics, width, bodyHeight);
        drawSparks(graphics, width, bodyHeight, particlesEnabled, elapsedSeconds);
        graphics.restore();
    }

    private static void drawGlow(GraphicsContext graphics, double width, double height, double bodyHeight) {
        graphics.setFill(
                new RadialGradient(
                        0.0,
                        0.0,
                        0.5,
                        0.45,
                        0.62,
                        true,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(155, 123, 255, 0.20)),
                        new Stop(0.55, Color.rgb(89, 224, 210, 0.10)),
                        new Stop(1, Color.rgb(89, 224, 210, 0.0))
                )
        );
        graphics.fillRect(0.0, 0.0, width, height);
        // Лёгкое тёплое свечение под нижней кромкой и хвостом.
        graphics.setFill(
                new RadialGradient(
                        0.0,
                        0.0,
                        0.5,
                        0.86,
                        0.5,
                        true,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(230, 195, 106, 0.10)),
                        new Stop(1, Color.rgb(230, 195, 106, 0.0))
                )
        );
        graphics.fillRect(0.0, 0.0, width, height);
        // Мягкая тень под облаком.
        graphics.save();
        graphics.translate(0.0, 3.0);
        graphics.setFill(Color.rgb(4, 2, 14, 0.42));
        fillCloudShape(graphics, width, bodyHeight);
        graphics.restore();
    }

    private static void drawTail(
            GraphicsContext graphics,
            double height,
            double bodyHeight,
            double tailX,
            double tailWidth,
            double tailApexInset
    ) {
        double tailHeight = Math.max(1.0, height - bodyHeight);
        double apexX = tailX + tailApexInset;
        double apexY = height - 1.5;
        double baseLeft = tailX + TAIL_BASE_INSET;
        double baseRight = tailX + tailWidth - TAIL_BASE_INSET;
        double baseY = bodyHeight - 2.0;
        double controlY = bodyHeight + tailHeight * 0.58;

        graphics.setFill(
                new LinearGradient(
                        0.0,
                        bodyHeight,
                        0.0,
                        height,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#221347")),
                        new Stop(0.65, Color.web("#140c2e")),
                        new Stop(1, Color.web("#0b071c"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(baseLeft, baseY);
        graphics.quadraticCurveTo(tailX + 1.0, controlY, apexX, apexY);
        graphics.quadraticCurveTo(tailX + tailWidth * 0.62, controlY - 2.0, baseRight, baseY);
        graphics.closePath();
        graphics.fill();

        graphics.setStroke(gold(0.84));
        graphics.setLineWidth(1.5);
        graphics.beginPath();
        graphics.moveTo(baseLeft, baseY);
        graphics.quadraticCurveTo(tailX + 1.0, controlY, apexX, apexY);
        graphics.quadraticCurveTo(tailX + tailWidth * 0.62, controlY - 2.0, baseRight, baseY);
        graphics.stroke();

        graphics.setStroke(gold(0.30));
        graphics.setLineWidth(0.9);
        graphics.beginPath();
        graphics.moveTo(baseLeft + 4.0, bodyHeight + 0.5);
        graphics.quadraticCurveTo(tailX + tailWidth * 0.34, controlY - 2.0, apexX - 0.8, apexY - 2.4);
        graphics.stroke();
        OraclePrimitives.drawFourPointStar(graphics, apexX, apexY - 1.2, 2.4, gold(0.72));
    }

    private static void drawBody(GraphicsContext graphics, double width, double bodyHeight) {
        graphics.setFill(
                new LinearGradient(
                        0.0,
                        0.0,
                        0.0,
                        bodyHeight,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(46, 30, 92, 0.95)),
                        new Stop(0.55, Color.rgb(27, 17, 62, 0.96)),
                        new Stop(1, Color.rgb(11, 7, 28, 0.97))
                )
        );
        fillCloudShape(graphics, width, bodyHeight);
        // Верхний световой блик для объёма облака.
        graphics.setFill(
                new RadialGradient(
                        0.0,
                        0.0,
                        0.28,
                        0.18,
                        0.62,
                        true,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(155, 123, 255, 0.20)),
                        new Stop(0.6, Color.rgb(89, 224, 210, 0.06)),
                        new Stop(1, Color.rgb(11, 7, 28, 0.0))
                )
        );
        graphics.fillRoundRect(
                BODY_LEFT + 2.0,
                BODY_TOP + 2.0,
                width - (BODY_LEFT + 2.0) * 2.0,
                bodyHeight - BODY_TOP - 5.0,
                BODY_CORNER - 4.0,
                BODY_CORNER - 4.0
        );
        // Золотой кант и тонкая внутренняя линия.
        graphics.setStroke(gold(0.88));
        graphics.setLineWidth(1.5);
        graphics.strokeRoundRect(
                BODY_LEFT,
                BODY_TOP,
                width - BODY_LEFT * 2.0,
                bodyHeight - BODY_TOP - 3.0,
                BODY_CORNER,
                BODY_CORNER
        );
        graphics.setStroke(gold(0.34));
        graphics.setLineWidth(0.8);
        graphics.strokeRoundRect(
                BODY_LEFT + 4.0,
                BODY_TOP + 4.0,
                width - (BODY_LEFT + 4.0) * 2.0,
                bodyHeight - BODY_TOP - 11.0,
                BODY_CORNER - 6.0,
                BODY_CORNER - 6.0
        );
    }

    private static void drawOrnaments(GraphicsContext graphics, double width, double bodyHeight) {
        OraclePrimitives.drawFourPointStar(graphics, 11.0, 10.5, 3.2, gold(0.82));
        OraclePrimitives.drawFourPointStar(graphics, width - 11.0, 10.5, 3.2, gold(0.82));
        OraclePrimitives.drawFourPointStar(graphics, width * 0.5, 8.8, 3.4, gold(0.76));
        OraclePrimitives.drawCrescent(graphics, 12.0, bodyHeight - 5.5, 3.0, gold(0.66));
        OraclePrimitives.drawCrescent(graphics, width - 12.0, bodyHeight - 5.5, 3.0, gold(0.66));
        OraclePrimitives.drawFourPointStar(graphics, width * 0.5, bodyHeight - 5.0, 2.8, gold(0.62));
        // Небольшие золотые бусины вдоль нижнего канта.
        graphics.setFill(gold(0.55));
        for (int index = 0; index < 5; index++) {
            double x = width * (0.22 + index * 0.14);
            if (Math.abs(x - width * 0.5) < 10.0) {
                continue;
            }
            double y = bodyHeight - 5.2;
            graphics.fillOval(x - 0.9, y - 0.9, 1.8, 1.8);
        }
        // Короткие завитки-орнамент в верхних углах.
        graphics.setStroke(gold(0.42));
        graphics.setLineWidth(1.0);
        graphics.beginPath();
        graphics.moveTo(10.0, 17.0);
        graphics.quadraticCurveTo(14.0, 14.0, 18.0, 16.5);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(width - 10.0, 17.0);
        graphics.quadraticCurveTo(width - 14.0, 14.0, width - 18.0, 16.5);
        graphics.stroke();
    }

    private static void drawSparks(
            GraphicsContext graphics,
            double width,
            double bodyHeight,
            boolean particlesEnabled,
            double elapsedSeconds
    ) {
        for (Spark spark : sparks(width, bodyHeight, particlesEnabled)) {
            double wave = 0.5 + 0.5 * Math.sin(elapsedSeconds * 2.4 + spark.phase());
            double alpha = 0.42 + 0.46 * wave;
            if (spark.cross()) {
                OraclePrimitives.drawFourPointStar(graphics, spark.x(), spark.y(), spark.radius(), gold(alpha));
                graphics.setFill(Color.rgb(255, 250, 230, alpha * 0.72));
                double core = spark.radius() * 0.36;
                graphics.fillOval(spark.x() - core, spark.y() - core, core * 2.0, core * 2.0);
            } else {
                graphics.setFill(gold(alpha));
                graphics.fillOval(
                        spark.x() - spark.radius(),
                        spark.y() - spark.radius(),
                        spark.radius() * 2.0,
                        spark.radius() * 2.0
                );
            }
        }
    }

    private static void fillCloudShape(GraphicsContext graphics, double width, double bodyHeight) {
        double bodyWidth = Math.max(1.0, width - BODY_LEFT * 2.0);
        double bodyHeightSafe = Math.max(1.0, bodyHeight - BODY_TOP - 3.0);
        // Основная скруглённая форма и наложенные облачные выступы.
        graphics.fillRoundRect(BODY_LEFT, BODY_TOP, bodyWidth, bodyHeightSafe, BODY_CORNER, BODY_CORNER);
        graphics.fillOval(width * 0.13, BODY_TOP - 4.0, width * 0.28, 18.0);
        graphics.fillOval(width * 0.55, BODY_TOP - 5.0, width * 0.30, 20.0);
        graphics.fillOval(width * 0.02, bodyHeight - 15.0, width * 0.22, 13.0);
        graphics.fillOval(width * 0.76, bodyHeight - 14.0, width * 0.20, 12.0);
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
