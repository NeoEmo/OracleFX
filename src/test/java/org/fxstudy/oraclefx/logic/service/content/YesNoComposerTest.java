package org.fxstudy.oraclefx.logic.service.content;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoCardMeaning;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoComposition;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoPosition;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdict;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class YesNoComposerTest {
    private static final YesNoSeed SEED = YesNoSeedLoader.loadStandard();
    private static final YesNoContent RUSSIAN = SEED.content(InterfaceLanguage.RU);
    private static final YesNoContent ENGLISH = SEED.content(InterfaceLanguage.EN);
    private final YesNoComposer composer = new YesNoComposer();

    @Test
    void mapsEveryPolaritySumToFiveVerdictClasses() {
        Assertions.assertEquals(YesNoVerdict.YES, YesNoVerdict.fromPolaritySum(3));
        Assertions.assertEquals(YesNoVerdict.YES, YesNoVerdict.fromPolaritySum(2));
        Assertions.assertEquals(YesNoVerdict.PROBABLY_YES, YesNoVerdict.fromPolaritySum(1));
        Assertions.assertEquals(YesNoVerdict.UNCLEAR, YesNoVerdict.fromPolaritySum(0));
        Assertions.assertEquals(YesNoVerdict.PROBABLY_NO, YesNoVerdict.fromPolaritySum(-1));
        Assertions.assertEquals(YesNoVerdict.NO, YesNoVerdict.fromPolaritySum(-2));
        Assertions.assertEquals(YesNoVerdict.NO, YesNoVerdict.fromPolaritySum(-3));
        Assertions.assertEquals(YesNoVerdict.YES, YesNoVerdict.fromCode("yes"));
        Assertions.assertEquals(YesNoVerdict.PROBABLY_NO, YesNoVerdict.fromCode(" probably_no "));
        Assertions.assertThrows(IllegalArgumentException.class, () -> YesNoVerdict.fromCode("unknown"));
        Assertions.assertThrows(NullPointerException.class, () -> YesNoVerdict.fromCode(null));
    }

    @Test
    void mapsYesNoPositionsToIndicesAndLocalizedLabels() {
        Assertions.assertEquals(YesNoPosition.YES, YesNoPosition.fromIndex(0));
        Assertions.assertEquals(YesNoPosition.NO, YesNoPosition.fromIndex(1));
        Assertions.assertEquals(YesNoPosition.RECOMMENDATION, YesNoPosition.fromIndex(2));
        Assertions.assertEquals(0, YesNoPosition.YES.index());
        Assertions.assertEquals(1, YesNoPosition.NO.index());
        Assertions.assertEquals(2, YesNoPosition.RECOMMENDATION.index());
        Assertions.assertEquals(3, YesNoPosition.COUNT);
        Assertions.assertThrows(IllegalArgumentException.class, () -> YesNoPosition.fromIndex(-1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> YesNoPosition.fromIndex(3));
        Assertions.assertEquals(RUSSIAN.labels().yesLabel(), YesNoPosition.YES.label(RUSSIAN.labels()));
        Assertions.assertEquals(RUSSIAN.labels().noLabel(), YesNoPosition.NO.label(RUSSIAN.labels()));
        Assertions.assertEquals(RUSSIAN.labels().recommendation(), YesNoPosition.RECOMMENDATION.label(RUSSIAN.labels()));
        Assertions.assertEquals(ENGLISH.labels().yesLabel(), YesNoPosition.YES.label(ENGLISH.labels()));
        Assertions.assertThrows(NullPointerException.class, () -> YesNoPosition.YES.label(null));
    }

    @Test
    void derivesVariantIndexDeterministicallyFromOrderedTriple() {
        Assertions.assertEquals(2, YesNoComposer.variantIndexFor(List.of(0, 15, 19)));
        Assertions.assertEquals(1, YesNoComposer.variantIndexFor(List.of(0, 1, 2)));
        Assertions.assertEquals(0, YesNoComposer.variantIndexFor(List.of(1, 2, 3)));
        Assertions.assertEquals(
                YesNoComposer.variantIndexFor(List.of(0, 15, 19)),
                YesNoComposer.variantIndexFor(List.of(0, 15, 19))
        );
        Assertions.assertNotEquals(
                YesNoComposer.variantIndexFor(List.of(0, 15, 19)),
                YesNoComposer.variantIndexFor(List.of(15, 0, 19))
        );
        Set<Integer> observed = new HashSet<>();
        for (int first = 0; first < YesNoContent.CARD_COUNT; first++) {
            for (int second = 0; second < YesNoContent.CARD_COUNT; second++) {
                for (int third = 0; third < YesNoContent.CARD_COUNT; third++) {
                    int index = YesNoComposer.variantIndexFor(List.of(first, second, third));
                    Assertions.assertTrue(index >= 0 && index < YesNoCardMeaning.VARIANT_COUNT);
                    observed.add(index);
                }
            }
        }
        Assertions.assertEquals(Set.of(0, 1, 2), observed);
        Assertions.assertThrows(NullPointerException.class, () -> YesNoComposer.variantIndexFor(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> YesNoComposer.variantIndexFor(List.of(0, 1)));
        Assertions.assertThrows(IllegalArgumentException.class, () -> YesNoComposer.variantIndexFor(List.of(0, 1, 2, 3)));
    }

    @Test
    void composesLocalizedBlocksFromOrderedCardsAndVariant() {
        List<Integer> cards = List.of(0, 15, 19);
        YesNoComposition russian = composer.compose(RUSSIAN, cards, 1);
        YesNoComposition english = composer.compose(ENGLISH, cards, 1);

        Assertions.assertEquals(YesNoVerdict.PROBABLY_YES, russian.verdict());
        Assertions.assertEquals(YesNoVerdict.PROBABLY_YES, english.verdict());
        Assertions.assertEquals("Итог: " + RUSSIAN.template(YesNoVerdict.PROBABLY_YES).label(), russian.outcomeLine());
        Assertions.assertEquals(
                "Outcome: " + ENGLISH.template(YesNoVerdict.PROBABLY_YES).label(),
                english.outcomeLine()
        );
        Assertions.assertTrue(russian.yesBlock().startsWith("Да\n"));
        Assertions.assertTrue(russian.yesBlock().contains(RUSSIAN.meaning(0).yesVariants().get(1)));
        Assertions.assertTrue(russian.noBlock().startsWith("Нет\n"));
        Assertions.assertTrue(russian.noBlock().contains(RUSSIAN.meaning(15).noVariants().get(1)));
        Assertions.assertTrue(russian
            .recommendationText()
            .contains(RUSSIAN.meaning(0).recommendationVariants().get(1)));
        Assertions.assertTrue(russian
            .recommendationText()
            .contains(RUSSIAN.meaning(15).recommendationVariants().get(1))
        );
        Assertions.assertTrue(russian
            .recommendationText()
            .contains(RUSSIAN.meaning(19).recommendationVariants().get(1))
        );
        Assertions.assertEquals(
                String.join(
                        "\n\n",
                        russian.yesBlock(),
                        russian.noBlock(),
                        russian.outcomeLine(),
                        "Рекомендация\n" + russian.recommendationText()
                ),
                russian.fullText()
        );
        Assertions.assertTrue(english.yesBlock().startsWith("Yes\n"));
        Assertions.assertTrue(english.noBlock().startsWith("No\n"));
        Assertions.assertTrue(english.fullText().contains("\n\nOutcome: Probably yes\n\nRecommendation\n"));
        Assertions.assertNotEquals(russian.fullText(), english.fullText());

        YesNoComposition russianOtherVariant = composer.compose(RUSSIAN, cards, 2);
        Assertions.assertNotEquals(russian.fullText(), russianOtherVariant.fullText());
        Assertions.assertNotEquals(russian.recommendationText(), russianOtherVariant.recommendationText());

        YesNoComposition reordered = composer.compose(RUSSIAN, List.of(15, 0, 19), 1);
        Assertions.assertEquals(YesNoVerdict.PROBABLY_YES, reordered.verdict());
        Assertions.assertNotEquals(russian.fullText(), reordered.fullText());
        Assertions.assertTrue(reordered.yesBlock().contains(RUSSIAN.meaning(15).yesVariants().get(1)));
        Assertions.assertTrue(reordered.noBlock().contains(RUSSIAN.meaning(0).noVariants().get(1)));
    }

    @Test
    void coversAllFiveVerdictClassesInBothLanguages() {
        List<Integer> positive = cardIdsWithPolarity(1);
        List<Integer> neutral = cardIdsWithPolarity(0);
        List<Integer> negative = cardIdsWithPolarity(-1);
        Assertions.assertFalse(positive.isEmpty());
        Assertions.assertFalse(neutral.isEmpty());
        Assertions.assertFalse(negative.isEmpty());
        List<List<Integer>> triples = List.of(
                List.of(positive.get(0), positive.get(1), positive.get(2)),
                List.of(positive.get(0), positive.get(1), neutral.get(0)),
                List.of(positive.get(0), neutral.get(0), neutral.get(1)),
                List.of(negative.get(0), neutral.get(0), neutral.get(1)),
                List.of(negative.get(0), negative.get(1), neutral.get(0)),
                List.of(negative.get(0), negative.get(1), negative.get(2))
        );
        List<YesNoVerdict> expected = List.of(
                YesNoVerdict.YES,
                YesNoVerdict.YES,
                YesNoVerdict.PROBABLY_YES,
                YesNoVerdict.PROBABLY_NO,
                YesNoVerdict.NO,
                YesNoVerdict.NO
        );
        for (int index = 0; index < triples.size(); index++) {
            Assertions.assertEquals(expected.get(index), composer.compose(RUSSIAN, triples.get(index), 0).verdict());
            Assertions.assertEquals(expected.get(index), composer.compose(ENGLISH, triples.get(index), 0).verdict());
        }
    }

    @Test
    void rejectsInvalidCompositionInput() {
        Assertions.assertThrows(NullPointerException.class, () -> composer.compose(null, List.of(0, 1, 2), 0));
        Assertions.assertThrows(NullPointerException.class, () -> composer.compose(RUSSIAN, null, 0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> composer.compose(RUSSIAN, List.of(0, 1), 0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> composer.compose(RUSSIAN, List.of(0, 1, 2), -1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> composer.compose(RUSSIAN, List.of(0, 1, 2), 3));
        Assertions.assertThrows(IllegalArgumentException.class, () -> composer.compose(RUSSIAN, List.of(0, 1, 99), 0));
    }

    @Test
    void guaranteesPairwiseUniquenessOfAllTriplesAndVariantsInBothLanguages() {
        int cardCount = YesNoContent.CARD_COUNT;
        int variantCount = 3;
        int tripleCount = cardCount * cardCount * cardCount;
        int expected = tripleCount * variantCount;
        Assertions.assertEquals(474_552, tripleCount);
        Assertions.assertEquals(474_552 * 3, expected);
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            YesNoContent content = SEED.content(language);
            long[] fullTextHashes = new long[expected];
            long[] recommendationHashes = new long[expected];
            int index = 0;
            for (int first = 0; first < cardCount; first++) {
                for (int second = 0; second < cardCount; second++) {
                    for (int third = 0; third < cardCount; third++) {
                        List<Integer> cards = List.of(first, second, third);
                        for (int variant = 0; variant < variantCount; variant++) {
                            YesNoComposition composition = composer.compose(content, cards, variant);
                            fullTextHashes[index] = hash64(composition.fullText());
                            recommendationHashes[index] = hash64(composition.recommendationText());
                            index++;
                        }
                    }
                }
            }
            Assertions.assertEquals(expected, index);
            assertAllUnique(fullTextHashes, language + " full texts");
            assertAllUnique(recommendationHashes, language + " recommendations");
        }
    }

    private static void assertAllUnique(long[] hashes, String description) {
        long[] sorted = hashes.clone();
        Arrays.sort(sorted);
        for (int index = 1; index < sorted.length; index++) {
            if (sorted[index] == sorted[index - 1]) {
                Assertions.fail("Найдено совпадение хешей: " + description);
            }
        }
    }

    private static long hash64(String text) {
        long hash = 0xcbf29ce484222325L;
        for (int index = 0; index < text.length(); index++) {
            hash ^= text.charAt(index);
            hash *= 0x100000001b3L;
        }
        hash ^= hash >>> 33;
        hash *= 0xff51afd7ed558ccdL;
        hash ^= hash >>> 33;
        hash *= 0xc4ceb9fe1a85ec53L;
        hash ^= hash >>> 33;
        return hash;
    }

    private static List<Integer> cardIdsWithPolarity(int polarity) {
        return RUSSIAN
            .cardMeanings()
            .values()
            .stream()
            .filter(meaning -> meaning.polarity() == polarity)
            .map(meaning -> meaning.cardId())
            .sorted()
            .toList();
    }
}
