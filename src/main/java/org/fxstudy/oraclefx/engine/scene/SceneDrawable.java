package org.fxstudy.oraclefx.engine.scene;

import javafx.scene.canvas.GraphicsContext;

/**
 * Именованный шаг процедурной отрисовки слоя на Canvas.
 */
@FunctionalInterface
public interface SceneDrawable {
    void draw(GraphicsContext graphics, SceneFrame frame);
}
