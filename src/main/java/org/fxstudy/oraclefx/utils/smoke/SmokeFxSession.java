package org.fxstudy.oraclefx.utils.smoke;

import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;

/**
 * Поднятая общим FX-bootstrap'ом smoke-прогона сцена, её окно и контроллер.
 */
public record SmokeFxSession(Stage stage, Scene scene, TarotController controller) {}
