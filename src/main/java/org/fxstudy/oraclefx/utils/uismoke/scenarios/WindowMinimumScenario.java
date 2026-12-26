package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import java.util.List;
import javafx.event.Event;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.launcher.TarotApplication;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Группа сценариев UI-smoke.
 */
public final class WindowMinimumScenario {
    private static void assertAppMenuUsableAtMinimumWindow(Scene scene, TarotController controller) throws Exception {
        ScenarioSupport.openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            scene.getRoot().layout();
            Bounds sceneBounds = new BoundingBox(0.0, 0.0, scene.getWidth(), scene.getHeight());
            assertWithin(ScenarioSupport.boundsInScene(menuPanel), sceneBounds, "панель меню внутри минимального окна");
            UiSmokeAssert.assertEquals(true, menuPanel.isVisible(), "панель меню видима на минимальном окне");
            ScenarioSupport.assertNoShowingPopupWindowInFx("меню приложения на минимальном окне");
            ScenarioSupport.assertAppMenuCursorsInFx(controller, "меню приложения на минимальном окне");
            controller.appMenu().hide();
            return null;
        });
        FxDriver.waitUntil(
                "закрытое меню приложения на минимальном окне",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.scene().getRoot().applyCss();
            settingsWindow.scene().getRoot().layout();
            if (settingsWindow.stage().getWidth() <= 0.0 || settingsWindow.stage().getHeight() <= 0.0) {
                throw new IllegalStateException("Окно настроек на минимальном окне имеет нулевой размер");
            }
            ScenarioSupport.sliderInFx(controller, ScenarioSupport.MUSIC_VOLUME_SLIDER_ID);
            ScenarioSupport.sliderInFx(controller, ScenarioSupport.SFX_VOLUME_SLIDER_ID);
            Event.fireEvent(
                    settingsWindow.scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false)
            );
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто на минимальном окне",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void runSettingsWindowClosePreservesReadingFlow(Scene scene, TarotController controller)
            throws Exception {
        String cardBefore = FxDriver.onFxThread(() -> controller.card.getText());
        String predictionBefore = FxDriver.onFxThread(() -> controller.prediction.getText());
        String chatBefore = FxDriver.onFxThread(() -> controller.chat.getText());
        TarotPhase phaseBefore = FxDriver.onFxThread(controller.tarot::phase);
        int slotCountBefore = FxDriver.onFxThread(controller.tarot::slotCount);
        String deckCounterBefore = FxDriver.onFxThread(() -> controller.deckCounter.getText());
        UiSmokeAssert.assertNonBlank(cardBefore, "карта перед проверкой закрытия окна настроек");

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false)
            );
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто по ESC без сброса гадания",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertReadingPreserved(
                controller,
                cardBefore,
                predictionBefore,
                chatBefore,
                phaseBefore,
                slotCountBefore,
                deckCounterBefore,
                "после закрытия окна настроек по ESC"
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC окна настроек");

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            Stage settingsStage = controller.settingsWindow().stage();
            Event.fireEvent(settingsStage, new WindowEvent(settingsStage, WindowEvent.WINDOW_CLOSE_REQUEST));
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто крестиком без сброса гадания",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertReadingPreserved(
                controller,
                cardBefore,
                predictionBefore,
                chatBefore,
                phaseBefore,
                slotCountBefore,
                deckCounterBefore,
                "после закрытия окна настроек крестиком"
        );
        FxDriver.waitForFocus(
                scene,
                controller.settingsMenu,
                "фокус вернулся на кнопку Меню после крестика окна настроек"
        );
    }

    private static void runMinimumWindowFlow(
            Scene scene,
            TarotController controller,
            OracleTextService oracleService,
            Path outputDirectory
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        Stage stage = FxDriver.onFxThread(() -> {
            if (scene.getWindow() instanceof Stage mainStage) {
                return mainStage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        FxDriver.onFxThread(() -> {
            stage.setWidth(TarotApplication.MIN_WIDTH);
            stage.setHeight(TarotApplication.MIN_HEIGHT);
            return null;
        });
        FxDriver.waitUntil(
                "окно уменьшено до минимального размера",
                () -> FxDriver.onFxThread(() -> Math.abs(stage.getWidth() - TarotApplication.MIN_WIDTH) <= ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                && Math.abs(stage.getHeight() - TarotApplication.MIN_HEIGHT) <= ScenarioSupport.LAYOUT_TOLERANCE_PIXELS),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        for (int slotIndex = 0; slotIndex < ScenarioSupport.THREE_CARD_COUNT; slotIndex++) {
            FxDriver.fireSlotClick(scene, controller, slotIndex);
            if (slotIndex < ScenarioSupport.THREE_CARD_COUNT - 1) {
                ScenarioSupport.waitForRevealedAndAwaiting(controller, slotIndex);
            }
        }
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 0);
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 1);
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 2);
        FxDriver.forceLayout(scene);
        assertMinimumWindowLayout(scene, controller);
        assertAppMenuUsableAtMinimumWindow(scene, controller);
        FxDriver.forceLayout(scene);
        ScenarioSupport.assertCardTextFitsWithoutVerticalScrollBar(
                controller,
                "расклад на три карты на минимальном окне"
        );
        ScenarioSupport.assertPredictionRemainsScrollable(controller);
        WritableImage minimumWindowFrame = FxDriver.snapshot(scene);
        FxDriver.save(minimumWindowFrame, outputDirectory.resolve("14-min-window-three-cards.png"));
        UiSmokeAssert.assertHasContent(minimumWindowFrame, "расклад на три карты на минимальном окне");
    }

    private static void assertMinimumWindowLayout(Scene scene, TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            assertPanelsWithinScene(scene, controller);
            assertTopPanelContents(scene, controller);
            assertRightPanelContents(controller);
            assertBottomPanelContents(scene, controller);
            assertSlotsAvailable(scene, controller);
            assertPositionLabelsInsideCanvas(scene);
            return null;
        });
    }

    private static void assertPanelsWithinScene(Scene scene, TarotController controller) {
        Bounds sceneBounds = new BoundingBox(0.0, 0.0, scene.getWidth(), scene.getHeight());
        Bounds topBounds = ScenarioSupport.boundsInScene(requiredNode(scene.lookup(".top-panel"), "верхняя панель"));
        Bounds bottomBounds =
                ScenarioSupport.boundsInScene(requiredNode(controller.questionField.getParent(), "нижняя панель"));
        Bounds rightBounds = ScenarioSupport.boundsInScene(requiredNode(controller.card.getParent(), "правая панель"));
        Bounds bubbleBounds = ScenarioSupport.boundsInScene(requiredNode(controller.chat, "речевое облако Оракула"));
        Bounds tarotBounds = ScenarioSupport.boundsInScene(controller.tarot);
        Bounds canvasBounds = ScenarioSupport.boundsInScene(FxDriver.canvasNodeInFx(scene));
        assertWithin(topBounds, sceneBounds, "верхняя панель внутри окна");
        assertWithin(bottomBounds, sceneBounds, "нижняя панель внутри окна");
        assertWithin(rightBounds, sceneBounds, "правая панель внутри окна");
        assertWithin(bubbleBounds, sceneBounds, "речевое облако Оракула внутри окна");
        assertWithin(tarotBounds, sceneBounds, "сцена карт внутри окна");
        assertWithin(canvasBounds, tarotBounds, "полотно карт внутри сцены карт");
        assertNoOverlap(topBounds, bottomBounds, "верхняя и нижняя панели");
        assertNoOverlap(topBounds, rightBounds, "верхняя и правая панели");
        assertNoOverlap(topBounds, tarotBounds, "верхняя панель и сцена карт");
        assertNoOverlap(bottomBounds, rightBounds, "нижняя и правая панели");
        assertNoOverlap(bottomBounds, tarotBounds, "нижняя панель и сцена карт");
        assertNoOverlap(rightBounds, tarotBounds, "правая панель и сцена карт");
        assertNoOverlap(bubbleBounds, topBounds, "речевое облако и верхняя панель");
        assertNoOverlap(bubbleBounds, rightBounds, "речевое облако и правая панель");
        assertNoOverlap(bubbleBounds, bottomBounds, "речевое облако и нижняя панель");
    }

    private static void assertTopPanelContents(Scene scene, TarotController controller) {
        Bounds topBounds = ScenarioSupport.boundsInScene(requiredNode(scene.lookup(".top-panel"), "верхняя панель"));
        Node deckCounter = ScenarioSupport.deckCounterLabelInFx(scene, "на минимальном окне");
        Node settingsMenu = requiredNode(controller.settingsMenu, "меню настроек");
        assertWithin(ScenarioSupport.boundsInScene(deckCounter), topBounds, "счётчик внутри верхней панели");
        assertWithin(ScenarioSupport.boundsInScene(settingsMenu), topBounds, "меню настроек внутри верхней панели");
        assertNoOverlap(
                ScenarioSupport.boundsInScene(deckCounter),
                ScenarioSupport.boundsInScene(settingsMenu),
                "счётчик и меню настроек"
        );
        assertNotClipped(deckCounter, "счётчик активной колоды");
    }

    private static void assertRightPanelContents(TarotController controller) {
        Bounds rightBounds = ScenarioSupport.boundsInScene(requiredNode(controller.card.getParent(), "правая панель"));
        Node[] rightChildren = {controller.card, controller.prediction};
        String[] rightNames = {"область карт", "предсказание"};
        for (int childIndex = 0; childIndex < rightChildren.length; childIndex++) {
            assertWithin(
                    ScenarioSupport.boundsInScene(rightChildren[childIndex]),
                    rightBounds,
                    rightNames[childIndex] + " внутри правой панели"
            );
            if (childIndex > 0) {
                assertNoOverlap(
                        ScenarioSupport.boundsInScene(rightChildren[childIndex - 1]),
                        ScenarioSupport.boundsInScene(rightChildren[childIndex]),
                        "соседние области правой панели: " + rightNames[childIndex - 1] + " и " + rightNames[childIndex]
                );
            }
        }
        if (controller.chat.getParent() == controller.card.getParent()) {
            throw new IllegalStateException("Речевое облако Оракула не должно находиться в правой панели");
        }
    }

    private static void assertBottomPanelContents(Scene scene, TarotController controller) {
        Bounds bottomBounds =
                ScenarioSupport.boundsInScene(requiredNode(controller.questionField.getParent(), "нижняя панель"));
        Node[] bottomChildren = {
                ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR),
                ScenarioSupport.findButton(scene, ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR),
                ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR),
                ScenarioSupport.findButton(scene, ScenarioSupport.MAJOR_ARCANA_THREE_BUTTON_SELECTOR),
                ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR),
                controller.questionField,
        };
        String[] bottomNames = {
                "Полная колода",
                "Старшие арканы",
                "Полная · 3 карты",
                "Старшие · 3 карты",
                "Сброс колоды",
                "поле вопроса",
        };
        for (int childIndex = 0; childIndex < bottomChildren.length; childIndex++) {
            Node child = bottomChildren[childIndex];
            Bounds childBounds = ScenarioSupport.boundsInScene(child);
            assertWithin(childBounds, bottomBounds, bottomNames[childIndex] + " внутри нижней панели");
            assertBottomChildFits(controller, child, childBounds, bottomNames[childIndex]);
            if (childIndex > 0) {
                assertNoOverlap(
                        ScenarioSupport.boundsInScene(bottomChildren[childIndex - 1]),
                        childBounds,
                        "соседние элементы нижней панели: " + bottomNames[childIndex - 1] + " и " + bottomNames[childIndex]
                );
            }
        }
    }

    private static void assertBottomChildFits(
            TarotController controller,
            Node child,
            Bounds childBounds,
            String childName
    ) {
        if (child == controller.questionField) {
            if (childBounds.getWidth() + ScenarioSupport.LAYOUT_TOLERANCE_PIXELS < controller.questionField.getMinWidth()) {
                throw new IllegalStateException(
                        "Поле вопроса сжато меньше минимальной ширины на минимальном окне: " + childBounds.getWidth()
                );
            }
            return;
        }
        assertNotClipped(child, "нижняя панель: " + childName);
    }

    private static void assertSlotsAvailable(Scene scene, TarotController controller) {
        Bounds canvasBounds = ScenarioSupport.boundsInScene(FxDriver.canvasNodeInFx(scene));
        for (int slotIndex = 0; slotIndex < ScenarioSupport.THREE_CARD_COUNT; slotIndex++) {
            Point2D center = controller.tarot.slotCenter(slotIndex);
            if (center.getX() <= 0.0
                    || center.getX() >= canvasBounds.getWidth()
                    || center.getY() <= 0.0
                    || center.getY() >= canvasBounds.getHeight()) {
                throw new IllegalStateException(
                        "Центр карты " + slotIndex + " вне полотна на минимальном окне: " + center
                );
            }
            UiSmokeAssert.assertEquals(
                    slotIndex,
                    controller.tarot.hitTest(center.getX(), center.getY()),
                    "карта " + slotIndex + " доступна для выбора на минимальном окне"
            );
        }
    }

    private static void assertPositionLabelsInsideCanvas(Scene scene) {
        Bounds canvasBounds = ScenarioSupport.boundsInScene(FxDriver.canvasNodeInFx(scene));
        List<Label> labels = ScenarioSupport.positionLabelsInFx(scene);
        if (labels.size() != ScenarioSupport.THREE_CARD_COUNT) {
            throw new IllegalStateException(
                    "На минимальном окне ожидались три подписи позиций, получено " + labels.size()
            );
        }
        for (Label label : labels) {
            assertWithin(
                    ScenarioSupport.boundsInScene(label),
                    canvasBounds,
                    "подпись «" + label.getText() + "» внутри сцены карт"
            );
        }
    }

    private static Node requiredNode(Node node, String description) {
        if (node == null) {
            throw new IllegalStateException("Не найден элемент: " + description);
        }
        return node;
    }

    private static void assertWithin(Bounds inner, Bounds outer, String description) {
        if (inner.getMinX() < outer.getMinX() - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                || inner.getMinY() < outer.getMinY() - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                || inner.getMaxX() > outer.getMaxX() + ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                || inner.getMaxY() > outer.getMaxY() + ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(description + ": " + inner + " выходит за " + outer);
        }
    }

    private static void assertNoOverlap(Bounds first, Bounds second, String description) {
        double overlapX = Math.min(first.getMaxX(), second.getMaxX()) - Math.max(first.getMinX(), second.getMinX());
        double overlapY = Math.min(first.getMaxY(), second.getMaxY()) - Math.max(first.getMinY(), second.getMinY());
        if (overlapX > ScenarioSupport.LAYOUT_TOLERANCE_PIXELS && overlapY > ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Перекрытие на минимальном окне: " + description + ": " + first + " и " + second
            );
        }
    }

    private static void assertNotClipped(Node node, String description) {
        if (node instanceof Region region) {
            double prefWidth = region.prefWidth(-1);
            if (node.getLayoutBounds().getWidth() + ScenarioSupport.LAYOUT_TOLERANCE_PIXELS < prefWidth) {
                throw new IllegalStateException(
                        "Элемент обрезан по ширине на минимальном окне: "
                        + description
                        + ": ширина "
                        + node.getLayoutBounds().getWidth()
                        + " меньше нужной "
                        + prefWidth
                );
            }
        }
    }

    public static void runMinimumWindow(ScenarioFixture fixture) throws Exception {
        runMinimumWindowFlow(fixture.scene(), fixture.controller(), fixture.oracleService(), fixture.outputDirectory());
    }

    public static void runSettingsWindowClosePreservesReading(ScenarioFixture fixture) throws Exception {
        runSettingsWindowClosePreservesReadingFlow(fixture.scene(), fixture.controller());
    }

    private WindowMinimumScenario() {
    }
}
