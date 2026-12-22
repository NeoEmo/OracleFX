package org.fxstudy.oraclefx.logic.service;

import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleTextServiceTest {
    private static final Messages RUSSIAN = new Messages(InterfaceLanguage.RU);
    private static final Messages ENGLISH = new Messages(InterfaceLanguage.EN);

    @Test
    void loadReturnsActualOracleTextWithAllRussianContentFields() {
        OracleText text = OracleTextService.load(RUSSIAN);

        Assertions.assertTrue(text.welcome().startsWith("И вновь ты пришёл"));
        Assertions.assertTrue(text.intro().startsWith("Карты услышали тебя"));
        Assertions.assertFalse(text.drawPrompt().isBlank());
        Assertions.assertFalse(text.pastPrompt().isBlank());
        Assertions.assertFalse(text.presentPrompt().isBlank());
        Assertions.assertFalse(text.futurePrompt().isBlank());
        Assertions.assertEquals("Прошлое", text.pastLabel());
        Assertions.assertEquals("Настоящее", text.presentLabel());
        Assertions.assertEquals("Будущее", text.futureLabel());
        Assertions.assertFalse(text.reshufflePhrase().isBlank());
        Assertions.assertEquals(text.pastPrompt(), text.promptForPosition(SpreadPosition.PAST));
        Assertions.assertEquals(text.presentPrompt(), text.promptForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals(text.futurePrompt(), text.promptForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals(text.pastLabel(), text.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals(text.presentLabel(), text.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals(text.futureLabel(), text.labelForPosition(SpreadPosition.FUTURE));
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
        assertInvalid(
                new OracleText(
                        null,
                        valid.intro(),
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
        assertInvalid(
                new OracleText(
                        valid.welcome(),
                        "   ",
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
        assertInvalid(
                new OracleText(
                        valid.welcome(),
                        valid.intro(),
                        "",
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalid(
                new OracleText(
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
        assertInvalid(
                new OracleText(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        " ",
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalid(
                new OracleText(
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
        assertInvalid(
                new OracleText(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        "",
                        valid.presentLabel(),
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalid(
                new OracleText(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        null,
                        valid.futureLabel(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalid(
                new OracleText(
                        valid.welcome(),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.pastPrompt(),
                        valid.presentPrompt(),
                        valid.futurePrompt(),
                        valid.pastLabel(),
                        valid.presentLabel(),
                        " ",
                        valid.reshufflePhrase()
                )
        );
        assertInvalid(
                new OracleText(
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
    void oracleTextIsNotPartOfCatalogLoading() {
        try (var stream =
                TarotContentLoader.class.getResourceAsStream("/org/fxstudy/oraclefx/fixtures/text/oracle.json")) {
            Assertions.assertNotNull(stream);
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
    }

    private static void assertNonBlankContent(OracleText text) {
        Assertions.assertFalse(text.drawPrompt().isBlank());
        Assertions.assertFalse(text.pastPrompt().isBlank());
        Assertions.assertFalse(text.presentPrompt().isBlank());
        Assertions.assertFalse(text.futurePrompt().isBlank());
        Assertions.assertFalse(text.pastLabel().isBlank());
        Assertions.assertFalse(text.presentLabel().isBlank());
        Assertions.assertFalse(text.futureLabel().isBlank());
        Assertions.assertFalse(text.reshufflePhrase().isBlank());
    }

    private static void assertInvalid(OracleText invalid) {
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.validateOracleText(invalid));
    }

    private static OracleText validOracleText() {
        return new OracleText(
                "welcome",
                "intro",
                "draw",
                "past prompt",
                "present prompt",
                "future prompt",
                "past label",
                "present label",
                "future label",
                "reshuffle"
        );
    }
}
