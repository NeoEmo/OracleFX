package org.fxstudy.oraclefx.logic.service;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.fxstudy.oraclefx.logic.model.card.CardData;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.TextPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.ThreeCardPrediction;

/**
 * Загружает JSON-ресурсы контента приложения.
 */
public final class TarotContentLoader {
    private static final String RESOURCE_ROOT = "/org/fxstudy/oraclefx/fixtures/";
    private static final Gson GSON = new Gson();

    private TarotContentLoader() {
    }

    static TarotCatalog loadStandard() {
        return TarotCatalog.of(
                readList("cards.json", CardData.class),
                readList("predictions/full-one.json", TextPrediction.class),
                readList("predictions/question.json", TextPrediction.class),
                readList("predictions/major-one.json", MajorPrediction.class),
                readList("predictions/three-card.json", ThreeCardPrediction.class)
        );
    }

    /**
     * Загружает текст Оракула из JSON-ресурса.
     */
    public static OracleText loadOracleText() {
        OracleText oracleText = readObject("text/oracle.json", OracleText.class);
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
        requireNonBlank(oracleText.pastPrompt(), "pastPrompt");
        requireNonBlank(oracleText.presentPrompt(), "presentPrompt");
        requireNonBlank(oracleText.futurePrompt(), "futurePrompt");
        requireNonBlank(oracleText.pastLabel(), "pastLabel");
        requireNonBlank(oracleText.presentLabel(), "presentLabel");
        requireNonBlank(oracleText.futureLabel(), "futureLabel");
        requireNonBlank(oracleText.reshufflePhrase(), "reshufflePhrase");
    }

    private static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Пустое поле текста Оракула: " + fieldName);
        }
    }

    private static <T> List<T> readList(String relativePath, Class<T> elementType) {
        Type listType = TypeToken.getParameterized(List.class, elementType).getType();
        return readJson(relativePath, listType);
    }

    private static <T> T readObject(String relativePath, Class<T> valueType) {
        return readJson(relativePath, valueType);
    }

    private static <T> T readJson(String relativePath, Type valueType) {
        String resourcePath = RESOURCE_ROOT + relativePath;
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
