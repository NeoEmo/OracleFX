package org.fxstudy.oraclefx.engine.sdk;

import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DescriptorContractTest {
    @Test
    void storesImmutableDeckDescriptorCollections() {
        List<CardDescriptor> cards = new ArrayList<>(List.of(card("card-0")));

        DeckDescriptor deck = new DeckDescriptor(
                "starter-deck",
                "Starter deck",
                "1.0.0",
                new AssetReference("decks/starter/back.png"),
                cards
        );
        cards.add(card("card-1"));

        Assertions.assertEquals("starter-deck", deck.id());
        Assertions.assertEquals("Starter deck", deck.name());
        Assertions.assertEquals("1.0.0", deck.contentVersion());
        Assertions.assertEquals(new AssetReference("decks/starter/back.png"), deck.backAsset());
        Assertions.assertEquals(List.of(card("card-0")), deck.cards());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> deck.cards().add(card("card-2")));
    }

    @Test
    void storesImmutableReadingDescriptorCollections() {
        List<String> deckIds = new ArrayList<>(List.of("starter-deck"));
        List<ReadingPositionDescriptor> positions =
                new ArrayList<>(List.of(new ReadingPositionDescriptor(0, "first", "First card")));

        ReadingDescriptor reading =
                new ReadingDescriptor("single-card", "Single card", "1.0.0", "1.0.0", deckIds, positions);
        deckIds.add("another-deck");
        positions.add(new ReadingPositionDescriptor(1, "second", "Second card"));

        Assertions.assertEquals("single-card", reading.id());
        Assertions.assertEquals("Single card", reading.name());
        Assertions.assertEquals("1.0.0", reading.contentVersion());
        Assertions.assertEquals("1.0.0", reading.layoutVersion());
        Assertions.assertEquals(List.of("starter-deck"), reading.supportedDeckIds());
        Assertions.assertEquals(List.of(new ReadingPositionDescriptor(0, "first", "First card")), reading.positions());
        Assertions.assertEquals(1, reading.cardCount());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> reading.supportedDeckIds().add("deck"));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> reading.positions().clear());
    }

    @Test
    void rejectsNullComponents() {
        Assertions.assertThrows(NullPointerException.class, () -> new AssetReference(null));
        Assertions.assertThrows(NullPointerException.class, () -> new CardDescriptor(
                null,
                "Card",
                new AssetReference("cards/card.png")
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new CardDescriptor(
                "card-0",
                null,
                new AssetReference("cards/card.png")
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new CardDescriptor("card-0", "Card", null));
        Assertions.assertThrows(NullPointerException.class, () -> new DeckDescriptor(
                null,
                "Deck",
                "1.0.0",
                new AssetReference("back.png"),
                List.of(card("card-0"))
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new DeckDescriptor(
                "deck",
                "Deck",
                "1.0.0",
                new AssetReference("back.png"),
                null
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingPositionDescriptor(0, null, "Position"));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingDescriptor(
                "reading",
                "Reading",
                null,
                "1.0.0",
                List.of("deck"),
                List.of(new ReadingPositionDescriptor(0, "first", "First"))
        ));
    }

    @Test
    void publicContractsDoNotReferenceUiControllerPreferencesOrLogicTypes() {
        List<Class<?>> contracts = List.of(
                AssetReference.class,
                CardDescriptor.class,
                DeckDescriptor.class,
                ReadingPositionDescriptor.class,
                ReadingDescriptor.class,
                DescriptorValidationException.class,
                DescriptorValidator.class
        );

        for (Class<?> contract : contracts) {
            assertUsesOnlySdkOrJdkTypes(contract);
        }
    }

    private static void assertUsesOnlySdkOrJdkTypes(Class<?> contract) {
        if (contract.isRecord()) {
            for (RecordComponent component : contract.getRecordComponents()) {
                assertAllowedType(contract, component.getType());
            }
        }
        for (Method method : contract.getDeclaredMethods()) {
            assertAllowedType(contract, method.getReturnType());
            for (Class<?> parameterType : method.getParameterTypes()) {
                assertAllowedType(contract, parameterType);
            }
        }
    }

    private static void assertAllowedType(Class<?> contract, Class<?> type) {
        String typeName = type.getName();
        boolean isJdkType = typeName.startsWith("java.") || typeName.startsWith("javax.");
        boolean isSdkType = typeName.startsWith("org.fxstudy.oraclefx.engine.sdk.");
        boolean allowedPrimitive = type.isPrimitive() || type.isArray() && isAllowedArrayType(type);
        Assertions.assertTrue(isJdkType || isSdkType || allowedPrimitive, () -> contract.getSimpleName()
                + " depends on forbidden type "
                + typeName);
    }

    private static boolean isAllowedArrayType(Class<?> type) {
        return isAllowedType(type.getComponentType());
    }

    private static boolean isAllowedType(Class<?> type) {
        String typeName = type.getName();
        return type.isPrimitive()
                || typeName.startsWith("java.")
                || typeName.startsWith("javax.")
                || typeName.startsWith("org.fxstudy.oraclefx.engine.sdk.");
    }

    private static CardDescriptor card(String id) {
        return new CardDescriptor(id, "Card " + id, new AssetReference("cards/" + id + ".png"));
    }
}
