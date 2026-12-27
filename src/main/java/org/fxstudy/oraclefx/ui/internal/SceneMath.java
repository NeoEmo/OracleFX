package org.fxstudy.oraclefx.ui.internal;

import org.fxstudy.oraclefx.engine.scene.SceneGeometry;

/**
 * Числовые помощники карточной сцены: ограничение прогресса и сглаживание
 * делегируют общим операциям {@link SceneGeometry}.
 */
final class SceneMath {
    private SceneMath() {
    }

    static double clamp01(double value) {
        return SceneGeometry.clamp01(value);
    }

    static double smoothStep(double progress) {
        return SceneGeometry.smoothStep(progress);
    }

    static double smoothStep(double edgeStart, double edgeEnd, double value) {
        return SceneGeometry.smoothStep(edgeStart, edgeEnd, value);
    }
}
