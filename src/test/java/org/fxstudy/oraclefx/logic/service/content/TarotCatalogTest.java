package org.fxstudy.oraclefx.logic.service.content;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.card.CardData;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.TextPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.ThreeCardPrediction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarotCatalogTest {
    private static final Gson GSON = new Gson();
    private static final String FIXTURES = "/org/fxstudy/oraclefx/fixtures/";

    @Test
    void standardCatalogLoadsAndReusesSingleton() {
        TarotCatalog catalog = TarotCatalog.standard();

        Assertions.assertSame(catalog, TarotCatalog.standard());
        Assertions.assertEquals("0. ШУТ", catalog.cardName(0));
        Assertions.assertEquals("XXI. МИР", catalog.cardName(21));
        Assertions.assertEquals("Король Мечей", catalog.cardName(77));
    }

    @Test
    void standardCatalogMapsModesToActualFixtureFiles() throws IOException {
        TarotCatalog catalog = TarotCatalog.standard();
        List<CardData> cards = loadList("cards.json", new TypeToken<List<CardData>>() {
        }.getType());
        List<TextPrediction> fullOne =
                loadList("predictions/full-one.json", new TypeToken<List<TextPrediction>>() {
        }.getType());
        List<TextPrediction> question =
                loadList("predictions/question.json", new TypeToken<List<TextPrediction>>() {
        }.getType());
        List<MajorPrediction> major =
                loadList("predictions/major-one.json", new TypeToken<List<MajorPrediction>>() {
        }.getType());
        List<ThreeCardPrediction> threeCard =
                loadList("predictions/three-card.json", new TypeToken<List<ThreeCardPrediction>>() {
        }.getType());

        Assertions.assertEquals(78, cards.size());
        for (CardData card : cards) {
            Assertions.assertEquals(card.name(), catalog.cardName(card.id()));
        }
        for (TextPrediction entry : fullOne) {
            Assertions.assertEquals(entry.text(), catalog.prediction(entry.id()));
        }
        for (TextPrediction entry : question) {
            Assertions.assertEquals(entry.text(), catalog.userPrediction(entry.id()));
        }
        for (MajorPrediction entry : major) {
            Assertions.assertEquals(entry.energy() + "\n" + entry.action(), catalog.majorPrediction(entry.id()));
        }
        for (ThreeCardPrediction entry : threeCard) {
            Assertions.assertEquals(entry.past(), catalog.predictionX3(entry.id(), 0));
            Assertions.assertEquals(entry.present(), catalog.predictionX3(entry.id(), 1));
            Assertions.assertEquals(entry.future(), catalog.predictionX3(entry.id(), 2));
        }
        Assertions.assertEquals(
                "· Начни что-то новое без лишних раздумий. Удача на стороне смелых!",
                catalog.prediction(0)
        );
        Assertions.assertTrue(catalog.userPrediction(0).startsWith("Всякое начинание несёт в себе кажущийся риск"));
        Assertions.assertEquals(
                "· Энергия дня: Начало, спонтанность, доверие пути.\n"
                + "· Что делать: Позволь себе небольшую авантюру. Действуй не по плану. "
                + "Будь открыт неожиданностям — они принесут удачу.",
                catalog.majorPrediction(0)
        );
        Assertions.assertTrue(catalog.predictionX3(0, 0).startsWith("Прошлое: Начало"));
    }

    @Test
    void catalogOfExposesProvidedFixtureEntries() throws IOException {
        List<CardData> cards = actualCards();
        List<TextPrediction> full = actualText("predictions/full-one.json");
        List<TextPrediction> question = actualText("predictions/question.json");
        List<MajorPrediction> majors = actualMajors();
        List<ThreeCardPrediction> threeCards = actualThreeCards();

        TarotCatalog catalog = TarotCatalog.of(cards, full, question, majors, threeCards);

        CardData card = cards.get(5);
        Assertions.assertEquals(card.name(), catalog.cardName(5));
        Assertions.assertEquals(full.get(5).text(), catalog.prediction(5));
        Assertions.assertEquals(question.get(5).text(), catalog.userPrediction(5));
        Assertions.assertEquals(majors.get(5).energy() + "\n" + majors.get(5).action(), catalog.majorPrediction(5));
        Assertions.assertEquals(threeCards.get(5).past(), catalog.predictionX3(5, 0));
        Assertions.assertEquals(threeCards.get(5).present(), catalog.predictionX3(5, 1));
        Assertions.assertEquals(threeCards.get(5).future(), catalog.predictionX3(5, 2));
    }

    @Test
    void rejectsWrongCardCounts() throws IOException {
        List<CardData> cards = actualCards();
        cards.removeLast();
        assertInvalid(
                cards,
                actualText("predictions/full-one.json"),
                actualText("predictions/question.json"),
                actualMajors(),
                actualThreeCards()
        );

        cards = actualCards();
        List<TextPrediction> full = actualText("predictions/full-one.json");
        full.removeLast();
        assertInvalid(cards, full, actualText("predictions/question.json"), actualMajors(), actualThreeCards());

        cards = actualCards();
        full = actualText("predictions/full-one.json");
        List<TextPrediction> question = actualText("predictions/question.json");
        question.removeLast();
        assertInvalid(cards, full, question, actualMajors(), actualThreeCards());

        cards = actualCards();
        full = actualText("predictions/full-one.json");
        question = actualText("predictions/question.json");
        List<MajorPrediction> majors = actualMajors();
        majors.removeLast();
        assertInvalid(cards, full, question, majors, actualThreeCards());

        cards = actualCards();
        full = actualText("predictions/full-one.json");
        question = actualText("predictions/question.json");
        majors = actualMajors();
        List<ThreeCardPrediction> threeCards = actualThreeCards();
        threeCards.removeLast();
        assertInvalid(cards, full, question, majors, threeCards);
    }

    @Test
    void rejectsDuplicateAndOutOfRangeIds() throws IOException {
        List<CardData> duplicateCards = actualCards();
        duplicateCards.set(1, new CardData(0, duplicateCards.get(1).name()));
        assertInvalid(
                duplicateCards,
                actualText("predictions/full-one.json"),
                actualText("predictions/question.json"),
                actualMajors(),
                actualThreeCards()
        );

        List<CardData> badCards = actualCards();
        badCards.set(0, new CardData(-1, badCards.get(0).name()));
        assertInvalid(
                badCards,
                actualText("predictions/full-one.json"),
                actualText("predictions/question.json"),
                actualMajors(),
                actualThreeCards()
        );

        List<TextPrediction> duplicatePredictions = actualText("predictions/full-one.json");
        duplicatePredictions.set(1, new TextPrediction(0, duplicatePredictions.get(1).text()));
        assertInvalid(
                actualCards(),
                duplicatePredictions,
                actualText("predictions/question.json"),
                actualMajors(),
                actualThreeCards()
        );
    }

    @Test
    void rejectsBlankTexts() throws IOException {
        List<CardData> badCards = actualCards();
        badCards.set(0, new CardData(0, " "));
        assertInvalid(
                badCards,
                actualText("predictions/full-one.json"),
                actualText("predictions/question.json"),
                actualMajors(),
                actualThreeCards()
        );

        List<TextPrediction> badPredictions = actualText("predictions/full-one.json");
        badPredictions.set(0, new TextPrediction(0, ""));
        assertInvalid(
                actualCards(),
                badPredictions,
                actualText("predictions/question.json"),
                actualMajors(),
                actualThreeCards()
        );

        List<MajorPrediction> badMajors = actualMajors();
        badMajors.set(0, new MajorPrediction(0, badMajors.get(0).energy(), " "));
        assertInvalid(
                actualCards(),
                actualText("predictions/full-one.json"),
                actualText("predictions/question.json"),
                badMajors,
                actualThreeCards()
        );

        List<ThreeCardPrediction> badThreeCards = actualThreeCards();
        badThreeCards.set(
                0,
                new ThreeCardPrediction(0, badThreeCards.get(0).past(), badThreeCards.get(0).present(), " ")
        );
        assertInvalid(
                actualCards(),
                actualText("predictions/full-one.json"),
                actualText("predictions/question.json"),
                actualMajors(),
                badThreeCards
        );
    }

    @Test
    void rejectsUnknownCardIdsAndPositions() throws IOException {
        TarotCatalog catalog = TarotCatalog.of(
                actualCards(),
                actualText("predictions/full-one.json"),
                actualText("predictions/question.json"),
                actualMajors(),
                actualThreeCards()
        );

        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.cardName(78));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.majorPrediction(22));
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

    private static List<CardData> actualCards() throws IOException {
        return new ArrayList<>(loadList("cards.json", new TypeToken<List<CardData>>() {
        }.getType()));
    }

    private static List<TextPrediction> actualText(String path) throws IOException {
        return new ArrayList<>(loadList(path, new TypeToken<List<TextPrediction>>() {
        }.getType()));
    }

    private static List<MajorPrediction> actualMajors() throws IOException {
        return new ArrayList<>(
                loadList("predictions/major-one.json", new TypeToken<List<MajorPrediction>>() {
                }.getType())
        );
    }

    private static List<ThreeCardPrediction> actualThreeCards() throws IOException {
        return new ArrayList<>(
                loadList("predictions/three-card.json", new TypeToken<List<ThreeCardPrediction>>() {
                }.getType())
        );
    }

    private static <T> List<T> loadList(String relativePath, Type listType) throws IOException {
        String path = FIXTURES + relativePath;
        try (InputStream stream = Objects.requireNonNull(TarotCatalogTest.class.getResourceAsStream(path), path);
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)
        ) {
            return GSON.fromJson(reader, listType);
        }
    }
}
