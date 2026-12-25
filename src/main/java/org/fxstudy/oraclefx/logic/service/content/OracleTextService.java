package org.fxstudy.oraclefx.logic.service.content;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.random.RandomGenerator;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;

/**
 * Хранит варианты текстов Оракула для поддерживаемых языков и выбирает
 * случайную реплику перед каждым произнесением. При ошибке загрузки
 * возвращает полный локализованный fallback.
 */
public final class OracleTextService {
    private static final String FALLBACK_DRAW_PROMPT_RU = "Вытяни карту из колоды — пусть она откроет тебе истину...";
    private static final String FALLBACK_PAST_PROMPT_RU =
            "Выбери карту прошлого — она поведает, что привело тебя к этому вопросу...";
    private static final String FALLBACK_PRESENT_PROMPT_RU =
            "Выбери карту настоящего — она расскажет, что происходит в твоей жизни сейчас...";
    private static final String FALLBACK_FUTURE_PROMPT_RU =
            "Выбери карту будущего — она укажет, что ждёт тебя впереди...";
    private static final String FALLBACK_PAST_LABEL_RU = "Прошлое";
    private static final String FALLBACK_PRESENT_LABEL_RU = "Настоящее";
    private static final String FALLBACK_FUTURE_LABEL_RU = "Будущее";
    private static final String FALLBACK_RESHUFFLE_PHRASE_RU = "Карты в колоде закончились — я перемешиваю её заново...";
    private static final String FALLBACK_DRAW_PROMPT_EN =
            "Draw a card from the deck — let it reveal the truth to you...";
    private static final String FALLBACK_PAST_PROMPT_EN =
            "Choose the card of the past — it will tell you what brought you to this question...";
    private static final String FALLBACK_PRESENT_PROMPT_EN =
            "Choose the card of the present — it will reveal what is happening in your life right now...";
    private static final String FALLBACK_FUTURE_PROMPT_EN =
            "Choose the card of the future — it will show you what lies ahead...";
    private static final String FALLBACK_PAST_LABEL_EN = "Past";
    private static final String FALLBACK_PRESENT_LABEL_EN = "Present";
    private static final String FALLBACK_FUTURE_LABEL_EN = "Future";
    private static final String FALLBACK_RESHUFFLE_PHRASE_EN =
            "The cards in the deck have run out — I am shuffling it anew...";
    private final RandomVariantSelector selector;
    private final Function<InterfaceLanguage, OracleTextVariants> loader;
    private final Map<InterfaceLanguage, OracleTextVariants> variantsByLanguage = new EnumMap<>(InterfaceLanguage.class);

    public OracleTextService(RandomGenerator random) {
        this(random, TarotContentLoader::loadOracleText);
    }

    OracleTextService(RandomGenerator random, Function<InterfaceLanguage, OracleTextVariants> loader) {
        this.selector = new RandomVariantSelector(Objects.requireNonNull(random, "random"));
        this.loader = Objects.requireNonNull(loader, "loader");
    }

    public OracleTextVariants variants(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        synchronized (variantsByLanguage) {
            OracleTextVariants variants = variantsByLanguage.get(language);
            if (variants == null) {
                variants = loadOrDefault(language, loader);
                variantsByLanguage.put(language, variants);
            }
            return variants;
        }
    }

    /**
     * Выбирает индекс варианта из списка указанного размера внедрённым генератором.
     */
    public int pickVariantIndex(int variantCount) {
        return selector.pickIndex(variantCount);
    }

    public String welcome(InterfaceLanguage language) {
        return selector.pick(variants(language).welcome());
    }

    public String welcome(InterfaceLanguage language, int variantIndex) {
        return variantAt(variants(language).welcome(), variantIndex);
    }

    public String intro(InterfaceLanguage language) {
        return selector.pick(variants(language).intro());
    }

    public String intro(InterfaceLanguage language, int variantIndex) {
        return variantAt(variants(language).intro(), variantIndex);
    }

    public String drawPrompt(InterfaceLanguage language) {
        return selector.pick(variants(language).drawPrompt());
    }

    public String drawPrompt(InterfaceLanguage language, int variantIndex) {
        return variantAt(variants(language).drawPrompt(), variantIndex);
    }

    public String positionPrompt(InterfaceLanguage language, SpreadPosition position) {
        return selector.pick(variants(language).promptsForPosition(position));
    }

    public String positionPrompt(InterfaceLanguage language, SpreadPosition position, int variantIndex) {
        return variantAt(variants(language).promptsForPosition(position), variantIndex);
    }

    public String positionLabel(InterfaceLanguage language, SpreadPosition position) {
        return variants(language).labelForPosition(position);
    }

    public String reshufflePhrase(InterfaceLanguage language) {
        return selector.pick(variants(language).reshufflePhrase());
    }

    public String reshufflePhrase(InterfaceLanguage language, int variantIndex) {
        return variantAt(variants(language).reshufflePhrase(), variantIndex);
    }

    private static String variantAt(List<String> variants, int variantIndex) {
        if (variantIndex < 0 || variantIndex >= variants.size()) {
            throw new IllegalArgumentException("Неизвестный вариант Оракула: " + variantIndex);
        }
        return variants.get(variantIndex);
    }

    private static OracleTextVariants loadOrDefault(
            InterfaceLanguage language,
            Function<InterfaceLanguage, OracleTextVariants> loader
    ) {
        try {
            OracleTextVariants loaded = loader.apply(language);
            TarotContentLoader.validateOracleText(loaded);
            return loaded;
        } catch (RuntimeException exception) {
            return fallback(language);
        }
    }

    static OracleTextVariants fallback(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        Messages messages = new Messages(language);
        if (language == InterfaceLanguage.EN) {
            return variants(
                    messages.oracleError(),
                    messages.oracleErrorHint(),
                    FALLBACK_DRAW_PROMPT_EN,
                    FALLBACK_PAST_PROMPT_EN,
                    FALLBACK_PRESENT_PROMPT_EN,
                    FALLBACK_FUTURE_PROMPT_EN,
                    FALLBACK_PAST_LABEL_EN,
                    FALLBACK_PRESENT_LABEL_EN,
                    FALLBACK_FUTURE_LABEL_EN,
                    FALLBACK_RESHUFFLE_PHRASE_EN
            );
        }
        return variants(
                messages.oracleError(),
                messages.oracleErrorHint(),
                FALLBACK_DRAW_PROMPT_RU,
                FALLBACK_PAST_PROMPT_RU,
                FALLBACK_PRESENT_PROMPT_RU,
                FALLBACK_FUTURE_PROMPT_RU,
                FALLBACK_PAST_LABEL_RU,
                FALLBACK_PRESENT_LABEL_RU,
                FALLBACK_FUTURE_LABEL_RU,
                FALLBACK_RESHUFFLE_PHRASE_RU
        );
    }

    private static OracleTextVariants variants(
            String welcome,
            String intro,
            String drawPrompt,
            String pastPrompt,
            String presentPrompt,
            String futurePrompt,
            String pastLabel,
            String presentLabel,
            String futureLabel,
            String reshufflePhrase
    ) {
        return new OracleTextVariants(
                repeatedThree(welcome),
                repeatedThree(intro),
                repeatedThree(drawPrompt),
                Map.of(
                        SpreadPosition.PAST,
                        repeatedThree(pastPrompt),
                        SpreadPosition.PRESENT,
                        repeatedThree(presentPrompt),
                        SpreadPosition.FUTURE,
                        repeatedThree(futurePrompt)
                ),
                Map.of(
                        SpreadPosition.PAST,
                        pastLabel,
                        SpreadPosition.PRESENT,
                        presentLabel,
                        SpreadPosition.FUTURE,
                        futureLabel
                ),
                repeatedThree(reshufflePhrase)
        );
    }

    private static List<String> repeatedThree(String value) {
        return List.of(value, value, value);
    }
}
