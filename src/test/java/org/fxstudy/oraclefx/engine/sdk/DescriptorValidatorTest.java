package org.fxstudy.oraclefx.engine.sdk;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DescriptorValidatorTest {
    @Test
    void acceptsMinimalValidDeckReadingAndCompatibility() {
        DeckDescriptor deck = validDeck();
        ReadingDescriptor reading = validReading();

        Assertions.assertDoesNotThrow(() -> DescriptorValidator.validateDeck(deck));
        Assertions.assertDoesNotThrow(() -> DescriptorValidator.validateReading(reading));
        Assertions.assertDoesNotThrow(() -> DescriptorValidator.validateCompatibility(deck, reading));
    }

    @Test
    void rejectsNullDescriptors() {
        Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateDeck(null));
        Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateReading(null));
        Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateCompatibility(
                null,
                validReading()
        ));
        Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateCompatibility(
                validDeck(),
                null
        ));
    }

    @Test
    void reportsAllIncompleteDeckFields() {
        DeckDescriptor deck = new DeckDescriptor(
                " ",
                "",
                "",
                new AssetReference(""),
                List.of(new CardDescriptor("", " ", new AssetReference(" ")))
        );

        DescriptorValidationException exception =
                Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateDeck(
                deck
        ));

        Assertions.assertTrue(exception.getMessage().contains("deck.id"));
        Assertions.assertTrue(exception.getMessage().contains("deck.name"));
        Assertions.assertTrue(exception.getMessage().contains("deck.contentVersion"));
        Assertions.assertTrue(exception.getMessage().contains("deck.backAsset"));
        Assertions.assertTrue(exception.getMessage().contains("deck.cards[0].id"));
        Assertions.assertTrue(exception.getMessage().contains("deck.cards[0].name"));
        Assertions.assertTrue(exception.getMessage().contains("deck.cards[0].faceAsset"));
        Assertions.assertTrue(exception.getMessage().contains("cards[0].id"));
    }

    @Test
    void rejectsEmptyDeckCardList() {
        DeckDescriptor deck =
                new DeckDescriptor("empty", "Empty deck", "1.0.0", new AssetReference("back.png"), List.of());

        DescriptorValidationException exception = assertDeckInvalid(deck);

        Assertions.assertTrue(exception.getMessage().contains("deck.cards"));
        Assertions.assertTrue(exception.getMessage().contains("пуст"));
    }

    @Test
    void rejectsDuplicateCardIdentifiers() {
        DeckDescriptor deck = new DeckDescriptor(
                "duplicate-deck",
                "Duplicate deck",
                "1.0.0",
                new AssetReference("back.png"),
                List.of(
                        new CardDescriptor("card-0", "First", new AssetReference("card-0.png")),
                        new CardDescriptor("card-0", "Second", new AssetReference("card-1.png"))
                )
        );

        DescriptorValidationException exception = assertDeckInvalid(deck);

        Assertions.assertTrue(exception.getMessage().contains("card-0"));
        Assertions.assertTrue(exception.getMessage().contains("повторяющийся"));
    }

    @Test
    void rejectsMalformedDeckIdentifierVersionAndAssetPaths() {
        DeckDescriptor deck = new DeckDescriptor(
                "deck id",
                "Deck",
                "version-one",
                new AssetReference("/absolute/back.png"),
                List.of(new CardDescriptor("bad/card", "Bad card", new AssetReference("../escape/card.png")))
        );

        DescriptorValidationException exception = assertDeckInvalid(deck);

        Assertions.assertTrue(exception.getMessage().contains("deck.id"));
        Assertions.assertTrue(exception.getMessage().contains("deck.contentVersion"));
        Assertions.assertTrue(exception.getMessage().contains("deck.backAsset"));
        Assertions.assertTrue(exception.getMessage().contains("deck.cards[0].id"));
        Assertions.assertTrue(exception.getMessage().contains("deck.cards[0].faceAsset"));
    }

    @Test
    void rejectsUnsafeOrNonRelativeAssetReferences() {
        List<String> invalidPaths = List.of(
                "",
                " ",
                "/leading-slash.png",
                "nested\\windows.png",
                "https://example.com/face.png",
                "C:/drive/face.png",
                "cards//face.png",
                "cards/./face.png",
                "cards/../face.png",
                "cards/"
        );

        for (String invalidPath : invalidPaths) {
            DeckDescriptor deck = new DeckDescriptor(
                    "path-deck",
                    "Path deck",
                    "1.0.0",
                    new AssetReference(invalidPath),
                    List.of(new CardDescriptor("card-0", "Card", new AssetReference("cards/card-0.png")))
            );

            DescriptorValidationException exception = assertDeckInvalid(deck);
            Assertions.assertTrue(exception.getMessage().contains("deck.backAsset"), () -> "Ожидалась ошибка пути для: "
                    + invalidPath);
        }
    }

    @Test
    void reportsAllIncompleteReadingFieldsWithoutPositions() {
        ReadingDescriptor reading = new ReadingDescriptor(" ", "", "", "", List.of(""), List.of());

        DescriptorValidationException exception = assertReadingInvalid(reading);

        Assertions.assertTrue(exception.getMessage().contains("reading.id"));
        Assertions.assertTrue(exception.getMessage().contains("reading.name"));
        Assertions.assertTrue(exception.getMessage().contains("reading.contentVersion"));
        Assertions.assertTrue(exception.getMessage().contains("reading.layoutVersion"));
        Assertions.assertTrue(exception.getMessage().contains("reading.supportedDeckIds[0]"));
        Assertions.assertTrue(exception.getMessage().contains("reading.positions"));
    }

    @Test
    void rejectsDuplicateAndInvalidPositionIdentifiers() {
        ReadingDescriptor reading = new ReadingDescriptor(
                "broken-reading",
                "Broken reading",
                "1.0.0",
                "1.0.0",
                List.of("starter-deck"),
                List.of(
                        new ReadingPositionDescriptor(0, "first", "First"),
                        new ReadingPositionDescriptor(1, "first", "Duplicate"),
                        new ReadingPositionDescriptor(2, " ", "")
                )
        );

        DescriptorValidationException exception = assertReadingInvalid(reading);

        Assertions.assertTrue(exception.getMessage().contains("reading.positions[1].id"));
        Assertions.assertTrue(exception.getMessage().contains("повторяющийся"));
        Assertions.assertTrue(exception.getMessage().contains("reading.positions[2].id"));
        Assertions.assertTrue(exception.getMessage().contains("reading.positions[2].name"));
    }

    @Test
    void rejectsInvalidAndDuplicatePositionIndexes() {
        ReadingDescriptor negativeIndex = new ReadingDescriptor(
                "negative-index",
                "Negative index",
                "1.0.0",
                "1.0.0",
                List.of("starter-deck"),
                List.of(new ReadingPositionDescriptor(-1, "first", "First"))
        );
        ReadingDescriptor outOfRange = new ReadingDescriptor(
                "out-of-range",
                "Out of range",
                "1.0.0",
                "1.0.0",
                List.of("starter-deck"),
                List.of(
                        new ReadingPositionDescriptor(0, "first", "First"),
                        new ReadingPositionDescriptor(2, "second", "Second")
                )
        );
        ReadingDescriptor duplicateIndex = new ReadingDescriptor(
                "duplicate-index",
                "Duplicate index",
                "1.0.0",
                "1.0.0",
                List.of("starter-deck"),
                List.of(
                        new ReadingPositionDescriptor(0, "first", "First"),
                        new ReadingPositionDescriptor(0, "second", "Second")
                )
        );

        Assertions.assertTrue(assertReadingInvalid(negativeIndex).getMessage().contains("positions[0].index"));
        Assertions.assertTrue(assertReadingInvalid(outOfRange).getMessage().contains("positions[1].index"));
        Assertions.assertTrue(assertReadingInvalid(duplicateIndex).getMessage().contains("повторяющийся индекс"));
    }

    @Test
    void rejectsInvalidAndDuplicateSupportedDeckIdentifiers() {
        ReadingDescriptor reading = new ReadingDescriptor(
                "deck-refs",
                "Deck refs",
                "1.0.0",
                "1.0.0",
                List.of("starter-deck", "starter-deck", "bad deck"),
                List.of(new ReadingPositionDescriptor(0, "first", "First"))
        );

        DescriptorValidationException exception = assertReadingInvalid(reading);

        Assertions.assertTrue(exception.getMessage().contains("supportedDeckIds[1]"));
        Assertions.assertTrue(exception.getMessage().contains("повторяющийся"));
        Assertions.assertTrue(exception.getMessage().contains("supportedDeckIds[2]"));
    }

    @Test
    void rejectsCompatibilityWhenReadingDoesNotSupportDeck() {
        ReadingDescriptor reading = new ReadingDescriptor(
                "other-reading",
                "Other reading",
                "1.0.0",
                "1.0.0",
                List.of("other-deck"),
                List.of(new ReadingPositionDescriptor(0, "first", "First"))
        );

        DescriptorValidationException exception = Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateCompatibility(
                validDeck(),
                reading
        ));

        Assertions.assertTrue(exception.getMessage().contains("starter-deck"));
        Assertions.assertTrue(exception.getMessage().contains("other-reading"));
    }

    @Test
    void rejectsCompatibilityWhenDeckHasTooFewCardsForReading() {
        ReadingDescriptor reading = new ReadingDescriptor(
                "three-card",
                "Three card",
                "1.0.0",
                "1.0.0",
                List.of("starter-deck"),
                List.of(
                        new ReadingPositionDescriptor(0, "first", "First"),
                        new ReadingPositionDescriptor(1, "second", "Second"),
                        new ReadingPositionDescriptor(2, "third", "Third")
                )
        );

        DescriptorValidationException exception = Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateCompatibility(
                validDeck(),
                reading
        ));

        Assertions.assertTrue(exception.getMessage().contains("three-card"));
        Assertions.assertTrue(exception.getMessage().contains("1"));
        Assertions.assertTrue(exception.getMessage().contains("3"));
    }

    @Test
    void combinesDeckReadingAndCompatibilityErrorsInSingleException() {
        DeckDescriptor deck = new DeckDescriptor(
                " ",
                "Deck",
                "1.0.0",
                new AssetReference("back.png"),
                List.of(new CardDescriptor("card-0", "Card", new AssetReference("card.png")))
        );
        ReadingDescriptor reading = new ReadingDescriptor(
                "reading",
                "Reading",
                "1.0.0",
                "1.0.0",
                List.of("starter-deck"),
                List.of(new ReadingPositionDescriptor(0, "first", "First"))
        );

        DescriptorValidationException exception = Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateCompatibility(
                deck,
                reading
        ));

        Assertions.assertTrue(exception.getMessage().contains("deck.id"));
        Assertions.assertFalse(exception.errors().isEmpty());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> exception.errors().add("extra"));
    }

    private static DescriptorValidationException assertDeckInvalid(DeckDescriptor deck) {
        return Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateDeck(deck));
    }

    private static DescriptorValidationException assertReadingInvalid(ReadingDescriptor reading) {
        return Assertions.assertThrows(DescriptorValidationException.class, () -> DescriptorValidator.validateReading(
                reading
        ));
    }

    private static DeckDescriptor validDeck() {
        return new DeckDescriptor(
                "starter-deck",
                "Starter deck",
                "1.0.0",
                new AssetReference("decks/starter/back.png"),
                List.of(new CardDescriptor("card-0", "The Fool", new AssetReference("decks/starter/cards/card-0.png")))
        );
    }

    private static ReadingDescriptor validReading() {
        return new ReadingDescriptor(
                "single-card",
                "Single card",
                "1.0.0",
                "1.0.0",
                List.of("starter-deck"),
                List.of(new ReadingPositionDescriptor(0, "first", "First card"))
        );
    }
}
