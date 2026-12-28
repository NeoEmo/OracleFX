package org.fxstudy.oraclefx.logic.service.content;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.card.CardData;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.TextPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.ThreeCardPrediction;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarotCatalogTest {
    private static final Gson GSON = new Gson();

    @Test
    void standardCatalogLoadsPerLanguageAndReusesEachLanguageCache() {
        TarotCatalog russian = TarotCatalog.standard(InterfaceLanguage.RU);
        TarotCatalog english = TarotCatalog.standard(InterfaceLanguage.EN);

        Assertions.assertSame(russian, TarotCatalog.standard(InterfaceLanguage.RU));
        Assertions.assertSame(english, TarotCatalog.standard(InterfaceLanguage.EN));
        Assertions.assertSame(russian, TarotCatalog.standard());
        Assertions.assertNotSame(russian, english);
        Assertions.assertThrows(NullPointerException.class, () -> TarotCatalog.standard(null));

        Assertions.assertEquals("0. ШУТ", russian.cardName(0));
        Assertions.assertEquals("XXI. МИР", russian.cardName(21));
        Assertions.assertEquals("Король Мечей", russian.cardName(77));
        Assertions.assertEquals("0. The Fool", english.cardName(0));
        Assertions.assertEquals("XXI. The World", english.cardName(21));
        Assertions.assertEquals("King of Swords", english.cardName(77));
        Assertions.assertNotEquals(russian.dailyPrediction(0), english.dailyPrediction(0));
        Assertions.assertNotEquals(russian.userPrediction(0), english.userPrediction(0));
        Assertions.assertNotEquals(russian.predictionX3(0, 0), english.predictionX3(0, 0));
    }

    @Test
    void standardCatalogMapsDailyFixturesForAllSeventyEightCardsAndMajorSubsetForBothLanguages() throws IOException {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            TarotCatalog catalog = TarotCatalog.standard(language);
            List<CardData> cards = actualCards(language);
            List<DailyPrediction> daily = actualDaily(language);
            List<TextPrediction> question = actualText(language, "predictions/question.json");
            List<ThreeCardPrediction> threeCard = actualThreeCards(language);

            Assertions.assertEquals(78, cards.size());
            Assertions.assertEquals(78, daily.size());
            Assertions.assertEquals(78, question.size());
            Assertions.assertEquals(78, threeCard.size());
            for (CardData card : cards) {
                Assertions.assertEquals(card.name(), catalog.cardName(card.id()));
            }
            for (DailyPrediction entry : daily) {
                Assertions.assertEquals(3, entry.variants().size());
                Assertions.assertEquals(3, new HashSet<>(entry.variants()).size());
                Assertions.assertEquals(entry.variants(), catalog.dailyPredictionVariants(entry.id()));
                Assertions.assertEquals(entry.variants().getFirst(), catalog.dailyPrediction(entry.id()));
                for (int variantIndex = 0; variantIndex < entry.variants().size(); variantIndex++) {
                    DailyPredictionVariant variant = entry.variants().get(variantIndex);
                    Assertions.assertFalse(variant.energy().isBlank());
                    Assertions.assertFalse(variant.attention().isBlank());
                    Assertions.assertFalse(variant.advice().isBlank());
                    Assertions.assertFalse(variant.possibilities().isBlank());
                    Assertions.assertFalse(variant.lesson().isBlank());
                    Assertions.assertEquals(variant, catalog.dailyPrediction(entry.id(), variantIndex));
                }
            }
            for (int majorId = 0; majorId < 22; majorId++) {
                Assertions.assertEquals(3, catalog.dailyPredictionVariants(majorId).size());
                Assertions.assertEquals(daily.get(majorId).variants(), catalog.dailyPredictionVariants(majorId));
            }
            for (TextPrediction entry : question) {
                Assertions.assertEquals(3, entry.variants().size());
                Assertions.assertEquals(entry.variants(), catalog.userPredictionVariants(entry.id()));
                Assertions.assertEquals(entry.variants().getFirst(), catalog.userPrediction(entry.id()));
            }
            for (ThreeCardPrediction entry : threeCard) {
                Assertions.assertEquals(entry.past(), catalog.predictionX3Variants(entry.id(), 0));
                Assertions.assertEquals(entry.present(), catalog.predictionX3Variants(entry.id(), 1));
                Assertions.assertEquals(entry.future(), catalog.predictionX3Variants(entry.id(), 2));
                Assertions.assertEquals(entry.past().getFirst(), catalog.predictionX3(entry.id(), 0));
                Assertions.assertEquals(entry.present().getFirst(), catalog.predictionX3(entry.id(), 1));
                Assertions.assertEquals(entry.future().getFirst(), catalog.predictionX3(entry.id(), 2));
            }
        }

        TarotCatalog russian = TarotCatalog.standard(InterfaceLanguage.RU);
        DailyPredictionVariant russianFool = russian.dailyPrediction(0);
        Assertions.assertEquals("Свежий ветер перемен и лёгкая открытость всему новому.", russianFool.energy());
        Assertions.assertTrue(russianFool.attention().startsWith("Не путай смелость с безрассудством"));
        Assertions.assertFalse(russianFool.energy().startsWith("·"));
        Assertions.assertTrue(russian.predictionX3(0, 0).startsWith("Прошлое: Начало"));

        TarotCatalog english = TarotCatalog.standard(InterfaceLanguage.EN);
        DailyPredictionVariant englishFool = english.dailyPrediction(0);
        Assertions.assertEquals("A fresh wind of change and an open, curious heart.", englishFool.energy());
        Assertions.assertTrue(english.userPrediction(0).startsWith("Every undertaking carries an apparent risk"));
        Assertions.assertFalse(englishFool.energy().startsWith("·"));
        Assertions.assertTrue(english.predictionX3(0, 0).startsWith("Past: A beginning made from pure impulse"));
    }

    @Test
    void catalogOfExposesProvidedFixtureEntries() throws IOException {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            List<CardData> cards = actualCards(language);
            List<DailyPrediction> daily = actualDaily(language);
            List<TextPrediction> question = actualText(language, "predictions/question.json");
            List<ThreeCardPrediction> threeCards = actualThreeCards(language);

            TarotCatalog catalog = TarotCatalog.of(cards, daily, question, threeCards);

            CardData card = cards.get(5);
            Assertions.assertEquals(card.name(), catalog.cardName(5));
            Assertions.assertEquals(daily.get(5).variants(), catalog.dailyPredictionVariants(5));
            Assertions.assertEquals(daily.get(5).variants().getFirst(), catalog.dailyPrediction(5));
            Assertions.assertEquals(question.get(5).variants(), catalog.userPredictionVariants(5));
            Assertions.assertEquals(question.get(5).variants().getFirst(), catalog.userPrediction(5));
            Assertions.assertEquals(threeCards.get(5).past(), catalog.predictionX3Variants(5, 0));
            Assertions.assertEquals(threeCards.get(5).present(), catalog.predictionX3Variants(5, 1));
            Assertions.assertEquals(threeCards.get(5).future(), catalog.predictionX3Variants(5, 2));
        }
    }

    @Test
    void rejectsWrongCardCountsAndMissingMajorSubset() throws IOException {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            List<CardData> cards = actualCards(language);
            cards.removeLast();
            assertInvalid(
                    cards,
                    actualDaily(language),
                    actualText(language, "predictions/question.json"),
                    actualThreeCards(language)
            );

            cards = actualCards(language);
            List<DailyPrediction> daily = actualDaily(language);
            daily.removeLast();
            assertInvalid(cards, daily, actualText(language, "predictions/question.json"), actualThreeCards(language));

            cards = actualCards(language);
            daily = actualDaily(language);
            daily.remove(21);
            assertInvalid(cards, daily, actualText(language, "predictions/question.json"), actualThreeCards(language));

            cards = actualCards(language);
            daily = actualDaily(language);
            List<TextPrediction> question = actualText(language, "predictions/question.json");
            question.removeLast();
            assertInvalid(cards, daily, question, actualThreeCards(language));

            cards = actualCards(language);
            daily = actualDaily(language);
            question = actualText(language, "predictions/question.json");
            List<ThreeCardPrediction> threeCards = actualThreeCards(language);
            threeCards.removeLast();
            assertInvalid(cards, daily, question, threeCards);
        }
    }

    @Test
    void rejectsNullListsAndEntries() throws IOException {
        List<CardData> cards = actualCards(InterfaceLanguage.RU);
        List<DailyPrediction> daily = actualDaily(InterfaceLanguage.RU);
        List<TextPrediction> question = actualText(InterfaceLanguage.RU, "predictions/question.json");
        List<ThreeCardPrediction> threeCards = actualThreeCards(InterfaceLanguage.RU);

        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(null, daily, question, threeCards));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(cards, null, question, threeCards));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(cards, daily, null, threeCards));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(cards, daily, question, null));

        List<CardData> nullCard = actualCards(InterfaceLanguage.RU);
        nullCard.set(0, null);
        assertInvalid(nullCard, daily, question, threeCards);

        List<DailyPrediction> nullDaily = actualDaily(InterfaceLanguage.RU);
        nullDaily.set(0, null);
        assertInvalid(cards, nullDaily, question, threeCards);

        List<TextPrediction> nullQuestion = actualText(InterfaceLanguage.RU, "predictions/question.json");
        nullQuestion.set(0, null);
        assertInvalid(cards, daily, nullQuestion, threeCards);

        List<ThreeCardPrediction> nullThreeCard = actualThreeCards(InterfaceLanguage.RU);
        nullThreeCard.set(0, null);
        assertInvalid(cards, daily, question, nullThreeCard);
    }

    @Test
    void rejectsDuplicateAndOutOfRangeIds() throws IOException {
        List<CardData> duplicateCards = actualCards(InterfaceLanguage.RU);
        duplicateCards.set(1, new CardData(0, duplicateCards.get(1).name()));
        assertInvalid(
                duplicateCards,
                actualDaily(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<CardData> badCards = actualCards(InterfaceLanguage.RU);
        badCards.set(0, new CardData(-1, badCards.get(0).name()));
        assertInvalid(
                badCards,
                actualDaily(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<DailyPrediction> duplicateDaily = actualDaily(InterfaceLanguage.RU);
        duplicateDaily.set(1, new DailyPrediction(0, duplicateDaily.get(1).variants()));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                duplicateDaily,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<DailyPrediction> badDaily = actualDaily(InterfaceLanguage.RU);
        badDaily.set(0, new DailyPrediction(78, badDaily.get(0).variants()));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                badDaily,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<TextPrediction> duplicateQuestion = actualText(InterfaceLanguage.RU, "predictions/question.json");
        duplicateQuestion.set(1, new TextPrediction(0, duplicateQuestion.get(1).variants()));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualDaily(InterfaceLanguage.RU),
                duplicateQuestion,
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<ThreeCardPrediction> duplicateThreeCards = actualThreeCards(InterfaceLanguage.RU);
        ThreeCardPrediction secondThreeCard = duplicateThreeCards.get(1);
        duplicateThreeCards.set(
                1,
                new ThreeCardPrediction(0, secondThreeCard.past(), secondThreeCard.present(), secondThreeCard.future())
        );
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualDaily(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                duplicateThreeCards
        );

        List<ThreeCardPrediction> badThreeCards = actualThreeCards(InterfaceLanguage.RU);
        ThreeCardPrediction firstThreeCard = badThreeCards.get(0);
        badThreeCards.set(
                0,
                new ThreeCardPrediction(78, firstThreeCard.past(), firstThreeCard.present(), firstThreeCard.future())
        );
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualDaily(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                badThreeCards
        );
    }

    @Test
    void rejectsBlankTextsAndMissingDailyFields() throws IOException {
        List<CardData> badCards = actualCards(InterfaceLanguage.RU);
        badCards.set(0, new CardData(0, " "));
        assertInvalid(
                badCards,
                actualDaily(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<DailyPrediction> blankEnergy = actualDaily(InterfaceLanguage.RU);
        replaceFirstVariant(blankEnergy, new DailyPredictionVariant(" ", "b", "c", "d", "e"));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                blankEnergy,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );
        List<DailyPrediction> blankAttention = actualDaily(InterfaceLanguage.RU);
        replaceFirstVariant(blankAttention, new DailyPredictionVariant("a", " ", "c", "d", "e"));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                blankAttention,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );
        List<DailyPrediction> blankAdvice = actualDaily(InterfaceLanguage.RU);
        replaceFirstVariant(blankAdvice, new DailyPredictionVariant("a", "b", null, "d", "e"));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                blankAdvice,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );
        List<DailyPrediction> blankPossibilities = actualDaily(InterfaceLanguage.RU);
        replaceFirstVariant(blankPossibilities, new DailyPredictionVariant("a", "b", "c", " ", "e"));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                blankPossibilities,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );
        List<DailyPrediction> blankLesson = actualDaily(InterfaceLanguage.RU);
        replaceFirstVariant(blankLesson, new DailyPredictionVariant("a", "b", "c", "d", ""));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                blankLesson,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<TextPrediction> badQuestion = actualText(InterfaceLanguage.RU, "predictions/question.json");
        badQuestion.set(0, new TextPrediction(0, List.of("", "second", "third")));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualDaily(InterfaceLanguage.RU),
                badQuestion,
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<ThreeCardPrediction> badThreeCards = actualThreeCards(InterfaceLanguage.RU);
        ThreeCardPrediction firstThreeCard = badThreeCards.get(0);
        badThreeCards.set(
                0,
                new ThreeCardPrediction(
                        0,
                        firstThreeCard.past(),
                        firstThreeCard.present(),
                        List.of("future", " ", "other")
                )
        );
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualDaily(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                badThreeCards
        );
    }

    @Test
    void rejectsInvalidVariantCountsNullVariantsAndIndistinguishableDailyVariants() throws IOException {
        List<CardData> cards = actualCards(InterfaceLanguage.RU);
        List<TextPrediction> question = actualText(InterfaceLanguage.RU, "predictions/question.json");
        List<ThreeCardPrediction> threeCards = actualThreeCards(InterfaceLanguage.RU);

        List<DailyPrediction> twoDailyVariants = actualDaily(InterfaceLanguage.RU);
        DailyPrediction firstDaily = twoDailyVariants.get(0);
        twoDailyVariants.set(0, new DailyPrediction(0, firstDaily.variants().subList(0, 2)));
        assertInvalid(cards, twoDailyVariants, question, threeCards);

        List<DailyPrediction> nullDailyVariants = actualDaily(InterfaceLanguage.RU);
        nullDailyVariants.set(0, new DailyPrediction(0, null));
        assertInvalid(cards, nullDailyVariants, question, threeCards);

        List<DailyPrediction> nullDailyVariant = actualDaily(InterfaceLanguage.RU);
        DailyPrediction firstDailyWithNull = nullDailyVariant.get(0);
        nullDailyVariant.set(
                0,
                new DailyPrediction(
                        0,
                        Arrays.asList(firstDailyWithNull.variants().get(0), null, firstDailyWithNull.variants().get(2))
                )
        );
        assertInvalid(cards, nullDailyVariant, question, threeCards);

        List<DailyPrediction> repeatedDailyVariants = actualDaily(InterfaceLanguage.RU);
        DailyPrediction firstRepeated = repeatedDailyVariants.get(0);
        repeatedDailyVariants.set(
                0,
                new DailyPrediction(
                        0,
                        List.of(
                                firstRepeated.variants().get(0),
                                firstRepeated.variants().get(1),
                                firstRepeated.variants().get(0)
                        )
                )
        );
        assertInvalid(cards, repeatedDailyVariants, question, threeCards);

        List<TextPrediction> twoVariantText = actualText(InterfaceLanguage.RU, "predictions/question.json");
        twoVariantText.set(0, new TextPrediction(0, List.of("one", "two")));
        assertInvalid(cards, actualDaily(InterfaceLanguage.RU), twoVariantText, threeCards);

        List<TextPrediction> fourVariantText = actualText(InterfaceLanguage.RU, "predictions/question.json");
        fourVariantText.set(0, new TextPrediction(0, List.of("one", "two", "three", "four")));
        assertInvalid(cards, actualDaily(InterfaceLanguage.RU), fourVariantText, threeCards);

        List<TextPrediction> nullQuestionVariant = actualText(InterfaceLanguage.RU, "predictions/question.json");
        nullQuestionVariant.set(0, new TextPrediction(0, null));
        assertInvalid(cards, actualDaily(InterfaceLanguage.RU), nullQuestionVariant, threeCards);

        List<ThreeCardPrediction> twoVariantThreeCards = actualThreeCards(InterfaceLanguage.RU);
        ThreeCardPrediction firstThreeCard = twoVariantThreeCards.get(0);
        twoVariantThreeCards.set(
                0,
                new ThreeCardPrediction(
                        0,
                        firstThreeCard.past().subList(0, 2),
                        firstThreeCard.present(),
                        firstThreeCard.future()
                )
        );
        assertInvalid(cards, actualDaily(InterfaceLanguage.RU), question, twoVariantThreeCards);

        List<ThreeCardPrediction> nullPresentThreeCards = actualThreeCards(InterfaceLanguage.RU);
        ThreeCardPrediction secondThreeCard = nullPresentThreeCards.get(0);
        nullPresentThreeCards.set(0, new ThreeCardPrediction(0, secondThreeCard.past(), null, secondThreeCard.future()));
        assertInvalid(cards, actualDaily(InterfaceLanguage.RU), question, nullPresentThreeCards);
    }

    @Test
    void rejectsUnknownCardIdsAndVariantIndices() throws IOException {
        TarotCatalog catalog = TarotCatalog.of(
                actualCards(InterfaceLanguage.RU),
                actualDaily(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualThreeCards(InterfaceLanguage.RU)
        );

        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.cardName(78));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.dailyPrediction(78));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.dailyPrediction(0, -1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.dailyPrediction(0, 3));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.userPrediction(78));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.predictionX3(0, 3));
    }

    private static void replaceFirstVariant(List<DailyPrediction> daily, DailyPredictionVariant replacement) {
        DailyPrediction first = daily.get(0);
        daily.set(0, new DailyPrediction(0, List.of(replacement, first.variants().get(1), first.variants().get(2))));
    }

    private static void assertInvalid(
            List<CardData> cards,
            List<DailyPrediction> daily,
            List<TextPrediction> question,
            List<ThreeCardPrediction> threeCards
    ) {
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(cards, daily, question, threeCards));
    }

    private static List<CardData> actualCards(InterfaceLanguage language) throws IOException {
        return new ArrayList<>(loadList(language, "cards.json", new TypeToken<List<CardData>>() {
        }.getType()));
    }

    private static List<DailyPrediction> actualDaily(InterfaceLanguage language) throws IOException {
        return new ArrayList<>(
                loadList(language, "predictions/daily.json", new TypeToken<List<DailyPrediction>>() {
                }.getType())
        );
    }

    private static List<TextPrediction> actualText(InterfaceLanguage language, String path) throws IOException {
        return new ArrayList<>(loadList(language, path, new TypeToken<List<TextPrediction>>() {
        }.getType()));
    }

    private static List<ThreeCardPrediction> actualThreeCards(InterfaceLanguage language) throws IOException {
        return new ArrayList<>(
                loadList(
                        language,
                        "predictions/three-card.json",
                        new TypeToken<List<ThreeCardPrediction>>() {
                        }.getType()
                )
        );
    }

    private static <T> List<T> loadList(InterfaceLanguage language, String relativePath, Type listType)
            throws IOException {
        String path = ResourcePaths.fixture(language.code(), relativePath);
        try (InputStream stream = Objects.requireNonNull(TarotCatalogTest.class.getResourceAsStream(path), path);
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)
        ) {
            return GSON.fromJson(reader, listType);
        }
    }
}
