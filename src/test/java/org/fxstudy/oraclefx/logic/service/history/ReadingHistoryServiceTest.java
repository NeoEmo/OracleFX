package org.fxstudy.oraclefx.logic.service.history;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.prediction.VariantIndices;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReadingHistoryServiceTest {
    private static final Instant FIXED_TIME = Instant.parse("2026-12-26T10:15:30Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_TIME, ZoneOffset.UTC);
    private static final Messages RUSSIAN = new Messages(InterfaceLanguage.RU);
    private static final Messages ENGLISH = new Messages(InterfaceLanguage.EN);
    @TempDir
    Path tempDir;

    @Test
    void recordsCompletedReadingWithTimeCardsIndicesSnapshotAndLanguage() {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        TarotService tarotService = new TarotService(new Random(7L));
        Reading reading = completeSpread(tarotService, DeckKind.FULL, SpreadSize.THREE);

        ReadingHistoryEntry entry = service.recordCompletedReading(
                ReadingKind.SPREAD,
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.empty(),
                reading,
                InterfaceLanguage.RU
        );

        Assertions.assertEquals(FIXED_TIME, entry.timestamp());
        Assertions.assertEquals(ReadingKind.SPREAD, entry.kind());
        Assertions.assertEquals(DeckKind.FULL, entry.deckKind());
        Assertions.assertEquals(SpreadSize.THREE, entry.spreadSize());
        Assertions.assertEquals(Optional.empty(), entry.question());
        Assertions.assertEquals(
                List.of(reading.cards().get(0).id(), reading.cards().get(1).id(), reading.cards().get(2).id()),
                entry.cardIds()
        );
        Assertions.assertEquals(reading.variantIndices(), entry.variantIndices());
        Assertions.assertEquals(reading.prediction(), entry.predictionSnapshot());
        Assertions.assertEquals(InterfaceLanguage.RU, entry.snapshotLanguage());
        Assertions.assertEquals(Optional.of(ReadingId.THREE_CARD), entry.readingId());
        Assertions.assertEquals(List.of(entry), service.entries());
        Assertions.assertTrue(Files.isRegularFile(historyFile));
    }

    @Test
    void recordsNewEntriesWithReadingIdAndPersistsItInHistoryJson() throws IOException {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        TarotService tarotService = new TarotService(new Random(7L));
        Reading daily = completeSpread(tarotService, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        Reading threeCard = completeSpread(tarotService, DeckKind.FULL, SpreadSize.THREE);
        Reading question = completeQuestion(tarotService, "Будет ли успех?", RUSSIAN);

        ReadingHistoryEntry dailyEntry = service.recordCompletedReading(
                ReadingKind.SPREAD,
                DeckKind.MAJOR_ARCANA,
                SpreadSize.ONE,
                Optional.empty(),
                daily,
                InterfaceLanguage.RU
        );
        ReadingHistoryEntry threeCardEntry = service.recordCompletedReading(
                ReadingKind.SPREAD,
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.empty(),
                threeCard,
                InterfaceLanguage.RU
        );
        ReadingHistoryEntry questionEntry = service.recordCompletedReading(
                ReadingKind.QUESTION,
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.of("Будет ли успех?"),
                question,
                InterfaceLanguage.RU
        );

        Assertions.assertEquals(Optional.of(ReadingId.DAILY), dailyEntry.readingId());
        Assertions.assertEquals(Optional.of(ReadingId.THREE_CARD), threeCardEntry.readingId());
        Assertions.assertEquals(Optional.empty(), questionEntry.readingId());

        String persisted = Files.readString(historyFile, StandardCharsets.UTF_8);
        Assertions.assertTrue(persisted.contains("\"readingId\": \"daily\""));
        Assertions.assertTrue(persisted.contains("\"readingId\": \"three_card\""));

        ReadingHistoryService restarted = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        Assertions.assertEquals(List.of(questionEntry, threeCardEntry, dailyEntry), restarted.entries());
    }

    @Test
    void readsLegacyHistoryWithoutReadingIdAndShowsSnapshotWithoutRestoringByNewFixtures() throws IOException {
        Path historyFile = tempDir.resolve("legacy-history.json");
        String legacyJson =
                """
                {
                  "version": 1,
                  "entries": [
                    {
                      "timestamp": "2026-12-26T10:15:30Z",
                      "kind": "SPREAD",
                      "deckKind": "FULL",
                      "spreadSize": "ONE",
                      "question": null,
                      "cardIds": [0],
                      "variantIndices": [0],
                      "prediction": "Старый снимок дневного гадания",
                      "snapshotLanguage": "RU"
                    }
                  ]
                }
                """;
        Files.writeString(historyFile, legacyJson, StandardCharsets.UTF_8);
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        ReadingHistoryEntry legacyEntry = service.entries().getFirst();
        Assertions.assertEquals(Optional.empty(), legacyEntry.readingId());
        Assertions.assertEquals("Старый снимок дневного гадания", legacyEntry.predictionSnapshot());

        TarotService tarotService = new TarotService(new Random(13L));
        ReadingHistoryView view = service.viewOf(legacyEntry, tarotService, ENGLISH);

        Assertions.assertTrue(view.predictionFromSnapshot());
        Assertions.assertEquals("Старый снимок дневного гадания", view.prediction());
        Assertions.assertEquals(TarotCatalog.standard(InterfaceLanguage.EN).cardName(0), view.cardsText());
        Assertions.assertNotEquals(
                ENGLISH.dailyPrediction(TarotCatalog.standard(InterfaceLanguage.EN).dailyPrediction(0, 0)),
                view.prediction()
        );
        ReadingHistoryView russianView = service.viewOf(legacyEntry, tarotService, RUSSIAN);
        Assertions.assertTrue(russianView.predictionFromSnapshot());
        Assertions.assertEquals("Старый снимок дневного гадания", russianView.prediction());
    }

    @Test
    void restoresNewDailyReadingOnAnotherLanguageByReadingIdForBothDecks() {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        for (DeckKind deckKind : DeckKind.values()) {
            TarotService russianTarot = new TarotService(new Random(19L));
            Reading russianReading = completeSpread(russianTarot, deckKind, SpreadSize.ONE);
            ReadingHistoryEntry entry = service.recordCompletedReading(
                    ReadingKind.SPREAD,
                    deckKind,
                    SpreadSize.ONE,
                    Optional.empty(),
                    russianReading,
                    InterfaceLanguage.RU
            );
            Assertions.assertEquals(Optional.of(ReadingId.DAILY), entry.readingId());

            ReadingHistoryView view = service.viewOf(entry, russianTarot, ENGLISH);

            int cardId = entry.cardIds().getFirst();
            int variantIndex = entry.variantIndices().at(0);
            TarotCatalog englishCatalog = TarotCatalog.standard(InterfaceLanguage.EN);
            DailyPredictionVariant englishVariant = englishCatalog.dailyPrediction(cardId, variantIndex);
            Assertions.assertFalse(view.predictionFromSnapshot());
            Assertions.assertEquals(ENGLISH.dailyPrediction(englishVariant), view.prediction());
            Assertions.assertEquals(englishCatalog.cardName(cardId), view.cardsText());
            Assertions.assertTrue(view.prediction().contains(ENGLISH.dailyEnergyLabel() + ": "));
            Assertions.assertTrue(view.prediction().contains(ENGLISH.dailyLessonLabel() + ": "));
            Assertions.assertNotEquals(russianReading.prediction(), view.prediction());
        }
    }

    @Test
    void survivesRestartWithoutDuplicatingEntries() {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        TarotService tarotService = new TarotService(new Random(11L));
        Reading reading = completeQuestion(tarotService, "Будет ли успех?", RUSSIAN);
        ReadingHistoryEntry first = service.recordCompletedReading(
                ReadingKind.QUESTION,
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.of("Будет ли успех?"),
                reading,
                InterfaceLanguage.RU
        );
        ReadingHistoryEntry second = manualQuestionEntry(1, 1_700_000_001L);
        service.add(second);

        ReadingHistoryService restarted = new ReadingHistoryService(historyFile, FIXED_CLOCK);

        Assertions.assertEquals(List.of(second, first), restarted.entries());
        Assertions.assertEquals(2, restarted.size());
    }

    @Test
    void limitsHistoryToLastHundredAndEvictsOldestWhileShowingNewestFirst() {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        for (int entryIndex = 0; entryIndex < 105; entryIndex++) {
            service.add(manualQuestionEntry(entryIndex, 1_700_000_000L + entryIndex));
        }

        List<ReadingHistoryEntry> entries = service.entries();

        Assertions.assertEquals(ReadingHistoryService.MAX_ENTRIES, entries.size());
        Assertions.assertEquals(service.size(), ReadingHistoryService.MAX_ENTRIES);
        Assertions.assertEquals("Ответ 104", entries.getFirst().predictionSnapshot());
        Assertions.assertEquals("Ответ 5", entries.getLast().predictionSnapshot());
        Assertions.assertTrue(entries
            .stream()
            .noneMatch(entry -> entry.predictionSnapshot().equals("Ответ 0")));

        ReadingHistoryService restarted = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        Assertions.assertEquals(entries, restarted.entries());
    }

    @Test
    void missingEmptyAndCorruptFilesGiveEmptyHistoryAndCanRecover() throws IOException {
        Path missingFile = tempDir.resolve("missing.json");
        Assertions.assertTrue(new ReadingHistoryService(missingFile, FIXED_CLOCK).entries().isEmpty());

        Path corruptFile = tempDir.resolve("corrupt.json");
        List<String> corruptContents = List.of(
                "",
                "   ",
                "{broken json",
                "[]",
                "{}",
                "{\"version\":999,\"entries\":[]}",
                "{\"version\":1,\"entries\":[{\"timestamp\":\"bad\"}]}",
                "{\"version\":1,\"entries\":[{\"timestamp\":\"2026-12-26T10:15:30Z\",\"kind\":\"QUESTION\","
                + "\"deckKind\":\"FULL\",\"spreadSize\":\"ONE\",\"question\":\"Вопрос\","
                + "\"cardIds\":[999],\"variantIndices\":[0],\"prediction\":\"Ответ\","
                + "\"snapshotLanguage\":\"RU\"}]}"
        );
        for (String content : corruptContents) {
            Files.writeString(corruptFile, content, StandardCharsets.UTF_8);
            ReadingHistoryService service = new ReadingHistoryService(corruptFile, FIXED_CLOCK);
            Assertions.assertTrue(service.entries().isEmpty(), "Содержимое должно давать пустую историю: " + content);
        }

        ReadingHistoryService recovered = new ReadingHistoryService(corruptFile, FIXED_CLOCK);
        ReadingHistoryEntry entry = manualQuestionEntry(1, 1_700_000_000L);
        recovered.add(entry);
        Assertions.assertEquals(List.of(entry), new ReadingHistoryService(corruptFile, FIXED_CLOCK).entries());
    }

    @Test
    void clearRemovesEntriesAndPersistsAcrossRestart() {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        service.add(manualQuestionEntry(1, 1_700_000_000L));
        service.add(manualQuestionEntry(2, 1_700_000_001L));

        service.clear();

        Assertions.assertTrue(service.entries().isEmpty());
        Assertions.assertEquals(0, service.size());
        Assertions.assertTrue(Files.isRegularFile(historyFile));
        Assertions.assertTrue(new ReadingHistoryService(historyFile, FIXED_CLOCK).entries().isEmpty());
    }

    @Test
    void viewRestoresQuestionOnAnotherLanguageWithoutCreatingDuplicates() {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        TarotService russianTarot = new TarotService(new Random(13L));
        Reading russianReading = completeQuestion(russianTarot, "Будет ли успех?", RUSSIAN);
        ReadingHistoryEntry entry = service.recordCompletedReading(
                ReadingKind.QUESTION,
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.of("Будет ли успех?"),
                russianReading,
                InterfaceLanguage.RU
        );
        TarotService englishTarot = new TarotService(new Random(13L));
        Reading englishReading = completeQuestion(englishTarot, "Будет ли успех?", ENGLISH);

        ReadingHistoryView view = service.viewOf(entry, russianTarot, ENGLISH);
        ReadingHistoryView repeatedView = service.viewOf(entry, russianTarot, ENGLISH);

        Assertions.assertEquals(Optional.empty(), entry.readingId());
        Assertions.assertFalse(view.predictionFromSnapshot());
        Assertions.assertNotEquals(entry.predictionSnapshot(), view.prediction());
        Assertions.assertEquals(englishReading.prediction(), view.prediction());
        Assertions.assertEquals(englishReading.cardsText(), view.cardsText());
        Assertions.assertEquals(view, repeatedView);
        Assertions.assertEquals(1, service.size());
        Assertions.assertEquals(List.of(entry), service.entries());
    }

    @Test
    void viewRestoresSpreadOnAnotherLanguage() {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        TarotService russianTarot = new TarotService(new Random(21L));
        Reading russianReading = completeSpread(russianTarot, DeckKind.FULL, SpreadSize.THREE);
        ReadingHistoryEntry entry = service.recordCompletedReading(
                ReadingKind.SPREAD,
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.empty(),
                russianReading,
                InterfaceLanguage.RU
        );
        TarotService englishTarot = new TarotService(new Random(21L), InterfaceLanguage.EN);
        Reading englishReading = completeSpread(englishTarot, DeckKind.FULL, SpreadSize.THREE);

        ReadingHistoryView view = service.viewOf(entry, russianTarot, ENGLISH);

        Assertions.assertEquals(Optional.of(ReadingId.THREE_CARD), entry.readingId());
        Assertions.assertFalse(view.predictionFromSnapshot());
        Assertions.assertEquals(englishReading.prediction(), view.prediction());
        Assertions.assertEquals(englishReading.cardsText(), view.cardsText());
        Assertions.assertTrue(view.cardsText().contains("\n\n"));
        Assertions.assertEquals(1, service.size());
    }

    @Test
    void viewFallsBackToSnapshotWhenStoredDataIsIncompatible() {
        Path historyFile = tempDir.resolve("history.json");
        ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);
        ReadingHistoryEntry incompatibleQuestion = new ReadingHistoryEntry(
                FIXED_TIME,
                ReadingKind.QUESTION,
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.of("Вопрос"),
                List.of(0),
                VariantIndices.of(99),
                "Сохранённый снимок",
                InterfaceLanguage.RU
        );
        TarotService tarotService = new TarotService(new Random(5L));

        ReadingHistoryView questionView = service.viewOf(incompatibleQuestion, tarotService, ENGLISH);

        Assertions.assertTrue(questionView.predictionFromSnapshot());
        Assertions.assertEquals("Сохранённый снимок", questionView.prediction());
        Assertions.assertEquals(tarotService.cardsText(List.of(0), InterfaceLanguage.EN), questionView.cardsText());

        ReadingHistoryEntry incompatibleSpread = new ReadingHistoryEntry(
                Instant.parse("2026-12-26T10:16:00Z"),
                ReadingKind.SPREAD,
                Optional.of(ReadingId.DAILY),
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.empty(),
                List.of(1),
                VariantIndices.of(99),
                "Снимок расклада",
                InterfaceLanguage.RU
        );

        ReadingHistoryView spreadView = service.viewOf(incompatibleSpread, tarotService, RUSSIAN);

        Assertions.assertTrue(spreadView.predictionFromSnapshot());
        Assertions.assertEquals("Снимок расклада", spreadView.prediction());
        Assertions.assertEquals(tarotService.cardsText(List.of(1), InterfaceLanguage.RU), spreadView.cardsText());
    }

    @Test
    void writeFailureDoesNotThrowOrLoseRecordedReading() throws IOException {
        Path directoryInsteadOfFile = tempDir.resolve("history-directory");
        Files.createDirectory(directoryInsteadOfFile);
        ReadingHistoryService service = new ReadingHistoryService(directoryInsteadOfFile, FIXED_CLOCK);
        TarotService tarotService = new TarotService(new Random(3L));
        Reading reading = completeSpread(tarotService, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);

        ReadingHistoryEntry entry = Assertions.assertDoesNotThrow(() -> service.recordCompletedReading(
                ReadingKind.SPREAD,
                DeckKind.MAJOR_ARCANA,
                SpreadSize.ONE,
                Optional.empty(),
                reading,
                InterfaceLanguage.RU
        ));

        Assertions.assertEquals(List.of(entry), service.entries());
        Assertions.assertTrue(Files.isDirectory(directoryInsteadOfFile));
    }

    @Test
    void resolveDefaultPathUsesOverridePlatformLocationsAndFallback() {
        Assertions.assertEquals(
                Path.of("C:/custom/history.json"),
                ReadingHistoryService.resolveDefaultPath(
                        "C:/custom/history.json",
                        "Windows 11",
                        "C:/Users/test/AppData/Roaming",
                        "/xdg",
                        "C:/Users/test"
                )
        );
        Assertions.assertEquals(
                Path.of("C:/Users/test/AppData/Roaming").resolve("OracleFX").resolve("history.json"),
                ReadingHistoryService.resolveDefaultPath(
                        null,
                        "Windows 11",
                        "C:/Users/test/AppData/Roaming",
                        "/xdg",
                        "C:/Users/test"
                )
        );
        Assertions.assertEquals(
                Path.of("/xdg").resolve("oraclefx").resolve("history.json"),
                ReadingHistoryService.resolveDefaultPath(" ", "Linux", null, "/xdg", "/home/test")
        );
        Assertions.assertEquals(
                Path.of("/home/test").resolve(".local").resolve("share").resolve("oraclefx").resolve("history.json"),
                ReadingHistoryService.resolveDefaultPath(null, "Linux", null, null, "/home/test")
        );
        Assertions.assertEquals(
                Path.of("C:/Users/test").resolve(".oraclefx").resolve("history.json"),
                ReadingHistoryService.resolveDefaultPath(null, "Windows 11", null, null, "C:/Users/test")
        );
        Assertions.assertEquals(
                Path.of(".oraclefx", "history.json"),
                ReadingHistoryService.resolveDefaultPath(null, "Windows 11", null, null, null)
        );
    }

    @Test
    void applicationDefaultsHonorsSystemPropertyOverride() {
        String previous = System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        Path overrideFile = tempDir.resolve("isolated-history.json");
        try {
            System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, overrideFile.toString());
            ReadingHistoryService service = ReadingHistoryService.applicationDefaults();
            Assertions.assertEquals(overrideFile, service.filePath());
        } finally {
            if (previous == null) {
                System.clearProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
            } else {
                System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, previous);
            }
        }
    }

    private static ReadingHistoryEntry manualQuestionEntry(int index, long epochSecond) {
        return new ReadingHistoryEntry(
                Instant.ofEpochSecond(epochSecond),
                ReadingKind.QUESTION,
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.of("Вопрос " + index),
                List.of(index % 78),
                VariantIndices.of(0),
                "Ответ " + index,
                InterfaceLanguage.RU
        );
    }

    private static Reading completeSpread(TarotService service, DeckKind deckKind, SpreadSize spreadSize) {
        SpreadSession session = service.startSpread(deckKind, spreadSize);
        while (!session.isComplete()) {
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
