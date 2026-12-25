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
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.card.CardData;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPredictionVariant;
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
        Assertions.assertNotEquals(russian.prediction(0), english.prediction(0));
        Assertions.assertNotEquals(russian.userPrediction(0), english.userPrediction(0));
        Assertions.assertNotEquals(russian.majorPrediction(0), english.majorPrediction(0));
        Assertions.assertNotEquals(russian.predictionX3(0, 0), english.predictionX3(0, 0));
    }

    @Test
    void standardCatalogMapsModesToActualFixtureFilesForBothLanguages() throws IOException {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            TarotCatalog catalog = TarotCatalog.standard(language);
            List<CardData> cards = actualCards(language);
            List<TextPrediction> fullOne = actualText(language, "predictions/full-one.json");
            List<TextPrediction> question = actualText(language, "predictions/question.json");
            List<MajorPrediction> major = actualMajors(language);
            List<ThreeCardPrediction> threeCard = actualThreeCards(language);

            Assertions.assertEquals(78, cards.size());
            Assertions.assertEquals(78, fullOne.size());
            Assertions.assertEquals(78, question.size());
            Assertions.assertEquals(22, major.size());
            Assertions.assertEquals(78, threeCard.size());
            for (CardData card : cards) {
                Assertions.assertEquals(card.name(), catalog.cardName(card.id()));
            }
            for (TextPrediction entry : fullOne) {
                Assertions.assertEquals(3, entry.variants().size());
                Assertions.assertEquals(entry.variants(), catalog.predictionVariants(entry.id()));
                Assertions.assertEquals(entry.variants().getFirst(), catalog.prediction(entry.id()));
            }
            for (TextPrediction entry : question) {
                Assertions.assertEquals(3, entry.variants().size());
                Assertions.assertEquals(entry.variants(), catalog.userPredictionVariants(entry.id()));
                Assertions.assertEquals(entry.variants().getFirst(), catalog.userPrediction(entry.id()));
            }
            for (MajorPrediction entry : major) {
                Assertions.assertEquals(3, entry.variants().size());
                Assertions.assertEquals(entry.variants(), catalog.majorPredictionVariants(entry.id()));
                for (int variantIndex = 0; variantIndex < entry.variants().size(); variantIndex++) {
                    MajorPredictionVariant variant = entry.variants().get(variantIndex);
                    Assertions.assertEquals(
                            variant.energy() + "\n" + variant.action(),
                            catalog.majorPrediction(entry.id(), variantIndex)
                    );
                }
                Assertions.assertEquals(
                        entry.variants().getFirst().energy() + "\n" + entry.variants().getFirst().action(),
                        catalog.majorPrediction(entry.id())
                );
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
        Assertions.assertEquals(
                "· Начни что-то новое без лишних раздумий. Удача на стороне смелых!",
                russian.prediction(0)
        );
        Assertions.assertTrue(russian.userPrediction(0).startsWith("Всякое начинание несёт в себе кажущийся риск"));
        Assertions.assertEquals(
                "· Энергия дня: Начало, спонтанность, доверие пути.\n"
                + "· Что делать: Позволь себе небольшую авантюру. Действуй не по плану. "
                + "Будь открыт неожиданностям — они принесут удачу.",
                russian.majorPrediction(0)
        );
        Assertions.assertTrue(russian.predictionX3(0, 0).startsWith("Прошлое: Начало"));

        TarotCatalog english = TarotCatalog.standard(InterfaceLanguage.EN);
        Assertions.assertEquals(
                "· Start something new without overthinking it. Fortune favors the bold!",
                english.prediction(0)
        );
        Assertions.assertTrue(english.userPrediction(0).startsWith("Every undertaking carries an apparent risk"));
        Assertions.assertEquals(
                "· Energy of the day: Beginning, spontaneity, trust in the path.\n"
                + "· What to do: Allow yourself a small adventure. Act without a plan. "
                + "Be open to surprises — they will bring good luck.",
                english.majorPrediction(0)
        );
        Assertions.assertTrue(english.predictionX3(0, 0).startsWith("Past: A beginning made from pure impulse"));
    }

    @Test
    void catalogOfExposesProvidedFixtureEntries() throws IOException {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            List<CardData> cards = actualCards(language);
            List<TextPrediction> full = actualText(language, "predictions/full-one.json");
            List<TextPrediction> question = actualText(language, "predictions/question.json");
            List<MajorPrediction> majors = actualMajors(language);
            List<ThreeCardPrediction> threeCards = actualThreeCards(language);

            TarotCatalog catalog = TarotCatalog.of(cards, full, question, majors, threeCards);

            CardData card = cards.get(5);
            Assertions.assertEquals(card.name(), catalog.cardName(5));
            Assertions.assertEquals(full.get(5).variants(), catalog.predictionVariants(5));
            Assertions.assertEquals(full.get(5).variants().getFirst(), catalog.prediction(5));
            Assertions.assertEquals(question.get(5).variants(), catalog.userPredictionVariants(5));
            Assertions.assertEquals(question.get(5).variants().getFirst(), catalog.userPrediction(5));
            Assertions.assertEquals(majors.get(5).variants(), catalog.majorPredictionVariants(5));
            Assertions.assertEquals(
                    majors.get(5).variants().getFirst().energy() + "\n" + majors
                        .get(5)
                        .variants()
                        .getFirst()
                        .action(),
                    catalog.majorPrediction(5)
            );
            Assertions.assertEquals(threeCards.get(5).past(), catalog.predictionX3Variants(5, 0));
            Assertions.assertEquals(threeCards.get(5).present(), catalog.predictionX3Variants(5, 1));
            Assertions.assertEquals(threeCards.get(5).future(), catalog.predictionX3Variants(5, 2));
        }
    }

    @Test
    void rejectsWrongCardCounts() throws IOException {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            List<CardData> cards = actualCards(language);
            cards.removeLast();
            assertInvalid(
                    cards,
                    actualText(language, "predictions/full-one.json"),
                    actualText(language, "predictions/question.json"),
                    actualMajors(language),
                    actualThreeCards(language)
            );

            cards = actualCards(language);
            List<TextPrediction> full = actualText(language, "predictions/full-one.json");
            full.removeLast();
            assertInvalid(
                    cards,
                    full,
                    actualText(language, "predictions/question.json"),
                    actualMajors(language),
                    actualThreeCards(language)
            );

            cards = actualCards(language);
            full = actualText(language, "predictions/full-one.json");
            List<TextPrediction> question = actualText(language, "predictions/question.json");
            question.removeLast();
            assertInvalid(cards, full, question, actualMajors(language), actualThreeCards(language));

            cards = actualCards(language);
            full = actualText(language, "predictions/full-one.json");
            question = actualText(language, "predictions/question.json");
            List<MajorPrediction> majors = actualMajors(language);
            majors.removeLast();
            assertInvalid(cards, full, question, majors, actualThreeCards(language));

            cards = actualCards(language);
            full = actualText(language, "predictions/full-one.json");
            question = actualText(language, "predictions/question.json");
            majors = actualMajors(language);
            List<ThreeCardPrediction> threeCards = actualThreeCards(language);
            threeCards.removeLast();
            assertInvalid(cards, full, question, majors, threeCards);
        }
    }

    @Test
    void rejectsNullListsAndEntries() throws IOException {
        List<CardData> cards = actualCards(InterfaceLanguage.RU);
        List<TextPrediction> full = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        List<TextPrediction> question = actualText(InterfaceLanguage.RU, "predictions/question.json");
        List<MajorPrediction> majors = actualMajors(InterfaceLanguage.RU);
        List<ThreeCardPrediction> threeCards = actualThreeCards(InterfaceLanguage.RU);

        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
                null,
                full,
                question,
                majors,
                threeCards
        ));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
                cards,
                null,
                question,
                majors,
                threeCards
        ));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
                cards,
                full,
                null,
                majors,
                threeCards
        ));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
                cards,
                full,
                question,
                null,
                threeCards
        ));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(cards, full, question, majors, null));

        List<CardData> nullCard = actualCards(InterfaceLanguage.RU);
        nullCard.set(0, null);
        assertInvalid(nullCard, full, question, majors, threeCards);

        List<TextPrediction> nullText = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        nullText.set(0, null);
        assertInvalid(cards, nullText, question, majors, threeCards);

        List<MajorPrediction> nullMajor = actualMajors(InterfaceLanguage.RU);
        nullMajor.set(0, null);
        assertInvalid(cards, full, question, nullMajor, threeCards);

        List<ThreeCardPrediction> nullThreeCard = actualThreeCards(InterfaceLanguage.RU);
        nullThreeCard.set(0, null);
        assertInvalid(cards, full, question, majors, nullThreeCard);
    }

    @Test
    void rejectsDuplicateAndOutOfRangeIds() throws IOException {
        List<CardData> duplicateCards = actualCards(InterfaceLanguage.RU);
        duplicateCards.set(1, new CardData(0, duplicateCards.get(1).name()));
        assertInvalid(
                duplicateCards,
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<CardData> badCards = actualCards(InterfaceLanguage.RU);
        badCards.set(0, new CardData(-1, badCards.get(0).name()));
        assertInvalid(
                badCards,
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<TextPrediction> duplicatePredictions = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        duplicatePredictions.set(1, new TextPrediction(0, duplicatePredictions.get(1).variants()));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                duplicatePredictions,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<TextPrediction> duplicateQuestion = actualText(InterfaceLanguage.RU, "predictions/question.json");
        duplicateQuestion.set(1, new TextPrediction(0, duplicateQuestion.get(1).variants()));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                duplicateQuestion,
                actualMajors(InterfaceLanguage.RU),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<MajorPrediction> duplicateMajors = actualMajors(InterfaceLanguage.RU);
        duplicateMajors.set(1, new MajorPrediction(0, duplicateMajors.get(1).variants()));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                duplicateMajors,
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<MajorPrediction> badMajors = actualMajors(InterfaceLanguage.RU);
        badMajors.set(0, new MajorPrediction(22, badMajors.get(0).variants()));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                badMajors,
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
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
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
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                badThreeCards
        );
    }

    @Test
    void rejectsBlankTexts() throws IOException {
        List<CardData> badCards = actualCards(InterfaceLanguage.RU);
        badCards.set(0, new CardData(0, " "));
        assertInvalid(
                badCards,
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<TextPrediction> badPredictions = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        badPredictions.set(0, new TextPrediction(0, List.of("", "second", "third")));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                badPredictions,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<TextPrediction> nullPredictionVariant = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        List<String> variantsWithNull = new ArrayList<>(nullPredictionVariant.get(0).variants());
        variantsWithNull.set(1, null);
        nullPredictionVariant.set(0, new TextPrediction(0, variantsWithNull));
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                nullPredictionVariant,
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<MajorPrediction> badMajors = actualMajors(InterfaceLanguage.RU);
        MajorPrediction firstMajor = badMajors.get(0);
        badMajors.set(
                0,
                new MajorPrediction(
                        0,
                        List.of(
                                firstMajor.variants().get(0),
                                new MajorPredictionVariant(" ", firstMajor.variants().get(1).action()),
                                firstMajor.variants().get(2)
                        )
                )
        );
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                badMajors,
                actualThreeCards(InterfaceLanguage.RU)
        );

        List<MajorPrediction> blankActionMajors = actualMajors(InterfaceLanguage.RU);
        MajorPrediction majorWithBlankAction = blankActionMajors.get(0);
        blankActionMajors.set(
                0,
                new MajorPrediction(
                        0,
                        List.of(
                                majorWithBlankAction.variants().get(0),
                                new MajorPredictionVariant(majorWithBlankAction.variants().get(1).energy(), " "),
                                majorWithBlankAction.variants().get(2)
                        )
                )
        );
        assertInvalid(
                actualCards(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                blankActionMajors,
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
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                badThreeCards
        );
    }

    @Test
    void rejectsInvalidVariantCountsAndNullVariants() throws IOException {
        List<CardData> cards = actualCards(InterfaceLanguage.RU);
        List<TextPrediction> full = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        List<TextPrediction> question = actualText(InterfaceLanguage.RU, "predictions/question.json");
        List<MajorPrediction> majors = actualMajors(InterfaceLanguage.RU);
        List<ThreeCardPrediction> threeCards = actualThreeCards(InterfaceLanguage.RU);

        List<TextPrediction> twoVariantText = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        twoVariantText.set(0, new TextPrediction(0, List.of("one", "two")));
        assertInvalid(cards, twoVariantText, question, majors, threeCards);

        List<TextPrediction> fourVariantText = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        fourVariantText.set(0, new TextPrediction(0, List.of("one", "two", "three", "four")));
        assertInvalid(cards, fourVariantText, question, majors, threeCards);

        List<TextPrediction> nullVariantText = actualText(InterfaceLanguage.RU, "predictions/full-one.json");
        nullVariantText.set(0, new TextPrediction(0, null));
        assertInvalid(cards, nullVariantText, question, majors, threeCards);

        List<MajorPrediction> twoVariantMajors = actualMajors(InterfaceLanguage.RU);
        twoVariantMajors.set(0, new MajorPrediction(0, twoVariantMajors.get(0).variants().subList(0, 2)));
        assertInvalid(cards, full, question, twoVariantMajors, threeCards);

        List<MajorPrediction> nullVariantMajors = actualMajors(InterfaceLanguage.RU);
        nullVariantMajors.set(0, new MajorPrediction(0, null));
        assertInvalid(cards, full, question, nullVariantMajors, threeCards);

        List<MajorPrediction> nullMajorEntry = actualMajors(InterfaceLanguage.RU);
        MajorPrediction firstMajor = nullMajorEntry.get(0);
        nullMajorEntry.set(
                0,
                new MajorPrediction(0, Arrays.asList(firstMajor.variants().get(0), null, firstMajor.variants().get(2)))
        );
        assertInvalid(cards, full, question, nullMajorEntry, threeCards);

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
        assertInvalid(cards, full, question, majors, twoVariantThreeCards);

        List<ThreeCardPrediction> nullPresentThreeCards = actualThreeCards(InterfaceLanguage.RU);
        ThreeCardPrediction secondThreeCard = nullPresentThreeCards.get(0);
        nullPresentThreeCards.set(0, new ThreeCardPrediction(0, secondThreeCard.past(), null, secondThreeCard.future()));
        assertInvalid(cards, full, question, majors, nullPresentThreeCards);
    }

    @Test
    void rejectsUnknownCardIdsAndPositions() throws IOException {
        TarotCatalog catalog = TarotCatalog.of(
                actualCards(InterfaceLanguage.RU),
                actualText(InterfaceLanguage.RU, "predictions/full-one.json"),
                actualText(InterfaceLanguage.RU, "predictions/question.json"),
                actualMajors(InterfaceLanguage.RU),
                actualThreeCards(InterfaceLanguage.RU)
        );

        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.cardName(78));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.prediction(78));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.userPrediction(78));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.majorPrediction(22));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.majorPrediction(0, -1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.majorPrediction(0, 3));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.predictionX3(0, 3));
    }

    private static void assertInvalid(
            List<CardData> cards,
            List<TextPrediction> full,
            List<TextPrediction> question,
            List<MajorPrediction> majors,
            List<ThreeCardPrediction> threeCards
    ) {
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
                cards,
                full,
                question,
                majors,
                threeCards
        ));
    }

    private static List<CardData> actualCards(InterfaceLanguage language) throws IOException {
        return new ArrayList<>(loadList(language, "cards.json", new TypeToken<List<CardData>>() {
        }.getType()));
    }

    private static List<TextPrediction> actualText(InterfaceLanguage language, String path) throws IOException {
        return new ArrayList<>(loadList(language, path, new TypeToken<List<TextPrediction>>() {
        }.getType()));
    }

    private static List<MajorPrediction> actualMajors(InterfaceLanguage language) throws IOException {
        return new ArrayList<>(
                loadList(language, "predictions/major-one.json", new TypeToken<List<MajorPrediction>>() {
                }.getType())
        );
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
