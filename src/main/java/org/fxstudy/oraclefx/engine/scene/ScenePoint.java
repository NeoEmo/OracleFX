package org.fxstudy.oraclefx.engine.scene;

import java.util.Objects;

/**
 * Неизменяемая точка на Canvas в пиксельных или локальных координатах сцены.
 */
public record ScenePoint(double x, double y) {
    public ScenePoint translated(double offsetX, double offsetY) {
        return new ScenePoint(x + offsetX, y + offsetY);
    }

    public double distanceTo(ScenePoint other) {
        Objects.requireNonNull(other, "other");
        return distanceTo(other.x, other.y);
    }

    public double distanceTo(double targetX, double targetY) {
        return Math.hypot(targetX - x, targetY - y);
    }
}
