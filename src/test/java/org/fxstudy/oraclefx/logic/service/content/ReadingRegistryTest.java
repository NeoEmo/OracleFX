package org.fxstudy.oraclefx.logic.service.content;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingContentSource;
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
        Assertions.assertEquals("daily", daily.id().code());
        Assertions.assertEquals(1, daily.cardCount());
        Assertions.assertEquals(List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA), daily.supportedDecks());
        Assertions.assertEquals(ReadingContentSource.JSON_FIXTURES, daily.contentSource());
        Assertions.assertTrue(daily.supports(DeckKind.FULL));
        Assertions.assertTrue(daily.supports(DeckKind.MAJOR_ARCANA));

        ReadingDefinition threeCard = registry.require(ReadingId.THREE_CARD);
        Assertions.assertEquals("three_card", threeCard.id().code());
        Assertions.assertEquals(3, threeCard.cardCount());
        Assertions.assertEquals(List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA), threeCard.supportedDecks());
        Assertions.assertEquals(ReadingContentSource.JSON_FIXTURES, threeCard.contentSource());

        ReadingDefinition yesNo = registry.require(ReadingId.YES_NO);
        Assertions.assertEquals("yes_no", yesNo.id().code());
        Assertions.assertEquals(3, yesNo.cardCount());
        Assertions.assertEquals(List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA), yesNo.supportedDecks());
        Assertions.assertEquals(ReadingContentSource.EMBEDDED_H2, yesNo.contentSource());
        Assertions.assertTrue(yesNo.supports(DeckKind.FULL));
        Assertions.assertTrue(yesNo.supports(DeckKind.MAJOR_ARCANA));

        Assertions.assertEquals(ReadingId.DAILY, ReadingId.fromCode("daily"));
        Assertions.assertEquals(ReadingId.THREE_CARD, ReadingId.fromCode("three_card"));
        Assertions.assertEquals(ReadingId.YES_NO, ReadingId.fromCode("yes_no"));
        Assertions.assertEquals(ReadingId.DAILY, registry.findIdByCode("daily").orElseThrow());
        Assertions.assertEquals(ReadingId.YES_NO, registry.findIdByCode("yes_no").orElseThrow());
    }

    @Test
    void definitionsHaveUniqueStableCodesAndMessageKeys() {
        Set<String> codes = new HashSet<>();
        Set<String> nameKeys = new HashSet<>();
        Set<String> shortKeys = new HashSet<>();
        for (ReadingId id : ReadingId.values()) {
            Assertions.assertFalse(id.code().isBlank(), id.name());
            Assertions.assertTrue(codes.add(id.code()), "дублируется код " + id.code());
            Assertions.assertFalse(id.nameMessageKey().isBlank(), id.name());
            Assertions.assertFalse(id.shortNameMessageKey().isBlank(), id.name());
            Assertions.assertTrue(nameKeys.add(id.nameMessageKey()), id.name());
            Assertions.assertTrue(shortKeys.add(id.shortNameMessageKey()), id.name());
        }
        Assertions.assertThrows(NullPointerException.class, () -> ReadingId.fromCode(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ReadingId.fromCode("unknown"));
    }

    @Test
    void customRegistryValidatesCompatibilityAgainstItsDefinitions() {
        ReadingRegistry onlyFullDaily = new ReadingRegistry(List.of(
                new ReadingDefinition(ReadingId.DAILY, 1, List.of(DeckKind.FULL), ReadingContentSource.JSON_FIXTURES)
        ));

        Assertions.assertEquals(List.of(DeckKind.FULL), onlyFullDaily.supportedDecks(ReadingId.DAILY));
        Assertions.assertTrue(onlyFullDaily.supports(ReadingId.DAILY, DeckKind.FULL));
        Assertions.assertFalse(onlyFullDaily.supports(ReadingId.DAILY, DeckKind.MAJOR_ARCANA));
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
        ReadingDefinition daily =
                new ReadingDefinition(ReadingId.DAILY, 1, List.of(DeckKind.FULL), ReadingContentSource.JSON_FIXTURES);
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingRegistry(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingRegistry(List.of()));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingRegistry(List.of(daily, daily)));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingRegistry(List.of(daily, null)));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingDefinition(
                ReadingId.DAILY,
                0,
                List.of(DeckKind.FULL),
                ReadingContentSource.JSON_FIXTURES
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingDefinition(
                ReadingId.DAILY,
                1,
                List.of(),
                ReadingContentSource.JSON_FIXTURES
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingDefinition(
                ReadingId.DAILY,
                1,
                List.of(DeckKind.FULL, DeckKind.FULL),
                ReadingContentSource.JSON_FIXTURES
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingDefinition(
                ReadingId.DAILY,
                1,
                List.of(DeckKind.FULL),
                null
        ));
    }

    private static List<ReadingId> ids(List<ReadingDefinition> definitions) {
        return definitions.stream().map(ReadingDefinition::id).toList();
    }
}
