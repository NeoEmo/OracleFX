package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.Objects;
import java.util.Optional;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;

/**
 * Цель текущего контекста для магической кнопки: позиционный слот 0–9,
 * свежие границы в координатах сцены, подсказка размещения и действие.
 */
public record MagicTarget(int slotIndex, Bounds sceneBounds, MagicPlacement placement, Runnable action, Node focusNode) {
    public MagicTarget {
        if (slotIndex < 0 || slotIndex >= KeyBindingAction.MAGIC_SLOT_COUNT) {
            throw new IllegalArgumentException("Индекс магического слота вне диапазона 0–9: " + slotIndex);
        }
        Objects.requireNonNull(sceneBounds, "sceneBounds");
        Objects.requireNonNull(placement, "placement");
        Objects.requireNonNull(action, "action");
    }

    public Optional<Node> focusNodeOptional() {
        return Optional.ofNullable(focusNode);
    }
}
