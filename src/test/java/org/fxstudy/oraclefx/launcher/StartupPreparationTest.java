package org.fxstudy.oraclefx.launcher;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoLabels;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.content.YesNoContent;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeedLoader;
import org.fxstudy.oraclefx.logic.service.content.internal.H2YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StartupPreparationTest {
    @Test
    void buildStepsInDeclaredStageOrder() {
        StartupContext context = new StartupContext();
        StartupPreparation preparation = new StartupPreparation(context, Runnable::run, 1400.0, 800.0);

        List<StartupPipeline.Step> steps = preparation.steps();

        Assertions.assertEquals(StartupStage.orderedStages(), steps
            .stream()
            .map(StartupPipeline.Step::stage)
            .toList());
        Assertions.assertEquals(6, steps.size());
    }

    @Test
    void contextStartsWithSafeDefaultsWhenStagesDidNotRun() {
        StartupContext context = new StartupContext();

        Assertions.assertEquals(InterfaceLanguage.RU, context.language());
        Assertions.assertEquals(GraphicsSettings.defaults(), context.graphicsSettings());
        Assertions.assertTrue(context.historyCardIds().isEmpty());
        Assertions.assertTrue(context.icons().isEmpty());
        Assertions.assertNull(context.historyService());
        Assertions.assertNull(context.messages());
        Assertions.assertNull(context.yesNoContentRepository());
    }

    @Test
    void warmsAndStoresSingleContentRepositoryInContext() throws Exception {
        StartupContext context = new StartupContext();
        context.setLanguage(InterfaceLanguage.EN);
        AtomicInteger createdCount = new AtomicInteger();
        AtomicInteger contentCalls = new AtomicInteger();
        YesNoContentRepository repository = new YesNoContentRepository() {
            @Override
            public YesNoContent content(InterfaceLanguage language) {
                contentCalls.incrementAndGet();
                return YesNoSeedLoader.loadStandard().content(language);
            }
        };
        StartupPreparation preparation = new StartupPreparation(context, Runnable::run, 1400.0, 800.0, () -> {
            createdCount.incrementAndGet();
            return repository;
        });

        runStage(preparation, StartupStage.CONTENT_CATALOGS);

        Assertions.assertEquals(1, createdCount.get());
        Assertions.assertSame(repository, context.yesNoContentRepository());
        Assertions.assertEquals(1, contentCalls.get());
        Assertions.assertNotNull(context.messages());
    }

    @Test
    void applicationDependenciesReuseWarmedRepositoryWithoutSecondInitialization(@TempDir Path tempDir) throws Exception {
        String previousContentFile = System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
        Path databaseFile = tempDir.resolve("content.mv.db");
        try {
            System.setProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, databaseFile.toString());
            StartupContext context = new StartupContext();
            StartupPreparation preparation = new StartupPreparation(context, Runnable::run, 1400.0, 800.0);

            runStage(preparation, StartupStage.CONTENT_CATALOGS);

            Assertions.assertTrue(Files.isRegularFile(databaseFile), "прогрев создал изолированную H2-базу");
            Assertions.assertInstanceOf(H2YesNoContentRepository.class, context.yesNoContentRepository());
            String changedLabel = "Изменённая подпись после прогрева";
            try (Connection connection = openDatabase(databaseFile);
                    Statement statement = connection.createStatement()
            ) {
                statement.executeUpdate(("UPDATE content_label SET label_value = '%s' WHERE language = 'ru' AND "
                        + "label_key = 'yes'")
                    .formatted(changedLabel)
                );
            }

            TarotControllerDependencies dependencies = TarotApplication.createDependencies(
                    context,
                        location -> {},
                    SilentSoundEffects.INSTANCE,
                    SilentMusicEngine.INSTANCE
            );
            YesNoLabels labels = dependencies.tarotService().yesNoLabels(InterfaceLanguage.RU);

            Assertions.assertEquals(
                    YesNoSeedLoader.loadStandard().content(InterfaceLanguage.RU).labels().yesLabel(),
                    labels.yesLabel(),
                    "TarotService использует прогретый экземпляр репозитория, а не создаёт второй"
            );
            Assertions.assertNotEquals(changedLabel, labels.yesLabel());
        } finally {
            restoreProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, previousContentFile);
        }
    }

    private static void runStage(StartupPreparation preparation, StartupStage stage) throws Exception {
        StartupPipeline.Step step =
                preparation
            .steps()
            .stream()
            .filter(candidate -> candidate.stage() == stage)
            .findFirst()
            .orElseThrow();
        step.task().run();
    }

    private static Connection openDatabase(Path databaseFile) throws Exception {
        String path = databaseFile.toAbsolutePath().toString().replace('\\', '/');
        String base = path.endsWith(".mv.db") ? path.substring(0, path.length() - ".mv.db".length()) : path;
        return DriverManager.getConnection("jdbc:h2:file:" + base + ";DB_CLOSE_ON_EXIT=FALSE", "sa", "");
    }

    private static void restoreProperty(String key, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previousValue);
        }
    }
}
