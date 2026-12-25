package org.fxstudy.oraclefx.logic.service.content;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.card.CardData;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.TextPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.ThreeCardPrediction;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Загружает JSON-ресурсы контента приложения выбранного языка.
 */
public final class TarotContentLoader {
    private static final Gson GSON = new Gson();

    private TarotContentLoader() {
    }

    static TarotCatalog loadStandard(InterfaceLanguage language) {
        String languageCode = Objects.requireNonNull(language, "language").code();
        return TarotCatalog.of(
                readList(languageCode, "cards.json", CardData.class),
                readList(languageCode, "predictions/full-one.json", TextPrediction.class),
                readList(languageCode, "predictions/question.json", TextPrediction.class),
                readList(languageCode, "predictions/major-one.json", MajorPrediction.class),
                readList(languageCode, "predictions/three-card.json", ThreeCardPrediction.class)
        );
    }

    /**
     * Загружает текст Оракула выбранного языка из JSON-ресурса.
     */
    public static OracleTextVariants loadOracleText(InterfaceLanguage language) {
        String languageCode = Objects.requireNonNull(language, "language").code();
        OracleTextVariants oracleText =
                readObject(languageCode, "text/oracle.json", OracleTextJson.class).toOracleTextVariants();
        validateOracleText(oracleText);
        return oracleText;
    }

    static void validateOracleText(OracleTextVariants oracleText) {
        if (oracleText == null) {
            throw new IllegalStateException("Текст Оракула отсутствует");
        }
        requireVariants(oracleText.welcome(), "welcome");
        requireVariants(oracleText.intro(), "intro");
        requireVariants(oracleText.drawPrompt(), "drawPrompt");
        for (SpreadPosition position : SpreadPosition.values()) {
            requireVariants(oracleText.promptsForPosition(position), "promptForPosition." + position.name());
            requireNonBlank(oracleText.labelForPosition(position), "labelForPosition." + position.name());
        }
        requireVariants(oracleText.reshufflePhrase(), "reshufflePhrase");
    }

    static List<String> requireVariants(List<String> variants, String fieldName) {
        if (variants == null || variants.size() != OracleTextJson.VARIANT_COUNT) {
            throw new IllegalStateException(
                    "Ожидалось " + OracleTextJson.VARIANT_COUNT + " варианта Оракула: " + fieldName
            );
        }
        for (String variant : variants) {
            requireNonBlank(variant, fieldName);
        }
        return List.copyOf(variants);
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Пустое поле текста Оракула: " + fieldName);
        }
        return value;
    }

    private static <T> List<T> readList(String languageCode, String relativePath, Class<T> elementType) {
        Type listType = TypeToken.getParameterized(List.class, elementType).getType();
        return readJson(languageCode, relativePath, listType);
    }

    private static <T> T readObject(String languageCode, String relativePath, Class<T> valueType) {
        return readJson(languageCode, relativePath, valueType);
    }

    private static <T> T readJson(String languageCode, String relativePath, Type valueType) {
        String resourcePath = ResourcePaths.fixture(languageCode, relativePath);
        try (InputStream stream = open(resourcePath);
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)
        ) {
            return parseJson(reader, valueType, resourcePath);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать ресурс " + resourcePath, exception);
        }
    }

    static <T> T parseJson(Reader reader, Type valueType, String resourcePath) {
        try {
            T value = GSON.fromJson(reader, valueType);
            if (value == null) {
                throw new IllegalStateException("Ресурс пуст: " + resourcePath);
            }
            return value;
        } catch (JsonParseException exception) {
            throw new IllegalStateException("Некорректный JSON в ресурсе " + resourcePath, exception);
        }
    }

    private static InputStream open(String resourcePath) {
        InputStream stream = TarotContentLoader.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IllegalStateException("Не найден ресурс " + resourcePath);
        }
        return stream;
    }
}
