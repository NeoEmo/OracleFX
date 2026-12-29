package org.fxstudy.oraclefx.logic.service.content;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoCardMeaning;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoLabels;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdict;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdictTemplate;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class YesNoContentTest {
    private static final String CARD_NAME_PLACEHOLDER = "{name}";

    @Test
    void standardSeedContainsCompleteLocalizedGlossaryAndTemplates() {
        YesNoSeed seed = YesNoSeedLoader.loadStandard();

        Assertions.assertEquals(YesNoSeedLoader.SUPPORTED_SCHEMA_VERSION, seed.schemaVersion());
        Assertions.assertEquals(2, seed.contentVersion());
        Assertions.assertEquals(Set.of(InterfaceLanguage.RU, InterfaceLanguage.EN), seed.languages().keySet());
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            YesNoContent content = seed.content(language);
            Assertions.assertEquals(language, content.language());
            Assertions.assertEquals(seed.contentVersion(), content.contentVersion());
            Assertions.assertFalse(content.labels().yesLabel().isBlank());
            Assertions.assertFalse(content.labels().noLabel().isBlank());
            Assertions.assertFalse(content.labels().recommendation().isBlank());
            Assertions.assertTrue(content.labels().outcomeLine("X").contains("X"));
            Assertions.assertEquals(YesNoVerdict.values().length, content.verdictTemplates().size());
            for (YesNoVerdict verdict : YesNoVerdict.values()) {
                YesNoVerdictTemplate template = content.template(verdict);
                Assertions.assertEquals(verdict, template.verdict());
                Assertions.assertFalse(template.label().isBlank());
                Assertions.assertTrue(template.template().contains(YesNoVerdictTemplate.FRAGMENTS_PLACEHOLDER));
                Assertions.assertTrue(template.render("fragments").contains("fragments"));
            }
            Assertions.assertEquals(YesNoContent.CARD_COUNT, content.cardMeanings().size());
            for (int cardId = 0; cardId < YesNoContent.CARD_COUNT; cardId++) {
                YesNoCardMeaning meaning = content.meaning(cardId);
                Assertions.assertEquals(cardId, meaning.cardId());
                Assertions.assertTrue(meaning.polarity() >= YesNoCardMeaning.MIN_POLARITY);
                Assertions.assertTrue(meaning.polarity() <= YesNoCardMeaning.MAX_POLARITY);
                assertVariants(meaning.yesVariants(), language + " yes " + cardId);
                assertVariants(meaning.noVariants(), language + " no " + cardId);
                assertVariants(meaning.recommendationVariants(), language + " recommendation " + cardId);
            }
            if (language == InterfaceLanguage.RU) {
                Assertions.assertTrue(content.meaning(0).yesVariants().getFirst().contains("0. ШУТ"));
            }
        }
        Assertions.assertEquals(78 * 3 * 3, variantCount(seed.content(InterfaceLanguage.RU)));
        Assertions.assertEquals(78 * 3 * 3, variantCount(seed.content(InterfaceLanguage.EN)));
        Assertions.assertEquals(0, seed.content(InterfaceLanguage.RU).meaning(2).polarity());
        Assertions.assertEquals(-1, seed.content(InterfaceLanguage.RU).meaning(15).polarity());
        Assertions.assertEquals(1, seed.content(InterfaceLanguage.RU).meaning(19).polarity());
        for (int cardId = 0; cardId < YesNoContent.CARD_COUNT; cardId++) {
            Assertions.assertEquals(
                    seed.content(InterfaceLanguage.RU).meaning(cardId).polarity(),
                    seed.content(InterfaceLanguage.EN).meaning(cardId).polarity(),
                    "полярность карты " + cardId
            );
        }
    }

    @Test
    void loaderRejectsUnsupportedSchemaVersionAndBrokenSeedData() throws IOException {
        String rawSeed = readSeedResource();
        Assertions.assertThrows(IllegalStateException.class, () -> YesNoSeedLoader.parse("{}", "test"));
        Assertions.assertThrows(IllegalStateException.class, () -> YesNoSeedLoader.parse("{broken", "test"));

        JsonObject wrongSchema = JsonParser.parseString(rawSeed).getAsJsonObject();
        wrongSchema.addProperty("schemaVersion", YesNoSeedLoader.SUPPORTED_SCHEMA_VERSION + 1);
        Assertions.assertThrows(IllegalStateException.class, () -> YesNoSeedLoader.parse(
                wrongSchema.toString(),
                "wrong-schema"
        ));

        JsonObject zeroContentVersion = JsonParser.parseString(rawSeed).getAsJsonObject();
        zeroContentVersion.addProperty("contentVersion", 0);
        Assertions.assertThrows(IllegalStateException.class, () -> YesNoSeedLoader.parse(
                zeroContentVersion.toString(),
                "zero-content-version"
        ));

        JsonObject missingCard = JsonParser.parseString(rawSeed).getAsJsonObject();
        JsonArray russianCards = missingCard
            .getAsJsonObject("languages")
            .getAsJsonObject("ru")
            .getAsJsonArray("cards");
        russianCards.remove(russianCards.size() - 1);
        Assertions.assertThrows(IllegalStateException.class, () -> YesNoSeedLoader.parse(
                missingCard.toString(),
                "missing-card"
        ));

        JsonObject duplicateVariant = JsonParser.parseString(rawSeed).getAsJsonObject();
        JsonObject firstRuCard = duplicateVariant
            .getAsJsonObject("languages")
            .getAsJsonObject("ru")
            .getAsJsonArray("cards")
            .get(0)
            .getAsJsonObject();
        JsonArray yesVariants = firstRuCard.getAsJsonArray("yes");
        yesVariants.set(1, yesVariants.get(0));
        Assertions.assertThrows(IllegalStateException.class, () -> YesNoSeedLoader.parse(
                duplicateVariant.toString(),
                "duplicate-variant"
        ));

        JsonObject missingTemplate = JsonParser.parseString(rawSeed).getAsJsonObject();
        missingTemplate.getAsJsonObject("languages").getAsJsonObject("en").getAsJsonArray("verdicts").remove(0);
        Assertions.assertThrows(IllegalStateException.class, () -> YesNoSeedLoader.parse(
                missingTemplate.toString(),
                "missing-template"
        ));
    }

    @Test
    void contentValidationRejectsMissingCardsBlankDuplicatesAndBadLabels() {
        YesNoContent standard = YesNoSeedLoader.loadStandard().content(InterfaceLanguage.RU);

        Map<Integer, YesNoCardMeaning> missingLast = new HashMap<>(standard.cardMeanings());
        missingLast.remove(YesNoContent.LAST_CARD_ID);
        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoContent(
                InterfaceLanguage.RU,
                1,
                standard.labels(),
                standard.verdictTemplates(),
                missingLast
        ));

        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoCardMeaning(
                0,
                2,
                List.of("a", "b", "c"),
                List.of("a", "b", "c"),
                List.of("a", "b", "c")
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoCardMeaning(
                0,
                0,
                List.of("a", "a", "c"),
                List.of("a", "b", "c"),
                List.of("a", "b", "c")
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoCardMeaning(
                0,
                0,
                List.of("a", " ", "c"),
                List.of("a", "b", "c"),
                List.of("a", "b", "c")
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoCardMeaning(
                0,
                0,
                List.of("a", "b"),
                List.of("a", "b", "c"),
                List.of("a", "b", "c")
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoLabels(
                "",
                "no",
                "Итог: {verdict}",
                "Рекомендация"
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoLabels(
                "yes",
                "no",
                "Итог",
                "Рекомендация"
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoVerdictTemplate(
                YesNoVerdict.YES,
                "Да",
                "Без фрагментов"
        ));

        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoCardMeaning(
                0,
                0,
                List.of(
                        "Карта «0. ШУТ» поддерживает «да»: один и тот же смысл.",
                        "Карта «0. ШУТ» склоняется к «да»: один и тот же смысл.",
                        "Карта «0. ШУТ» подаёт знак согласия: один и тот же смысл."
                ),
                List.of("a", "b", "c"),
                List.of("a", "b", "c")
        ));

        Map<Integer, YesNoCardMeaning> duplicateAcrossCards = new HashMap<>(standard.cardMeanings());
        YesNoCardMeaning first = duplicateAcrossCards.get(0);
        YesNoCardMeaning second = duplicateAcrossCards.get(1);
        duplicateAcrossCards.put(
                1,
                new YesNoCardMeaning(
                        1,
                        second.polarity(),
                        List.of(
                                first.yesVariants().getFirst(),
                                second.yesVariants().get(1),
                                second.yesVariants().get(2)
                        ),
                        second.noVariants(),
                        second.recommendationVariants()
                )
        );
        Assertions.assertThrows(IllegalArgumentException.class, () -> new YesNoContent(
                InterfaceLanguage.RU,
                1,
                standard.labels(),
                standard.verdictTemplates(),
                duplicateAcrossCards
        ));
    }

    @Test
    void everyPositionHasThreeSubstantivelyDifferentVariants() {
        YesNoSeed seed = YesNoSeedLoader.loadStandard();
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            for (YesNoCardMeaning meaning : seed.content(language).cardMeanings().values()) {
                assertSubstantiveVariants(meaning.yesVariants(), language + " yes " + meaning.cardId());
                assertSubstantiveVariants(meaning.noVariants(), language + " no " + meaning.cardId());
                assertSubstantiveVariants(
                        meaning.recommendationVariants(),
                        language + " recommendation " + meaning.cardId()
                );
            }
        }
    }

    @Test
    void representsAllVariantTextsWithoutCardNamePlaceholders() {
        YesNoSeed seed = YesNoSeedLoader.loadStandard();
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            for (YesNoCardMeaning meaning : seed.content(language).cardMeanings().values()) {
                List<String> all = new ArrayList<>();
                all.addAll(meaning.yesVariants());
                all.addAll(meaning.noVariants());
                all.addAll(meaning.recommendationVariants());
                for (String text : all) {
                    Assertions.assertFalse(text.contains(CARD_NAME_PLACEHOLDER), text);
                }
            }
        }
    }

    private static void assertVariants(List<String> variants, String description) {
        Assertions.assertEquals(YesNoCardMeaning.VARIANT_COUNT, variants.size(), description);
        Set<String> distinct = new HashSet<>();
        for (String variant : variants) {
            Assertions.assertNotNull(variant, description);
            Assertions.assertFalse(variant.isBlank(), description);
            Assertions.assertTrue(distinct.add(variant), description + " duplicate: " + variant);
        }
    }

    private static void assertSubstantiveVariants(List<String> variants, String description) {
        assertVariants(variants, description);
        Set<String> cores = new HashSet<>();
        for (String variant : variants) {
            int separatorIndex = variant.indexOf(':');
            Assertions.assertTrue(separatorIndex > 0, description + ": нет префикса перед содержанием: " + variant);
            String core = variant
                .substring(separatorIndex + 1)
                .strip()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
            Assertions.assertFalse(core.isBlank(), description + ": пустое содержание варианта");
            Assertions.assertTrue(
                    cores.add(core),
                    description + ": варианты отличаются только префиксом, общее содержание: " + core
            );
        }
    }

    private static int variantCount(YesNoContent content) {
        int count = 0;
        for (YesNoCardMeaning meaning : content.cardMeanings().values()) {
            count += meaning.yesVariants().size();
            count += meaning.noVariants().size();
            count += meaning.recommendationVariants().size();
        }
        return count;
    }

    private static String readSeedResource() throws IOException {
        try (InputStream stream = YesNoContentTest.class.getResourceAsStream(ResourcePaths.YES_NO_SEED)) {
            Assertions.assertNotNull(stream, ResourcePaths.YES_NO_SEED);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
