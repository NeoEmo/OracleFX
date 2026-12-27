package org.fxstudy.oraclefx.logic.service.content;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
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
    void loadReturnsActualOracleTextVariantsWithAllRussianContentFields() {
        OracleTextService service = new OracleTextService(new FixedIndexRandom(0));
        OracleTextVariants text = service.variants(InterfaceLanguage.RU);

        Assertions.assertEquals(3, text.welcome().size());
        Assertions.assertEquals(
                "{name}, ты вновь пришёл... Хочешь погадать о себе на старших Арканах или на всех картах сразу?",
                text.welcome().getFirst()
        );
        for (String welcomeVariant : text.welcome()) {
            Assertions.assertTrue(welcomeVariant.contains("{name}"), "RU welcome: " + welcomeVariant);
        }
        Assertions.assertEquals(
                "Карты услышали тебя... Я начинаю медленно тасовать их... Я вижу результат...",
                service.intro(InterfaceLanguage.RU)
        );
        assertAllVariantsNonBlank(text);
        Assertions.assertEquals("Прошлое", text.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Настоящее", text.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Будущее", text.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals(
                "Вытяни карту из колоды — пусть она откроет тебе истину...",
                service.drawPrompt(InterfaceLanguage.RU)
        );
        Assertions.assertEquals(
                "Выбери карту прошлого — она поведает, что привело тебя к этому вопросу...",
                service.positionPrompt(InterfaceLanguage.RU, SpreadPosition.PAST)
        );
        Assertions.assertEquals(
                "Карты в колоде закончились — я перемешиваю её заново...",
                service.reshufflePhrase(InterfaceLanguage.RU)
        );
    }

    @Test
    void loadReturnsEnglishOracleTextVariantsForEnglishLanguage() {
        OracleTextService service = new OracleTextService(new FixedIndexRandom(0));
        OracleTextVariants text = service.variants(InterfaceLanguage.EN);

        Assertions.assertEquals(
                "{name}, you have come to me once again... Would you like a reading for yourself with the Major Arcana, "
                + "or with the entire deck?",
                service.welcome(InterfaceLanguage.EN)
        );
        for (String welcomeVariant : text.welcome()) {
            Assertions.assertTrue(welcomeVariant.contains("{name}"), "EN welcome: " + welcomeVariant);
        }
        Assertions.assertTrue(service.intro(InterfaceLanguage.EN).startsWith("The cards have heard you"));
        Assertions.assertEquals(
                "Draw a card from the deck — let it reveal the truth to you...",
                service.drawPrompt(InterfaceLanguage.EN)
        );
        Assertions.assertEquals(
                "Choose the card of the past — it will tell you what brought you to this question...",
                service.positionPrompt(InterfaceLanguage.EN, SpreadPosition.PAST)
        );
        Assertions.assertEquals(
                "Choose the card of the present — it will reveal what is happening in your life right now...",
                service.positionPrompt(InterfaceLanguage.EN, SpreadPosition.PRESENT)
        );
        Assertions.assertEquals(
                "Choose the card of the future — it will show you what lies ahead...",
                service.positionPrompt(InterfaceLanguage.EN, SpreadPosition.FUTURE)
        );
        Assertions.assertEquals("Past", text.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Present", text.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Future", text.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals(
                "The cards in the deck have run out — I am shuffling it anew...",
                service.reshufflePhrase(InterfaceLanguage.EN)
        );
        assertAllVariantsNonBlank(text);
    }

    @Test
    void selectsVariantPerUtteranceWithInjectedGenerator() {
        OracleTextService service =
                new OracleTextService(new FixedSequenceRandom(0, 1, 2, 1), OracleTextServiceTest::syntheticVariants);

        Assertions.assertEquals("ru-welcome-1", service.welcome(InterfaceLanguage.RU));
        Assertions.assertEquals("ru-welcome-2", service.welcome(InterfaceLanguage.RU));
        Assertions.assertEquals("ru-draw-3", service.drawPrompt(InterfaceLanguage.RU));
        Assertions.assertEquals("ru-past-2", service.positionPrompt(InterfaceLanguage.RU, SpreadPosition.PAST));
    }

    @Test
    void selectsRequestedVariantByIndexForEverySpeechField() {
        OracleTextService service =
                new OracleTextService(new FixedIndexRandom(1), OracleTextServiceTest::syntheticVariants);

        Assertions.assertEquals("ru-welcome-2", service.welcome(InterfaceLanguage.RU));
        Assertions.assertEquals("ru-intro-2", service.intro(InterfaceLanguage.RU));
        Assertions.assertEquals("ru-draw-2", service.drawPrompt(InterfaceLanguage.RU));
        for (SpreadPosition position : SpreadPosition.values()) {
            Assertions.assertEquals(
                    "ru-" + position.name().toLowerCase() + "-2",
                    service.positionPrompt(InterfaceLanguage.RU, position)
            );
        }
        Assertions.assertEquals("ru-reshuffle-2", service.reshufflePhrase(InterfaceLanguage.RU));
        Assertions.assertEquals("en-welcome-2", service.welcome(InterfaceLanguage.EN));
        Assertions.assertEquals("Прошлое", service.positionLabel(InterfaceLanguage.RU, SpreadPosition.PAST));
        Assertions.assertEquals("Past", service.positionLabel(InterfaceLanguage.EN, SpreadPosition.PAST));
    }

    @Test
    void selectsRequestedVariantByIndexInCurrentLanguage() {
        OracleTextService service =
                new OracleTextService(new FixedIndexRandom(1), OracleTextServiceTest::syntheticVariants);

        Assertions.assertEquals(1, service.pickVariantIndex(3));
        Assertions.assertEquals("ru-welcome-2", service.welcome(InterfaceLanguage.RU, 1));
        Assertions.assertEquals("en-welcome-2", service.welcome(InterfaceLanguage.EN, 1));
        Assertions.assertEquals("ru-intro-2", service.intro(InterfaceLanguage.RU, 1));
        Assertions.assertEquals("en-intro-2", service.intro(InterfaceLanguage.EN, 1));
        Assertions.assertEquals("ru-draw-2", service.drawPrompt(InterfaceLanguage.RU, 1));
        Assertions.assertEquals("en-draw-2", service.drawPrompt(InterfaceLanguage.EN, 1));
        for (SpreadPosition position : SpreadPosition.values()) {
            String expectedSuffix = position.name().toLowerCase();
            Assertions.assertEquals(
                    "ru-" + expectedSuffix + "-2",
                    service.positionPrompt(InterfaceLanguage.RU, position, 1)
            );
            Assertions.assertEquals(
                    "en-" + expectedSuffix + "-2",
                    service.positionPrompt(InterfaceLanguage.EN, position, 1)
            );
        }
        Assertions.assertEquals("ru-reshuffle-2", service.reshufflePhrase(InterfaceLanguage.RU, 1));
        Assertions.assertEquals("en-reshuffle-2", service.reshufflePhrase(InterfaceLanguage.EN, 1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.welcome(InterfaceLanguage.RU, -1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.welcome(InterfaceLanguage.RU, 3));
    }

    @Test
    void loadFromReturnsLocalizedFallbackWhenOnlyOneLanguageFails() {
        OracleTextService service = new OracleTextService(new Random(1L), language -> {
            if (language == InterfaceLanguage.EN) {
                throw new IllegalStateException("broken oracle.json");
            }
            return syntheticVariants(language);
        });

        OracleTextVariants russian = service.variants(InterfaceLanguage.RU);
        Assertions.assertEquals("ru-welcome-1", russian.welcome().getFirst());
        assertAllVariantsNonBlank(russian);

        OracleTextVariants english = service.variants(InterfaceLanguage.EN);
        Assertions.assertEquals(ENGLISH.oracleError(), english.welcome().getFirst());
        Assertions.assertEquals(ENGLISH.oracleErrorHint(), english.intro().getFirst());
        Assertions.assertEquals(
                "Draw a card from the deck — let it reveal the truth to you...",
                english.drawPrompt().getFirst()
        );
        Assertions.assertEquals("Past", english.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Present", english.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Future", english.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals(
                "The cards in the deck have run out — I am shuffling it anew...",
                english.reshufflePhrase().getFirst()
        );
        assertAllVariantsNonBlank(english);
    }

    @Test
    void loadsEachLanguageLazilyOnce() {
        List<InterfaceLanguage> loadedLanguages = new ArrayList<>();
        OracleTextService service = new OracleTextService(new FixedIndexRandom(0), language -> {
            loadedLanguages.add(language);
            return syntheticVariants(language);
        });

        Assertions.assertTrue(loadedLanguages.isEmpty());
        Assertions.assertEquals("en-welcome-1", service.welcome(InterfaceLanguage.EN));
        Assertions.assertEquals(List.of(InterfaceLanguage.EN), loadedLanguages);
        Assertions.assertEquals("en-welcome-1", service.welcome(InterfaceLanguage.EN));
        Assertions.assertEquals(List.of(InterfaceLanguage.EN), loadedLanguages);

        Assertions.assertEquals("ru-welcome-1", service.welcome(InterfaceLanguage.RU));
        Assertions.assertEquals(List.of(InterfaceLanguage.EN, InterfaceLanguage.RU), loadedLanguages);
        Assertions.assertEquals("ru-welcome-1", service.welcome(InterfaceLanguage.RU));
        Assertions.assertEquals(List.of(InterfaceLanguage.EN, InterfaceLanguage.RU), loadedLanguages);
    }

    @Test
    void invalidLoadedVariantsUseLocalizedFallback() {
        OracleTextService service = new OracleTextService(new Random(1L), language -> {
            OracleTextVariants valid = syntheticVariants(language);
            if (language == InterfaceLanguage.RU) {
                return new OracleTextVariants(
                        List.of("only-one", "only-two"),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.positionPrompts(),
                        valid.positionLabels(),
                        valid.reshufflePhrase()
                );
            }
            return withPositionLabel(valid, SpreadPosition.FUTURE, " ");
        });

        Messages russian = new Messages(InterfaceLanguage.RU);
        OracleTextVariants ru = service.variants(InterfaceLanguage.RU);
        Assertions.assertEquals(russian.oracleError(), ru.welcome().getFirst());
        Assertions.assertEquals(russian.oracleErrorHint(), ru.intro().getFirst());
        Assertions.assertEquals("Прошлое", ru.labelForPosition(SpreadPosition.PAST));
        assertAllVariantsNonBlank(ru);

        Messages english = new Messages(InterfaceLanguage.EN);
        OracleTextVariants en = service.variants(InterfaceLanguage.EN);
        Assertions.assertEquals(english.oracleError(), en.welcome().getFirst());
        Assertions.assertEquals("Future", en.labelForPosition(SpreadPosition.FUTURE));
        assertAllVariantsNonBlank(en);
    }

    @Test
    void loaderRejectsMalformedAndEmptyJson() {
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.parseJson(
                new StringReader(""),
                OracleTextJson.class,
                "empty"
        ));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.parseJson(
                new StringReader("   "),
                OracleTextJson.class,
                "blank"
        ));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.parseJson(
                new StringReader("{"),
                OracleTextJson.class,
                "broken"
        ));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.parseJson(
                new StringReader("null"),
                OracleTextJson.class,
                "null"
        ));
        OracleTextJson emptyFields =
                TarotContentLoader.parseJson(new StringReader("{}"), OracleTextJson.class, "empty-fields");
        Assertions.assertThrows(IllegalStateException.class, emptyFields::toOracleTextVariants);
    }

    @Test
    void fallbackUsesRequestedLanguageAndRemainsComplete() {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            Messages messages = new Messages(language);
            OracleTextService service = new OracleTextService(new Random(1L), ignored -> {
                throw new IllegalStateException("broken oracle.json");
            });

            OracleTextVariants text = service.variants(language);
            Assertions.assertEquals(messages.oracleError(), service.welcome(language));
            Assertions.assertEquals(messages.oracleErrorHint(), service.intro(language));
            Assertions.assertEquals(messages.oracleError(), text.welcome().getFirst());
            Assertions.assertEquals(messages.oracleErrorHint(), text.intro().getFirst());
            assertAllVariantsNonBlank(text);
            assertNonBlankContent(text);
        }
    }

    @Test
    void russianAndEnglishFallbacksContainLocalizedPromptsAndLabels() {
        OracleTextVariants russian = OracleTextService.fallback(InterfaceLanguage.RU);
        OracleTextVariants english = OracleTextService.fallback(InterfaceLanguage.EN);

        Assertions.assertEquals(
                "Вытяни карту из колоды — пусть она откроет тебе истину...",
                russian.drawPrompt().getFirst()
        );
        Assertions.assertEquals("Прошлое", russian.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Настоящее", russian.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Будущее", russian.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals(
                "Карты в колоде закончились — я перемешиваю её заново...",
                russian.reshufflePhrase().getFirst()
        );

        Assertions.assertEquals(
                "Draw a card from the deck — let it reveal the truth to you...",
                english.drawPrompt().getFirst()
        );
        Assertions.assertEquals(
                "Choose the card of the past — it will tell you what brought you to this question...",
                english.promptsForPosition(SpreadPosition.PAST).getFirst()
        );
        Assertions.assertEquals(
                "Choose the card of the present — it will reveal what is happening in your life right now...",
                english.promptsForPosition(SpreadPosition.PRESENT).getFirst()
        );
        Assertions.assertEquals(
                "Choose the card of the future — it will show you what lies ahead...",
                english.promptsForPosition(SpreadPosition.FUTURE).getFirst()
        );
        Assertions.assertEquals("Past", english.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Present", english.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Future", english.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals(
                "The cards in the deck have run out — I am shuffling it anew...",
                english.reshufflePhrase().getFirst()
        );
        assertAllVariantsNonBlank(russian);
        assertAllVariantsNonBlank(english);
    }

    @Test
    void loaderValidatesEveryOracleFieldAsThreeNonBlankVariants() {
        Assertions.assertDoesNotThrow(() -> TarotContentLoader.validateOracleText(validOracleText()));
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.validateOracleText(null));

        OracleTextVariants valid = validOracleText();
        assertInvalid(
                oracleText(
                        valid,
                        List.of("one", " ", "three"),
                        valid.intro(),
                        valid.drawPrompt(),
                        valid.reshufflePhrase()
                )
        );
        assertInvalid(oracleText(valid, valid.welcome(), List.of("   "), valid.drawPrompt(), valid.reshufflePhrase()));
        assertInvalid(oracleText(valid, valid.welcome(), valid.intro(), List.of("one", "two"), valid.reshufflePhrase()));
        assertInvalid(oracleText(valid, valid.welcome(), valid.intro(), valid.drawPrompt(), List.of("one", "two", " ")));
        for (SpreadPosition position : SpreadPosition.values()) {
            assertInvalid(withPositionPrompt(valid, position, List.of("only", "two")));
            assertInvalid(withPositionPrompt(valid, position, List.of("one", " ", "three")));
            assertInvalid(withPositionLabel(valid, position, null));
            assertInvalid(withPositionLabel(valid, position, " "));
        }
        assertInvalid(null);
    }

    @Test
    void oracleTextJsonParsesThreeVariantsAndPreservesEveryVariant() {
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

        OracleTextVariants text = json.toOracleTextVariants();

        Assertions.assertEquals(List.of("welcome-1", "welcome-2", "welcome-3"), text.welcome());
        Assertions.assertEquals(List.of("intro-1", "intro-2", "intro-3"), text.intro());
        Assertions.assertEquals(List.of("draw-1", "draw-2", "draw-3"), text.drawPrompt());
        Assertions.assertEquals(List.of("past-1", "past-2", "past-3"), text.promptsForPosition(SpreadPosition.PAST));
        Assertions.assertEquals(
                List.of("present-1", "present-2", "present-3"),
                text.promptsForPosition(SpreadPosition.PRESENT)
        );
        Assertions.assertEquals(
                List.of("future-1", "future-2", "future-3"),
                text.promptsForPosition(SpreadPosition.FUTURE)
        );
        Assertions.assertEquals("Past label", text.labelForPosition(SpreadPosition.PAST));
        Assertions.assertEquals("Present label", text.labelForPosition(SpreadPosition.PRESENT));
        Assertions.assertEquals("Future label", text.labelForPosition(SpreadPosition.FUTURE));
        Assertions.assertEquals(List.of("reshuffle-1", "reshuffle-2", "reshuffle-3"), text.reshufflePhrase());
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

    private static OracleTextVariants syntheticVariants(InterfaceLanguage language) {
        String prefix = language.code();
        Map<SpreadPosition, String> labels = language == InterfaceLanguage.EN
                ? Map.of(
                        SpreadPosition.PAST,
                        "Past",
                        SpreadPosition.PRESENT,
                        "Present",
                        SpreadPosition.FUTURE,
                        "Future"
        )
                : Map.of(
                        SpreadPosition.PAST,
                        "Прошлое",
                        SpreadPosition.PRESENT,
                        "Настоящее",
                        SpreadPosition.FUTURE,
                        "Будущее"
        );
        return new OracleTextVariants(
                variants(prefix, "welcome"),
                variants(prefix, "intro"),
                variants(prefix, "draw"),
                Map.of(
                        SpreadPosition.PAST,
                        variants(prefix, "past"),
                        SpreadPosition.PRESENT,
                        variants(prefix, "present"),
                        SpreadPosition.FUTURE,
                        variants(prefix, "future")
                ),
                labels,
                variants(prefix, "reshuffle")
        );
    }

    private static List<String> variants(String prefix, String field) {
        return List.of(prefix + "-" + field + "-1", prefix + "-" + field + "-2", prefix + "-" + field + "-3");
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
        Assertions.assertThrows(IllegalStateException.class, invalid::toOracleTextVariants);
    }

    private static void assertAllVariantsNonBlank(OracleTextVariants text) {
        assertThreeNonBlank(text.welcome());
        assertThreeNonBlank(text.intro());
        assertThreeNonBlank(text.drawPrompt());
        assertThreeNonBlank(text.reshufflePhrase());
        for (SpreadPosition position : SpreadPosition.values()) {
            assertThreeNonBlank(text.promptsForPosition(position));
        }
    }

    private static void assertThreeNonBlank(List<String> variants) {
        Assertions.assertNotNull(variants);
        Assertions.assertEquals(3, variants.size());
        for (String variant : variants) {
            Assertions.assertNotNull(variant);
            Assertions.assertFalse(variant.isBlank());
        }
    }

    private static void assertNonBlankContent(OracleTextVariants text) {
        Assertions.assertFalse(text.drawPrompt().getFirst().isBlank());
        for (SpreadPosition position : SpreadPosition.values()) {
            Assertions.assertFalse(text.promptsForPosition(position).getFirst().isBlank());
            Assertions.assertFalse(text.labelForPosition(position).isBlank());
        }
        Assertions.assertFalse(text.reshufflePhrase().getFirst().isBlank());
    }

    private static void assertInvalid(OracleTextVariants invalid) {
        Assertions.assertThrows(IllegalStateException.class, () -> TarotContentLoader.validateOracleText(invalid));
    }

    private static OracleTextVariants oracleText(
            OracleTextVariants valid,
            List<String> welcome,
            List<String> intro,
            List<String> drawPrompt,
            List<String> reshufflePhrase
    ) {
        return new OracleTextVariants(
                welcome,
                intro,
                drawPrompt,
                valid.positionPrompts(),
                valid.positionLabels(),
                reshufflePhrase
        );
    }

    private static OracleTextVariants withPositionPrompt(
            OracleTextVariants text,
            SpreadPosition position,
            List<String> prompt
    ) {
        EnumMap<SpreadPosition, List<String>> prompts = new EnumMap<>(SpreadPosition.class);
        prompts.putAll(text.positionPrompts());
        prompts.put(position, prompt);
        return new OracleTextVariants(
                text.welcome(),
                text.intro(),
                text.drawPrompt(),
                prompts,
                text.positionLabels(),
                text.reshufflePhrase()
        );
    }

    private static OracleTextVariants withPositionLabel(OracleTextVariants text, SpreadPosition position, String label) {
        EnumMap<SpreadPosition, String> labels = new EnumMap<>(SpreadPosition.class);
        labels.putAll(text.positionLabels());
        labels.put(position, label);
        return new OracleTextVariants(
                text.welcome(),
                text.intro(),
                text.drawPrompt(),
                text.positionPrompts(),
                labels,
                text.reshufflePhrase()
        );
    }

    private static OracleTextVariants validOracleText() {
        return new OracleTextVariants(
                THREE_VARIANTS,
                THREE_VARIANTS,
                THREE_VARIANTS,
                Map.of(
                        SpreadPosition.PAST,
                        THREE_VARIANTS,
                        SpreadPosition.PRESENT,
                        THREE_VARIANTS,
                        SpreadPosition.FUTURE,
                        THREE_VARIANTS
                ),
                Map.of(
                        SpreadPosition.PAST,
                        "past label",
                        SpreadPosition.PRESENT,
                        "present label",
                        SpreadPosition.FUTURE,
                        "future label"
                ),
                THREE_VARIANTS
        );
    }

    private static final class FixedIndexRandom extends Random {
        private final int index;

        FixedIndexRandom(int index) {
            this.index = index;
        }

        @Override
        public int nextInt(int bound) {
            Assertions.assertEquals(3, bound);
            return index;
        }
    }

    private static final class FixedSequenceRandom extends Random {
        private final int[] indices;
        private int nextIndex;

        FixedSequenceRandom(int... indices) {
            this.indices = indices;
        }

        @Override
        public int nextInt(int bound) {
            Assertions.assertEquals(3, bound);
            if (nextIndex >= indices.length) {
                throw new IllegalStateException("Случайные индексы закончились");
            }
            return indices[nextIndex++];
        }
    }
}
