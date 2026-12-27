package org.fxstudy.oraclefx.engine.scene;

import java.util.Objects;

/**
 * Слой сцены: имя для управления, видимость, прозрачность 0..1 и действие
 * отрисовки. Слой не знает о настройках приложения и не читает Preferences.
 */
public record SceneLayer(String name, boolean visible, double opacity, SceneDrawable drawable) {
    public SceneLayer {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Имя слоя не должно быть пустым");
        }
        if (!Double.isFinite(opacity) || opacity < 0.0 || opacity > 1.0) {
            throw new IllegalArgumentException("Прозрачность слоя должна быть в диапазоне 0..1: " + opacity);
        }
        Objects.requireNonNull(drawable, "drawable");
    }

    public static SceneLayer of(String name, SceneDrawable drawable) {
        return new SceneLayer(name, true, 1.0, drawable);
    }

    public SceneLayer withVisible(boolean visible) {
        return new SceneLayer(name, visible, opacity, drawable);
    }

    public SceneLayer withOpacity(double opacity) {
        return new SceneLayer(name, visible, opacity, drawable);
    }

    public boolean isParticipating() {
        return visible && opacity > 0.0;
    }
}
