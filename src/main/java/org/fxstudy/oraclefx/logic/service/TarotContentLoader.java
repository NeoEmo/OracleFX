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
        OracleText text = readObject("text/oracle.json", OracleText.class);
        if (text.welcome() == null || text.welcome().isBlank() || text.intro() == null || text.intro().isBlank()) {
            throw new IllegalStateException("Пустой текст Оракула в text/oracle.json");
        }
        return text;
    }

    private static <T> List<T> readList(String relativePath, Class<T> elementType) {
        String path = RESOURCE_ROOT + relativePath;
        Type listType = TypeToken.getParameterized(List.class, elementType).getType();
        try (InputStream stream = open(path);
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)
        ) {
            List<T> values = GSON.fromJson(reader, listType);
            if (values == null) {
                throw new IllegalStateException("Ресурс пуст: " + path);
            }
            return values;
        } catch (JsonParseException e) {
            throw new IllegalStateException("Некорректный JSON в ресурсе " + path, e);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать ресурс " + path, e);
        }
    }

    private static <T> T readObject(String relativePath, Class<T> type) {
        String path = RESOURCE_ROOT + relativePath;
        try (InputStream stream = open(path);
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)
        ) {
            T value = GSON.fromJson(reader, type);
            if (value == null) {
                throw new IllegalStateException("Ресурс пуст: " + path);
            }
            return value;
        } catch (JsonParseException e) {
            throw new IllegalStateException("Некорректный JSON в ресурсе " + path, e);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать ресурс " + path, e);
        }
    }

    private static InputStream open(String path) {
        InputStream stream = TarotContentLoader.class.getResourceAsStream(path);
        if (stream == null) {
            throw new IllegalStateException("Не найден ресурс " + path);
        }
        return stream;
    }
}
