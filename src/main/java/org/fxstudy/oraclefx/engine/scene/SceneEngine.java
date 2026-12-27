package org.fxstudy.oraclefx.engine.scene;

import java.util.Objects;
import javafx.scene.canvas.GraphicsContext;

/**
 * Точка входа процедурной отрисовки кадра: очищает Canvas и последовательно
 * рисует слои из {@link SceneLayerStack}. Не зависит от контроллера, лаунчера
 * и настроек; вызывающая сторона передаёт готовый {@link SceneFrame}.
 */
public final class SceneEngine {
    private final SceneLayerStack layers;

    public SceneEngine() {
        this(SceneLayerStack.empty());
    }

    public SceneEngine(SceneLayerStack layers) {
        this.layers = Objects.requireNonNull(layers, "layers");
    }

    public SceneLayerStack layers() {
        return layers;
    }

    public SceneEngine withLayers(SceneLayerStack layers) {
        return new SceneEngine(layers);
    }

    public void render(GraphicsContext graphics, SceneFrame frame) {
        Objects.requireNonNull(graphics, "graphics");
        Objects.requireNonNull(frame, "frame");
        graphics.clearRect(0.0, 0.0, frame.width(), frame.height());
        layers.render(graphics, frame);
    }
}
