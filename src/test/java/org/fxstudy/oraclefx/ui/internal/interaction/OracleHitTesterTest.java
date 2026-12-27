package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.Optional;
import javafx.geometry.Point2D;
import org.fxstudy.oraclefx.logic.service.i18n.OracleInteractionSubject;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleMetrics;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleHitTesterTest {
    @Test
    void detectsOracleCrystalBallAndCandlesTableInLogicalScene() {
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.ORACLE),
                OracleHitTester.targetAtLogical(380.0, 300.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.ORACLE),
                OracleHitTester.targetAtLogical(380.0, 500.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CRYSTAL_BALL),
                OracleHitTester.targetAtLogical(380.0, 618.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CANDLES_TABLE),
                OracleHitTester.targetAtLogical(200.0, 700.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CANDLES_TABLE),
                OracleHitTester.targetAtLogical(560.0, 700.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CANDLES_TABLE),
                OracleHitTester.targetAtLogical(380.0, 790.0)
        );
    }

    @Test
    void crystalBallTakesPrecedenceOverTableAndRobeOverlap() {
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CRYSTAL_BALL),
                OracleHitTester.targetAtLogical(380.0, 670.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CRYSTAL_BALL),
                OracleHitTester.targetAtLogical(380.0, 575.0)
        );
    }

    @Test
    void ballStandResolvesCrystalBallConsistently() {
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CRYSTAL_BALL),
                OracleHitTester.targetAtLogical(380.0, 688.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CRYSTAL_BALL),
                OracleHitTester.targetAtLogical(340.0, 690.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CRYSTAL_BALL),
                OracleHitTester.targetAtLogical(420.0, 690.0)
        );
    }

    @Test
    void candleFlamesMapToCandlesTableInsteadOfOracleOrFreeSpace() {
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CANDLES_TABLE),
                OracleHitTester.targetAtLogical(188.0, 616.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CANDLES_TABLE),
                OracleHitTester.targetAtLogical(230.0, 622.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CANDLES_TABLE),
                OracleHitTester.targetAtLogical(530.0, 622.0)
        );
        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CANDLES_TABLE),
                OracleHitTester.targetAtLogical(572.0, 616.0)
        );
    }

    @Test
    void returnsEmptyForFreeSpaceAndOutsideLogicalScene() {
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLogical(50.0, 80.0));
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLogical(700.0, 100.0));
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLogical(-20.0, 300.0));
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLogical(380.0, 950.0));
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLogical(800.0, 300.0));
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLogical(Double.NaN, 300.0));
        Assertions.assertTrue(OracleHitTester.isInsideLogicalScene(0.0, 0.0));
        Assertions.assertTrue(OracleHitTester.isInsideLogicalScene(760.0, 900.0));
        Assertions.assertTrue(OracleHitTester.isInsideLogicalScene(100.0, 100.0));
        Assertions.assertFalse(OracleHitTester.isInsideLogicalScene(-0.1, 100.0));
        Assertions.assertFalse(OracleHitTester.isInsideLogicalScene(760.1, 100.0));
        Assertions.assertFalse(OracleHitTester.isInsideLogicalScene(100.0, -0.1));
        Assertions.assertFalse(OracleHitTester.isInsideLogicalScene(100.0, 900.1));
        Assertions.assertFalse(OracleHitTester.isInsideLogicalScene(Double.NaN, 100.0));
    }

    @Test
    void convertsLocalViewCoordinatesUsingOracleSceneTransform() {
        double width = 1400.0;
        double height = 800.0;
        double scale = OracleMetrics.scale(height);
        double translateX = OracleMetrics.translateX(width, height);
        double localX = translateX + 380.0 * scale;
        double localY = 618.0 * scale;

        Assertions.assertEquals(
                Optional.of(OracleInteractionSubject.CRYSTAL_BALL),
                OracleHitTester.targetAtLocal(localX, localY, width, height)
        );
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLocal(4.0, 4.0, width, height));
        Assertions.assertEquals(
                Optional.empty(),
                OracleHitTester.targetAtLocal(translateX + 800.0 * scale, 100.0 * scale, width, height)
        );
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLocal(localX, localY, 0.0, height));
        Assertions.assertEquals(Optional.empty(), OracleHitTester.targetAtLocal(localX, localY, width, -1.0));
        Assertions.assertEquals(
                Optional.of(new Point2D(380.0, 618.0)),
                OracleHitTester
                    .logicalAtLocal(localX, localY, width, height)
                    .map(point -> new Point2D(
                            Math.round(point.getX() * 1.0e6) / 1.0e6,
                            Math.round(point.getY() * 1.0e6) / 1.0e6
                    ))
        );
        Assertions.assertEquals(Optional.empty(), OracleHitTester.logicalAtLocal(Double.NaN, localY, width, height));
        Assertions.assertEquals(Optional.empty(), OracleHitTester.logicalAtLocal(localX, localY, width, 0.0));
    }
}
