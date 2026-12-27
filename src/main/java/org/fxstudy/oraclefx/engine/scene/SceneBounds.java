package org.fxstudy.oraclefx.engine.scene;

/**
 * Прямоугольная область сцены, заданная левым верхним углом и размерами.
 */
public record SceneBounds(double left, double top, double width, double height) {
    public SceneBounds {
        if (!Double.isFinite(left) || !Double.isFinite(top)) {
            throw new IllegalArgumentException("Координаты области должны быть конечными числами");
        }
        if (!Double.isFinite(width) || !Double.isFinite(height) || width < 0.0 || height < 0.0) {
            throw new IllegalArgumentException("Размеры области должны быть неотрицательными конечными числами");
        }
    }

    public static SceneBounds fromCenter(double centerX, double centerY, double width, double height) {
        return new SceneBounds(centerX - width * 0.5, centerY - height * 0.5, width, height);
    }

    public double right() {
        return left + width;
    }

    public double bottom() {
        return top + height;
    }

    public double centerX() {
        return left + width * 0.5;
    }

    public double centerY() {
        return top + height * 0.5;
    }

    public boolean contains(double pointX, double pointY) {
        return pointX >= left && pointX <= right() && pointY >= top && pointY <= bottom();
    }

    public SceneBounds inset(double horizontalInset, double verticalInset) {
        return new SceneBounds(
                left + horizontalInset,
                top + verticalInset,
                width - horizontalInset * 2.0,
                height - verticalInset * 2.0
        );
    }

    public SceneBounds translated(double offsetX, double offsetY) {
        return new SceneBounds(left + offsetX, top + offsetY, width, height);
    }
}
