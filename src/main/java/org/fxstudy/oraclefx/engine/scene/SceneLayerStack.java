package org.fxstudy.oraclefx.engine.scene;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javafx.scene.canvas.GraphicsContext;

/**
 * Упорядоченный снизу вверх набор слоёв сцены. Композиция неизменяема: замена,
 * удаление и переключение слоёв возвращают новый стек. При отрисовке каждый
 * слой получает изолированное состояние GraphicsContext и учитывает свою
 * прозрачность.
 */
public final class SceneLayerStack {
    private final List<SceneLayer> layers;

    private SceneLayerStack(List<SceneLayer> layers) {
        this.layers = List.copyOf(layers);
    }

    public static SceneLayerStack empty() {
        return new SceneLayerStack(List.of());
    }

    public static SceneLayerStack of(SceneLayer... layers) {
        Objects.requireNonNull(layers, "layers");
        List<SceneLayer> layerList = Arrays.asList(layers);
        Set<String> names = new HashSet<>();
        for (SceneLayer layer : layerList) {
            Objects.requireNonNull(layer, "layer");
            if (!names.add(layer.name())) {
                throw new IllegalArgumentException("Слой с именем уже добавлен: " + layer.name());
            }
        }
        return new SceneLayerStack(layerList);
    }

    public List<SceneLayer> layers() {
        return layers;
    }

    public List<SceneLayer> visibleLayers() {
        return layers.stream().filter(SceneLayer::isParticipating).toList();
    }

    public SceneLayerStack withLayer(SceneLayer layer) {
        Objects.requireNonNull(layer, "layer");
        List<SceneLayer> updatedLayers = new ArrayList<>(layers);
        for (int layerIndex = 0; layerIndex < updatedLayers.size(); layerIndex++) {
            if (updatedLayers.get(layerIndex).name().equals(layer.name())) {
                updatedLayers.set(layerIndex, layer);
                return new SceneLayerStack(updatedLayers);
            }
        }
        updatedLayers.add(layer);
        return new SceneLayerStack(updatedLayers);
    }

    public SceneLayerStack withoutLayer(String name) {
        Objects.requireNonNull(name, "name");
        boolean containsLayer = layers
            .stream()
            .anyMatch(layer -> layer.name().equals(name));
        if (!containsLayer) {
            return this;
        }
        List<SceneLayer> remainingLayers = layers
            .stream()
            .filter(layer -> !layer.name().equals(name))
            .toList();
        return new SceneLayerStack(remainingLayers);
    }

    public void render(GraphicsContext graphics, SceneFrame frame) {
        Objects.requireNonNull(graphics, "graphics");
        Objects.requireNonNull(frame, "frame");
        for (SceneLayer layer : visibleLayers()) {
            graphics.save();
            try {
                if (layer.opacity() < 1.0) {
                    graphics.setGlobalAlpha(graphics.getGlobalAlpha() * layer.opacity());
                }
                layer.drawable().draw(graphics, frame);
            } finally {
                graphics.restore();
            }
        }
    }
}
