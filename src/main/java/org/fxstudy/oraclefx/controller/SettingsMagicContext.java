package org.fxstudy.oraclefx.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import org.fxstudy.oraclefx.ui.internal.magic.MagicPlacement;
import org.fxstudy.oraclefx.ui.internal.magic.MagicTarget;
import org.fxstudy.oraclefx.ui.internal.magic.MagicTargetProvider;
import org.fxstudy.oraclefx.ui.internal.magic.MagicTargetSelection;

/**
 * Цели магических кнопок, порядок фокуса и иерархия клавиши «назад» для окна
 * настроек: вкладки слева направо занимают слоты 0–3, затем видимые элементы
 * активной вкладки сверху вниз — слоты 4–9.
 */
final class SettingsMagicContext implements MagicTargetProvider {
    private final SettingsWindow settingsWindow;
    private final KeyBindingsPanel keyBindingsPanel;

    SettingsMagicContext(SettingsWindow settingsWindow, KeyBindingsPanel keyBindingsPanel) {
        this.settingsWindow = Objects.requireNonNull(settingsWindow, "settingsWindow");
        this.keyBindingsPanel = Objects.requireNonNull(keyBindingsPanel, "keyBindingsPanel");
    }

    @Override
    public List<MagicTarget> targets() {
        if (!settingsWindow.isShowing() || keyBindingsPanel.isCapturing() || keyBindingsPanel.isConfirmingConflict()) {
            return List.of();
        }
        Bounds sceneBounds = settingsWindow.sceneBounds();
        if (sceneBounds.getWidth() <= 0.0 || sceneBounds.getHeight() <= 0.0) {
            return List.of();
        }
        List<MagicTarget> tabTargets = buildTabTargets(sceneBounds);
        List<MagicTarget> visibleTargets = new ArrayList<>(MagicTargetSelection.visibleWithin(tabTargets, sceneBounds));
        List<MagicTarget> controlTargets = buildControlTargets(sceneBounds);
        List<MagicTarget> visibleControls = MagicTargetSelection.visibleWithin(controlTargets, sceneBounds);
        Bounds contentViewport = settingsWindow.activeTabViewportBounds();
        if (contentViewport != null) {
            visibleControls = MagicTargetSelection.visibleWithin(visibleControls, contentViewport);
        }
        if (settingsWindow.activeTab() == SettingsTab.CONTROLS) {
            Bounds scrollViewport = keyBindingsPanel.visibleViewportBoundsInScene();
            if (scrollViewport != null) {
                visibleControls = MagicTargetSelection.visibleWithin(visibleControls, scrollViewport);
            }
        }
        visibleTargets.addAll(visibleControls);
        return List.copyOf(visibleTargets);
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

    private List<MagicTarget> buildTabTargets(Bounds sceneBounds) {
        List<MagicTarget> tabTargets = new ArrayList<>();
        for (SettingsTab tab : SettingsTab.values()) {
            Node headerNode = settingsWindow.tabHeader(tab);
            Bounds targetBounds = sceneBoundsOf(headerNode);
            if (targetBounds == null || !hasVisibleOverlap(targetBounds, sceneBounds)) {
                continue;
            }
            SettingsTab tabToActivate = tab;
            tabTargets.add(
                    new MagicTarget(
                            SettingsMagicSlots.tabSlotIndex(tab),
                            targetBounds,
                            MagicPlacement.ABOVE,
                            () -> settingsWindow.activateTab(tabToActivate),
                            headerNode
                    )
            );
        }
        return tabTargets;
    }

    private List<MagicTarget> buildControlTargets(Bounds sceneBounds) {
        List<SettingsMagicControl> controls =
                SettingsMagicSlots.limitedControls(settingsWindow.activeTabMagicControls());
        List<MagicTarget> controlTargets = new ArrayList<>();
        for (int controlIndex = 0; controlIndex < controls.size(); controlIndex++) {
            OptionalInt slotIndex = SettingsMagicSlots.controlSlotIndex(controlIndex);
            if (slotIndex.isEmpty()) {
                continue;
            }
            SettingsMagicControl control = controls.get(controlIndex);
            Bounds targetBounds = sceneBoundsOf(control.boundsNode());
            if (targetBounds == null) {
                continue;
            }
            controlTargets.add(
                    new MagicTarget(
                            slotIndex.getAsInt(),
                            targetBounds,
                            MagicPlacement.LEFT,
                            control.action(),
                            control.focusNode()
                    )
            );
        }
        return controlTargets;
    }

    private Bounds sceneBoundsOf(Node node) {
        if (node == null || node.getScene() != settingsWindow.scene()) {
            return null;
        }
        Bounds bounds = node.localToScene(node.getBoundsInLocal());
        if (bounds == null || bounds.getWidth() <= 0.0 || bounds.getHeight() <= 0.0) {
            return null;
        }
        return bounds;
    }

    private static boolean hasVisibleOverlap(Bounds targetBounds, Bounds viewportBounds) {
        return targetBounds.getMinX() < viewportBounds.getMaxX()
                && targetBounds.getMaxX() > viewportBounds.getMinX()
                && targetBounds.getMinY() < viewportBounds.getMaxY()
                && targetBounds.getMaxY() > viewportBounds.getMinY();
    }
}
