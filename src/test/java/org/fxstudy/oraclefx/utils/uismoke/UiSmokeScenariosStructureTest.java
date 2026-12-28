package org.fxstudy.oraclefx.utils.uismoke;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class UiSmokeScenariosStructureTest {
    private static final List<String> SCENARIO_CLASSES = List.of(
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.StartupMenuSettingsScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.ReadingButtonBindingsScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.UserNameScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.ActiveDeckPersistenceScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.GraphicsParticlesScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.GameFlowScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.TypingShuffleScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.WindowMinimumScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.MagicKeyboardScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.Stage8IntegrationScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.SpeechBubbleScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.YesNoScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.EngineSceneScenario",
            "org.fxstudy.oraclefx.utils.uismoke.scenarios.InteractionScenario"
    );

    @Test
    void scenarioGroupsAreFinalAndUseCompositionInsteadOfInheritance() throws Exception {
        for (String className : SCENARIO_CLASSES) {
            Class<?> scenarioClass = Class.forName(className, false, getClass().getClassLoader());
            Assertions.assertTrue(Modifier.isFinal(scenarioClass.getModifiers()), className + " должен быть final");
            Assertions.assertEquals(
                    Object.class,
                    scenarioClass.getSuperclass(),
                    className + " не должен наследоваться от базового сценария"
            );
            long publicStaticMethods = Arrays
                .stream(scenarioClass.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers())
                        && Modifier.isStatic(method.getModifiers()))
                .count();
            Assertions.assertTrue(publicStaticMethods > 0, className + " должен предоставлять точку входа сценария");
        }
    }

    @Test
    void fixtureIsSharedRecordAndSupportHasNoInstanceState() throws Exception {
        Class<?> fixtureClass = Class.forName(
                "org.fxstudy.oraclefx.utils.uismoke.scenarios.ScenarioFixture",
                false,
                getClass().getClassLoader()
        );
        Class<?> supportClass = Class.forName(
                "org.fxstudy.oraclefx.utils.uismoke.scenarios.ScenarioSupport",
                false,
                getClass().getClassLoader()
        );
        Assertions.assertTrue(fixtureClass.isRecord(), "ScenarioFixture должен быть общим record-fixture");
        Assertions.assertEquals(7, fixtureClass.getRecordComponents().length, "состав ScenarioFixture");
        Assertions.assertTrue(Modifier.isFinal(supportClass.getModifiers()), "ScenarioSupport должен быть final");
        for (Method method : supportClass.getDeclaredMethods()) {
            Assertions.assertTrue(
                    Modifier.isStatic(method.getModifiers()),
                    "ScenarioSupport не должен хранить разделяемое состояние: " + method.getName()
            );
        }
    }
}
