package org.fxstudy.oraclefx.launcher;

import java.util.Objects;

/**
 * Наблюдаемый прогресс конвейера запуска: сколько этапов завершено из общего
 * числа и какой этап выполняется сейчас.
 */
public record StartupProgress(int completedStages, int totalStages, StartupStage activeStage) {
    public StartupProgress {
        if (totalStages <= 0) {
            throw new IllegalArgumentException("Общее число этапов запуска должно быть положительным: " + totalStages);
        }
        if (completedStages < 0 || completedStages > totalStages) {
            throw new IllegalArgumentException(
                    "Завершённых этапов должно быть от 0 до " + totalStages + ": " + completedStages
            );
        }
        Objects.requireNonNull(activeStage, "activeStage");
    }

    /**
     * Доля завершённых этапов в диапазоне 0..1 для прогресс-бара.
     */
    public double fraction() {
        return (double) completedStages / totalStages;
    }

    public boolean isComplete() {
        return completedStages == totalStages;
    }
}
