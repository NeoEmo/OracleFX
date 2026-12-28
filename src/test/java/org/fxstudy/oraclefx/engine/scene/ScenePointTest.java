package org.fxstudy.oraclefx.engine.scene;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ScenePointTest {
    @Test
    void translatesWithoutMutatingOriginal() {
        ScenePoint origin = new ScenePoint(10.0, 20.0);
        ScenePoint moved = origin.translated(-4.5, 7.25);

        Assertions.assertEquals(10.0, origin.pointX());
        Assertions.assertEquals(20.0, origin.pointY());
        Assertions.assertEquals(new ScenePoint(5.5, 27.25), moved);
    }

    @Test
    void measuresDistanceToPointAndCoordinates() {
        ScenePoint origin = new ScenePoint(0.0, 0.0);
        ScenePoint offset = new ScenePoint(3.0, 4.0);

        Assertions.assertEquals(5.0, origin.distanceTo(offset), 1.0e-9);
        Assertions.assertEquals(5.0, origin.distanceTo(3.0, 4.0), 1.0e-9);
        Assertions.assertEquals(0.0, origin.distanceTo(origin), 1.0e-9);
        Assertions.assertThrows(NullPointerException.class, () -> origin.distanceTo(null));
    }
}
