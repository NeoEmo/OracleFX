package org.fxstudy.oraclefx.logic.service.content;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingDefinition;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ReadingRegistryTest {
    @Test
    void standardRegistryContainsDailyThreeCardAndYesNoReadings() {
        ReadingRegistry registry = ReadingRegistry.standard();

        Assertions.assertEquals(
                List.of(ReadingId.DAILY, ReadingId.THREE_CARD, ReadingId.YES_NO),
                ids(registry.definitions())
        );

        ReadingDefinition daily = registry.require(ReadingId.DAILY);
        Assertions.assertEquals("daily", daily.readingId().code());
        Assertions.assertEquals(1, daily.cardCount());
        Assertions.assertEquals(List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA), daily.supportedDecks());
        Assertions.assertTrue(daily.isDeckSupported(DeckKind.FULL));
        Assertions.assertTrue(daily.isDeckSupported(DeckKind.MAJOR_ARCANA));

        ReadingDefinition threeCard = registry.require(ReadingId.THREE_CARD);
        Assertions.assertEquals("three_card", threeCard.readingId().code());
        Assertions.assertEquals(3, threeCard.cardCount());
        Assertions.assertEquals(List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA), threeCard.supportedDecks());

        ReadingDefinition yesNo = registry.require(ReadingId.YES_NO);
        Assertions.assertEquals("yes_no", yesNo.readingId().code());
        Assertions.assertEquals(3, yesNo.cardCount());
        Assertions.assertEquals(List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA), yesNo.supportedDecks());
        Assertions.assertTrue(yesNo.isDeckSupported(DeckKind.FULL));
        Assertions.assertTrue(yesNo.isDeckSupported(DeckKind.MAJOR_ARCANA));

        Assertions.assertEquals(ReadingId.DAILY, ReadingId.fromCode("daily"));
        Assertions.assertEquals(ReadingId.THREE_CARD, ReadingId.fromCode("three_card"));
        Assertions.assertEquals(ReadingId.YES_NO, ReadingId.fromCode("yes_no"));
    }

    @Test
    void definitionsHaveUniqueStableCodesAndMessageKeys() {
        Set<String> codes = new HashSet<>();
        Set<String> nameKeys = new HashSet<>();
        Set<String> shortKeys = new HashSet<>();
        for (ReadingId readingId : ReadingId.values()) {
            Assertions.assertFalse(readingId.code().isBlank(), readingId.name());
            Assertions.assertTrue(codes.add(readingId.code()), "дублируется код " + readingId.code());
            Assertions.assertFalse(readingId.nameMessageKey().isBlank(), readingId.name());
            Assertions.assertFalse(readingId.shortNameMessageKey().isBlank(), readingId.name());
            Assertions.assertTrue(nameKeys.add(readingId.nameMessageKey()), readingId.name());
            Assertions.assertTrue(shortKeys.add(readingId.shortNameMessageKey()), readingId.name());
        }
        Assertions.assertThrows(NullPointerException.class, () -> ReadingId.fromCode(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ReadingId.fromCode("unknown"));
    }

    @Test
    void customRegistryValidatesCompatibilityAgainstItsDefinitions() {
        ReadingRegistry onlyFullDaily =
                new ReadingRegistry(List.of(new ReadingDefinition(ReadingId.DAILY, 1, List.of(DeckKind.FULL))));

        Assertions.assertEquals(List.of(DeckKind.FULL), onlyFullDaily.supportedDecks(ReadingId.DAILY));
        Assertions.assertTrue(onlyFullDaily.isCompatible(ReadingId.DAILY, DeckKind.FULL));
        Assertions.assertFalse(onlyFullDaily.isCompatible(ReadingId.DAILY, DeckKind.MAJOR_ARCANA));
        Assertions.assertDoesNotThrow(() -> onlyFullDaily.requireCompatible(ReadingId.DAILY, DeckKind.FULL));
        Assertions.assertThrows(IllegalArgumentException.class, () -> onlyFullDaily.requireCompatible(
                ReadingId.DAILY,
                DeckKind.MAJOR_ARCANA
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> onlyFullDaily.require(ReadingId.THREE_CARD));
        Assertions.assertThrows(NullPointerException.class, () -> onlyFullDaily.require(null));
        Assertions.assertThrows(NullPointerException.class, () -> onlyFullDaily.requireCompatible(null, DeckKind.FULL));
        Assertions.assertThrows(NullPointerException.class, () -> onlyFullDaily.requireCompatible(ReadingId.DAILY, null));
    }

    @Test
    void registryRejectsInvalidDefinitions() {
        ReadingDefinition daily = new ReadingDefinition(ReadingId.DAILY, 1, List.of(DeckKind.FULL));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingRegistry(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingRegistry(List.of()));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingRegistry(List.of(daily, daily)));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingRegistry(List.of(daily, null)));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingDefinition(
                ReadingId.DAILY,
                0,
                List.of(DeckKind.FULL)
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingDefinition(
                ReadingId.DAILY,
                1,
                List.of()
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingDefinition(
                ReadingId.DAILY,
                1,
                List.of(DeckKind.FULL, DeckKind.FULL)
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingDefinition(ReadingId.DAILY, 1, null));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingDefinition(null, 1, List.of(DeckKind.FULL)));
    }

    private static List<ReadingId> ids(List<ReadingDefinition> definitions) {
        return definitions.stream().map(ReadingDefinition::readingId).toList();
    }
}
