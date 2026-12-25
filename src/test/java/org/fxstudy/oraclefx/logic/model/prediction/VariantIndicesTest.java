package org.fxstudy.oraclefx.logic.model.prediction;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class VariantIndicesTest {
    @Test
    void storesCopiedIndices() {
        VariantIndices indices = VariantIndices.of(2, 0, 1);

        Assertions.assertEquals(3, indices.size());
        Assertions.assertEquals(2, indices.at(0));
        Assertions.assertEquals(0, indices.at(1));
        Assertions.assertEquals(1, indices.at(2));
        Assertions.assertTrue(VariantIndices.empty().indices().isEmpty());
    }

    @Test
    void rejectsNullAndNegativeIndices() {
        Assertions.assertThrows(NullPointerException.class, () -> new VariantIndices(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> VariantIndices.of(1, -1));
    }
}
