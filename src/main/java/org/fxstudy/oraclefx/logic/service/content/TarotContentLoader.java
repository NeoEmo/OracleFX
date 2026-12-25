package org.fxstudy.oraclefx.logic.service.content;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.card.CardData;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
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
        String localeCode = Objects.requireNonNull(language, "language").code();
        return TarotCatalog.of(
                readList(localeCode, "cards.json", CardData.class),
                readList(localeCode, "predictions/full-one.json", TextPrediction.class),
                readList(localeCode, "predictions/question.json", TextPrediction.class),
                readList(localeCode, "predictions/major-one.json", MajorPrediction.class),
                readList(localeCode, "predictions/three-card.json", ThreeCardPrediction.class)
        );
    }

    /**
     * Загружает русский текст Оракула из JSON-ресурса.
     */
    public static OracleText loadOracleText() {
        return loadOracleText(InterfaceLanguage.RU);
    }

    /**
     * Загружает текст Оракула выбранного языка из JSON-ресурса.
     */
    public static OracleText loadOracleText(InterfaceLanguage language) {
        String localeCode = Objects.requireNonNull(language, "language").code();
        OracleText oracleText = readObject(localeCode, "text/oracle.json", OracleTextJson.class).toOracleText();
        validateOracleText(oracleText);
        return oracleText;
    }

    static void validateOracleText(OracleText oracleText) {
        if (oracleText == null) {
            throw new IllegalStateException("Текст Оракула отсутствует");
        }
        requireNonBlank(oracleText.welcome(), "welcome");
        requireNonBlank(oracleText.intro(), "intro");
        requireNonBlank(oracleText.drawPrompt(), "drawPrompt");
        for (SpreadPosition position : SpreadPosition.values()) {
            requireNonBlank(oracleText.promptForPosition(position), "promptForPosition." + position.name());
            requireNonBlank(oracleText.labelForPosition(position), "labelForPosition." + position.name());
        }
        requireNonBlank(oracleText.reshufflePhrase(), "reshufflePhrase");
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Пустое поле текста Оракула: " + fieldName);
        }
    }

    private static <T> List<T> readList(String localeCode, String relativePath, Class<T> elementType) {
        Type listType = TypeToken.getParameterized(List.class, elementType).getType();
        return readJson(localeCode, relativePath, listType);
    }

    private static <T> T readObject(String localeCode, String relativePath, Class<T> valueType) {
        return readJson(localeCode, relativePath, valueType);
    }

    private static <T> T readJson(String localeCode, String relativePath, Type valueType) {
        String resourcePath = ResourcePaths.fixture(localeCode, relativePath);
        try (InputStream stream = open(resourcePath);
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)
        ) {
            T value = GSON.fromJson(reader, valueType);
            if (value == null) {
                throw new IllegalStateException("Ресурс пуст: " + resourcePath);
            }
            return value;
        } catch (JsonParseException exception) {
            throw new IllegalStateException("Некорректный JSON в ресурсе " + resourcePath, exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать ресурс " + resourcePath, exception);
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
