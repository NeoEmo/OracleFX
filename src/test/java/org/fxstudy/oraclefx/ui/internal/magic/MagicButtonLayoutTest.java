package org.fxstudy.oraclefx.ui.internal.magic;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MagicButtonLayoutTest {
    private static final double SCENE_WIDTH = 800.0;
    private static final double SCENE_HEIGHT = 600.0;
    private static final Bounds TARGET_BOUNDS = new BoundingBox(100.0, 100.0, 80.0, 30.0);

    @Test
    void placesBadgeAboveTargetCenteredHorizontally() {
        Point2D center = MagicButtonLayout.centerFor(TARGET_BOUNDS, MagicPlacement.ABOVE, SCENE_WIDTH, SCENE_HEIGHT);

        Assertions.assertEquals(140.0, center.getX(), 0.0001);
        Assertions.assertEquals(
                100.0 - MagicButtonLayout.ABOVE_GAP - MagicButtonLayout.BUTTON_RADIUS,
                center.getY(),
                0.0001
        );
    }

    @Test
    void placesBadgeAboveTargetAlignedToRightEdge() {
        Point2D center =
                MagicButtonLayout.centerFor(TARGET_BOUNDS, MagicPlacement.ABOVE_RIGHT, SCENE_WIDTH, SCENE_HEIGHT);

        Assertions.assertEquals(
                180.0 - MagicButtonLayout.BUTTON_RADIUS - MagicButtonLayout.EDGE_MARGIN,
                center.getX(),
                0.0001
        );
        Assertions.assertEquals(
                100.0 - MagicButtonLayout.ABOVE_GAP - MagicButtonLayout.BUTTON_RADIUS,
                center.getY(),
                0.0001
        );
    }

    @Test
    void placesBadgeLeftOfRowCenteredVertically() {
        Point2D center = MagicButtonLayout.centerFor(TARGET_BOUNDS, MagicPlacement.LEFT, SCENE_WIDTH, SCENE_HEIGHT);

        Assertions.assertEquals(
                100.0 - MagicButtonLayout.LEFT_GAP - MagicButtonLayout.BUTTON_RADIUS,
                center.getX(),
                0.0001
        );
        Assertions.assertEquals(115.0, center.getY(), 0.0001);
    }

    @Test
    void clampsBadgeInsideSceneBounds() {
        Bounds topLeftTarget = new BoundingBox(-50.0, 5.0, 20.0, 20.0);
        Point2D topLeftCenter =
                MagicButtonLayout.centerFor(topLeftTarget, MagicPlacement.ABOVE, SCENE_WIDTH, SCENE_HEIGHT);
        double minimumCenter = MagicButtonLayout.BUTTON_RADIUS + MagicButtonLayout.EDGE_MARGIN;
        Assertions.assertEquals(minimumCenter, topLeftCenter.getX(), 0.0001);
        Assertions.assertEquals(minimumCenter, topLeftCenter.getY(), 0.0001);

        Bounds bottomRightTarget = new BoundingBox(790.0, 590.0, 40.0, 20.0);
        Point2D bottomRightCenter =
                MagicButtonLayout.centerFor(bottomRightTarget, MagicPlacement.LEFT, SCENE_WIDTH, SCENE_HEIGHT);
        Assertions.assertEquals(
                790.0 - MagicButtonLayout.LEFT_GAP - MagicButtonLayout.BUTTON_RADIUS,
                bottomRightCenter.getX(),
                0.0001
        );
        Assertions.assertEquals(
                SCENE_HEIGHT - MagicButtonLayout.BUTTON_RADIUS - MagicButtonLayout.EDGE_MARGIN,
                bottomRightCenter.getY(),
                0.0001
        );

        Bounds farRightTarget = new BoundingBox(1000.0, 590.0, 40.0, 20.0);
        Point2D farRightCenter =
                MagicButtonLayout.centerFor(farRightTarget, MagicPlacement.LEFT, SCENE_WIDTH, SCENE_HEIGHT);
        Assertions.assertEquals(
                SCENE_WIDTH - MagicButtonLayout.BUTTON_RADIUS - MagicButtonLayout.EDGE_MARGIN,
                farRightCenter.getX(),
                0.0001
        );
    }

    @Test
    void centersBadgeInTooSmallScene() {
        Point2D center = MagicButtonLayout.clampCenter(0.0, 0.0, 20.0, 10.0);

        Assertions.assertEquals(10.0, center.getX(), 0.0001);
        Assertions.assertEquals(5.0, center.getY(), 0.0001);
    }

    @Test
    void placesBadgeBelowTargetCenteredHorizontally() {
        Point2D center = MagicButtonLayout.centerFor(TARGET_BOUNDS, MagicPlacement.BELOW, SCENE_WIDTH, SCENE_HEIGHT);

        Assertions.assertEquals(140.0, center.getX(), 0.0001);
        Assertions.assertEquals(
                130.0 + MagicButtonLayout.BELOW_GAP + MagicButtonLayout.BUTTON_RADIUS,
                center.getY(),
                0.0001
        );
    }

    @Test
    void scalesButtonGeometryAndHitRadius() {
        Point2D center =
                MagicButtonLayout.centerFor(TARGET_BOUNDS, MagicPlacement.ABOVE, SCENE_WIDTH, SCENE_HEIGHT, 1.5);
        Assertions.assertEquals(
                100.0 - MagicButtonLayout.ABOVE_GAP - MagicButtonLayout.BUTTON_RADIUS * 1.5,
                center.getY(),
                0.0001
        );
        Assertions.assertTrue(MagicButtonLayout.contains(
                new Point2D(100.0, 100.0),
                100.0 + MagicButtonLayout.HIT_RADIUS * 1.5,
                100.0,
                1.5
        ));
        Assertions.assertFalse(MagicButtonLayout.contains(
                new Point2D(100.0, 100.0),
                100.0 + MagicButtonLayout.HIT_RADIUS * 1.5 + 0.1,
                100.0,
                1.5
        ));
    }

    @Test
    void detectsHitsOnlyInsideButtonHitRadius() {
        Point2D center = new Point2D(100.0, 100.0);

        Assertions.assertTrue(MagicButtonLayout.contains(center, 100.0, 100.0));
        Assertions.assertTrue(MagicButtonLayout.contains(center, 100.0 + MagicButtonLayout.HIT_RADIUS, 100.0));
        Assertions.assertFalse(MagicButtonLayout.contains(center, 100.0 + MagicButtonLayout.HIT_RADIUS + 0.1, 100.0));
        Assertions.assertFalse(MagicButtonLayout.contains(center, 100.0, 100.0 + MagicButtonLayout.HIT_RADIUS + 0.1));
    }
}
