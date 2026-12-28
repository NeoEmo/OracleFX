package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;

/**
 * Открытый сценарием изолированный контроллер с окном и сценой для проверок UI-smoke.
 */
record ControllerSession(Stage stage, Scene scene, TarotController controller) {}
