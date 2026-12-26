package org.fxstudy.oraclefx.launcher;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class StartupPipelineTest {
    @Test
    void defaultStagesFollowDeclaredInitializationOrder() {
        Assertions.assertEquals(
                List.of(
                        StartupStage.SETTINGS_AND_LANGUAGE,
                        StartupStage.CONTENT_CATALOGS,
                        StartupStage.READING_HISTORY,
                        StartupStage.FONTS_AND_CURSORS,
                        StartupStage.CARD_CACHES,
                        StartupStage.ORACLE_STATIC_LAYERS
                ),
                StartupStage.orderedStages()
        );
    }

    @Test
    void runsStagesInOrderAndReportsMonotonicProgressWithinZeroToOne() {
        AtomicLong clockNanos = new AtomicLong(1_000_000_000L);
        List<StartupStage> executedStages = new ArrayList<>();
        List<StartupProgress> progressEvents = new ArrayList<>();
        List<StartupPipeline.Step> steps = new ArrayList<>();
        for (StartupStage stage : StartupStage.orderedStages()) {
            steps.add(new StartupPipeline.Step(stage, () -> {
                executedStages.add(stage);
                clockNanos.addAndGet(25_000_000L);
            }));
        }
        StartupPipeline pipeline = new StartupPipeline(steps, new StartupPipeline.Listener() {
            @Override
            public void onProgress(StartupProgress progress) {
                progressEvents.add(progress);
            }
        }, clockNanos::get);

        long elapsedNanos = pipeline.run();

        Assertions.assertEquals(StartupStage.orderedStages(), executedStages, "этапы выполняются в объявленном порядке");
        Assertions.assertEquals(6 * 25_000_000L, elapsedNanos, "длительность считается по внедрённому времени");
        Assertions.assertFalse(progressEvents.isEmpty(), "прогресс наблюдаем");
        Assertions.assertEquals(0.0, progressEvents.getFirst().fraction(), 0.0, "старт с нулевого прогресса");
        Assertions.assertTrue(progressEvents.getLast().isComplete(), "финальный прогресс завершён");
        Assertions.assertEquals(1.0, progressEvents.getLast().fraction(), 0.0, "финальный прогресс равен 1");
        double previousFraction = -1.0;
        for (StartupProgress progress : progressEvents) {
            Assertions.assertEquals(6, progress.totalStages());
            Assertions.assertTrue(progress.fraction() >= 0.0 && progress.fraction() <= 1.0);
            Assertions.assertTrue(
                    progress.fraction() >= previousFraction,
                    "прогресс не должен убывать: " + previousFraction + " -> " + progress.fraction()
            );
            previousFraction = progress.fraction();
        }
    }

    @Test
    void isolatesStageErrorAndContinuesRemainingStages() {
        StartupStage failingStage = StartupStage.READING_HISTORY;
        IllegalStateException expectedError = new IllegalStateException("boom");
        List<StartupStage> executedStages = new ArrayList<>();
        List<StartupStage> failedStages = new ArrayList<>();
        List<Throwable> errors = new ArrayList<>();
        List<StartupProgress> progressEvents = new ArrayList<>();
        List<StartupPipeline.Step> steps = List.of(
                new StartupPipeline.Step(StartupStage.SETTINGS_AND_LANGUAGE, () -> executedStages.add(
                        StartupStage.SETTINGS_AND_LANGUAGE
                )),
                new StartupPipeline.Step(failingStage, () -> {
                    executedStages.add(failingStage);
                    throw expectedError;
                }),
                new StartupPipeline.Step(StartupStage.CONTENT_CATALOGS, () -> executedStages.add(
                        StartupStage.CONTENT_CATALOGS
                ))
        );
        StartupPipeline pipeline = new StartupPipeline(steps, new StartupPipeline.Listener() {
            @Override
            public void onProgress(StartupProgress progress) {
                progressEvents.add(progress);
            }

            @Override
            public void onStageFailed(StartupStage stage, Throwable error) {
                failedStages.add(stage);
                errors.add(error);
            }
        });

        long elapsedNanos = pipeline.run();

        Assertions.assertTrue(elapsedNanos >= 0L);
        Assertions.assertEquals(
                List.of(StartupStage.SETTINGS_AND_LANGUAGE, failingStage, StartupStage.CONTENT_CATALOGS),
                executedStages,
                "после сбоя выполняются оставшиеся этапы"
        );
        Assertions.assertEquals(List.of(failingStage), failedStages);
        Assertions.assertEquals(List.of(expectedError), errors);
        Assertions.assertTrue(progressEvents.getLast().isComplete(), "конвейер доходит до полного прогресса");
        Assertions.assertEquals(1.0, progressEvents.getLast().fraction(), 0.0);
    }

    @Test
    void errorStageDoesNotPreventFinalProgress() {
        List<StartupProgress> progressEvents = new ArrayList<>();
        StartupPipeline pipeline = new StartupPipeline(
                List.of(
                        new StartupPipeline.Step(StartupStage.SETTINGS_AND_LANGUAGE, () -> {
                            throw new AssertionError("stage failure");
                        }),
                        new StartupPipeline.Step(StartupStage.CONTENT_CATALOGS, () -> {})
                ),
                new StartupPipeline.Listener() {
                    @Override
                    public void onProgress(StartupProgress progress) {
                        progressEvents.add(progress);
                    }
                }
        );

        pipeline.run();

        Assertions.assertTrue(progressEvents.getLast().isComplete());
        Assertions.assertEquals(1.0, progressEvents.getLast().fraction(), 0.0);
    }

    @Test
    void emptyPipelineDoesNotAddArtificialDelayNearThreshold() {
        List<StartupPipeline.Step> steps = List.of(
                new StartupPipeline.Step(StartupStage.SETTINGS_AND_LANGUAGE, () -> {}),
                new StartupPipeline.Step(StartupStage.CONTENT_CATALOGS, () -> {}),
                new StartupPipeline.Step(StartupStage.READING_HISTORY, () -> {}),
                new StartupPipeline.Step(StartupStage.FONTS_AND_CURSORS, () -> {}),
                new StartupPipeline.Step(StartupStage.CARD_CACHES, () -> {}),
                new StartupPipeline.Step(StartupStage.ORACLE_STATIC_LAYERS, () -> {})
        );
        StartupPipeline pipeline = new StartupPipeline(steps, new StartupPipeline.Listener() {
        });

        long elapsedNanos = pipeline.run();

        Assertions.assertTrue(
                elapsedNanos < StartupSplashPolicy.DEFAULT_THRESHOLD_NANOS,
                "конвейер без работы не ждёт порог splash: " + elapsedNanos
        );
    }

    @Test
    void progressValidatesBoundsAndFraction() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new StartupProgress(
                -1,
                2,
                StartupStage.SETTINGS_AND_LANGUAGE
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new StartupProgress(
                3,
                2,
                StartupStage.SETTINGS_AND_LANGUAGE
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new StartupProgress(
                0,
                0,
                StartupStage.SETTINGS_AND_LANGUAGE
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new StartupProgress(0, 2, null));
        Assertions.assertEquals(0.5, new StartupProgress(1, 2, StartupStage.CONTENT_CATALOGS).fraction(), 0.0);
    }
}
