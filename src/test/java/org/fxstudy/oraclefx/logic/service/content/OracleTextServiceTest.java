package org.fxstudy.oraclefx.logic.service.content;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleTextServiceTest {
    private static final Messages RUSSIAN = new Messages(InterfaceLanguage.RU);
    private static final Messages ENGLISH = new Messages(InterfaceLanguage.EN);
    private static final List<String> THREE_VARIANTS = List.of("first", "second", "third");

    @Test
    void loadReturnsActualOracleTextWithAllRussianContentFields() {
        OracleText text = OracleTextService.load(RUSSIAN);

        Assertions.assertEquals(
                "И вновь ты пришёл... Хочешь погадать о себе на старших Арканах или на всех картах сразу?",
                text.welcome()
        );
        Assertions.assertEquals(
                "Карты услышали тебя... Я начинаю медленно тасовать их... Я вижу результат...",
                text.intro()
        );
        Assertions.assertFalse(text.drawPrompt().isBlank());
        Assertions.assertFalse(text.promptForPosition(SpreadPosition.PAST).isBlank());
        Assertions.assertFalse(text.promptForPosition(SpreadPosition.PRESENT).isBlank());
        Assertions.assertFalse(text.promptForPosition(SpreadPosition.FUTURE).isBlank());
        Assertions.assertEquals("Прошлое", text.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Настоящее", text.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Будущее", text.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertFalse(text.reshufflePhrase().isBlank());
    }

    @Test
    void loadReturnsEnglishOracleTextForEnglishMessages() {
        OracleText text = OracleTextService.load(ENGLISH);

        Assertions.assertEquals(
                "You have come to me once again... Would you like a reading for yourself with the Major Arcana, "
                + "or with the entire deck?",
                text.welcome()
        );
        Assertions.assertTrue(text.intro().startsWith("The cards have heard you"));
        Assertions.assertEquals("Draw a card from the deck — let it reveal the truth to you...", text.drawPrompt());
        Assertions.assertEquals(
                "Choose the card of the past — it will tell you what brought you to this question...",
                text.promptForPosition(SpreadPosition.PAST)
        );
        Assertions.assertEquals(
                "Choose the card of the present — it will reveal what is happening in your life right now...",
                text.promptForPosition(SpreadPosition.PRESENT)
        );
        Assertions.assertEquals(
                "Choose the card of the future — it will show you what lies ahead...",
                text.promptForPosition(SpreadPosition.FUTURE)
        );
        Assertions.assertEquals("Past", text.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Present", text.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Future", text.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals(
                "The cards in the deck have run out — I am shuffling it anew...",
                text.reshufflePhrase()
        );
    }

    @Test
    void loadFromReturnsFallbackWithNonBlankContentWhenSourceFails() {
        OracleText text = OracleTextService.loadFrom(() -> {
            throw new IllegalStateException("broken oracle.json");
        }, RUSSIAN);

        Assertions.assertEquals(RUSSIAN.oracleError(), text.welcome());
        Assertions.assertEquals(RUSSIAN.oracleErrorHint(), text.intro());
        assertNonBlankContent(text);
    }

    @Test
    void fallbackUsesRequestedLanguageAndRemainsComplete() {
        for (Messages messages : new Messages[] {RUSSIAN, ENGLISH}) {
            OracleText text = OracleTextService.loadFrom(() -> {
                throw new IllegalStateException("broken oracle.json");
            }, messages);

            Assertions.assertEquals(messages.oracleError(), text.welcome());
            Assertions.assertEquals(messages.oracleErrorHint(), text.intro());
            assertNonBlankContent(text);
        }
    }

    @Test
    void loaderValidatesEveryOracleFieldAsNonBlank() {
        Assertions.assertDoesNotThrow(() -> TarotContentLoader.validateOracleText(validOracleText()));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.validateOracleText(null));

        OracleText valid = validOracleText();
        assertInvalid(oracleText(valid, null, valid.intro(), valid.drawPrompt(), valid.reshufflePhrase()));
        assertInvalid(oracleText(valid, valid.welcome(), "   ", valid.drawPrompt(), valid.reshufflePhrase()));
        assertInvalid(oracleText(valid, valid.welcome(), valid.intro(), "", valid.reshufflePhrase()));
        for (SpreadPosition position : SpreadPosition.values()) {
            assertInvalid(withPositionPrompt(valid, position, null));
            assertInvalid(withPositionPrompt(valid, position, " "));
            assertInvalid(withPositionLabel(valid, position, null));
            assertInvalid(withPositionLabel(valid, position, ""));
        }
        assertInvalid(oracleText(valid, valid.welcome(), valid.intro(), valid.drawPrompt(), null));
    }

    @Test
    void oracleTextJsonParsesThreeVariantsAndUsesFirstDeterministically() {
        OracleTextJson json = new OracleTextJson(
                List.of("welcome-1", "welcome-2", "welcome-3"),
                List.of("intro-1", "intro-2", "intro-3"),
                List.of("draw-1", "draw-2", "draw-3"),
                List.of("past-1", "past-2", "past-3"),
                List.of("present-1", "present-2", "present-3"),
                List.of("future-1", "future-2", "future-3"),
                "Past label",
                "Present label",
                "Future label",
                List.of("reshuffle-1", "reshuffle-2", "reshuffle-3")
        );

        OracleText text = json.toOracleText();

        Assertions.assertEquals("welcome-1", text.welcome());
        Assertions.assertEquals("intro-1", text.intro());
        Assertions.assertEquals("draw-1", text.drawPrompt());
        Assertions.assertEquals("past-1", text.promptForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("present-1", text.promptForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("future-1", text.promptForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals("Past label", text.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Present label", text.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Future label", text.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals("reshuffle-1", text.reshufflePhrase());
    }

    @Test
    void oracleTextJsonRejectsMissingExtraAndBlankVariants() {
        assertInvalidJson(jsonWithWelcome(null));
        assertInvalidJson(jsonWithWelcome(List.of("only-one", "only-two")));
        assertInvalidJson(jsonWithWelcome(List.of("one", "two", "three", "four")));
        assertInvalidJson(jsonWithWelcome(List.of("one", " ", "three")));
        assertInvalidJson(jsonWithWelcome(Arrays.asList("one", null, "three")));

        OracleTextJson valid = validOracleJson();
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        null,
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        valid.intro(),
                        null,
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        null,
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        null,
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        null,
                        valid.pastLabel(),
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        valid.futureLabel(),
                        null
                )
        );
    }

    @Test
    void oracleTextJsonRejectsBlankLabels() {
        OracleTextJson valid = validOracleJson();
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        null,
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        " ",
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalidJson(
                new OracleTextJson(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        null,
                        valid.reshufflePhrase()
                )
        );
    }

    @Test
    void oracleTextIsNotPartOfCatalogLoading() {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            try (var stream =
                    TarotContentLoader.class
                .getResourceAsStream(ResourcePaths.fixture(language.code(), "text/oracle.json"))) {
                Assertions.assertNotNull(stream);
            } catch (Exception exception) {
                throw new AssertionError(exception);
            }
        }
    }

    private static OracleTextJson validOracleJson() {
        return new OracleTextJson(
                THREE_VARIANTS,
                THREE_VARIANTS,
                THREE_VARIANTS,
                THREE_VARIANTS,
                THREE_VARIANTS,
                THREE_VARIANTS,
                "past",
                "present",
                "future",
                THREE_VARIANTS
        );
    }

    private static OracleTextJson jsonWithWelcome(List<String> welcome) {
        OracleTextJson valid = validOracleJson();
        return new OracleTextJson(
                welcome,
                valid.intro(),
                valid.drawPrompt(),
                valid.pastPrompt(),
                valid.presentPrompt(),
                valid.futurePrompt(),
                valid.pastLabel(),
                valid.presentLabel(),
                valid.futureLabel(),
                valid.reshufflePhrase()
        );
    }

    private static void assertInvalidJson(OracleTextJson invalid) {
        Assertions.assertThrows(IllegalStateException.class, invalid::toOracleText);
    }

    private static void assertNonBlankContent(OracleText text) {
        Assertions.assertFalse(text.drawPrompt().isBlank());
        for (SpreadPosition position : SpreadPosition.values()) {
            Assertions.assertFalse(text.promptForPosition(position).isBlank());
            Assertions.assertFalse(text.labelForPosition(position).isBlank());
        }
        Assertions.assertFalse(text.reshufflePhrase().isBlank());
    }

    private static void assertInvalid(OracleText invalid) {
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.validateOracleText(invalid));
    }

    private static OracleText oracleText(
            OracleText valid,
            String welcome,
            String intro,
            String drawPrompt,
            String reshufflePhrase
    ) {
        return new OracleText(
                welcome,
                intro,
                drawPrompt,
                valid.positionPrompts(),
                valid.positionLabels(),
                reshufflePhrase
        );
    }

    private static OracleText withPositionPrompt(OracleText text, SpreadPosition position, String prompt) {
        EnumMap<SpreadPosition, String> prompts = new EnumMap<>(text.positionPrompts());
        prompts.put(position, prompt);
        return new OracleText(
                text.welcome(),
                text.intro(),
                text.drawPrompt(),
                prompts,
                text.positionLabels(),
                text.reshufflePhrase()
        );
    }

    private static OracleText withPositionLabel(OracleText text, SpreadPosition position, String label) {
        EnumMap<SpreadPosition, String> labels = new EnumMap<>(text.positionLabels());
        labels.put(position, label);
        return new OracleText(
                text.welcome(),
                text.intro(),
                text.drawPrompt(),
                text.positionPrompts(),
                labels,
                text.reshufflePhrase()
        );
    }

    private static OracleText validOracleText() {
        return new OracleText(
                "welcome",
                "intro",
                "draw",
                Map.of(
                        SpreadPosition.PAST,
                        "past prompt",
                        SpreadPosition.PRESENT,
                        "present prompt",
                        SpreadPosition.FUTURE,
                        "future prompt"
                ),
                Map.of(
                        SpreadPosition.PAST,
                        "past label",
                        SpreadPosition.PRESENT,
                        "present label",
                        SpreadPosition.FUTURE,
                        "future label"
                ),
                "reshuffle"
        );
    }
}
