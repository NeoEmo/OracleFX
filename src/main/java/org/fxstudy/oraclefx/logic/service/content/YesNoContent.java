package org.fxstudy.oraclefx.logic.service.content;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoCardMeaning;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoLabels;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdict;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdictTemplate;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Валидированный локализованный глоссарий «Да или Нет»: подписи, шаблоны
 * пяти классов итога и значения всех 78 карт.
 */
public record YesNoContent(
        InterfaceLanguage language,
        int contentVersion,
        YesNoLabels labels,
        Map<YesNoVerdict, YesNoVerdictTemplate> verdictTemplates,
        Map<Integer, YesNoCardMeaning> cardMeanings
) {
    public static final int CARD_COUNT = 78;
    public static final int LAST_CARD_ID = CARD_COUNT - 1;

    public YesNoContent {
        Objects.requireNonNull(language, "language");
        if (contentVersion <= 0) {
            throw new IllegalArgumentException("Версия контента должна быть положительной: " + contentVersion);
        }
        Objects.requireNonNull(labels, "labels");
        Objects.requireNonNull(verdictTemplates, "verdictTemplates");
        Objects.requireNonNull(cardMeanings, "cardMeanings");
        verdictTemplates = copyVerdictTemplates(verdictTemplates);
        cardMeanings = copyCardMeanings(cardMeanings);
        validateFragmentUniqueness(cardMeanings, language);
    }

    public YesNoCardMeaning meaning(int cardId) {
        YesNoCardMeaning meaning = cardMeanings.get(cardId);
        if (meaning == null) {
            throw new IllegalArgumentException("Неизвестная карта «Да или Нет»: " + cardId);
        }
        return meaning;
    }

    public YesNoVerdictTemplate template(YesNoVerdict verdict) {
        Objects.requireNonNull(verdict, "verdict");
        YesNoVerdictTemplate template = verdictTemplates.get(verdict);
        if (template == null) {
            throw new IllegalArgumentException("Нет шаблона итога «Да или Нет»: " + verdict);
        }
        return template;
    }

    private static Map<YesNoVerdict, YesNoVerdictTemplate> copyVerdictTemplates(
            Map<YesNoVerdict, YesNoVerdictTemplate> source
    ) {
        EnumMap<YesNoVerdict, YesNoVerdictTemplate> copy = new EnumMap<>(YesNoVerdict.class);
        for (YesNoVerdict verdict : YesNoVerdict.values()) {
            YesNoVerdictTemplate template = source.get(verdict);
            if (template == null) {
                throw new IllegalArgumentException("Отсутствует шаблон класса итога: " + verdict);
            }
            if (template.verdict() != verdict) {
                throw new IllegalArgumentException("Шаблон итога не совпадает с ключом: " + verdict);
            }
            copy.put(verdict, template);
        }
        if (source.size() != YesNoVerdict.values().length) {
            throw new IllegalArgumentException("Лишние шаблоны классов итога в контенте");
        }
        return Map.copyOf(copy);
    }

    private static Map<Integer, YesNoCardMeaning> copyCardMeanings(Map<Integer, YesNoCardMeaning> source) {
        if (source.size() != CARD_COUNT) {
            throw new IllegalArgumentException(
                    "Глоссарий «Да или Нет» должен содержать " + CARD_COUNT + " карт, а не " + source.size()
            );
        }
        for (int cardId = 0; cardId < CARD_COUNT; cardId++) {
            YesNoCardMeaning meaning = source.get(cardId);
            if (meaning == null) {
                throw new IllegalArgumentException("В глоссарии «Да или Нет» отсутствует карта " + cardId);
            }
            if (meaning.cardId() != cardId) {
                throw new IllegalArgumentException("Ключ карты не совпадает с id: " + cardId);
            }
        }
        return Map.copyOf(source);
    }

    private static void validateFragmentUniqueness(
            Map<Integer, YesNoCardMeaning> cardMeanings,
            InterfaceLanguage language
    ) {
        Set<String> yesFragments = new HashSet<>();
        Set<String> noFragments = new HashSet<>();
        Set<String> recommendationFragments = new HashSet<>();
        for (YesNoCardMeaning meaning : cardMeanings.values()) {
            addUnique(yesFragments, meaning.yesVariants(), "yes", language);
            addUnique(noFragments, meaning.noVariants(), "no", language);
            addUnique(recommendationFragments, meaning.recommendationVariants(), "recommendation", language);
        }
    }

    private static void addUnique(Set<String> seen, List<String> variants, String position, InterfaceLanguage language) {
        for (String variant : variants) {
            if (!seen.add(variant)) {
                throw new IllegalArgumentException(
                        "Дублирующийся фрагмент " + position + " (" + language + "): " + variant
                );
            }
        }
    }
}
