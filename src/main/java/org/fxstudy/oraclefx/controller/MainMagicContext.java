package org.fxstudy.oraclefx.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.ui.internal.magic.MagicPlacement;
import org.fxstudy.oraclefx.ui.internal.magic.MagicTarget;
import org.fxstudy.oraclefx.ui.internal.magic.MagicTargetProvider;

/**
 * Цели главного окна и меню для магических кнопок, порядок фокуса и
 * иерархия клавиши «назад» в главной сцене.
 */
final class MainMagicContext implements MagicTargetProvider {
    private static final int QUESTION_FIELD_SLOT = 5;
    private static final int MENU_TRIGGER_SLOT = 6;
    private final TarotController controller;
    private final AppMenu appMenu;
    private final SettingsWindow settingsWindow;
    private final ReadingFlowCoordinator readingFlow;
    private final Runnable onStateChanged;

    MainMagicContext(
            TarotController controller,
            AppMenu appMenu,
            SettingsWindow settingsWindow,
            ReadingFlowCoordinator readingFlow,
            Runnable onStateChanged
    ) {
        this.controller = Objects.requireNonNull(controller, "controller");
        this.appMenu = Objects.requireNonNull(appMenu, "appMenu");
        this.settingsWindow = Objects.requireNonNull(settingsWindow, "settingsWindow");
        this.readingFlow = Objects.requireNonNull(readingFlow, "readingFlow");
        this.onStateChanged = Objects.requireNonNull(onStateChanged, "onStateChanged");
    }

    @Override
    public List<MagicTarget> targets() {
        if (settingsWindow.isShowing()) {
            return List.of();
        }
        if (appMenu.isOpen()) {
            return menuTargets();
        }
        if (readingFlow.hasActiveReading()) {
            return cardTargets();
        }
        return mainTargets();
    }

    List<Node> focusTargets() {
        if (settingsWindow.isShowing()) {
            return List.of();
        }
        if (appMenu.isOpen()) {
            return List.copyOf(appMenu.itemButtons());
        }
        List<Node> focusTargets = new ArrayList<>();
        focusTargets.add(controller.menuTrigger());
        focusTargets.add(controller.fullDeckOneButton);
        focusTargets.add(controller.majorArcanaOneButton);
        focusTargets.add(controller.fullDeckThreeButton);
        focusTargets.add(controller.majorArcanaThreeButton);
        focusTargets.add(controller.resetDeckButton);
        focusTargets.add(controller.questionField);
        return focusTargets;
    }

    boolean handleBack() {
        if (settingsWindow.isShowing()) {
            return false;
        }
        if (appMenu.isOpen()) {
            appMenu.hide();
            appMenu.focusTrigger();
            onStateChanged.run();
            return true;
        }
        if (readingFlow.hasActiveReading()) {
            readingFlow.cancelActiveReading();
            onStateChanged.run();
            return true;
        }
        appMenu.show();
        onStateChanged.run();
        return true;
    }

    boolean handleConfirm(Node focusOwner) {
        if (focusOwner == controller.menuTrigger()) {
            appMenu.toggle();
            onStateChanged.run();
            return true;
        }
        return false;
    }

    private List<MagicTarget> mainTargets() {
        List<MagicTarget> targets = new ArrayList<>();
        addNodeTarget(
                targets,
                0,
                controller.fullDeckOneButton,
                MagicPlacement.ABOVE,
                controller.fullDeckOneButton::fire
        );
        addNodeTarget(
                targets,
                1,
                controller.majorArcanaOneButton,
                MagicPlacement.ABOVE,
                controller.majorArcanaOneButton::fire
        );
        addNodeTarget(
                targets,
                2,
                controller.fullDeckThreeButton,
                MagicPlacement.ABOVE,
                controller.fullDeckThreeButton::fire
        );
        addNodeTarget(
                targets,
                3,
                controller.majorArcanaThreeButton,
                MagicPlacement.ABOVE,
                controller.majorArcanaThreeButton::fire
        );
        addNodeTarget(targets, 4, controller.resetDeckButton, MagicPlacement.ABOVE, controller.resetDeckButton::fire);
        addNodeTarget(
                targets,
                QUESTION_FIELD_SLOT,
                controller.questionField,
                MagicPlacement.ABOVE,
                this::focusQuestionField
        );
        addNodeTarget(targets, MENU_TRIGGER_SLOT, controller.menuTrigger(), MagicPlacement.ABOVE, appMenu::toggle);
        return targets;
    }

    private List<MagicTarget> cardTargets() {
        TarotView tarot = controller.tarot;
        if (tarot == null) {
            return List.of();
        }
        TarotPhase phase = tarot.phase();
        if (phase != TarotPhase.AWAITING_CHOICE && phase != TarotPhase.REVEALING) {
            return List.of();
        }
        List<MagicTarget> targets = new ArrayList<>();
        int slotCount = tarot.slotCount();
        for (int slotIndex = 0; slotIndex < slotCount; slotIndex++) {
            if (tarot.slotState(slotIndex) != SlotRevealState.COVERED) {
                continue;
            }
            Bounds bounds = tarot.slotBoundsInScene(slotIndex);
            int targetSlotIndex = slotIndex;
            targets.add(
                    new MagicTarget(
                            targetSlotIndex,
                            bounds,
                            MagicPlacement.ABOVE,
                            () -> tarot.selectCoveredSlot(targetSlotIndex),
                            null
                    )
            );
        }
        return targets;
    }

    private List<MagicTarget> menuTargets() {
        List<Button> items = appMenu.itemButtons();
        List<MagicTarget> targets = new ArrayList<>();
        for (int itemIndex = 0; itemIndex < items.size(); itemIndex++) {
            Button item = items.get(itemIndex);
            addNodeTarget(targets, itemIndex, item, MagicPlacement.LEFT, item::fire);
        }
        return targets;
    }

    private void addNodeTarget(
            List<MagicTarget> targets,
            int slotIndex,
            Node node,
            MagicPlacement placement,
            Runnable action
    ) {
        if (node == null || node.getScene() == null) {
            return;
        }
        Bounds sceneBounds = node.localToScene(node.getBoundsInLocal());
        if (sceneBounds == null) {
            return;
        }
        targets.add(new MagicTarget(slotIndex, sceneBounds, placement, action, node));
    }

    private void focusQuestionField() {
        TextField questionField = controller.questionField;
        if (questionField == null) {
            return;
        }
        questionField.requestFocus();
        questionField.selectAll();
    }
}
