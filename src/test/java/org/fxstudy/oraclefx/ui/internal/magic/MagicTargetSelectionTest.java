package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.Arrays;
import java.util.List;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MagicTargetSelectionTest {
    private static final Bounds VIEWPORT = new BoundingBox(0.0, 0.0, 300.0, 200.0);

    @Test
    void keepsOnlyTargetsIntersectingViewportInOriginalOrder() {
        MagicTarget visibleFirst = target(0, 10.0, 10.0, 40.0, 20.0);
        MagicTarget clippedAbove = target(1, 10.0, -40.0, 40.0, 20.0);
        MagicTarget visibleSecond = target(2, 10.0, 120.0, 40.0, 20.0);
        MagicTarget clippedBelow = target(3, 10.0, 250.0, 40.0, 20.0);
        MagicTarget visibleThird = target(4, 280.0, 50.0, 30.0, 20.0);

        List<MagicTarget> selected = MagicTargetSelection.visibleWithin(
                List.of(visibleFirst, clippedAbove, visibleSecond, clippedBelow, visibleThird),
                VIEWPORT
        );

        Assertions.assertEquals(List.of(visibleFirst, visibleSecond, visibleThird), selected);
        Assertions.assertEquals(List.of(0, 2, 4), selected.stream().map(MagicTarget::slotIndex).toList());
    }

    @Test
    void skipsNullAndNonIntersectingTargetsAndRejectsMissingViewport() {
        MagicTarget visible = target(0, 10.0, 10.0, 20.0, 20.0);
        MagicTarget touchingRightEdge = target(1, 300.0, 10.0, 20.0, 20.0);
        MagicTarget outside = target(2, 400.0, 10.0, 20.0, 20.0);

        List<MagicTarget> selected =
                MagicTargetSelection.visibleWithin(Arrays.asList(null, visible, outside, touchingRightEdge), VIEWPORT);

        Assertions.assertEquals(List.of(visible), selected);
        Assertions.assertEquals(List.of(), MagicTargetSelection.visibleWithin(null, VIEWPORT));
        Assertions.assertEquals(List.of(), MagicTargetSelection.visibleWithin(List.of(visible), null));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> MagicTargetSelection
            .visibleWithin(List.of(visible), VIEWPORT)
            .add(visible));
    }

    private static MagicTarget target(int slotIndex, double x, double y, double width, double height) {
        return new MagicTarget(slotIndex, new BoundingBox(x, y, width, height), MagicPlacement.ABOVE, () -> {}, null);
    }
}
