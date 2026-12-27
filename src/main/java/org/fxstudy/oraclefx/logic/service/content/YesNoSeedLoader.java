package org.fxstudy.oraclefx.logic.service.content;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoCardMeaning;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoContent;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoLabels;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoSeed;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdict;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdictTemplate;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Читает и валидирует версионированный JSON-сид контента «Да или Нет» из
 * ресурсов приложения: версию схемы, полноту языков и 78 карт, непустые
 * и различимые варианты, шаблоны всех пяти классов итога.
 */
public final class YesNoSeedLoader {
    public static final int SUPPORTED_SCHEMA_VERSION = 1;
    private static final String SCHEMA_VERSION_FIELD = "schemaVersion";
    private static final String CONTENT_VERSION_FIELD = "contentVersion";
    private static final String LANGUAGES_FIELD = "languages";
    private static final String LABELS_FIELD = "labels";
    private static final String VERDICTS_FIELD = "verdicts";
    private static final String CARDS_FIELD = "cards";
    private static final String YES_FIELD = "yes";
    private static final String NO_FIELD = "no";
    private static final String OUTCOME_LINE_FIELD = "outcomeLine";
    private static final String RECOMMENDATION_FIELD = "recommendation";
    private static final String VERDICT_FIELD = "verdict";
    private static final String LABEL_FIELD = "label";
    private static final String TEMPLATE_FIELD = "template";
    private static final String ID_FIELD = "id";
    private static final String POLARITY_FIELD = "polarity";
    private static volatile YesNoSeed standardSeed;

    private YesNoSeedLoader() {
    }

    public static YesNoSeed loadStandard() {
        YesNoSeed cached = standardSeed;
        if (cached != null) {
            return cached;
        }
        synchronized (YesNoSeedLoader.class) {
            if (standardSeed == null) {
                standardSeed = readStandard();
            }
            return standardSeed;
        }
    }

    static YesNoSeed parse(String json, String source) {
        Objects.requireNonNull(json, "json");
        String description = source == null ? "сид «Да или Нет»" : source;
        JsonElement rootElement;
        try {
            rootElement = JsonParser.parseString(json);
        } catch (JsonParseException exception) {
            throw new IllegalStateException("Некорректный JSON в " + description, exception);
        }
        if (rootElement == null || !rootElement.isJsonObject()) {
            throw new IllegalStateException("Корень сида должен быть объектом: " + description);
        }
        JsonObject root = rootElement.getAsJsonObject();
        int schemaVersion = requireInt(root, SCHEMA_VERSION_FIELD, description);
        if (schemaVersion != SUPPORTED_SCHEMA_VERSION) {
            throw new IllegalStateException("Неподдерживаемая версия схемы сида "
                    + description
                    + ": "
                    + schemaVersion);
        }
        int contentVersion = requireInt(root, CONTENT_VERSION_FIELD, description);
        if (contentVersion <= 0) {
            throw new IllegalStateException("Версия контента сида должна быть положительной: " + contentVersion);
        }
        JsonObject languagesObject = requireObject(root, LANGUAGES_FIELD, description);
        EnumMap<InterfaceLanguage, YesNoContent> languages = new EnumMap<>(InterfaceLanguage.class);
        try {
            for (InterfaceLanguage language : InterfaceLanguage.values()) {
                JsonObject languageObject = requireObject(languagesObject, language.code(), description);
                languages.put(language, parseLanguage(languageObject, language, contentVersion, description));
            }
            return new YesNoSeed(schemaVersion, contentVersion, languages);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Некорректные данные в сиде «Да или Нет»: " + description, exception);
        }
    }

    private static YesNoSeed readStandard() {
        String resourcePath = ResourcePaths.YES_NO_SEED;
        try (InputStream stream = YesNoSeedLoader.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Не найден ресурс сида «Да или Нет»: " + resourcePath);
            }
            return parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8), resourcePath);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать ресурс сида «Да или Нет»: " + resourcePath, exception);
        }
    }

    private static YesNoContent parseLanguage(
            JsonObject languageObject,
            InterfaceLanguage language,
            int contentVersion,
            String description
    ) {
        String languageDescription = description + "[" + language.code() + "]";
        JsonObject labelsObject = requireObject(languageObject, LABELS_FIELD, languageDescription);
        YesNoLabels labels = new YesNoLabels(
                requireString(labelsObject, YES_FIELD, languageDescription),
                requireString(labelsObject, NO_FIELD, languageDescription),
                requireString(labelsObject, OUTCOME_LINE_FIELD, languageDescription),
                requireString(labelsObject, RECOMMENDATION_FIELD, languageDescription)
        );
        EnumMap<YesNoVerdict, YesNoVerdictTemplate> templates =
                parseVerdicts(requireArray(languageObject, VERDICTS_FIELD, languageDescription), languageDescription);
        Map<Integer, YesNoCardMeaning> cards =
                parseCards(requireArray(languageObject, CARDS_FIELD, languageDescription), languageDescription);
        return new YesNoContent(language, contentVersion, labels, templates, cards);
    }

    private static EnumMap<YesNoVerdict, YesNoVerdictTemplate> parseVerdicts(JsonArray array, String description) {
        EnumMap<YesNoVerdict, YesNoVerdictTemplate> templates = new EnumMap<>(YesNoVerdict.class);
        for (int index = 0; index < array.size(); index++) {
            JsonElement element = array.get(index);
            if (element == null || !element.isJsonObject()) {
                throw new IllegalStateException("Элемент verdicts должен быть объектом: " + description);
            }
            JsonObject object = element.getAsJsonObject();
            YesNoVerdict verdict;
            try {
                verdict = YesNoVerdict.valueOf(requireString(object, VERDICT_FIELD, description).trim());
            } catch (IllegalArgumentException exception) {
                throw new IllegalStateException("Неизвестный класс итога в сиде: " + description, exception);
            }
            YesNoVerdictTemplate template = new YesNoVerdictTemplate(
                    verdict,
                    requireString(object, LABEL_FIELD, description),
                    requireString(object, TEMPLATE_FIELD, description)
            );
            if (templates.put(verdict, template) != null) {
                throw new IllegalStateException("Дублируется класс итога в сиде: " + verdict);
            }
        }
        return templates;
    }

    private static Map<Integer, YesNoCardMeaning> parseCards(JsonArray array, String description) {
        Map<Integer, YesNoCardMeaning> cards = new HashMap<>();
        for (int index = 0; index < array.size(); index++) {
            JsonElement element = array.get(index);
            if (element == null || !element.isJsonObject()) {
                throw new IllegalStateException("Элемент cards должен быть объектом: " + description);
            }
            JsonObject object = element.getAsJsonObject();
            int cardId = requireInt(object, ID_FIELD, description);
            if (cardId < 0 || cardId >= YesNoContent.CARD_COUNT) {
                throw new IllegalStateException("Недопустимый id карты в сиде «Да или Нет»: " + cardId);
            }
            int polarity = requireInt(object, POLARITY_FIELD, description);
            YesNoCardMeaning meaning = new YesNoCardMeaning(
                    cardId,
                    polarity,
                    requireStringList(object, YES_FIELD, description),
                    requireStringList(object, NO_FIELD, description),
                    requireStringList(object, RECOMMENDATION_FIELD, description)
            );
            if (cards.put(cardId, meaning) != null) {
                throw new IllegalStateException("Дублируется id карты в сиде «Да или Нет»: " + cardId);
            }
        }
        return cards;
    }

    private static JsonObject requireObject(JsonObject parent, String field, String description) {
        JsonElement element = parent.get(field);
        if (element == null || !element.isJsonObject()) {
            throw new IllegalStateException("Ожидался объект в поле " + field + ": " + description);
        }
        return element.getAsJsonObject();
    }

    private static JsonArray requireArray(JsonObject parent, String field, String description) {
        JsonElement element = parent.get(field);
        if (element == null || !element.isJsonArray()) {
            throw new IllegalStateException("Ожидался массив в поле " + field + ": " + description);
        }
        return element.getAsJsonArray();
    }

    private static int requireInt(JsonObject parent, String field, String description) {
        JsonElement element = parent.get(field);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalStateException("Ожидалось число в поле " + field + ": " + description);
        }
        return element.getAsInt();
    }

    private static String requireString(JsonObject parent, String field, String description) {
        JsonElement element = parent.get(field);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalStateException("Ожидалась строка в поле " + field + ": " + description);
        }
        String value = element.getAsString();
        if (value.isBlank()) {
            throw new IllegalStateException("Пустое поле " + field + ": " + description);
        }
        return value;
    }

    private static List<String> requireStringList(JsonObject parent, String field, String description) {
        JsonArray array = requireArray(parent, field, description);
        List<String> values = new ArrayList<>(array.size());
        for (JsonElement element : array) {
            if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                throw new IllegalStateException("Ожидалась строка в массиве " + field + ": " + description);
            }
            values.add(element.getAsString());
        }
        return values;
    }
}
