package org.fxstudy.oraclefx.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.scene.Node;

/**
 * Клавиатурный контекст окна настроек без магических кнопок: порядок обхода
 * фокуса, подтверждение вкладок и иерархия клавиши «назад».
 */
final class SettingsKeyboardContext {
    private final SettingsWindow settingsWindow;
    private final KeyBindingsPanel keyBindingsPanel;

    SettingsKeyboardContext(SettingsWindow settingsWindow, KeyBindingsPanel keyBindingsPanel) {
        this.settingsWindow = Objects.requireNonNull(settingsWindow, "settingsWindow");
        this.keyBindingsPanel = Objects.requireNonNull(keyBindingsPanel, "keyBindingsPanel");
    }

    List<Node> focusTargets() {
        if (keyBindingsPanel.isCapturing()) {
            return List.of();
        }
        if (keyBindingsPanel.isConfirmingConflict()) {
            return keyBindingsPanel.conflictFocusTargets();
        }
        List<Node> focusTargets = new ArrayList<>();
        for (SettingsTab tab : SettingsTab.values()) {
            Node headerNode = settingsWindow.tabHeader(tab);
            if (headerNode != null) {
                focusTargets.add(headerNode);
            }
        }
        focusTargets.addAll(settingsWindow.activeTabFocusTargets());
        focusTargets.add(settingsWindow.exitButtonNode());
        focusTargets.add(settingsWindow.closeButtonNode());
        return List.copyOf(focusTargets);
    }

    boolean handleBack() {
        if (keyBindingsPanel.isCapturing()) {
            keyBindingsPanel.cancelCapture();
            return true;
        }
        if (keyBindingsPanel.isConfirmingConflict()) {
            keyBindingsPanel.cancelConflict();
            return true;
        }
        settingsWindow.hide();
        return true;
    }

    boolean handleConfirm(Node focusOwner) {
        Optional<SettingsTab> focusedTab = settingsWindow.tabForHeaderNode(focusOwner);
        if (focusedTab.isPresent()) {
            settingsWindow.activateTab(focusedTab.get());
            return true;
        }
        return false;
    }
}
