package org.fxstudy.oraclefx.controller;

import java.util.Objects;
import javafx.scene.Node;

/**
 * Элемент активной вкладки окна настроек как цель магической кнопки:
 * узел для расчёта границ, действие активации и необязательный узел фокуса.
 */
record SettingsMagicControl(Node boundsNode, Runnable action, Node focusNode) {
    SettingsMagicControl {
        Objects.requireNonNull(boundsNode, "boundsNode");
        Objects.requireNonNull(action, "action");
    }
}
