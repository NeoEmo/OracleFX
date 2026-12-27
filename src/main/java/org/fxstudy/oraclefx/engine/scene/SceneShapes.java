package org.fxstudy.oraclefx.engine.scene;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.FillRule;

/**
 * Базовые линии, формы и декоративные примитивы процедурной отрисовки на
 * JavaFX Canvas. Все методы работают с переданным {@link GraphicsContext} и не
 * зависят от рендереров конкретных сцен.
 */
public final class SceneShapes {
    private static final double FULL_CIRCLE_DEGREES = 360.0;
    private static final double STAR_START_OFFSET_DEGREES = -90.0;
    private static final double STAR_VERTEX_STEP_FACTOR = 180.0;
    private static final double FOUR_POINT_STAR_CONTROL_RATIO = 0.18;
    private static final double CRESCENT_OFFSET_X_RATIO = 0.42;
    private static final double CRESCENT_OFFSET_Y_RATIO = -0.12;
    private static final double CRESCENT_INNER_RADIUS_RATIO = 0.86;
    private static final int DIAMOND_VERTEX_COUNT = 4;

    private SceneShapes() {
    }

    public static List<ScenePoint> starVertices(
            double centerX,
            double centerY,
            int pointCount,
            double outerRadius,
            double innerRadius,
            double rotationDegrees
    ) {
        if (pointCount < 1) {
            throw new IllegalArgumentException("Количество лучей звезды должно быть положительным: " + pointCount);
        }
        int vertexCount = pointCount * 2;
        List<ScenePoint> vertices = new ArrayList<>(vertexCount);
        for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
            double pointRadius = vertexIndex % 2 == 0 ? outerRadius : innerRadius;
            double angleDegrees =
                    rotationDegrees + STAR_START_OFFSET_DEGREES + vertexIndex * STAR_VERTEX_STEP_FACTOR / pointCount;
            vertices.add(SceneGeometry.pointOnCircle(centerX, centerY, pointRadius, angleDegrees));
        }
        return List.copyOf(vertices);
    }

    public static List<ScenePoint> diamondVertices(double centerX, double centerY, double halfWidth, double halfHeight) {
        return List.of(
                new ScenePoint(centerX, centerY - halfHeight),
                new ScenePoint(centerX + halfWidth, centerY),
                new ScenePoint(centerX, centerY + halfHeight),
                new ScenePoint(centerX - halfWidth, centerY)
        );
    }

    public static void drawLine(
            GraphicsContext graphics,
            double startX,
            double startY,
            double endX,
            double endY,
            double lineWidth,
            Color color
    ) {
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
        graphics.strokeLine(startX, startY, endX, endY);
    }

    public static void drawDot(GraphicsContext graphics, double centerX, double centerY, double radius, Color color) {
        graphics.setFill(color);
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);
    }

    public static void drawRing(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color,
            double lineWidth
    ) {
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
        graphics.strokeOval(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);
    }

    public static void drawDiamond(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double halfWidth,
            double halfHeight,
            Color color
    ) {
        List<ScenePoint> vertices = diamondVertices(centerX, centerY, halfWidth, halfHeight);
        double[] xCoordinates = new double[DIAMOND_VERTEX_COUNT];
        double[] yCoordinates = new double[DIAMOND_VERTEX_COUNT];
        for (int vertexIndex = 0; vertexIndex < DIAMOND_VERTEX_COUNT; vertexIndex++) {
            xCoordinates[vertexIndex] = vertices.get(vertexIndex).x();
            yCoordinates[vertexIndex] = vertices.get(vertexIndex).y();
        }
        graphics.setFill(color);
        graphics.fillPolygon(xCoordinates, yCoordinates, DIAMOND_VERTEX_COUNT);
    }

    public static void drawStar(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            int pointCount,
            double outerRadius,
            double innerRadius,
            double rotationDegrees,
            Color color
    ) {
        List<ScenePoint> vertices =
                starVertices(centerX, centerY, pointCount, outerRadius, innerRadius, rotationDegrees);
        int vertexCount = vertices.size();
        double[] xCoordinates = new double[vertexCount];
        double[] yCoordinates = new double[vertexCount];
        for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
            xCoordinates[vertexIndex] = vertices.get(vertexIndex).x();
            yCoordinates[vertexIndex] = vertices.get(vertexIndex).y();
        }
        graphics.setFill(color);
        graphics.fillPolygon(xCoordinates, yCoordinates, vertexCount);
    }

    public static void drawFourPointStar(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        double controlRadius = radius * FOUR_POINT_STAR_CONTROL_RATIO;
        graphics.setFill(color);
        graphics.beginPath();
        graphics.moveTo(centerX, centerY - radius);
        graphics.quadraticCurveTo(centerX + controlRadius, centerY - controlRadius, centerX + radius, centerY);
        graphics.quadraticCurveTo(centerX + controlRadius, centerY + controlRadius, centerX, centerY + radius);
        graphics.quadraticCurveTo(centerX - controlRadius, centerY + controlRadius, centerX - radius, centerY);
        graphics.quadraticCurveTo(centerX - controlRadius, centerY - controlRadius, centerX, centerY - radius);
        graphics.closePath();
        graphics.fill();
    }

    public static void drawCrescent(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        double innerRadius = radius * CRESCENT_INNER_RADIUS_RATIO;
        graphics.save();
        graphics.setFillRule(FillRule.EVEN_ODD);
        graphics.beginPath();
        graphics.arc(centerX, centerY, radius, radius, 0.0, FULL_CIRCLE_DEGREES);
        graphics.closePath();
        graphics.arc(
                centerX + radius * CRESCENT_OFFSET_X_RATIO,
                centerY + radius * CRESCENT_OFFSET_Y_RATIO,
                innerRadius,
                innerRadius,
                0.0,
                FULL_CIRCLE_DEGREES
        );
        graphics.closePath();
        graphics.setFill(color);
        graphics.fill();
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.restore();
    }

    public static void drawCrescent(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            double rotationDegrees,
            Color color
    ) {
        double innerRadius = radius * CRESCENT_INNER_RADIUS_RATIO;
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        graphics.setFillRule(FillRule.EVEN_ODD);
        graphics.beginPath();
        graphics.arc(0.0, 0.0, radius, radius, 0.0, FULL_CIRCLE_DEGREES);
        graphics.closePath();
        graphics.arc(
                radius * CRESCENT_OFFSET_X_RATIO,
                radius * CRESCENT_OFFSET_Y_RATIO,
                innerRadius,
                innerRadius,
                0.0,
                FULL_CIRCLE_DEGREES
        );
        graphics.closePath();
        graphics.setFill(color);
        graphics.fill();
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.restore();
    }

    public static void drawGlow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color,
            double alpha
    ) {
        graphics.setFill(SceneBrushes.glow(centerX, centerY, radius, color, alpha));
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);
    }

    public static void traceRoundRectPath(
            GraphicsContext graphics,
            double left,
            double top,
            double width,
            double height,
            double cornerRadius
    ) {
        graphics.moveTo(left + cornerRadius, top);
        graphics.lineTo(left + width - cornerRadius, top);
        graphics.quadraticCurveTo(left + width, top, left + width, top + cornerRadius);
        graphics.lineTo(left + width, top + height - cornerRadius);
        graphics.quadraticCurveTo(left + width, top + height, left + width - cornerRadius, top + height);
        graphics.lineTo(left + cornerRadius, top + height);
        graphics.quadraticCurveTo(left, top + height, left, top + height - cornerRadius);
        graphics.lineTo(left, top + cornerRadius);
        graphics.quadraticCurveTo(left, top, left + cornerRadius, top);
    }

    public static void strokeRoundRect(
            GraphicsContext graphics,
            double left,
            double top,
            double width,
            double height,
            double arcWidth,
            double arcHeight,
            Color color,
            double lineWidth
    ) {
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
        graphics.strokeRoundRect(left, top, width, height, arcWidth, arcHeight);
    }

    public static void fillTriangle(
            GraphicsContext graphics,
            double firstX,
            double firstY,
            double secondX,
            double secondY,
            double thirdX,
            double thirdY
    ) {
        graphics.fillPolygon(new double[] {firstX, secondX, thirdX}, new double[] {firstY, secondY, thirdY}, 3);
    }
}
