package org.fxstudy.oraclefx.logic.service.game;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.prediction.VariantIndices;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoComposition;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.content.YesNoComposer;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.export.ReadingTextFormatter;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryEntry;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryView;
import org.fxstudy.oraclefx.logic.service.history.ReadingKind;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class YesNoReadingIntegrationTest {
    private static final Messages RUSSIAN = new Messages(InterfaceLanguage.RU);
    private static final Messages ENGLISH = new Messages(InterfaceLanguage.EN);
    private static final Instant FIXED_TIME = Instant.parse("2026-12-27T10:15:30Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_TIME, ZoneOffset.UTC);
    @TempDir
    Path tempDir;

    @Test
    void routesYesNoReadingForBothDecksThroughRegistryAndComposesFromH2Content() throws Exception {
        YesNoContentRepository repository = repository();
        for (DeckKind deckKind : DeckKind.values()) {
            TarotService service = new TarotService(new Random(11L), InterfaceLanguage.RU, repository);
            SpreadSession session = service.startReading(ReadingId.YES_NO, deckKind);

            Assertions.assertEquals(deckKind, session.deckKind());
            Assertions.assertEquals(ReadingId.YES_NO, session.readingId().orElseThrow());
            Assertions.assertEquals(3, session.totalPositions());
            Assertions.assertFalse(session.isQuestion());
            Assertions.assertFalse(session.hasAutoShuffled());

            List<Card> cards = drawAll(session);
            Reading reading = session.complete();
            Assertions.assertEquals(cards, reading.cards());
            Assertions.assertEquals(1, reading.variantIndices().size());
            List<Integer> cardIds = cards.stream().map(Card::id).toList();
            int variantIndex = reading.variantIndices().at(0);
            Assertions.assertEquals(YesNoComposer.variantIndexFor(cardIds), variantIndex);
            Assertions.assertTrue(variantIndex >= 0 && variantIndex < 3);
            if (deckKind == DeckKind.MAJOR_ARCANA) {
                Assertions.assertTrue(cards.stream().allMatch(MajorArcana.class::isInstance));
            }
            YesNoComposition expected =
                    new YesNoComposer().compose(repository.content(InterfaceLanguage.RU), cardIds, variantIndex);
            Assertions.assertEquals(expected.fullText(), reading.prediction());
            Assertions.assertEquals(
                    cards
                        .stream()
                        .map(service::cardName)
                        .reduce((left, right) -> left + "\n\n" + right)
                        .orElseThrow(),
                    reading.cardsText()
            );
            Assertions.assertEquals(service.totalCardCount(deckKind) - 3, service.remainingCardCount(deckKind));
        }
    }

    @Test
    void determinesVariantDeterministicallyFromOrderedTripleRegardlessOfSeed() throws Exception {
        YesNoContentRepository repository = repository();
        TarotService first = new TarotService(new Random(42L), InterfaceLanguage.RU, repository);
        TarotService second = new TarotService(new Random(42L), InterfaceLanguage.RU, repository);
        Set<Integer> observedVariants = new HashSet<>();
        for (int readingIndex = 0; readingIndex < 12; readingIndex++) {
            SpreadSession firstSession = first.startReading(ReadingId.YES_NO, DeckKind.FULL);
            SpreadSession secondSession = second.startReading(ReadingId.YES_NO, DeckKind.FULL);
            drawAll(firstSession);
            drawAll(secondSession);
            Reading firstReading = firstSession.complete();
            Reading secondReading = secondSession.complete();
            List<Integer> cardIds = firstReading.cards().stream().map(Card::id).toList();
            int expectedVariant = YesNoComposer.variantIndexFor(cardIds);
            Assertions.assertEquals(expectedVariant, firstReading.variantIndices().at(0));
            Assertions.assertEquals(expectedVariant, secondReading.variantIndices().at(0));
            Assertions.assertEquals(firstReading, secondReading);
            observedVariants.add(expectedVariant);
        }
        Assertions.assertTrue(observedVariants.size() > 1, "разные тройки должны видеть разные варианты");
        Assertions.assertTrue(observedVariants
            .stream()
            .allMatch(index -> index >= 0 && index < 3));
    }

    @Test
    void languageSwitchRelocalizesCompletedAndIncompleteYesNoReadings() throws Exception {
        YesNoContentRepository repository = repository();
        TarotService service = new TarotService(new Random(7L), InterfaceLanguage.RU, repository);
        SpreadSession completedSession = service.startReading(ReadingId.YES_NO, DeckKind.FULL);
        drawAll(completedSession);
        Reading russianReading = completedSession.complete();
        int variantIndex = russianReading.variantIndices().at(0);
        List<Integer> cardIds = russianReading.cards().stream().map(Card::id).toList();
        YesNoComposition expectedEnglish =
                new YesNoComposer().compose(repository.content(InterfaceLanguage.EN), cardIds, variantIndex);

        Reading englishReading = service.relocalize(completedSession, ENGLISH).orElseThrow();

        Assertions.assertEquals(russianReading.cards(), englishReading.cards());
        Assertions.assertEquals(russianReading.variantIndices(), englishReading.variantIndices());
        Assertions.assertEquals(expectedEnglish.fullText(), englishReading.prediction());
        Assertions.assertNotEquals(russianReading.prediction(), englishReading.prediction());
        Assertions.assertTrue(englishReading.prediction().contains("Outcome: "));
        Assertions.assertEquals(InterfaceLanguage.EN, service.language());
        Assertions.assertEquals(
                repository.content(InterfaceLanguage.EN).labels().yesLabel(),
                service.yesNoLabels(InterfaceLanguage.EN).yesLabel()
        );

        SpreadSession incompleteSession = service.startReading(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA);
        Card firstCard = incompleteSession.drawNext();
        service.setLanguage(InterfaceLanguage.EN);
        Assertions.assertTrue(service.relocalize(incompleteSession, ENGLISH).isEmpty());
        incompleteSession.drawNext();
        incompleteSession.drawNext();
        Reading englishIncomplete = incompleteSession.complete();
        int incompleteVariant = englishIncomplete.variantIndices().at(0);
        Assertions.assertEquals(
                new YesNoComposer()
                    .compose(
                            repository.content(InterfaceLanguage.EN),
                            englishIncomplete.cards().stream().map(Card::id).toList(),
                            incompleteVariant
                    )
                    .fullText(),
                englishIncomplete.prediction()
        );
        Assertions.assertEquals(firstCard, englishIncomplete.cards().getFirst());
    }

    @Test
    void restoresYesNoReadingFromHistoryWithReadingIdSnapshotAndLanguage() throws Exception {
        YesNoContentRepository repository = repository();
        TarotService service = new TarotService(new Random(19L), InterfaceLanguage.RU, repository);
        SpreadSession session = service.startReading(ReadingId.YES_NO, DeckKind.FULL);
        drawAll(session);
        Reading russianReading = session.complete();
        ReadingHistoryService history = new ReadingHistoryService(tempDir.resolve("history.json"), FIXED_CLOCK);
        ReadingHistoryEntry entry = history.recordCompletedReading(
                ReadingKind.SPREAD,
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.empty(),
                russianReading,
                InterfaceLanguage.RU,
                Optional.of(ReadingId.YES_NO)
        );

        Assertions.assertEquals(Optional.of(ReadingId.YES_NO), entry.readingId());
        Assertions.assertEquals(russianReading.prediction(), entry.predictionSnapshot());
        ReadingHistoryService restarted = new ReadingHistoryService(tempDir.resolve("history.json"), FIXED_CLOCK);
        ReadingHistoryEntry reloaded = restarted.entries().getFirst();
        Assertions.assertEquals(entry, reloaded);
        Assertions.assertEquals(Optional.of(ReadingId.YES_NO), reloaded.readingId());

        ReadingHistoryView englishView = restarted.viewOf(reloaded, service, ENGLISH);
        int variantIndex = russianReading.variantIndices().at(0);
        List<Integer> cardIds = russianReading.cards().stream().map(Card::id).toList();
        YesNoComposition expectedEnglish =
                new YesNoComposer().compose(repository.content(InterfaceLanguage.EN), cardIds, variantIndex);
        Assertions.assertFalse(englishView.predictionFromSnapshot());
        Assertions.assertEquals(expectedEnglish.fullText(), englishView.prediction());
        Assertions.assertTrue(englishView.cardsText().contains("\n\n"));

        String exported =
                new ReadingTextFormatter(ZoneOffset.UTC).format(russianReading, Optional.empty(), FIXED_TIME, RUSSIAN);
        Assertions.assertTrue(exported.contains("Карты: "));
        Assertions.assertTrue(exported.endsWith(russianReading.prediction()));
        Assertions.assertTrue(exported.contains("Итог: "));
        Assertions.assertTrue(exported.contains("Рекомендация\n"));
    }

    @Test
    void historyReadsLegacyEntriesWithoutReadingIdAndRestoresYesNoViaNewApi() throws Exception {
        YesNoContentRepository repository = repository();
        TarotService service = new TarotService(new Random(23L), InterfaceLanguage.RU, repository);
        Path historyFile = tempDir.resolve("legacy-history.json");
        Files.writeString(
                historyFile,
                """
                {
                  "version": 1,
                  "entries": [
                    {
                      "timestamp": "2026-12-27T10:15:30Z",
                      "kind": "SPREAD",
                      "deckKind": "FULL",
                      "spreadSize": "THREE",
                      "question": null,
                      "cardIds": [0, 1, 2],
                      "variantIndices": [0],
                      "prediction": "Старый снимок",
                      "snapshotLanguage": "RU"
                    }
                  ]
                }
                """,
                StandardCharsets.UTF_8
        );
        ReadingHistoryEntry legacy = new ReadingHistoryService(historyFile, FIXED_CLOCK).entries().getFirst();
        Assertions.assertTrue(legacy.readingId().isEmpty());
        Assertions.assertTrue(new ReadingHistoryService(historyFile, FIXED_CLOCK)
            .entries()
            .getFirst()
            .readingId()
            .isEmpty()
        );

        Assertions.assertEquals(1, YesNoComposer.variantIndexFor(List.of(0, 1, 2)));
        Reading restored = service.restoreReading(
                Optional.of(ReadingId.YES_NO),
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.empty(),
                List.of(0, 1, 2),
                VariantIndices.of(2),
                ENGLISH
        );
        Assertions.assertEquals(VariantIndices.of(2), restored.variantIndices());
        Assertions.assertEquals(
                new YesNoComposer().compose(repository.content(InterfaceLanguage.EN), List.of(0, 1, 2), 2).fullText(),
                restored.prediction()
        );
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                Optional.of(ReadingId.YES_NO),
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.empty(),
                List.of(0),
                VariantIndices.of(1),
                ENGLISH
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                Optional.of(ReadingId.YES_NO),
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.of("Вопрос"),
                List.of(0, 1, 2),
                VariantIndices.of(1),
                ENGLISH
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                Optional.of(ReadingId.YES_NO),
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.empty(),
                List.of(0, 1, 2),
                VariantIndices.of(3),
                ENGLISH
        ));
    }

    private YesNoContentRepository repository() {
        return YesNoContentRepository.embedded(tempDir.resolve("content.mv.db"));
    }

    private static List<Card> drawAll(SpreadSession session) {
        ArrayList<Card> cards = new ArrayList<>(session.totalPositions());
        while (!session.isComplete()) {
            cards.add(session.drawNext());
        }
        return List.copyOf(cards);
    }
}
