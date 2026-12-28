package org.fxstudy.oraclefx.engine.scene;

import java.util.Objects;

/**
 * Неизменяемая точка на Canvas в пиксельных или локальных координатах сцены.
 */
public record ScenePoint(double pointX, double pointY) {
    public ScenePoint translated(double offsetX, double offsetY) {
        return new ScenePoint(pointX + offsetX, pointY + offsetY);
    }

    public double distanceTo(ScenePoint other) {
        Objects.requireNonNull(other, "other");
        return distanceTo(other.pointX, other.pointY);
    }

    public double distanceTo(double targetX, double targetY) {
        return Math.hypot(targetX - pointX, targetY - pointY);
    }
}
