package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Выбранные индексы вариантов текста предсказания для позиций расклада.
 * Сохраняются, чтобы при смене языка пересобрать тот же смысл предсказания.
 */
public record VariantIndices(List<Integer> indices) {
    public VariantIndices {
        Objects.requireNonNull(indices, "indices");
        indices = List.copyOf(indices);
        for (int index : indices) {
            if (index < 0) {
                throw new IllegalArgumentException("Индекс варианта не может быть отрицательным: " + index);
            }
        }
    }

    public static VariantIndices of(int... indices) {
        Objects.requireNonNull(indices, "indices");
        return new VariantIndices(Arrays.stream(indices).boxed().toList());
    }

    public static VariantIndices empty() {
        return new VariantIndices(List.of());
    }

    public int at(int position) {
        return indices.get(position);
    }

    public int size() {
        return indices.size();
    }
}
