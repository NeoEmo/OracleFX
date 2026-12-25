package org.fxstudy.oraclefx.logic.service.content;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RandomVariantSelectorTest {
    private static final List<String> VARIANTS = List.of("first", "second", "third");

    @Test
    void rejectsNullGenerator() {
        Assertions.assertThrows(NullPointerException.class, () -> new RandomVariantSelector(null));
    }

    @Test
    void picksOnlyAllowedElementsAndIsDeterministicForFixedSeed() {
        RandomVariantSelector first = new RandomVariantSelector(new Random(42L));
        RandomVariantSelector second = new RandomVariantSelector(new Random(42L));

        for (int drawIndex = 0; drawIndex < 50; drawIndex++) {
            String firstPick = first.pick(VARIANTS);
            String secondPick = second.pick(VARIANTS);
            Assertions.assertEquals(firstPick, secondPick);
            Assertions.assertTrue(VARIANTS.contains(firstPick));
        }
    }

    @Test
    void reachesEveryAllowedElement() {
        RandomVariantSelector selector = new RandomVariantSelector(new Random(7L));
        Set<String> picked = new HashSet<>();
        for (int drawIndex = 0; drawIndex < 100; drawIndex++) {
            picked.add(selector.pick(VARIANTS));
        }

        Assertions.assertEquals(Set.copyOf(VARIANTS), picked);
    }

    @Test
    void picksByIndexFromInjectedGenerator() {
        RandomVariantSelector selector = new RandomVariantSelector(new FixedIndexRandom(2));

        Assertions.assertEquals(2, selector.pickIndex(3));
        Assertions.assertEquals("third", selector.pick(VARIANTS));
    }

    @Test
    void rejectsNullOrEmptyInput() {
        RandomVariantSelector selector = new RandomVariantSelector(new Random(1L));

        Assertions.assertThrows(NullPointerException.class, () -> selector.pick(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> selector.pick(List.of()));
        Assertions.assertThrows(IllegalArgumentException.class, () -> selector.pickIndex(0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> selector.pickIndex(-1));
    }

    private static final class FixedIndexRandom extends Random {
        private final int index;

        FixedIndexRandom(int index) {
            this.index = index;
        }

        @Override
        public int nextInt(int bound) {
            Assertions.assertEquals(3, bound);
            return index;
        }
    }
}
