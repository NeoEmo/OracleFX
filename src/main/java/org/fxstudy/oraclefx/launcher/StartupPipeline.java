package org.fxstudy.oraclefx.launcher;

import java.util.List;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * Управляемый конвейер этапов запуска: выполняет этапы по порядку, сообщает
 * наблюдаемый прогресс и изолирует ошибку любого этапа, чтобы запуск
 * приложения продолжался с безопасными значениями.
 */
public final class StartupPipeline {
    @FunctionalInterface
    public interface Task {
        void run() throws Exception;
    }

    public record Step(StartupStage stage, Task task) {
        public Step {
            Objects.requireNonNull(stage, "stage");
            Objects.requireNonNull(task, "task");
        }
    }

    public interface Listener {
        default void onProgress(StartupProgress progress) {}

        default void onStageFailed(StartupStage stage, Throwable error) {}
    }

    private final List<Step> steps;
    private final Listener listener;
    private final LongSupplier nanoTimeSource;

    public StartupPipeline(List<Step> steps, Listener listener) {
        this(steps, listener, System::nanoTime);
    }

    StartupPipeline(List<Step> steps, Listener listener, LongSupplier nanoTimeSource) {
        Objects.requireNonNull(steps, "steps");
        if (steps.isEmpty()) {
            throw new IllegalArgumentException("Конвейер запуска должен содержать хотя бы один этап");
        }
        this.steps = List.copyOf(steps);
        this.listener = Objects.requireNonNull(listener, "listener");
        this.nanoTimeSource = Objects.requireNonNull(nanoTimeSource, "nanoTimeSource");
    }

    /**
     * Выполняет этапы по порядку без искусственных пауз. Ошибка этапа
     * передаётся слушателю, но не прерывает оставшиеся этапы.
     *
     * @return фактическая длительность выполнения по источнику времени
     */
    public long run() {
        long startedAtNanos = nanoTimeSource.getAsLong();
        int totalStages = steps.size();
        for (int stageIndex = 0; stageIndex < totalStages; stageIndex++) {
            Step step = steps.get(stageIndex);
            notifyProgress(new StartupProgress(stageIndex, totalStages, step.stage()));
            try {
                step.task().run();
            } catch (Throwable error) {
                if (error instanceof VirtualMachineError) {
                    throw (Error) error;
                }
                notifyStageFailed(step.stage(), error);
            }
            notifyProgress(new StartupProgress(stageIndex + 1, totalStages, step.stage()));
        }
        return nanoTimeSource.getAsLong() - startedAtNanos;
    }

    private void notifyProgress(StartupProgress progress) {
        try {
            listener.onProgress(progress);
        } catch (RuntimeException | LinkageError _) {
            // Ошибка наблюдателя прогресса не должна прерывать запуск приложения.
        }
    }

    private void notifyStageFailed(StartupStage stage, Throwable error) {
        try {
            listener.onStageFailed(stage, error);
        } catch (RuntimeException | LinkageError _) {
            // Ошибка обработчика сбоя не должна прерывать запуск приложения.
        }
    }
}
