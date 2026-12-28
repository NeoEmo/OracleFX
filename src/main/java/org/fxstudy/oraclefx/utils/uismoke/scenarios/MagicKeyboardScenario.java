package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.ui.internal.KeySymbol;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonLayout;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonOverlay;
import org.fxstudy.oraclefx.ui.internal.magic.MagicPlacement;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Группа сценариев UI-smoke.
 */
public final class MagicKeyboardScenario {
    private static void runMagicButtonsAndKeyboardFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            OracleTextService oracleService,
            KeyBindingsPreferences isolatedKeyBindingsPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            RecordingSoundEffects soundEffects,
            Path outputDirectory
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        ScenarioSupport.restoreDefaultWindowSize(scene);
        FxDriver.onFxThread(() -> {
            controller.appMenu().hide();
            ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "стартовое состояние после сброса перед магическими кнопками",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.EMPTY
                && !controller.hasActiveReading()
                && russian
                            .deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE)
                            .equals(controller.deckCounter.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForWelcomeText(controller, oracleText, russian);
        FxDriver.onFxThread(() -> {
            controller.questionField.requestFocus();
            return null;
        });
        FxDriver.waitForFocus(
                scene,
                controller.questionField,
                "фокус в поле вопроса до проверки недоступных экспортных кнопок"
        );
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.settingsMenu, "TAB пропускает недоступные кнопки Копировать и Экспорт");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(
                scene,
                controller.questionField,
                "SHIFT+TAB пропускает недоступные кнопки Копировать и Экспорт"
        );
        FxDriver.onFxThread(() -> {
            controller.menuTrigger().requestFocus();
            return null;
        });
        FxDriver.waitForFocus(
                scene,
                controller.menuTrigger(),
                "фокус вернулся на кнопку Меню перед проверкой магических кнопок"
        );
        FxDriver.forceLayout(scene);
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "магические кнопки главного окна"
        );
        assertMainMagicButtons(scene, controller);
        assertClickOutsideMagicButtonsNotIntercepted(scene, controller);
        WritableImage mainMagicFrame = FxDriver.snapshot(scene);
        FxDriver.save(mainMagicFrame, outputDirectory.resolve("16-magic-main.png"));
        UiSmokeAssert.assertHasContent(mainMagicFrame, "магические кнопки главного окна");

        Point2D menuBadgeBeforeResize = FxDriver.onFxThread(() -> controller.magicButtonCenter(6).orElseThrow());
        Point2D bottomBadgeBeforeResize = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow());
        Stage mainStage = FxDriver.onFxThread(() -> {
            if (scene.getWindow() instanceof Stage stage) {
                return stage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        FxDriver.onFxThread(() -> {
            mainStage.setWidth(ScenarioSupport.SCENE_WIDTH - 140.0);
            mainStage.setHeight(ScenarioSupport.SCENE_HEIGHT - 40.0);
            return null;
        });
        FxDriver.waitUntil(
                "окно уменьшено для пересчёта магических кнопок",
                () -> FxDriver.onFxThread(() -> scene.getWidth() < ScenarioSupport.SCENE_WIDTH - 80.0
                && scene.getHeight() < ScenarioSupport.SCENE_HEIGHT - 15.0),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "магические кнопки после изменения размера окна"
        );
        assertMainMagicButtons(scene, controller);
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
            overlay.refreshNow();
            Point2D menuBadgeAfterResize = overlay.buttonCenter(6).orElseThrow();
            Bounds menuBounds = ScenarioSupport.boundsInScene(controller.settingsMenu);
            if (Math.abs(menuBadgeAfterResize.getX() - (menuBounds.getMinX() + menuBounds.getWidth() * 0.5)) > ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException("Магическая кнопка меню не пересчитала X после resize");
            }
            if (menuBadgeAfterResize.getY() <= menuBounds.getMaxY()) {
                throw new IllegalStateException("Магическая кнопка меню должна быть под кнопкой Меню");
            }
            if (Math.abs(menuBadgeAfterResize.getX() - menuBadgeBeforeResize.getX()) < 1.0) {
                throw new IllegalStateException("Магическая кнопка меню не сдвинулась после изменения ширины окна");
            }
            Point2D questionBadgeAfterResize = overlay.buttonCenter(5).orElseThrow();
            Bounds questionBoundsAfter =
                    controller.questionField.localToScene(controller.questionField.getBoundsInLocal());
            Point2D expectedQuestionBadge = MagicButtonLayout.centerFor(
                    questionBoundsAfter,
                    MagicPlacement.ABOVE_RIGHT,
                    scene.getWidth(),
                    scene.getHeight()
            );
            if (Math.abs(questionBadgeAfterResize.getX() - expectedQuestionBadge.getX()) > ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException(
                        "Магическая кнопка поля вопроса не пересчитала позицию после изменения размера окна: expected="
                        + expectedQuestionBadge
                        + ", actual="
                        + questionBadgeAfterResize
                );
            }
            Point2D bottomBadgeAfterResize = overlay.buttonCenter(0).orElseThrow();
            if (bottomBadgeAfterResize.getY() >= bottomBadgeBeforeResize.getY() - 5.0) {
                throw new IllegalStateException(
                        "Магические кнопки нижней панели не сдвинулись после изменения высоты окна: "
                        + bottomBadgeBeforeResize
                        + " -> "
                        + bottomBadgeAfterResize
                );
            }
            return null;
        });
        ScenarioSupport.restoreDefaultWindowSize(scene);
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главные кнопки после восстановления размера окна"
        );
        assertMainMagicButtons(scene, controller);

        double centerYBeforeBob = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow().getY());
        Thread.sleep(ScenarioSupport.MAGIC_BOB_DELAY_MS);
        double centerYAfterBob = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow().getY());
        if (Math.abs(centerYAfterBob - centerYBeforeBob) < 0.05) {
            throw new IllegalStateException("Магическая кнопка не левитирует: y не изменился");
        }

        long clicksBeforeMagicMouseClick =
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        fireMagicButtonMouseClick(scene, controller, 2);
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        UiSmokeAssert.assertEquals(
                clicksBeforeMagicMouseClick + 1,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "клик по магической кнопке запускает ровно одно действие без двойного звука"
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                3,
                ScenarioSupport.THREE_CARD_MAGIC_SLOTS,
                "кнопки над обложками трёх карт"
        );
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
            for (int slotIndex = 0; slotIndex < ScenarioSupport.THREE_CARD_COUNT; slotIndex++) {
                Bounds slotBounds = controller.tarot.slotBoundsInScene(slotIndex);
                Point2D center = overlay.buttonCenter(slotIndex).orElseThrow();
                if (Math.abs(center.getX() - (slotBounds.getMinX() + slotBounds.getWidth() * 0.5)) > 0.5) {
                    throw new IllegalStateException("Кнопка слота " + slotIndex + " не над центром обложки");
                }
                if (center.getY() >= slotBounds.getMinY() - MagicButtonLayout.BOB_AMPLITUDE) {
                    throw new IllegalStateException("Кнопка слота " + slotIndex + " не над верхней гранью обложки");
                }
                if (slotIndex > 0) {
                    Point2D previousCenter = overlay.buttonCenter(slotIndex - 1).orElseThrow();
                    if (previousCenter.getX() >= center.getX()) {
                        throw new IllegalStateException("Кнопки над обложками не упорядочены слева направо");
                    }
                }
            }
            return null;
        });
        WritableImage cardMagicFrame = FxDriver.snapshot(scene);
        FxDriver.save(cardMagicFrame, outputDirectory.resolve("16-magic-cards.png"));
        UiSmokeAssert.assertHasContent(cardMagicFrame, "магические кнопки над обложками карт");

        FxDriver.onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вне поля ввода перед магической клавишей");
        long picksBeforeMagicKey = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        long flipsBeforeMagicKey = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.CARD_FLIP_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT2, false);
        FxDriver.waitUntil(
                "во время переворота кнопки остаются над оставшимися обложками",
                () -> FxDriver.onFxThread(() -> {
                    if (controller.tarot.phase() != TarotPhase.REVEALING
                    || controller.tarot.slotState(1) != SlotRevealState.REVEALING) {
                        return false;
                    }
                    MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
                    overlay.refreshNow();
                    return overlay.visibleSlotIndices().equals(List.of(0, 2))
                    && overlay.buttonSymbol(0).map("1"::equals).orElse(false)
                    && overlay.buttonSymbol(2).map("3"::equals).orElse(false);
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        long picksDuringReveal = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT3, false);
        UiSmokeAssert.assertEquals(
                picksDuringReveal,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "магическая клавиша во время переворота не выбирает другую обложку"
        );
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 1);
        FxDriver.waitUntil(
                "подпись позиции после выбора средней карты",
                () -> ScenarioSupport.positionLabels(scene).size() == 1,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                picksBeforeMagicKey + 1,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "магическая клавиша выбирает карту одним действием"
        );
        UiSmokeAssert.assertEquals(
                flipsBeforeMagicKey + 1,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.CARD_FLIP_EVENT),
                "магическая клавиша запускает один переворот"
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                2,
                List.of(0, 2),
                "оставшиеся обложки сохраняют номера слотов 0 и 2"
        );
        assertNoMagicButtonOverlapsLabels(scene, controller, "после выбора средней карты");
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик после выбора средней карты магической клавишей"
        );
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT3, false);
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 2);
        ScenarioSupport.waitForMagicTargets(controller, 1, List.of(0), "после выбора правой карты остаётся слот 0");
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        FxDriver.waitUntil(
                "завершение расклада тремя магическими клавишами",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.COMPLETE),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                9,
                ScenarioSupport.COMPLETED_READING_MAGIC_SLOTS,
                "главный контекст после завершения расклада"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertExportMagicSlotsInFx(controller);
            return null;
        });
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 3, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик после завершённого расклада магическими клавишами"
        );

        long clicksBeforeKeyboardSpread =
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT3, false);
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        UiSmokeAssert.assertEquals(
                clicksBeforeKeyboardSpread + 1,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "магическая клавиша запускает расклад без двойного звука"
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                3,
                ScenarioSupport.THREE_CARD_MAGIC_SLOTS,
                "обложки перед отменой гадания"
        );
        long picksBeforeCancel = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        fireMagicButtonMouseClick(scene, controller, 0);
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 0);
        UiSmokeAssert.assertEquals(
                picksBeforeCancel + 1,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "клик по магической кнопке обложки выбирает карту без двойного действия"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 4, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик перед отменой активного гадания"
        );
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена активного гадания по ESC",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY
                && controller.tarot.slotCount() == 0),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главные кнопки после отмены гадания"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 4, ScenarioSupport.FULL_DECK_SIZE),
                "отмена гадания не сбрасывает колоду"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals("", controller.card.getText(), "область карт очищена отменой");
            UiSmokeAssert.assertEquals("", controller.prediction.getText(), "предсказание очищено отменой");
            UiSmokeAssert.assertEquals("", controller.questionField.getText(), "поле вопроса очищено отменой");
            UiSmokeAssert.assertEquals(
                    russian.questionPlaceholder(),
                    controller.questionField.getPromptText(),
                    "подсказка вопроса сброшена"
            );
            return null;
        });
        ScenarioSupport.waitForWelcomeText(controller, oracleText, russian);
        Thread.sleep(ScenarioSupport.CANCEL_STALE_CALLBACK_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    "",
                    controller.card.getText(),
                    "запоздавший колбэк не вернул название карты после отмены"
            );
            UiSmokeAssert.assertEquals(
                    "",
                    controller.prediction.getText(),
                    "запоздавший колбэк не вернул предсказание после отмены"
            );
            UiSmokeAssert.assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), "фаза сцены карт после отмены");
            return null;
        });

        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        ScenarioSupport.waitForMagicTargets(controller, 1, List.of(0), "обложка нового расклада после отмены");
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        FxDriver.waitUntil(
                "завершение нового расклада после отмены",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.COMPLETE),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта после отмены и нового расклада"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 5, ScenarioSupport.FULL_DECK_SIZE),
                "новый расклад после отмены вытянул ровно одну карту"
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                9,
                ScenarioSupport.COMPLETED_READING_MAGIC_SLOTS,
                "главный контекст перед меню"
        );

        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню открыто по ESC в главном окне",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
        ScenarioSupport.waitForMagicTargets(controller, 0, List.of(), "в открытом меню нет магических кнопок");
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
            if (overlay.buttonCenter(6).isPresent()) {
                throw new IllegalStateException("Кнопка Меню не должна получать магическую кнопку");
            }
            return null;
        });
        List<Button> itemButtons = FxDriver.onFxThread(() -> controller.appMenu().itemButtons());
        FxDriver.waitForFocus(scene, itemButtons.get(0), "фокус на первом пункте открытого меню");
        FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        FxDriver.waitForFocus(scene, itemButtons.get(1), "стрелка вниз перевела фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.UP, false);
        FxDriver.waitForFocus(scene, itemButtons.get(0), "стрелка вверх вернула фокус на пункт Настройки");
        for (int step = 0; step < 5; step++) {
            FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        }
        FxDriver.waitForFocus(scene, itemButtons.get(5), "стрелки вниз дошли до пункта Email");
        WritableImage classicMenuFrame = FxDriver.snapshot(scene);
        FxDriver.save(classicMenuFrame, outputDirectory.resolve("16-menu-classic.png"));
        UiSmokeAssert.assertHasContent(classicMenuFrame, "классическое меню без магических кнопок");
        int openedLinksBeforeKeyboardLink = linkOpenerRecorder.openedLocations().size();
        long clicksBeforeKeyboardLink = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "меню закрыто после выбора ссылки классической клавиатурной навигацией",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                openedLinksBeforeKeyboardLink + 1,
                linkOpenerRecorder.openedLocations().size(),
                "клавиатурная навигация открыла ровно одну ссылку"
        );
        UiSmokeAssert.assertEquals(
                ExternalLink.EMAIL.url(),
                linkOpenerRecorder.openedLocations().getLast(),
                "клавиатурная навигация выбрала пункт Email"
        );
        UiSmokeAssert.assertEquals(
                clicksBeforeKeyboardLink + 1,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "выбор пункта меню клавиатурой вызвал один звук клика"
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус возвращён кнопке меню после выбора ссылки");
        ScenarioSupport.waitForMagicTargets(
                controller,
                9,
                ScenarioSupport.COMPLETED_READING_MAGIC_SLOTS,
                "главный контекст после выбора ссылки"
        );

        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню открыто перед закрытием по ESC",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                0,
                List.of(),
                "в меню перед закрытием по ESC нет магических кнопок"
        );
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус возвращён кнопке меню после ESC");
        ScenarioSupport.waitForMagicTargets(
                controller,
                9,
                ScenarioSupport.COMPLETED_READING_MAGIC_SLOTS,
                "главный контекст после закрытия меню"
        );

        FxDriver.onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус на кнопке меню перед TAB");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.fullDeckOneButton, "TAB перевёл фокус на первую кнопку");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, controller.settingsMenu, "SHIFT+TAB вернул фокус на кнопку меню");
        for (int step = 0; step < 5; step++) {
            FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        }
        FxDriver.waitForFocus(scene, controller.resetDeckButton, "TAB дошли до кнопки сброса колоды");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.questionField, "TAB перевёл фокус в поле вопроса");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.copyPredictionButton, "TAB перевёл фокус на кнопку Копировать");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.exportPredictionButton, "TAB перевёл фокус на кнопку Экспорт");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.settingsMenu, "TAB циклически вернул фокус на кнопку меню");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, controller.exportPredictionButton, "SHIFT+TAB вернул фокус на кнопку Экспорт");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, controller.copyPredictionButton, "SHIFT+TAB вернул фокус на кнопку Копировать");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, controller.questionField, "SHIFT+TAB циклически вернул фокус в поле вопроса");

        FxDriver.onFxThread(() -> {
            controller.questionField.clear();
            return null;
        });
        long clicksBeforeQuestionDigit = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireKeyPressAt(controller.questionField, KeyCode.DIGIT2, false);
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.questionField,
                    new KeyEvent(KeyEvent.KEY_TYPED, "2", "2", KeyCode.UNDEFINED, false, false, false, false)
            );
            return null;
        });
        UiSmokeAssert.assertEquals(
                "2",
                FxDriver.onFxThread(() -> controller.questionField.getText()),
                "цифра вводится в поле вопроса"
        );
        UiSmokeAssert.assertEquals(
                clicksBeforeQuestionDigit,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "магическая клавиша в поле вопроса не запускает действие"
        );
        FxDriver.onFxThread(() -> {
            controller.questionField.setText(ScenarioSupport.QUESTION);
            controller.questionField.requestFocus();
            controller.questionField.positionCaret(controller.questionField.getText().length());
            return null;
        });
        FxDriver.waitForFocus(scene, controller.questionField, "фокус в поле вопроса перед ENTER");
        FxDriver.fireKeyPressAt(controller.questionField, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "ENTER в поле вопроса отправил вопрос",
                () -> FxDriver.onFxThread(() -> controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена вопроса по ESC",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главный контекст после отмены вопроса"
        );

        FxDriver.onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню открыто перед открытием настроек клавиатурой",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
        ScenarioSupport.waitForMagicTargets(
                controller,
                0,
                List.of(),
                "в меню перед открытием настроек нет магических кнопок"
        );
        List<Button> menuItemsForSettings = FxDriver.onFxThread(() -> controller.appMenu().itemButtons());
        FxDriver.waitForFocus(scene, menuItemsForSettings.get(0), "фокус на пункте Настройки перед ENTER");
        long clicksBeforeMenuSettings = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "окно настроек открыто клавишей подтверждения пункта Настройки",
                () -> FxDriver.onFxThread(() -> controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                clicksBeforeMenuSettings + 1,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "выбор пункта Настройки клавиатурой вызвал один звук"
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                0,
                List.of(),
                "окно настроек скрывает магические кнопки главного окна"
        );
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.Q);
        KeyBindings rebound = KeyBindings.defaults().withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        UiSmokeAssert.assertEquals(
                rebound,
                isolatedKeyBindingsPreferences.load(),
                "новая клавиша магического слота сохранена"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(rebound, controller.keyBindings(), "новая раскладка применена сразу");
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после переназначения клавиши",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главный контекст после закрытия окна настроек"
        );
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
            UiSmokeAssert.assertEquals(
                    "Q",
                    overlay.buttonSymbol(0).orElseThrow(),
                    "символ магической кнопки обновился после переназначения"
            );
            return null;
        });
        long clicksBeforeOldKey = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        Thread.sleep(ScenarioSupport.PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.hasActiveReading(),
                    "старая клавиша магического слота освобождена"
            );
            UiSmokeAssert.assertEquals(
                    clicksBeforeOldKey,
                    ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                    "старая клавиша не запускает действие"
            );
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.Q, false);
        FxDriver.waitUntil(
                "новая клавиша магического слота запустила расклад",
                () -> FxDriver.onFxThread(() -> controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена расклада после проверки новой клавиши",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            controller.onKeyBindingsChanged(KeyBindings.defaults());
            return null;
        });
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главный контекст после сброса раскладки клавиш"
        );
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
            UiSmokeAssert.assertEquals(
                    "1",
                    overlay.buttonSymbol(0).orElseThrow(),
                    "символ кнопки вернулся после сброса раскладки"
            );
            return null;
        });
        runReboundDefaultKeysInMainFlow(scene, controller, isolatedKeyBindingsPreferences);
    }

    private static void runReboundDefaultKeysInMainFlow(
            Scene scene,
            TarotController controller,
            KeyBindingsPreferences isolatedKeyBindingsPreferences
    ) throws Exception {
        KeyBindings focusOnFunctionKey = KeyBindings.defaults().withKey(KeyBindingAction.FOCUS_TRAVERSAL, KeyCode.F1);
        FxDriver.onFxThread(() -> {
            controller.onKeyBindingsChanged(focusOnFunctionKey);
            controller.menuTrigger().requestFocus();
            return null;
        });
        FxDriver.waitForFocus(scene, controller.menuTrigger(), "фокус на кнопке Меню перед переназначенным TAB");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        Thread.sleep(ScenarioSupport.PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    controller.menuTrigger(),
                    scene.getFocusOwner(),
                    "старый TAB не переводит фокус после переназначения перехода фокуса на F1"
            );
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        Thread.sleep(ScenarioSupport.PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    controller.menuTrigger(),
                    scene.getFocusOwner(),
                    "старый SHIFT+TAB не переводит фокус после переназначения перехода фокуса на F1"
            );
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.F1, false);
        FxDriver.waitForFocus(scene, controller.fullDeckOneButton, "F1 перевёл фокус на первую кнопку");
        FxDriver.fireSceneKey(scene, KeyCode.F1, true);
        FxDriver.waitForFocus(scene, controller.menuTrigger(), "SHIFT+F1 вернул фокус на кнопку Меню");

        KeyBindings confirmOnFunctionKey = KeyBindings.defaults().withKey(KeyBindingAction.CONFIRM, KeyCode.F2);
        FxDriver.onFxThread(() -> {
            controller.onKeyBindingsChanged(confirmOnFunctionKey);
            controller.fullDeckOneButton.requestFocus();
            return null;
        });
        FxDriver.waitForFocus(scene, controller.fullDeckOneButton, "фокус на кнопке перед проверкой старого ENTER");
        FxDriver.fireKeyPressAt(controller.fullDeckOneButton, KeyCode.ENTER, false);
        Thread.sleep(ScenarioSupport.PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.hasActiveReading(),
                    "старый ENTER не активирует кнопку после переназначения подтверждения на F2"
            );
            UiSmokeAssert.assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), "старый ENTER не запускает расклад");
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.F2, false);
        FxDriver.waitUntil(
                "F2 активировал кнопку подтверждения",
                () -> FxDriver.onFxThread(() -> controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена расклада после проверки F2",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            controller.onKeyBindingsChanged(KeyBindings.defaults());
            return null;
        });
        UiSmokeAssert.assertEquals(
                KeyBindings.defaults(),
                isolatedKeyBindingsPreferences.load(),
                "раскладка по умолчанию восстановлена после проверки F1 и F2"
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главный контекст после проверки F1 и F2"
        );
    }

    private static void runSettingsMagicAndKeyboardFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            KeyBindingsPreferences isolatedKeyBindingsPreferences,
            GraphicsSettingsPreferences isolatedGraphicsPreferences
    ) throws Exception {
        KeyBindings defaults = KeyBindings.defaults();
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка клавиш по умолчанию перед сценарием окна настроек"
        );
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "настройки графики по умолчанию перед сценарием окна настроек"
        );
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            UiSmokeAssert.assertEquals(true, settingsWindow.isShowing(), "окно настроек открыто для сценария");
            if (settingsWindow.scene().getRoot().lookup("#" + MagicButtonOverlay.CANVAS_ID) != null) {
                throw new IllegalStateException("В окне настроек не должно быть Canvas магических кнопок");
            }
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            return null;
        });
        ScenarioSupport.waitForMagicTargets(
                controller,
                0,
                List.of(),
                "окно настроек скрывает магические кнопки главного окна"
        );
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "русский язык перед сценарием окна настроек"
        );
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            return null;
        });
        Scene settingsScene = controller.settingsWindow().scene();
        Node soundTabHeader = FxDriver.onFxThread(() -> controller.settingsWindow().tabHeader(SettingsTab.SOUND));
        Node graphicsTabHeader = FxDriver.onFxThread(() -> controller.settingsWindow().tabHeader(SettingsTab.GRAPHICS));
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().tabPane().requestFocus();
            return null;
        });
        FxDriver.fireSettingsKey(controller, KeyCode.TAB, false);
        FxDriver.waitForFocus(settingsScene, soundTabHeader, "TAB перевёл фокус на вкладку Звук");
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(soundTabHeader::isFocused),
                "вкладка Звук показывает видимый фокус"
        );
        FxDriver.onFxThread(() -> {
            Node focusIndicator = soundTabHeader.lookup(".focus-indicator");
            if (focusIndicator != null && focusIndicator.getOpacity() > 0.01) {
                throw new IllegalStateException(
                        "У активной вкладки остался стандартный внутренний focus-indicator: opacity=" + focusIndicator.getOpacity()
                );
            }
            return null;
        });
        FxDriver.fireSettingsKey(controller, KeyCode.TAB, false);
        FxDriver.waitForFocus(settingsScene, graphicsTabHeader, "TAB перевёл фокус на вкладку Графика");
        FxDriver.fireSettingsKey(controller, KeyCode.TAB, true);
        FxDriver.waitForFocus(settingsScene, soundTabHeader, "SHIFT+TAB вернул фокус на вкладку Звук");
        FxDriver.fireSettingsKey(controller, KeyCode.TAB, false);
        FxDriver.waitForFocus(settingsScene, graphicsTabHeader, "TAB снова перевёл фокус на вкладку Графика");
        FxDriver.fireSettingsKey(controller, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "CONFIRM выбрал вкладку Графика",
                () -> FxDriver.onFxThread(() -> controller
                    .settingsWindow()
                    .tabPane()
                    .getSelectionModel()
                    .getSelectedIndex() == SettingsTab.GRAPHICS.ordinal()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            ScenarioSupport.assertGraphicsSectionOrderInFx(controller);
            assertGraphicsSectionsVerticalOrderInFx(controller);
            ScrollPane graphicsScroll = ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
            UiSmokeAssert.assertEquals(0.0, graphicsScroll.getVvalue(), "вкладка Графика открыта с начала секции Окно");
            assertNodeVisibleInScrollPaneInFx(
                    graphicsScroll,
                    ScenarioSupport.labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID),
                    "секция Окно при открытии вкладки Графика"
            );
            assertNodeVisibleInScrollPaneInFx(
                    graphicsScroll,
                    ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID),
                    "переключатель Максимизировано при открытии вкладки Графика"
            );
            return null;
        });
        ScenarioSupport.setSettingsStageHeight(controller, 480.0);
        FxDriver.onFxThread(() -> {
            ScrollPane graphicsScroll = ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
            graphicsScroll.setVvalue(0.0);
            return null;
        });
        FxDriver.waitUntil(
                "содержимое вкладки Графика прокручивается",
                () -> FxDriver.onFxThread(() -> ScenarioSupport.isScrollableInFx(ScenarioSupport.settingsTabScrollPaneInFx(
                        controller,
                        SettingsTab.GRAPHICS
                ))),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.pressSettingsKey(controller, KeyCode.PAGE_DOWN);
        Thread.sleep(60);
        double graphicsMiddleScroll = FxDriver.onFxThread(() -> ScenarioSupport
            .settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS)
            .getVvalue());
        FxDriver.waitUntil(
                "Page Down плавно прокрутил вкладку Графика",
                () -> FxDriver.onFxThread(() -> ScenarioSupport
                    .settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS)
                    .getVvalue() > 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(250);
        double graphicsBottomScroll = FxDriver.onFxThread(() -> ScenarioSupport
            .settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS)
            .getVvalue());
        if (graphicsMiddleScroll <= 0.0 || graphicsMiddleScroll >= graphicsBottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Down прокрутил вкладку Графика не плавно: middle=" + graphicsMiddleScroll + ", end=" + graphicsBottomScroll
            );
        }
        ScenarioSupport.pressSettingsKey(controller, KeyCode.PAGE_UP);
        Thread.sleep(60);
        double graphicsMiddleUpScroll = FxDriver.onFxThread(() -> ScenarioSupport
            .settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS)
            .getVvalue());
        FxDriver.waitUntil(
                "Page Up плавно прокрутил вкладку Графика вверх",
                () -> FxDriver.onFxThread(() -> ScenarioSupport
                    .settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS)
                    .getVvalue() < 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        if (graphicsMiddleUpScroll <= 0.0 || graphicsMiddleUpScroll >= graphicsBottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Up прокрутил вкладку Графика не плавно: middle=" + graphicsMiddleUpScroll + ", start=" + graphicsBottomScroll
            );
        }
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).setVvalue(0.0);
            return null;
        });
        focusSettingsNodeByTraversal(
                controller,
                ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID),
                30,
                "TAB дошёл до размера магических кнопок в прокручиваемой вкладке Графика"
        );
        FxDriver.waitUntil(
                "фокус на нижнем контроле прокрутил вкладку Графика к нему",
                () -> FxDriver.onFxThread(() -> {
                    ScrollPane graphicsScroll =
                    ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                    Node focusOwner = controller.settingsWindow().scene().getFocusOwner();
                    return graphicsScroll.getVvalue() > 0.05
                    && ScenarioSupport.isNodeVisibleInScrollPaneInFx(graphicsScroll, focusOwner);
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID).requestFocus();
            return null;
        });
        FxDriver.waitUntil(
                "программный фокус вернул прокрутку вкладки Графика к секции Окно",
                () -> FxDriver.onFxThread(() -> {
                    ScrollPane graphicsScroll =
                    ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                    return graphicsScroll.getVvalue() < 0.05
                    && ScenarioSupport.isNodeVisibleInScrollPaneInFx(
                                    graphicsScroll,
                                    ScenarioSupport.labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID)
                            );
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            ScrollPane graphicsScroll = ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
            graphicsScroll.setVvalue(1.0);
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            return null;
        });
        FxDriver.onFxThread(() -> {
            ScrollPane graphicsScroll = ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
            UiSmokeAssert.assertEquals(
                    0.0,
                    graphicsScroll.getVvalue(),
                    "переключение вкладок сбрасывает прокрутку Графики к секции Окно"
            );
            assertNodeVisibleInScrollPaneInFx(
                    graphicsScroll,
                    ScenarioSupport.labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID),
                    "секция Окно после возврата на вкладку Графика"
            );
            return null;
        });
        ScenarioSupport.setSettingsStageHeight(controller, 680.0);

        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            CheckBox particlesToggle =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.PARTICLES_TOGGLE_ID);
            CheckBox magicButtonsToggle =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID);
            Slider sizeSlider = ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID);
            UiSmokeAssert.assertEquals(russian.particlesLabel(), particlesToggle.getText(), "подпись частиц");
            UiSmokeAssert.assertEquals(
                    russian.magicButtonsLabel(),
                    magicButtonsToggle.getText(),
                    "подпись магических кнопок"
            );
            UiSmokeAssert.assertEquals(
                    russian.magicButtonsSizeLabel(),
                    ScenarioSupport.labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_CAPTION_ID).getText(),
                    "подпись размера магических кнопок"
            );
            UiSmokeAssert.assertEquals(
                    "100%",
                    ScenarioSupport.labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_VALUE_ID).getText(),
                    "значение размера магических кнопок по умолчанию"
            );
            UiSmokeAssert.assertEquals(true, magicButtonsToggle.isSelected(), "магические кнопки включены по умолчанию");
            if (Math.abs(sizeSlider.getValue() - 100.0) > 0.001) {
                throw new IllegalStateException("Размер магических кнопок по умолчанию должен быть 100%");
            }
            return null;
        });
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).fire();
            return null;
        });
        GraphicsSettings hiddenMagic = GraphicsSettings.defaults().withMagicButtonsVisible(false);
        UiSmokeAssert.assertEquals(
                hiddenMagic,
                controller.graphicsSettings(),
                "выключение магических кнопок применено сразу"
        );
        UiSmokeAssert.assertEquals(
                hiddenMagic,
                isolatedGraphicsPreferences.load(),
                "выключение магических кнопок сохранено"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).setValue(125.0);
            return null;
        });
        GraphicsSettings hiddenAndLarge = hiddenMagic.withMagicButtonsSizePercent(125);
        UiSmokeAssert.assertEquals(
                hiddenAndLarge,
                controller.graphicsSettings(),
                "размер магических кнопок применён сразу"
        );
        UiSmokeAssert.assertEquals(
                hiddenAndLarge,
                isolatedGraphicsPreferences.load(),
                "размер магических кнопок сохранён"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    "125%",
                    ScenarioSupport.labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_VALUE_ID).getText(),
                    "значение размера магических кнопок обновилось"
            );
            return null;
        });
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            UiSmokeAssert.assertEquals(
                    english.magicButtonsLabel(),
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).getText(),
                    "английская подпись магических кнопок"
            );
            UiSmokeAssert.assertEquals(
                    english.magicButtonsSizeLabel(),
                    ScenarioSupport.labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_CAPTION_ID).getText(),
                    "английская подпись размера магических кнопок"
            );
            return null;
        });
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            UiSmokeAssert.assertEquals(
                    russian.magicButtonsLabel(),
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).getText(),
                    "русская подпись магических кнопок после возврата языка"
            );
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто ESC перед проверкой скрытых магических кнопок",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню");
        ScenarioSupport.waitForMagicTargets(controller, 0, List.of(), "скрытые магические кнопки главного окна");
        FxDriver.onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        Thread.sleep(ScenarioSupport.PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.hasActiveReading(),
                    "скрытые магические кнопки не срабатывают по клавише"
            );
            return null;
        });

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).fire();
            ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).setValue(140.0);
            return null;
        });
        GraphicsSettings visibleAndLarge = GraphicsSettings.defaults().withMagicButtonsSizePercent(140);
        UiSmokeAssert.assertEquals(
                visibleAndLarge,
                controller.graphicsSettings(),
                "включение и размер магических кнопок применены"
        );
        UiSmokeAssert.assertEquals(visibleAndLarge, isolatedGraphicsPreferences.load(), "включение и размер сохранены");
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после включения магических кнопок",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "магические кнопки с увеличенным размером"
        );
        FxDriver.onFxThread(() -> {
            double expectedRadius = MagicButtonLayout.BUTTON_RADIUS * 1.4;
            if (Math.abs(controller.magicOverlay().buttonRadius() - expectedRadius) > 0.001) {
                throw new IllegalStateException(
                        "Радиус магических кнопок должен вырасти на 40%: ожидалось "
                        + expectedRadius
                        + ", получено "
                        + controller.magicOverlay().buttonRadius()
                );
            }
            return null;
        });

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).setValue(100.0);
            settingsWindow.selectTab(SettingsTab.CONTROLS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            return null;
        });
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "размер магических кнопок возвращён к 100%"
        );
        FxDriver.waitUntil(
                "список управления прокручиваем",
                () -> FxDriver.onFxThread(() -> {
                    SettingsWindow settingsWindow = controller.settingsWindow();
                    Node scrollNode = settingsWindow.findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
                    if (!(scrollNode instanceof ScrollPane scrollPane)) {
                        return false;
                    }
                    Node content = scrollPane.getContent();
                    return scrollPane.getViewportBounds().getHeight() > 0.0
                    && content != null
                    && content.getBoundsInLocal().getHeight() > scrollPane.getViewportBounds().getHeight() + 5.0;
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane =
                    (ScrollPane) controller.settingsWindow().findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
            scrollPane.setVvalue(0.0);
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.PAGE_DOWN);
        Thread.sleep(60);
        double controlsMiddleScroll = FxDriver.onFxThread(() -> ((ScrollPane) controller
            .settingsWindow()
            .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
            .getVvalue());
        FxDriver.waitUntil(
                "Page Down плавно прокрутил список управления",
                () -> FxDriver.onFxThread(() -> ((ScrollPane) controller
                    .settingsWindow()
                    .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
                    .getVvalue() > 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(250);
        double controlsBottomScroll = FxDriver.onFxThread(() -> ((ScrollPane) controller
            .settingsWindow()
            .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
            .getVvalue());
        if (controlsMiddleScroll <= 0.0 || controlsMiddleScroll >= controlsBottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Down прокрутил список управления не плавно: middle=" + controlsMiddleScroll + ", end=" + controlsBottomScroll
            );
        }
        ScenarioSupport.pressSettingsKey(controller, KeyCode.PAGE_UP);
        Thread.sleep(60);
        double controlsMiddleUpScroll = FxDriver.onFxThread(() -> ((ScrollPane) controller
            .settingsWindow()
            .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
            .getVvalue());
        FxDriver.waitUntil(
                "Page Up плавно прокрутил список управления вверх",
                () -> FxDriver.onFxThread(() -> ((ScrollPane) controller
                    .settingsWindow()
                    .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
                    .getVvalue() < 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(250);
        if (controlsMiddleUpScroll <= 0.0 || controlsMiddleUpScroll >= controlsBottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Up прокрутил список управления не плавно: middle=" + controlsMiddleUpScroll + ", start=" + controlsBottomScroll
            );
        }

        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane =
                    (ScrollPane) controller.settingsWindow().findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
            scrollPane.setVvalue(0.0);
            return null;
        });
        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.PAGE_DOWN);
        KeyBindings pageDownRebound = defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.PAGE_DOWN);
        UiSmokeAssert.assertEquals(
                pageDownRebound,
                controller.keyBindings(),
                "Page Down в режиме захвата назначается клавишей, а не прокручивает список"
        );
        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane =
                    (ScrollPane) controller.settingsWindow().findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
            UiSmokeAssert.assertEquals(0.0, scrollPane.getVvalue(), "захват Page Down не прокрутил список");
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "сброс после захвата Page Down");

        Node backKeyButton =
                FxDriver.onFxThread(() -> ScenarioSupport.controlsKeyButtonInFx(controller, KeyBindingAction.BACK));
        focusSettingsNodeByTraversal(controller, backKeyButton, 30, "TAB дошёл до действия Назад");
        FxDriver.fireSettingsKey(controller, KeyCode.ENTER, false);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    russian.keyBindingCapturePrompt(),
                    ScenarioSupport.controlsKeyButtonInFx(controller, KeyBindingAction.BACK).getText(),
                    "CONFIRM запустил захват клавиши Назад"
            );
            return null;
        });
        FxDriver.fireSettingsKey(controller, KeyCode.B, false);
        KeyBindings backRebound = defaults.withKey(KeyBindingAction.BACK, KeyCode.B);
        UiSmokeAssert.assertEquals(backRebound, controller.keyBindings(), "новая клавиша Назад назначена");
        UiSmokeAssert.assertEquals(backRebound, isolatedKeyBindingsPreferences.load(), "новая клавиша Назад сохранена");
        FxDriver.fireSettingsKey(controller, KeyCode.ESCAPE, false);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "старая ESC больше не закрывает окно настроек после переназначения Назад"
            );
            return null;
        });
        FxDriver.fireSettingsKey(controller, KeyCode.B, false);
        FxDriver.waitUntil(
                "окно настроек закрыто новой клавишей Назад",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главные кнопки после закрытия по новой Назад"
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после новой клавиши Назад");

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "сброс раскладки после переназначения Назад");
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка по умолчанию сохранена после сброса Назад"
        );
        FxDriver.fireSettingsKey(controller, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "окно настроек закрыто ESC после сброса раскладки",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC");
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главные кнопки после сброса и закрытия"
        );
        runSettingsReboundConfirmConflictFlow(scene, controller, russian, isolatedKeyBindingsPreferences);
    }

    private static void runSettingsReboundConfirmConflictFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            KeyBindingsPreferences isolatedKeyBindingsPreferences
    ) throws Exception {
        KeyBindings defaults = KeyBindings.defaults();
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.CONFIRM);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.F2);
        KeyBindings confirmRebound = defaults.withKey(KeyBindingAction.CONFIRM, KeyCode.F2);
        UiSmokeAssert.assertEquals(confirmRebound, controller.keyBindings(), "CONFIRM переназначен на F2");
        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.Q);
        KeyBindings slotOneRebound = confirmRebound.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "магический слот 1 назначен на Q");
        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.Q);
        Scene settingsScene = controller.settingsWindow().scene();
        Node replaceButton = FxDriver.onFxThread(() -> ScenarioSupport.settingsButtonInFx(
                controller,
                SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID
        ));
        FxDriver.waitForFocus(settingsScene, replaceButton, "фокус на кнопке Заменить перед проверкой старого ENTER");
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.Q,
                    KeyBindingAction.MAGIC_SLOT_1,
                    "конфликт перед проверкой старого ENTER"
            );
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "конфликт ещё не изменяет раскладку");
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ENTER);
        Thread.sleep(ScenarioSupport.PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.Q,
                    KeyBindingAction.MAGIC_SLOT_1,
                    "старый ENTER не подтвердил замену"
            );
            UiSmokeAssert.assertEquals(
                    slotOneRebound,
                    controller.keyBindings(),
                    "старый ENTER не подтверждает замену после переназначения CONFIRM на F2"
            );
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.F2);
        KeyBindings replaced = slotOneRebound.withReplacedKey(KeyBindingAction.MAGIC_SLOT_2, KeyCode.Q);
        UiSmokeAssert.assertEquals(replaced, controller.keyBindings(), "F2 подтвердил замену конфликтующей клавиши");
        UiSmokeAssert.assertEquals(replaced, isolatedKeyBindingsPreferences.load(), "замена через F2 сохранена");
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertKeyBindingsControlsInFx(
                    controller,
                    russian,
                    replaced,
                    "замена после переназначения CONFIRM"
            );
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                defaults,
                controller.keyBindings(),
                "сброс восстановил раскладку после замены через F2"
        );
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "сброс после замены через F2 сохранён"
        );
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после проверки старого ENTER",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.menuTrigger(), "фокус вернулся на кнопку Меню после проверки F2");
        ScenarioSupport.waitForMagicTargets(
                controller,
                7,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "главные кнопки после проверки F2"
        );
    }

    private static void focusSettingsNodeByTraversal(
            TarotController controller,
            Node targetNode,
            int maxSteps,
            String description
    ) throws Exception {
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            Scene settingsScene = settingsWindow.scene();
            for (int step = 0; step <= maxSteps; step++) {
                if (settingsScene.getFocusOwner() == targetNode) {
                    return null;
                }
                Event.fireEvent(
                        settingsScene.getRoot(),
                        new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, false, false, false, false)
                );
            }
            throw new IllegalStateException(
                    description + ": фокус остался на " + settingsScene.getFocusOwner() + " вместо " + targetNode
            );
        });
        FxDriver.waitForFocus(controller.settingsWindow().scene(), targetNode, description);
    }

    private static void assertMainMagicButtons(Scene scene, TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
            KeyBindings defaults = KeyBindings.defaults();
            double previousX = Double.NEGATIVE_INFINITY;
            for (int slotIndex = 0; slotIndex < ScenarioSupport.MAIN_MAGIC_SLOTS.size(); slotIndex++) {
                Point2D center = overlay.buttonCenter(slotIndex).orElseThrow();
                if (slotIndex != 6) {
                    if (center.getX() <= previousX) {
                        throw new IllegalStateException(
                                "Магические кнопки главного окна не упорядочены слева направо: слот "
                                + slotIndex
                                + ", center="
                                + center
                                + ", previousX="
                                + previousX
                                + ", scene="
                                + scene.getWidth()
                                + "x"
                                + scene.getHeight()
                        );
                    }
                    previousX = center.getX();
                }
                KeyCode expectedKey =
                        defaults.keyFor(KeyBindingAction.forMagicSlotIndex(slotIndex).orElseThrow()).orElseThrow();
                UiSmokeAssert.assertEquals(
                        KeySymbol.symbolFor(expectedKey),
                        overlay.buttonSymbol(slotIndex).orElseThrow(),
                        "символ магической кнопки главного окна " + slotIndex
                );
                Node targetNode = mainMagicTargetNode(controller, slotIndex);
                Bounds targetBounds = ScenarioSupport.boundsInScene(targetNode);
                if (slotIndex == 6) {
                    if (center.getY() <= targetBounds.getMaxY() + MagicButtonLayout.BELOW_GAP) {
                        throw new IllegalStateException(
                                "Кнопка Меню должна быть под кнопкой, не перекрывая её: center=" + center + ", target=" + targetBounds
                        );
                    }
                } else if (center.getY() >= targetBounds.getMinY() - MagicButtonLayout.BOB_AMPLITUDE) {
                    throw new IllegalStateException(
                            "Кнопка главного окна "
                            + slotIndex
                            + " не над целью: center="
                            + center
                            + ", target="
                            + targetBounds
                            + ", scene="
                            + scene.getWidth()
                            + "x"
                            + scene.getHeight()
                    );
                }
            }
            return null;
        });
    }

    private static Node mainMagicTargetNode(TarotController controller, int slotIndex) {
        return switch (slotIndex) {
            case 0 -> controller.fullDeckOneButton;
            case 1 -> controller.majorArcanaOneButton;
            case 2 -> controller.fullDeckThreeButton;
            case 3 -> controller.majorArcanaThreeButton;
            case 4 -> controller.resetDeckButton;
            case 5 -> controller.questionField;
            case 6 -> controller.menuTrigger();
            default -> throw new IllegalStateException("Неизвестный слот магической кнопки главного окна: "
                    + slotIndex);
        };
    }

    private static void assertClickOutsideMagicButtonsNotIntercepted(Scene scene, TarotController controller)
            throws Exception {
        FxDriver.onFxThread(() -> {
            Node root = scene.getRoot();
            AtomicInteger receivedClicks = new AtomicInteger();
            EventHandler<MouseEvent> clickHandler = event -> receivedClicks.incrementAndGet();
            root.addEventHandler(MouseEvent.MOUSE_CLICKED, clickHandler);
            MouseEvent outsideClick = FxDriver.createMouseClick(
                    root,
                    ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                    ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
            );
            try {
                Event.fireEvent(root, outsideClick);
                UiSmokeAssert.assertEquals(1, receivedClicks.get(), "клик вне магических кнопок доходит до интерфейса");
                UiSmokeAssert.assertEquals(false, outsideClick.isConsumed(), "клик вне хитбокса не поглощается");
            } finally {
                root.removeEventHandler(MouseEvent.MOUSE_CLICKED, clickHandler);
            }
            return null;
        });
    }

    private static void assertNoMagicButtonOverlapsLabels(Scene scene, TarotController controller, String description)
            throws Exception {
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
            List<Label> labels = ScenarioSupport.positionLabelsInFx(scene);
            if (labels.isEmpty()) {
                throw new IllegalStateException(description + ": не найдена подпись позиции");
            }
            for (Integer slotIndex : overlay.visibleSlotIndices()) {
                Point2D center = overlay.buttonCenter(slotIndex).orElseThrow();
                Bounds badgeBounds = new BoundingBox(
                        center.getX() - MagicButtonLayout.BUTTON_RADIUS,
                        center.getY() - MagicButtonLayout.BUTTON_RADIUS,
                        MagicButtonLayout.BUTTON_RADIUS * 2.0,
                        MagicButtonLayout.BUTTON_RADIUS * 2.0
                );
                for (Label label : labels) {
                    if (badgeBounds.intersects(ScenarioSupport.boundsInScene(label))) {
                        throw new IllegalStateException(
                                description + ": магическая кнопка слота " + slotIndex + " перекрывает подпись позиции"
                        );
                    }
                }
            }
            return null;
        });
    }

    private static void fireMagicButtonMouseClick(Scene scene, TarotController controller, int slotIndex)
            throws Exception {
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = ScenarioSupport.requiredMagicOverlay(controller);
            Point2D center = overlay
                .buttonCenter(slotIndex)
                .orElseThrow(() -> new IllegalStateException("Нет магической кнопки в слоте " + slotIndex));
            Node eventTarget = controller.fullDeckOneButton;
            Event.fireEvent(
                    eventTarget,
                    FxDriver.createMouseEvent(
                            eventTarget,
                            MouseEvent.MOUSE_PRESSED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            true
                    )
            );
            Event.fireEvent(
                    eventTarget,
                    FxDriver.createMouseEvent(
                            eventTarget,
                            MouseEvent.MOUSE_RELEASED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            false
                    )
            );
            return null;
        });
    }

    private static void assertGraphicsSectionsVerticalOrderInFx(TarotController controller) {
        List<String> captionIds = List.of(
                SettingsWindow.WINDOW_SECTION_CAPTION_ID,
                SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID,
                SettingsWindow.ORACLE_SECTION_CAPTION_ID,
                SettingsWindow.MAGIC_BUTTONS_SECTION_CAPTION_ID
        );
        double previousBottom = Double.NEGATIVE_INFINITY;
        for (String captionId : captionIds) {
            Bounds captionBounds = ScenarioSupport.boundsInScene(ScenarioSupport.labelInFx(controller, captionId));
            if (captionBounds.getMinY() < previousBottom - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException(
                        "Секции вкладки Графика идут не в порядке Окно → Анимации → Оракул → Магические кнопки: "
                        + captionId
                        + " ("
                        + captionBounds
                        + ")"
                );
            }
            previousBottom = captionBounds.getMaxY();
        }
    }

    private static void assertNodeVisibleInScrollPaneInFx(ScrollPane scrollPane, Node node, String description) {
        if (!ScenarioSupport.isNodeVisibleInScrollPaneInFx(scrollPane, node)) {
            throw new IllegalStateException(
                    description
                    + ": элемент не виден в прокручиваемой области, bounds="
                    + ScenarioSupport.boundsInScene(node)
                    + ", viewport="
                    + ScenarioSupport.boundsInScene(scrollPane.lookup(".viewport"))
            );
        }
    }

    public static void runMagicButtonsAndKeyboard(ScenarioFixture fixture) throws Exception {
        runMagicButtonsAndKeyboardFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.oracleService(),
                fixture.keyBindingsPreferences(),
                fixture.linkOpenerRecorder(),
                fixture.soundEffects(),
                fixture.outputDirectory()
        );
    }

    public static void runSettingsMagicAndKeyboard(ScenarioFixture fixture) throws Exception {
        runSettingsMagicAndKeyboardFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.english(),
                fixture.languagePreferences(),
                fixture.keyBindingsPreferences(),
                fixture.graphicsPreferences()
        );
    }

    private MagicKeyboardScenario() {
    }
}
