package org.fxstudy.oraclefx.logic.service.content;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoCardMeaning;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoComposition;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoPosition;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdict;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdictTemplate;

/**
 * Чистый детерминированный компоновщик «Да или Нет»: по упорядоченной тройке
 * карт и индексу варианта собирает блоки «Да», «Нет», строку итога и
 * рекомендацию из фрагментов всех трёх карт и шаблона класса итога. Компоновщик
 * не зависит от колоды и допускает любые id карт в упорядоченной тройке, что
 * позволяет проверять уникальность композиции на всём пространстве троек.
 */
public final class YesNoComposer {
    public static final int CARD_COUNT = YesNoPosition.COUNT;
    private static final String BLOCK_SEPARATOR = "\n\n";
    private static final String FRAGMENT_SEPARATOR = " ";
    private static final String BLOCK_LINE_SEPARATOR = "\n";
    private static final int HASH_INITIAL = 0x811c9dc5;
    private static final int HASH_PRIME = 0x01000193;

    /**
     * Стабильно выводит индекс варианта «Да или Нет» из упорядоченной тройки
     * id карт в порядке позиций «Да»/«Нет»/«Рекомендация» (FNV-1a, {@code mod 3}).
     */
    public static int variantIndexFor(List<Integer> orderedCardIds) {
        requireOrderedCardIds(orderedCardIds);
        int key = HASH_INITIAL;
        for (int cardId : orderedCardIds) {
            key = (key ^ cardId) * HASH_PRIME;
        }
        return Math.floorMod(key, YesNoCardMeaning.VARIANT_COUNT);
    }

    public YesNoComposition compose(YesNoContent content, List<Integer> orderedCardIds, int variantIndex) {
        Objects.requireNonNull(content, "content");
        requireOrderedCardIds(orderedCardIds);
        if (variantIndex < 0 || variantIndex >= YesNoCardMeaning.VARIANT_COUNT) {
            throw new IllegalArgumentException("Неизвестный вариант «Да или Нет»: " + variantIndex);
        }
        List<YesNoCardMeaning> meanings = orderedCardIds.stream().map(content::meaning).toList();
        int polaritySum = meanings.stream().mapToInt(YesNoCardMeaning::polarity).sum();
        YesNoVerdict verdict = YesNoVerdict.fromPolaritySum(polaritySum);
        YesNoVerdictTemplate template = content.template(verdict);
        String yesText = meanings.get(YesNoPosition.YES.index()).yesVariants().get(variantIndex);
        String noText = meanings.get(YesNoPosition.NO.index()).noVariants().get(variantIndex);
        String recommendationFragments = meanings
            .stream()
            .map(meaning -> meaning.recommendationVariants().get(variantIndex))
            .collect(Collectors.joining(FRAGMENT_SEPARATOR));
        String recommendationText = template.render(recommendationFragments);
        String yesBlock = content.labels().yesLabel() + BLOCK_LINE_SEPARATOR + yesText;
        String noBlock = content.labels().noLabel() + BLOCK_LINE_SEPARATOR + noText;
        String outcomeLine = content.labels().outcomeLine(template.label());
        String recommendationBlock = content.labels().recommendation() + BLOCK_LINE_SEPARATOR + recommendationText;
        String fullText = String.join(BLOCK_SEPARATOR, yesBlock, noBlock, outcomeLine, recommendationBlock);
        return new YesNoComposition(verdict, yesBlock, noBlock, outcomeLine, recommendationText, fullText);
    }

    private static void requireOrderedCardIds(List<Integer> orderedCardIds) {
        Objects.requireNonNull(orderedCardIds, "orderedCardIds");
        if (orderedCardIds.size() != CARD_COUNT) {
            throw new IllegalArgumentException(
                    "Для «Да или Нет» нужны ровно " + CARD_COUNT + " карты: " + orderedCardIds.size()
            );
        }
        for (int positionIndex = 0; positionIndex < CARD_COUNT; positionIndex++) {
            Objects.requireNonNull(orderedCardIds.get(positionIndex), "orderedCardIds[" + positionIndex + "]");
        }
    }
}
