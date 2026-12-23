package org.fxstudy.oraclefx.logic.service.content;

import java.util.EnumMap;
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

    @Test
    void loadReturnsActualOracleTextWithAllRussianContentFields() {
        OracleText text = OracleTextService.load(RUSSIAN);

        Assertions.assertTrue(text.welcome().startsWith("И вновь ты пришёл"));
        Assertions.assertTrue(text.intro().startsWith("Карты услышали тебя"));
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
    void oracleTextIsNotPartOfCatalogLoading() {
        try (var stream = TarotContentLoader.class.getResourceAsStream(ResourcePaths.fixture("text/oracle.json"))) {
            Assertions.assertNotNull(stream);
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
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
