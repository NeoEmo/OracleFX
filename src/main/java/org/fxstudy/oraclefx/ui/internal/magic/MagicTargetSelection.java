package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Bounds;

/**
 * Чистый отбор видимых целей магических кнопок: цель попадает в слой,
 * только если её границы пересекают видимую область контекста.
 */
public final class MagicTargetSelection {
    private MagicTargetSelection() {
    }

    public static List<MagicTarget> visibleWithin(List<MagicTarget> candidates, Bounds viewportBounds) {
        if (candidates == null || viewportBounds == null || candidates.isEmpty()) {
            return List.of();
        }
        List<MagicTarget> visibleTargets = new ArrayList<>();
        for (MagicTarget candidate : candidates) {
            if (candidate == null) {
                continue;
            }
            Bounds targetBounds = candidate.sceneBounds();
            if (targetBounds.getWidth() <= 0.0 || targetBounds.getHeight() <= 0.0) {
                continue;
            }
            if (hasVisibleOverlap(targetBounds, viewportBounds)) {
                visibleTargets.add(candidate);
            }
        }
        return List.copyOf(visibleTargets);
    }

    private static boolean hasVisibleOverlap(Bounds targetBounds, Bounds viewportBounds) {
        return targetBounds.getMinX() < viewportBounds.getMaxX()
                && targetBounds.getMaxX() > viewportBounds.getMinX()
                && targetBounds.getMinY() < viewportBounds.getMaxY()
                && targetBounds.getMaxY() > viewportBounds.getMinY();
    }
}
