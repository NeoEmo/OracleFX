package org.fxstudy.oraclefx.logic.service.export;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ReadingTextFormatterTest {
    private static final Instant FIXED_TIMESTAMP = Instant.parse("2026-12-26T10:15:30Z");
    private static final ZoneId UTC = ZoneOffset.UTC;
    private static final Messages RUSSIAN = new Messages(InterfaceLanguage.RU);
    private static final Messages ENGLISH = new Messages(InterfaceLanguage.EN);
    private static final long RANDOM_SEED = 42L;
    private final ReadingTextFormatter formatter = new ReadingTextFormatter(UTC);

    @Test
    void formatsQuestionReadingInRussian() {
        TarotService service = new TarotService(new Random(RANDOM_SEED));
        Reading reading = completeQuestion(service, "Будет ли успех?", RUSSIAN);

        String text = formatter.format(reading, Optional.of("Будет ли успех?"), FIXED_TIMESTAMP, RUSSIAN);

        String expected = String.join(
                "\n",
                "OracleFX — 26.12.2026 10:15",
                "Вопрос: Будет ли успех?",
                "Карты: " + reading.cardsText(),
                "Предсказание:",
                reading.prediction()
        );
        Assertions.assertEquals(expected, text);
    }

    @Test
    void formatsEnglishQuestionReadingWithLocalizedLabels() {
        TarotService service = new TarotService(new Random(RANDOM_SEED));
        Reading reading = completeQuestion(service, "Will it succeed?", ENGLISH);

        String text = formatter.format(reading, Optional.of("Will it succeed?"), FIXED_TIMESTAMP, ENGLISH);

        String expected = String.join(
                "\n",
                "OracleFX — 26.12.2026 10:15",
                "Question: Will it succeed?",
                "Cards: " + reading.cardsText(),
                "Prediction:",
                reading.prediction()
        );
        Assertions.assertEquals(expected, text);
    }

    @Test
    void formatsThreeCardFullDeckSpreadWithoutQuestion() {
        TarotService service = new TarotService(new Random(RANDOM_SEED));
        Reading reading = completeSpread(service, DeckKind.FULL, SpreadSize.THREE);

        String text = formatter.format(reading, Optional.empty(), FIXED_TIMESTAMP, RUSSIAN);

        String cardsLine = Arrays.stream(reading.cardsText().split("\n\n")).collect(Collectors.joining(", "));
        String expected = String.join(
                "\n",
                "OracleFX — 26.12.2026 10:15",
                "Карты: " + cardsLine,
                "Предсказание:",
                reading.prediction()
        );
        Assertions.assertEquals(expected, text);
        Assertions.assertFalse(text.contains("Вопрос:"));
    }

    @Test
    void formatsMajorArcanaDeckLocalizedForBothLanguages() {
        TarotService service = new TarotService(new Random(RANDOM_SEED));
        service.setLanguage(InterfaceLanguage.EN);
        Reading reading = completeSpread(service, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);

        String englishText = formatter.format(reading, Optional.empty(), FIXED_TIMESTAMP, ENGLISH);

        String englishCardName = reading.cardsText();
        service.setLanguage(InterfaceLanguage.EN);
        String expectedEnglishName = service.cardName(reading.cards().getFirst());
        Assertions.assertEquals(englishCardName, expectedEnglishName);
        String expectedEnglish = String.join(
                "\n",
                "OracleFX — 26.12.2026 10:15",
                "Cards: " + expectedEnglishName,
                "Prediction:",
                reading.prediction()
        );
        Assertions.assertEquals(expectedEnglish, englishText);

        service.setLanguage(InterfaceLanguage.RU);
        String russianCardName = service.cardName(reading.cards().getFirst());
        Assertions.assertNotEquals(englishCardName, russianCardName, "название карты локализуется");
        Reading russianReading = new Reading(reading.cards(), russianCardName, reading.prediction());
        String russianText = formatter.format(russianReading, Optional.empty(), FIXED_TIMESTAMP, RUSSIAN);
        Assertions.assertTrue(russianText.contains("\nКарты: " + russianCardName + "\n"));
        Assertions.assertTrue(russianText.endsWith("\nПредсказание:\n" + reading.prediction()));
    }

    @Test
    void omitsBlankQuestionAndTrimsProvidedQuestion() {
        TarotService service = new TarotService(new Random(RANDOM_SEED));
        Reading reading = completeSpread(service, DeckKind.FULL, SpreadSize.ONE);

        String withoutQuestion = formatter.format(reading, Optional.of("   "), FIXED_TIMESTAMP, RUSSIAN);
        Assertions.assertFalse(withoutQuestion.contains("Вопрос:"));

        String withQuestion = formatter.format(reading, Optional.of("  Есть ли путь?  "), FIXED_TIMESTAMP, RUSSIAN);
        Assertions.assertTrue(withQuestion.contains("\nВопрос: Есть ли путь?\n"));
    }

    @Test
    void formatsTimestampUsingFormatterZone() {
        TarotService service = new TarotService(new Random(RANDOM_SEED));
        Reading reading = completeSpread(service, DeckKind.FULL, SpreadSize.ONE);
        ReadingTextFormatter plusThree = new ReadingTextFormatter(ZoneOffset.ofHours(3));

        String text = plusThree.format(reading, Optional.empty(), FIXED_TIMESTAMP, RUSSIAN);

        Assertions.assertTrue(text.startsWith("OracleFX — 26.12.2026 13:15\n"));
    }

    @Test
    void formatsDailyReadingWithFiveLocalizedSectionsOnBothDecks() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);
        for (DeckKind deckKind : DeckKind.values()) {
            TarotService service = new TarotService(new Random(RANDOM_SEED));
            Reading russianReading = completeDaily(service, deckKind);
            int cardId = russianReading.cards().getFirst().id();
            int variantIndex = russianReading.variantIndices().at(0);
            DailyPredictionVariant russianVariant =
                    TarotCatalog.standard(InterfaceLanguage.RU).dailyPrediction(cardId, variantIndex);

            String russianText = formatter.format(russianReading, Optional.empty(), FIXED_TIMESTAMP, russian);
            String expectedRussian = String.join(
                    "\n",
                    "OracleFX — 26.12.2026 10:15",
                    "Карты: " + russianReading.cardsText(),
                    "Предсказание:",
                    russian.dailyPrediction(russianVariant)
            );
            Assertions.assertEquals(expectedRussian, russianText);
            Assertions.assertTrue(russianText.contains("\nЭнергия: " + russianVariant.energy() + "\n\n"));
            Assertions.assertTrue(russianText.contains("\nВнимание: " + russianVariant.attention() + "\n\n"));
            Assertions.assertTrue(russianText.contains("\nСовет: " + russianVariant.advice() + "\n\n"));
            Assertions.assertTrue(russianText.contains("\nВозможности: " + russianVariant.possibilities() + "\n\n"));
            Assertions.assertTrue(russianText.endsWith("\nУрок: " + russianVariant.lesson()));
            Assertions.assertFalse(russianVariant.energy().startsWith("·"));

            service.setLanguage(InterfaceLanguage.EN);
            Reading englishReading = completeDaily(service, deckKind);
            int englishCardId = englishReading.cards().getFirst().id();
            int englishVariantIndex = englishReading.variantIndices().at(0);
            DailyPredictionVariant englishVariant =
                    TarotCatalog.standard(InterfaceLanguage.EN).dailyPrediction(englishCardId, englishVariantIndex);
            String englishText = formatter.format(englishReading, Optional.empty(), FIXED_TIMESTAMP, english);
            String expectedEnglish = String.join(
                    "\n",
                    "OracleFX — 26.12.2026 10:15",
                    "Cards: " + englishReading.cardsText(),
                    "Prediction:",
                    english.dailyPrediction(englishVariant)
            );
            Assertions.assertEquals(expectedEnglish, englishText);
            Assertions.assertTrue(englishText.contains("\nEnergy: " + englishVariant.energy() + "\n\n"));
            Assertions.assertTrue(englishText.contains("\nAttention: " + englishVariant.attention() + "\n\n"));
            Assertions.assertTrue(englishText.contains("\nAdvice: " + englishVariant.advice() + "\n\n"));
            Assertions.assertTrue(englishText.contains("\nPossibilities: " + englishVariant.possibilities() + "\n\n"));
            Assertions.assertTrue(englishText.endsWith("\nLesson: " + englishVariant.lesson()));
        }
    }

    private static Reading completeDaily(TarotService service, DeckKind deckKind) {
        SpreadSession session = service.startReading(ReadingId.DAILY, deckKind);
        session.drawNext();
        return session.complete();
    }

    private static Reading completeSpread(TarotService service, DeckKind deckKind, SpreadSize spreadSize) {
        SpreadSession session = service.startSpread(deckKind, spreadSize);
        for (int drawn = 0; drawn < spreadSize.count(); drawn++) {
            session.drawNext();
        }
        return session.complete();
    }

    private static Reading completeQuestion(TarotService service, String question, Messages messages) {
        SpreadSession session = service.startQuestion(question, messages);
        session.drawNext();
        return session.complete();
    }
}
