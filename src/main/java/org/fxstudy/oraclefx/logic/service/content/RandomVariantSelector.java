package org.fxstudy.oraclefx.logic.service.content;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Выбирает случайный вариант из непустого списка с помощью внедряемого генератора.
 */
public final class RandomVariantSelector {
    private final RandomGenerator random;

    public RandomVariantSelector(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Возвращает случайный индекс в диапазоне {@code [0, bound)}.
     */
    public int pickIndex(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("Размер списка вариантов должен быть положительным: " + bound);
        }
        return random.nextInt(bound);
    }

    /**
     * Возвращает случайный элемент непустого списка.
     */
    public <T> T pick(List<T> values) {
        Objects.requireNonNull(values, "values");
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Список вариантов пуст");
        }
        return values.get(pickIndex(values.size()));
    }
}
