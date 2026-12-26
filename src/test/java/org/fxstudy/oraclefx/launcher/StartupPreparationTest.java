package org.fxstudy.oraclefx.launcher;

import java.util.List;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
    }
}
