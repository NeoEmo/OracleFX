package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import static org.fxstudy.oraclefx.utils.uismoke.scenarios.ScenarioSupport.QUESTION;
import java.nio.file.Path;
import java.util.List;
import java.util.prefs.Preferences;
import javafx.event.ActionEvent;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Группа сценариев UI-smoke.
 */
public final class GameFlowScenario {
    private static void assertNoOracleBlipsBeforeLatestEvent(
            RecordingSoundEffects soundEffects,
            String markerEventName,
            long expectedBlipCount,
            String description
    ) {
        List<String> events = soundEffects.events();
        int markerIndex = events.lastIndexOf(markerEventName);
        if (markerIndex < 0) {
            throw new IllegalStateException("Не найдено звуковое событие " + markerEventName + ": " + events);
        }
        long blipCountBeforeMarker =
                events
            .subList(0, markerIndex + 1)
            .stream()
            .filter(RecordingSoundEffects.ORACLE_BLIP_EVENT::equals)
            .count();
        UiSmokeAssert.assertEquals(expectedBlipCount, blipCountBeforeMarker, description);
    }

    private static void runOneCardFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            OracleTextService oracleService,
            Path outputDirectory,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            String realPreferenceBefore,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        Messages english = new Messages(InterfaceLanguage.EN);
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "раздача одной карты обложкой вверх",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.DEALING,
                FxDriver.STARTUP_TIMEOUT_MS
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик до вытягивания карты"
        );
        Node oneCardCanvasNode = FxDriver.canvasNode(scene);
        Point2D dealingSlotCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(0));
        FxDriver.movePointerTo(scene, dealingSlotCenter.getX(), dealingSlotCenter.getY());
        ScenarioSupport.assertDefaultMagicCursor(oneCardCanvasNode, "курсор во время раздачи");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover во время раздачи отсутствует"
        );
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "нажатие во время раздачи отсутствует"
        );
        FxDriver.movePointerTo(
                scene,
                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "клик во время раздачи игнорируется"
        );
        Thread.sleep(ScenarioSupport.DEAL_ANIMATION_START_DELAY_MS);
        WritableImage firstDealFrame = FxDriver.snapshot(scene);
        FxDriver.save(firstDealFrame, outputDirectory.resolve("02-deal-start.png"));
        Thread.sleep(ScenarioSupport.DEAL_ANIMATION_STEP_DELAY_MS);
        WritableImage secondDealFrame = FxDriver.snapshot(scene);
        FxDriver.save(secondDealFrame, outputDirectory.resolve("02-deal-mid.png"));
        UiSmokeAssert.assertFramesDiffer(firstDealFrame, secondDealFrame, "анимация раздачи обложкой");
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "общий призыв вытянуть карту",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                "область карт пуста до клика"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание пусто до клика"
        );
        UiSmokeAssert.assertEquals(
                0,
                ScenarioSupport.positionLabels(scene).size(),
                "для одной карты нет подписей позиций"
        );
        WritableImage oneCardFaceDown = FxDriver.snapshot(scene);
        FxDriver.save(oneCardFaceDown, outputDirectory.resolve("03-one-card-face-down.png"));
        UiSmokeAssert.assertHasContent(oneCardFaceDown, "одна карта обложкой вверх");
        Point2D coveredSlotCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(0));
        FxDriver.movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover по интерактивной обложке"
        );
        assertInteractiveCursor(oneCardCanvasNode, "над интерактивной обложкой");
        Thread.sleep(ScenarioSupport.HOVER_SETTLE_DELAY_MS);
        WritableImage hoverFrame = FxDriver.snapshot(scene);
        FxDriver.save(hoverFrame, outputDirectory.resolve("03a-one-card-hover.png"));
        UiSmokeAssert.assertHasContent(hoverFrame, "наведение на обложку");
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.SECONDARY,
                false
        );
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "вторичная кнопка не нажимает карту"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "вторичная кнопка не меняет фазу"
        );
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_RELEASED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.SECONDARY,
                false
        );
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.PRIMARY,
                true
        );
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "основная кнопка нажала обложку"
        );
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(() -> controller.tarot.hitTest(coveredSlotCenter.getX(), coveredSlotCenter.getY())),
                "нажатая сжатая карта остаётся целью hit-testing"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "нажатие не запускает переворот"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "нажатие не вытягивает карту"
        );
        Thread.sleep(ScenarioSupport.PRESS_SETTLE_DELAY_MS);
        WritableImage pressFrame = FxDriver.snapshot(scene);
        FxDriver.save(pressFrame, outputDirectory.resolve("03b-one-card-press.png"));
        UiSmokeAssert.assertHasContent(pressFrame, "нажатие на обложку");
        UiSmokeAssert.assertFramesDiffer(hoverFrame, pressFrame, "визуальный отклик нажатия на обложку");
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_RELEASED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.PRIMARY,
                false
        );
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "отпускание сняло отклик нажатия"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "отпускание без клика не переворачивает карту"
        );
        FxDriver.movePointerTo(
                scene,
                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
        );
        ScenarioSupport.assertDefaultMagicCursor(oneCardCanvasNode, "курсор над пустым местом");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover снят при уходе с карты"
        );
        Thread.sleep(ScenarioSupport.HOVER_SETTLE_DELAY_MS);
        WritableImage hoverExitFrame = FxDriver.snapshot(scene);
        FxDriver.save(hoverExitFrame, outputDirectory.resolve("03c-one-card-hover-exit.png"));
        UiSmokeAssert.assertHasContent(hoverExitFrame, "снятие наведения с обложки");
        FxDriver.movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        assertInteractiveCursor(oneCardCanvasNode, "возврат курсора на обложку");
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_EXITED,
                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                MouseButton.NONE,
                false
        );
        ScenarioSupport.assertDefaultMagicCursor(oneCardCanvasNode, "курсор после выхода мыши из сцены карт");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover снят при выходе мыши"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "проверки наведения не изменили фазу"
        );

        FxDriver.fireSlotClick(scene, controller, 0);
        long blipsBeforeCardName = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        long predictionRevealsBeforeCardName =
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT);
        ScenarioSupport.assertDefaultMagicCursor(oneCardCanvasNode, "курсор во время переворота");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover снят во время переворота"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик уменьшился на 1 после клика"
        );
        FxDriver.waitUntil(
                "начало переворота выбранной карты",
                () -> FxDriver.onFxThread(() -> controller.tarot.slotState(0)) == SlotRevealState.REVEALING,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(ScenarioSupport.FLIP_MID_DELAY_MS);
        WritableImage oneCardFlipFrame = FxDriver.snapshot(scene);
        FxDriver.save(oneCardFlipFrame, outputDirectory.resolve("03d-one-card-flip.png"));
        UiSmokeAssert.assertHasContent(oneCardFlipFrame, "промежуточный кадр переворота карты");
        FxDriver.waitUntil(
                "переворот выбранной карты",
                () -> FxDriver.onFxThread(() -> controller.tarot.slotState(0)) == SlotRevealState.REVEALING
                || FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                "показ предсказания после печати названия карты",
                () -> ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT) > predictionRevealsBeforeCardName,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertNoOracleBlipsBeforeLatestEvent(
                soundEffects,
                RecordingSoundEffects.PREDICTION_REVEAL_EVENT,
                blipsBeforeCardName,
                "blip не звучит при печати названия карты"
        );
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "название карты после расклада на одну карту"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание после расклада на одну карту"
        );
        UiSmokeAssert.assertEquals(
                0,
                ScenarioSupport.positionLabels(scene).size(),
                "после одной карты подписей позиций нет"
        );
        WritableImage oneCardFrame = FxDriver.snapshot(scene);
        FxDriver.save(oneCardFrame, outputDirectory.resolve("03-one-card.png"));
        UiSmokeAssert.assertHasContent(oneCardFrame, "расклад на одну карту");
        FxDriver.movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        ScenarioSupport.assertDefaultMagicCursor(oneCardCanvasNode, "курсор над раскрытой картой");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover над раскрытой картой отсутствует"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик после расклада на одну карту полной колоды"
        );

        String cardTextBeforeSwitch = FxDriver.onFxThread(() -> controller.card.getText());
        String chatTextBeforeSwitch = FxDriver.onFxThread(() -> controller.chat.getText());
        String predictionTextBeforeSwitch = FxDriver.onFxThread(() -> controller.prediction.getText());
        int singleCardId = ScenarioSupport.cardIdByName(ScenarioSupport.RUSSIAN_CATALOG, cardTextBeforeSwitch);
        int fullOneVariantIndex = ScenarioSupport.dailyVariantIndex(
                ScenarioSupport.RUSSIAN_CATALOG,
                russian,
                singleCardId,
                predictionTextBeforeSwitch,
                "вариант дневного предсказания полной колоды"
        );
        ScenarioSupport.assertDailySections(
                predictionTextBeforeSwitch,
                russian,
                ScenarioSupport.RUSSIAN_CATALOG.dailyPrediction(singleCardId, fullOneVariantIndex),
                "пять секций дневного предсказания полной колоды"
        );
        String expectedEnglishCardText = ScenarioSupport.ENGLISH_CATALOG.cardName(singleCardId);
        String expectedEnglishPrediction = ScenarioSupport.formatDailyPrediction(
                ScenarioSupport.ENGLISH_CATALOG,
                english,
                singleCardId,
                fullOneVariantIndex
        );
        ScenarioSupport.assertDailySections(
                expectedEnglishPrediction,
                english,
                ScenarioSupport.ENGLISH_CATALOG.dailyPrediction(singleCardId, fullOneVariantIndex),
                "пять секций дневного предсказания на английском"
        );
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        String expectedEnglishChat = englishOracle
            .intro()
            .get(ScenarioSupport.variantIndex(
                    oracleText.intro(),
                    chatTextBeforeSwitch,
                    "вступление Оракула на одной карте"
            ));
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "английский интерфейс"
        );
        ScenarioSupport.assertSelectedLanguage(controller, InterfaceLanguage.EN);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "сохранённый английский язык"
        );
        UiSmokeAssert.assertEquals(
                realPreferenceBefore,
                Preferences
                    .userNodeForPackage(InterfaceLanguagePreferences.class)
                    .get(InterfaceLanguagePreferences.LANGUAGE_KEY, null),
                "реальные пользовательские настройки не изменены"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishCardText,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта переведена на английский без смены вытянутой карты"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishPrediction,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание переведено на английский с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула переведена на английский с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.COMPLETE,
                FxDriver.onFxThread(controller.tarot::phase),
                "расклад остался завершённым"
        );
        UiSmokeAssert.assertEquals(
                ScenarioSupport.ONE_CARD_COUNT,
                FxDriver.onFxThread(controller.tarot::slotCount),
                "карта осталась на сцене"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "карта осталась раскрытой"
        );
        WritableImage englishFrame = FxDriver.snapshot(scene);
        FxDriver.save(englishFrame, outputDirectory.resolve("03b-one-card-english.png"));
        UiSmokeAssert.assertHasContent(englishFrame, "английский интерфейс расклада на одну карту");
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "возврат к русскому интерфейсу"
        );
        ScenarioSupport.assertSelectedLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(InterfaceLanguage.RU, isolatedLanguagePreferences.load(), "сохранённый русский язык");
        UiSmokeAssert.assertEquals(
                cardTextBeforeSwitch,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта восстановлена после возврата языка"
        );
        UiSmokeAssert.assertEquals(
                predictionTextBeforeSwitch,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание восстановлено после возврата языка"
        );
        UiSmokeAssert.assertEquals(
                chatTextBeforeSwitch,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула восстановлена после возврата языка"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "карта осталась раскрытой после возврата языка"
        );
    }

    private static double runThreeCardFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            OracleTextService oracleService,
            Path outputDirectory,
            double oneCardHeight,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        Messages english = new Messages(InterfaceLanguage.EN);
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                "область карт очищена новым раскладом"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание очищено новым раскладом"
        );
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв выбрать карту прошлого",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.PAST)
                    .contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(0, ScenarioSupport.positionLabels(scene).size(), "до выбора карт подписей нет");
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик до кликов по трём картам"
        );
        WritableImage threeFaceDown = FxDriver.snapshot(scene);
        FxDriver.save(threeFaceDown, outputDirectory.resolve("04-three-face-down.png"));
        UiSmokeAssert.assertHasContent(threeFaceDown, "три карты обложкой вверх");
        // Первый клик — правый слот (2), сразу же пробуем кликнуть по другому слоту во время переворота.
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 2);
            FxDriver.fireSlotClickInFx(scene, controller, 0);
            return null;
        });
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 2, ScenarioSupport.FULL_DECK_SIZE),
                "первый клик вытянул одну карту, второй во время переворота заблокирован"
        );
        Node threeCardCanvasNode = FxDriver.canvasNode(scene);
        Point2D otherCoveredCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(1));
        FxDriver.movePointerTo(scene, otherCoveredCenter.getX(), otherCoveredCenter.getY());
        ScenarioSupport.assertDefaultMagicCursor(threeCardCanvasNode, "курсор над обложкой во время переворота");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover во время переворота отсутствует"
        );
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 2);
        FxDriver.waitUntil(
                "призыв выбрать карту настоящего",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.PRESENT)
                    .contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String firstCardName = FxDriver.onFxThread(() -> controller.card.getText());
        UiSmokeAssert.assertNonBlank(firstCardName, "имя первой выбранной карты");
        UiSmokeAssert.assertEquals(1, ScenarioSupport.positionLabels(scene).size(), "одна подпись после первой карты");
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        String presentPromptBeforeSwitch = FxDriver.onFxThread(() -> controller.chat.getText());
        String expectedEnglishPresentPrompt = englishOracle
            .promptsForPosition(SpreadPosition.PRESENT)
            .get(ScenarioSupport.variantIndex(
                    oracleText.promptsForPosition(SpreadPosition.PRESENT),
                    presentPromptBeforeSwitch,
                    "призыв выбрать карту настоящего"
            ));
        int firstCardId = ScenarioSupport.cardIdByName(ScenarioSupport.RUSSIAN_CATALOG, firstCardName);
        String expectedEnglishFirstCard = ScenarioSupport.ENGLISH_CATALOG.cardName(firstCardId);
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 2, ScenarioSupport.FULL_DECK_SIZE),
                "английский во время незавершённого расклада на три карты"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishFirstCard,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "уже открытая карта переведена на английский без сброса расклада"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание остаётся пустым до завершения расклада"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishPresentPrompt,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "текущий призыв Оракула переведён на английский с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "незавершённый расклад сохранил фазу ожидания выбора"
        );
        UiSmokeAssert.assertEquals(
                ScenarioSupport.THREE_CARD_COUNT,
                FxDriver.onFxThread(controller.tarot::slotCount),
                "три слота сохранены при смене языка"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(2)),
                "раскрытая карта осталась раскрытой"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.COVERED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "закрытая карта осталась закрытой"
        );
        UiSmokeAssert.assertEquals(
                1,
                ScenarioSupport.positionLabels(scene).size(),
                "подпись позиции сохранена при смене языка"
        );
        ScenarioSupport.assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.PAST), 2);
        WritableImage englishPartialFrame = FxDriver.snapshot(scene);
        FxDriver.save(englishPartialFrame, outputDirectory.resolve("04a-three-after-first-english.png"));
        UiSmokeAssert.assertHasContent(englishPartialFrame, "незавершённый расклад на английском");

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 2, ScenarioSupport.FULL_DECK_SIZE),
                "русский во время незавершённого расклада на три карты"
        );
        UiSmokeAssert.assertEquals(
                firstCardName,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "имя первой карты восстановлено на русском"
        );
        UiSmokeAssert.assertEquals(
                presentPromptBeforeSwitch,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "текущий призыв Оракула восстановлен на русском"
        );
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        WritableImage afterFirstLabelFrame = FxDriver.snapshot(scene);
        FxDriver.save(afterFirstLabelFrame, outputDirectory.resolve("04a-three-after-first.png"));
        UiSmokeAssert.assertHasContent(afterFirstLabelFrame, "подпись «Прошлое» над выбранной картой");
        // Второй клик — левый слот (0), ещё один клик по оставшейся обложке во время переворота.
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 0);
            FxDriver.fireSlotClickInFx(scene, controller, 1);
            return null;
        });
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 3, ScenarioSupport.FULL_DECK_SIZE),
                "второй клик вытянул одну карту, третий во время переворота заблокирован"
        );
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 0);
        FxDriver.waitUntil(
                "призыв выбрать карту будущего",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.FUTURE)
                    .contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String twoCardsText = FxDriver.onFxThread(() -> controller.card.getText());
        UiSmokeAssert.assertEquals(
                firstCardName + "\n\n",
                twoCardsText.substring(0, Math.min(firstCardName.length() + 2, twoCardsText.length())),
                "имена карт накапливаются в порядке кликов"
        );
        UiSmokeAssert.assertEquals(2, twoCardsText.split("\n\n").length, "две карты в области карт");
        UiSmokeAssert.assertEquals(2, ScenarioSupport.positionLabels(scene).size(), "две подписи после второй карты");
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        // Третий клик — центральный слот (1).
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 1);
            return null;
        });
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 4, ScenarioSupport.FULL_DECK_SIZE),
                "третий клик уменьшил счётчик ещё на 1"
        );
        FxDriver.waitUntil(
                "завершение выбора третьей карты",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForSimultaneousIntroAndPrediction(controller, oracleText);
        FxDriver.waitUntil(
                "вступление Оракула завершено во время печати предсказания",
                () -> oracleText.intro().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        long blipsBeforePredictionTail =
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        String predictionBeforeTail = FxDriver.onFxThread(() -> controller.prediction.getText());
        Thread.sleep(ScenarioSupport.TYPING_PROGRESS_DELAY_MS);
        String predictionAfterTail = FxDriver.onFxThread(() -> controller.prediction.getText());
        if (predictionAfterTail.length() <= predictionBeforeTail.length()) {
            throw new IllegalStateException("Предсказание завершилось до проверки отсутствия blip-речи");
        }
        UiSmokeAssert.assertEquals(
                blipsBeforePredictionTail,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                "blip не звучит при печати предсказания"
        );
        String threeCardsText = FxDriver.onFxThread(() -> controller.card.getText());
        UiSmokeAssert.assertEquals(3, threeCardsText.split("\n\n").length, "три карты в области карт");
        UiSmokeAssert.assertEquals(3, ScenarioSupport.positionLabels(scene).size(), "три подписи после третьей карты");
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 1);
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertEquals(
                threeCardsText,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "область карт сохраняет три названия"
        );
        UiSmokeAssert.assertEquals(
                3,
                ScenarioSupport.positionLabels(scene).size(),
                "подписи позиций остаются после завершения"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание расклада на три карты"
        );
        ScenarioSupport.assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты");
        ScenarioSupport.assertPredictionRemainsScrollable(controller);
        double threeCardHeight = FxDriver.onFxThread(() -> controller.card.getHeight());
        if (threeCardHeight <= oneCardHeight) {
            throw new IllegalStateException(
                    "Высота области карт не выросла после трёх карт: " + oneCardHeight + " -> " + threeCardHeight
            );
        }
        WritableImage threeCardsFrame = FxDriver.snapshot(scene);
        FxDriver.save(threeCardsFrame, outputDirectory.resolve("05-three-cards.png"));
        UiSmokeAssert.assertHasContent(threeCardsFrame, "расклад на три карты");
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 4, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик после расклада на три карты полной колоды"
        );

        String threeCardChatBeforeSwitch = FxDriver.onFxThread(() -> controller.chat.getText());
        String threeCardPredictionBeforeSwitch = FxDriver.onFxThread(() -> controller.prediction.getText());
        String[] threeCardNames = threeCardsText.split("\n\n", -1);
        String[] threeCardPredictionLines = threeCardPredictionBeforeSwitch.split("\n\n", -1);
        if (threeCardNames.length != ScenarioSupport.THREE_CARD_COUNT
                || threeCardPredictionLines.length != ScenarioSupport.THREE_CARD_COUNT) {
            throw new IllegalStateException(
                    "Ожидались три карты и три строки предсказания: " + threeCardsText + " / " + threeCardPredictionBeforeSwitch
            );
        }
        int[] threeCardIds = new int[ScenarioSupport.THREE_CARD_COUNT];
        int[] threeCardVariantIndices = new int[ScenarioSupport.THREE_CARD_COUNT];
        StringBuilder expectedEnglishCardsText = new StringBuilder();
        StringBuilder expectedEnglishPredictionText = new StringBuilder();
        for (int positionIndex = 0; positionIndex < ScenarioSupport.THREE_CARD_COUNT; positionIndex++) {
            threeCardIds[positionIndex] = ScenarioSupport.cardIdByName(
                    ScenarioSupport.RUSSIAN_CATALOG,
                    threeCardNames[positionIndex]
            );
            threeCardVariantIndices[positionIndex] = ScenarioSupport.variantIndex(
                    ScenarioSupport.RUSSIAN_CATALOG.predictionX3Variants(threeCardIds[positionIndex], positionIndex),
                    threeCardPredictionLines[positionIndex],
                    "вариант предсказания позиции " + positionIndex
            );
            if (positionIndex > 0) {
                expectedEnglishCardsText.append("\n\n");
                expectedEnglishPredictionText.append("\n\n");
            }
            expectedEnglishCardsText.append(ScenarioSupport.ENGLISH_CATALOG.cardName(threeCardIds[positionIndex]));
            expectedEnglishPredictionText.append(ScenarioSupport.ENGLISH_CATALOG
                .predictionX3Variants(threeCardIds[positionIndex], positionIndex)
                .get(threeCardVariantIndices[positionIndex])
            );
        }
        String expectedEnglishThreeCardChat = englishOracle
            .intro()
            .get(ScenarioSupport.variantIndex(
                    oracleText.intro(),
                    threeCardChatBeforeSwitch,
                    "вступление Оракула на трёх картах"
            ));

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 4, ScenarioSupport.FULL_DECK_SIZE),
                "английский интерфейс расклада на три карты"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishCardsText.toString(),
                FxDriver.onFxThread(() -> controller.card.getText()),
                "три карты переведены на английский без потери порядка"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishPredictionText.toString(),
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание трёх карт переведено с сохранением независимых вариантов"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishThreeCardChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула на трёх картах переведена с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.COMPLETE,
                FxDriver.onFxThread(controller.tarot::phase),
                "расклад на три карты остался завершённым"
        );
        UiSmokeAssert.assertEquals(
                ScenarioSupport.THREE_CARD_COUNT,
                FxDriver.onFxThread(controller.tarot::slotCount),
                "все три карты остались на сцене"
        );
        for (int slotIndex = 0; slotIndex < ScenarioSupport.THREE_CARD_COUNT; slotIndex++) {
            int currentSlotIndex = slotIndex;
            UiSmokeAssert.assertEquals(
                    SlotRevealState.REVEALED,
                    FxDriver.onFxThread(() -> controller.tarot.slotState(currentSlotIndex)),
                    "карта " + slotIndex + " осталась раскрытой"
            );
        }
        UiSmokeAssert.assertEquals(
                ScenarioSupport.THREE_CARD_COUNT,
                ScenarioSupport.positionLabels(scene).size(),
                "три подписи позиций сохранены при смене языка"
        );
        ScenarioSupport.assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.PAST), 2);
        ScenarioSupport.assertPositionLabel(
                scene,
                controller,
                englishOracle.labelForPosition(SpreadPosition.PRESENT),
                0
        );
        ScenarioSupport.assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.FUTURE), 1);
        WritableImage threeCardsEnglishFrame = FxDriver.snapshot(scene);
        FxDriver.save(threeCardsEnglishFrame, outputDirectory.resolve("05a-three-cards-english.png"));
        UiSmokeAssert.assertHasContent(threeCardsEnglishFrame, "расклад на три карты на английском");

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 4, ScenarioSupport.FULL_DECK_SIZE),
                "русский интерфейс расклада на три карты после возврата"
        );
        UiSmokeAssert.assertEquals(
                threeCardsText,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "названия трёх карт восстановлены на русском"
        );
        UiSmokeAssert.assertEquals(
                threeCardPredictionBeforeSwitch,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание трёх карт восстановлено на русском с теми же вариантами"
        );
        UiSmokeAssert.assertEquals(
                threeCardChatBeforeSwitch,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула восстановлена на русском"
        );
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 1);
        return threeCardHeight;
    }

    private static void runMajorAndQuestionFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            OracleTextService oracleService,
            Path outputDirectory,
            double oneCardHeight
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "общий призыв для старшего аркана",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "счётчик старших арканов до вытягивания"
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(FxDriver.onFxThread(() -> controller.card.getText()), "карта старшего аркана");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание старшего аркана"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE - 1,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "счётчик после расклада на старших арканах"
        );
        if (FxDriver.onFxThread(() -> controller.card.getHeight()) > oneCardHeight
                + ScenarioSupport.FIT_TOLERANCE_PIXELS) {
            throw new IllegalStateException("Высота области карт одной карты неожиданно выросла");
        }

        String majorCardBeforeSwitch = FxDriver.onFxThread(() -> controller.card.getText());
        String majorChatBeforeSwitch = FxDriver.onFxThread(() -> controller.chat.getText());
        String majorPredictionBeforeSwitch = FxDriver.onFxThread(() -> controller.prediction.getText());
        int majorCardId = ScenarioSupport.cardIdByName(ScenarioSupport.RUSSIAN_CATALOG, majorCardBeforeSwitch);
        int majorVariantIndex = ScenarioSupport.dailyVariantIndex(
                ScenarioSupport.RUSSIAN_CATALOG,
                russian,
                majorCardId,
                majorPredictionBeforeSwitch,
                "вариант дневного предсказания старших арканов"
        );
        ScenarioSupport.assertDailySections(
                majorPredictionBeforeSwitch,
                russian,
                ScenarioSupport.RUSSIAN_CATALOG.dailyPrediction(majorCardId, majorVariantIndex),
                "пять секций дневного предсказания старших арканов"
        );
        String expectedEnglishMajorCard = ScenarioSupport.ENGLISH_CATALOG.cardName(majorCardId);
        String expectedEnglishMajorPrediction = ScenarioSupport.formatDailyPrediction(
                ScenarioSupport.ENGLISH_CATALOG,
                english,
                majorCardId,
                majorVariantIndex
        );
        ScenarioSupport.assertDailySections(
                expectedEnglishMajorPrediction,
                english,
                ScenarioSupport.ENGLISH_CATALOG.dailyPrediction(majorCardId, majorVariantIndex),
                "пять секций дневного предсказания старших арканов на английском"
        );
        String expectedEnglishMajorChat = englishOracle
            .intro()
            .get(ScenarioSupport.variantIndex(
                    oracleText.intro(),
                    majorChatBeforeSwitch,
                    "вступление Оракула на старшем аркане"
            ));
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE - 1,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "английский перед вопросом"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishMajorCard,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта старшего аркана переведена на английский"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishMajorPrediction,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "дневное предсказание старшего аркана переведено с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishMajorChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула после старшего аркана переведена"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "карта старшего аркана осталась раскрытой"
        );
        String questionCardTextBefore = FxDriver.onFxThread(() -> controller.card.getText());
        String questionChatTextBefore = FxDriver.onFxThread(() -> controller.chat.getText());
        String questionPredictionTextBefore = FxDriver.onFxThread(() -> controller.prediction.getText());
        FxDriver.onFxThread(() -> {
            controller.questionField.setText(ScenarioSupport.EMPTY_QUESTION_INPUT);
            controller.questionField.requestFocus();
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        Thread.sleep(ScenarioSupport.EMPTY_QUESTION_SETTLE_DELAY_MS);
        assertQuestionFieldKeepsFocus(scene, controller);
        UiSmokeAssert.assertEquals(
                ScenarioSupport.EMPTY_QUESTION_INPUT,
                FxDriver.onFxThread(() -> controller.questionField.getText()),
                "поле вопроса не очищено после пустого ввода"
        );
        UiSmokeAssert.assertEquals(
                questionChatTextBefore,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "чат не изменён пустым вопросом"
        );
        UiSmokeAssert.assertEquals(
                questionCardTextBefore,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "область карт не изменена пустым вопросом"
        );
        UiSmokeAssert.assertEquals(
                questionPredictionTextBefore,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание не изменено пустым вопросом"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                english.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE - 1,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "пустой вопрос не меняет активную колоду"
        );
        FxDriver.onFxThread(() -> {
            controller.questionField.setText("в".repeat(QuestionText.MAX_LENGTH + 50));
            return null;
        });
        UiSmokeAssert.assertEquals(
                QuestionText.MAX_LENGTH,
                FxDriver.onFxThread(() -> controller.questionField.getText().length()),
                "длина поля вопроса ограничена 200 символами"
        );
        FxDriver.onFxThread(() -> {
            controller.questionField.setText("  " + QUESTION + "  ");
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.questionField.getText()),
                "поле вопроса очищено после запуска"
        );
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "общий призыв вытянуть карту для вопроса",
                () -> englishOracle.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                english.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 4, ScenarioSupport.FULL_DECK_SIZE),
                "вопрос выбрал полную колоду"
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, englishOracle, "");
        String questionPrediction = FxDriver.onFxThread(() -> controller.prediction.getText());
        if (!questionPrediction.contains(QUESTION)) {
            throw new IllegalStateException("Текст предсказания не содержит заданный вопрос: " + questionPrediction);
        }
        String expectedEnglishQuestionLead =
                english.applyUserName("{name}, for the question \"" + QUESTION + "\" the cards answer: ");
        if (!questionPrediction.startsWith(expectedEnglishQuestionLead)) {
            throw new IllegalStateException("Ответ на вопрос не на активном английском языке: " + questionPrediction);
        }
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPrompt(),
                english.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 5, ScenarioSupport.FULL_DECK_SIZE),
                "английский после вопроса"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта для предсказания на вопрос"
        );
        UiSmokeAssert.assertEquals(0, ScenarioSupport.positionLabels(scene).size(), "для вопроса подписей позиций нет");

        String questionChatText = FxDriver.onFxThread(() -> controller.chat.getText());
        String questionCardText = FxDriver.onFxThread(() -> controller.card.getText());
        int questionCardId = ScenarioSupport.cardIdByName(ScenarioSupport.ENGLISH_CATALOG, questionCardText);
        int englishQuestionVariantIndex = ScenarioSupport.questionVariantIndex(
                ScenarioSupport.ENGLISH_CATALOG,
                english,
                QUESTION,
                questionCardId,
                questionPrediction
        );
        String expectedRussianQuestionCard = ScenarioSupport.RUSSIAN_CATALOG.cardName(questionCardId);
        String expectedRussianQuestionPrediction = russian.questionAnswer(
                QUESTION,
                ScenarioSupport.RUSSIAN_CATALOG.userPredictionVariants(questionCardId).get(englishQuestionVariantIndex)
        );
        String expectedRussianQuestionChat = oracleText
            .intro()
            .get(ScenarioSupport.variantIndex(
                    englishOracle.intro(),
                    questionChatText,
                    "вступление Оракула после вопроса"
            ));
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPrompt(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 5, ScenarioSupport.FULL_DECK_SIZE),
                "русский после вопроса"
        );
        UiSmokeAssert.assertEquals(
                expectedRussianQuestionChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "чат переведён на русский с сохранением варианта после вопроса"
        );
        UiSmokeAssert.assertEquals(
                expectedRussianQuestionCard,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта переведена на русский при смене языка после вопроса"
        );
        UiSmokeAssert.assertEquals(
                expectedRussianQuestionPrediction,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "обёртка вопроса и толкование переведены на русский с тем же вариантом"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.COMPLETE,
                FxDriver.onFxThread(controller.tarot::phase),
                "ответ на вопрос остался завершённым"
        );
        UiSmokeAssert.assertEquals(
                ScenarioSupport.ONE_CARD_COUNT,
                FxDriver.onFxThread(controller.tarot::slotCount),
                "карта вопроса осталась на сцене"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "карта вопроса осталась раскрытой"
        );
        WritableImage questionFrame = FxDriver.snapshot(scene);
        FxDriver.save(questionFrame, outputDirectory.resolve("06-question.png"));
        UiSmokeAssert.assertHasContent(questionFrame, "предсказание на вопрос");
    }

    private static void runNewSpreadCancellationFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            OracleTextService oracleService,
            Path outputDirectory,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        // Отмена во время переворота и печати названия первой карты.
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        long stopEventsBeforeNewSpread =
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 1);
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        if (ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT) <= stopEventsBeforeNewSpread) {
            throw new IllegalStateException("Новый расклад не остановил blip-речь предыдущего призыва");
        }
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв нового расклада после отмены",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(ScenarioSupport.CANCEL_STALE_CALLBACK_DELAY_MS);
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                "отменённая печать названия не попала в новый расклад"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "отменённое предсказание не попало в новый расклад"
        );
        UiSmokeAssert.assertEquals(
                0,
                ScenarioSupport.positionLabels(scene).size(),
                "подписи отменённого расклада удалены"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 6, ScenarioSupport.FULL_DECK_SIZE),
                "уже вытянутая карта отменённого расклада осталась израсходованной"
        );
        WritableImage cancelDuringRevealFrame = FxDriver.snapshot(scene);
        FxDriver.save(cancelDuringRevealFrame, outputDirectory.resolve("07-cancel-during-reveal.png"));
        UiSmokeAssert.assertHasContent(cancelDuringRevealFrame, "новый расклад после отмены переворота");
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        String cancelledNewCardText = FxDriver.onFxThread(() -> controller.card.getText());
        if (cancelledNewCardText.contains("\n\n")) {
            throw new IllegalStateException(
                    "После отмены новый расклад должен содержать одну карту: " + cancelledNewCardText
            );
        }
        UiSmokeAssert.assertNonBlank(cancelledNewCardText, "карта после отменённого расклада");
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 7, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик после завершения нового расклада"
        );
        // Отмена после раскрытой карты с подписью позиции.
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 0);
        FxDriver.waitUntil(
                "подпись первой карты отменяемого расклада",
                () -> ScenarioSupport.positionLabels(scene).size() == 1,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 8, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик отменяемого расклада после одного клика"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        UiSmokeAssert.assertEquals(
                0,
                ScenarioSupport.positionLabels(scene).size(),
                "новый расклад убрал старые подписи"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                "новый расклад очистил область карт"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "новый расклад очистил предсказание"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 8, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик сохранил израсходованную карту отменённого расклада"
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта после отмены расклада с подписью"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 9, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик после завершения расклада отмены с подписью"
        );
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPrompt(),
                english.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 9, ScenarioSupport.FULL_DECK_SIZE),
                "английский после отмены раскладов"
        );
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPrompt(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 9, ScenarioSupport.FULL_DECK_SIZE),
                "русский после отмены раскладов"
        );
    }

    private static void runResetFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            OracleTextService oracleService,
            Path outputDirectory,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            SoundSettingsPreferences isolatedSoundPreferences,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        SoundSettings soundSettingsBeforeReset = isolatedSoundPreferences.load();
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                "первый полный сброс после завершённого расклада"
        );
        FxDriver.waitUntil(
                "печать приветствия после сброса",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return ScenarioSupport.isPartialOracleVariant(
                            chatText,
                            ScenarioSupport.personalizedVariants(russian, oracleText.welcome())
                    );
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        WritableImage welcomeTypingFrame = FxDriver.snapshot(scene);
        FxDriver.save(welcomeTypingFrame, outputDirectory.resolve("08-reset-welcome-typing.png"));
        UiSmokeAssert.assertHasContent(welcomeTypingFrame, "приветствие печатается после сброса");
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                oracleText,
                "первый полный сброс после завершённого расклада"
        );
        ScenarioSupport.assertSelectedLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "сброс сохранил русский язык в настройках"
        );
        UiSmokeAssert.assertEquals(
                soundSettingsBeforeReset,
                isolatedSoundPreferences.load(),
                "сброс сохранил настройки звука в хранилище"
        );
        ScenarioSupport.assertSoundControls(
                controller,
                soundSettingsBeforeReset,
                "сброс сохранил настройки звука в меню"
        );
        WritableImage resetFrame = FxDriver.snapshot(scene);
        FxDriver.save(resetFrame, outputDirectory.resolve("08-after-reset.png"));
        UiSmokeAssert.assertHasContent(resetFrame, "сцена после сброса колоды");

        FxDriver.onFxThread(() -> {
            Button resetButton = ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR);
            resetButton.fire();
            resetButton.fire();
            ScenarioSupport.assertResetCleanInFx(scene, controller, russian, "повторный сброс");
            return null;
        });
        UiSmokeAssert.assertEquals(
                0,
                ScenarioSupport.positionLabels(scene).size(),
                "повторный сброс оставил сцену без подписей"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "повторный сброс сохранил полную колоду"
        );
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                oracleText,
                "повторный сброс"
        );
        WritableImage repeatedResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(repeatedResetFrame, outputDirectory.resolve("08a-repeated-reset.png"));
        UiSmokeAssert.assertHasContent(repeatedResetFrame, "сцена после повторного сброса");

        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта старшего аркана перед сбросом"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание старшего аркана перед сбросом"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE - 1,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "счётчик старших арканов перед сбросом после завершённого расклада"
        );
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.MAJOR_ARCANA,
                ScenarioSupport.MAJOR_DECK_SIZE,
                "сброс после завершённого расклада"
        );
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.MAJOR_ARCANA,
                ScenarioSupport.MAJOR_DECK_SIZE,
                oracleText,
                "сброс после завершённого расклада"
        );
        ScenarioSupport.assertSelectedLanguage(controller, InterfaceLanguage.RU);
        WritableImage afterCompletedResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(afterCompletedResetFrame, outputDirectory.resolve("08b-reset-after-completed-spread.png"));
        UiSmokeAssert.assertHasContent(afterCompletedResetFrame, "сцена после сброса завершённого расклада");

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "английский перед сбросом"
        );
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "сохранённый английский перед сбросом"
        );
        fireResetAndAssertClean(
                scene,
                controller,
                english,
                DeckKind.MAJOR_ARCANA,
                ScenarioSupport.MAJOR_DECK_SIZE,
                "сброс на английском"
        );
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                english,
                DeckKind.MAJOR_ARCANA,
                ScenarioSupport.MAJOR_DECK_SIZE,
                englishOracle,
                "сброс на английском"
        );
        ScenarioSupport.assertSelectedLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "английский сохранён после сброса"
        );
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "сброс сохранил английский язык в настройках"
        );
        UiSmokeAssert.assertEquals(
                soundSettingsBeforeReset,
                isolatedSoundPreferences.load(),
                "сброс на английском сохранил настройки звука"
        );
        ScenarioSupport.assertSoundControls(
                controller,
                soundSettingsBeforeReset,
                "сброс на английском сохранил настройки звука в меню"
        );
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "возврат к русскому после сброса"
        );

        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 0);
        FxDriver.waitUntil(
                "парящая подпись перед сбросом незавершённого выбора",
                () -> ScenarioSupport.positionLabels(scene).size() == 1,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 0);
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "первая карта незавершённого выбора вытянута перед сбросом"
        );
        Node selectionCanvasNode = FxDriver.canvasNode(scene);
        Point2D selectionSlotCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(1));
        FxDriver.movePointerTo(scene, selectionSlotCenter.getX(), selectionSlotCenter.getY());
        UiSmokeAssert.assertEquals(
                1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover перед сбросом выбора"
        );
        assertInteractiveCursor(selectionCanvasNode, "обложка перед сбросом выбора");
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                selectionSlotCenter.getX(),
                selectionSlotCenter.getY(),
                MouseButton.PRIMARY,
                true
        );
        UiSmokeAssert.assertEquals(
                1,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "нажатие перед сбросом выбора"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "незавершённый выбор перед сбросом"
        );
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                "сброс во время незавершённого выбора"
        );
        ScenarioSupport.assertDefaultMagicCursor(
                selectionCanvasNode,
                "курсор после сброса во время наведения и нажатия"
        );
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                oracleText,
                "сброс во время незавершённого выбора"
        );
        WritableImage selectionResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(selectionResetFrame, outputDirectory.resolve("08c-reset-during-selection.png"));
        UiSmokeAssert.assertHasContent(selectionResetFrame, "сцена после сброса незавершённого выбора");

        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "раздача и частичная печать призыва перед сбросом",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return controller.tarot.phase() == TarotPhase.DEALING
                    && ScenarioSupport.isPartialOracleVariant(
                                    chatText,
                                    oracleText.promptsForPosition(SpreadPosition.PAST)
                            );
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        long stopEventsBeforeTypingReset =
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                "сброс во время раздачи и печати"
        );
        if (ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT) <= stopEventsBeforeTypingReset) {
            throw new IllegalStateException("Сброс во время печати не остановил blip-речь Оракула");
        }
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                oracleText,
                "сброс во время раздачи и печати"
        );
        WritableImage dealingResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(dealingResetFrame, outputDirectory.resolve("08d-reset-during-deal-typing.png"));
        UiSmokeAssert.assertHasContent(dealingResetFrame, "сцена после сброса во время раздачи и печати");

        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 0);
            return null;
        });
        FxDriver.waitUntil(
                "переворот и печать названия перед сбросом",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.REVEALING
                && controller.tarot.slotState(0) == SlotRevealState.REVEALING
                && !controller.card.getText().isEmpty()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "карта вытянута перед сбросом во время переворота"
        );
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                "сброс во время переворота и печати названия"
        );
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                oracleText,
                "сброс во время переворота и печати названия"
        );
        WritableImage revealResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(revealResetFrame, outputDirectory.resolve("08e-reset-during-reveal.png"));
        UiSmokeAssert.assertHasContent(revealResetFrame, "сцена после сброса во время переворота");

        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв нового расклада после сброса",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта следующего расклада после сброса"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание следующего расклада после сброса"
        );
        UiSmokeAssert.assertEquals(
                0,
                ScenarioSupport.positionLabels(scene).size(),
                "у следующего расклада на одну карту нет подписей"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик после следующего расклада после сброса"
        );
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "русский интерфейс следующего расклада после сброса"
        );
        WritableImage nextReadingFrame = FxDriver.snapshot(scene);
        FxDriver.save(nextReadingFrame, outputDirectory.resolve("08f-next-reading-after-reset.png"));
        UiSmokeAssert.assertHasContent(nextReadingFrame, "следующий расклад после сброса");
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                "финальный сброс после следующего расклада"
        );
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                oracleText,
                "финальный сброс после следующего расклада"
        );

        FxDriver.onFxThread(() -> {
            controller.questionField.setText(QUESTION);
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.questionField.getText()),
                "поле вопроса очищено после вопроса после сброса"
        );
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв вопроса после сброса",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "вопрос после сброса выбрал полную колоду"
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        String nextQuestionPrediction = FxDriver.onFxThread(() -> controller.prediction.getText());
        if (!nextQuestionPrediction.contains(QUESTION)
                || !nextQuestionPrediction.startsWith(russian.applyUserName(
                        "{name}, на вопрос \"" + QUESTION + "\" карты отвечают: "
        ))) {
            throw new IllegalStateException(
                    "Вопрос после сброса не сформировал предсказание: " + nextQuestionPrediction
            );
        }
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 1, ScenarioSupport.FULL_DECK_SIZE),
                "счётчик после вопроса после сброса"
        );
        WritableImage nextQuestionFrame = FxDriver.snapshot(scene);
        FxDriver.save(nextQuestionFrame, outputDirectory.resolve("08g-next-question-after-reset.png"));
        UiSmokeAssert.assertHasContent(nextQuestionFrame, "вопрос после сброса");
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                "сброс после вопроса после сброса"
        );
        ScenarioSupport.assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                ScenarioSupport.FULL_DECK_SIZE,
                oracleText,
                "сброс после вопроса после сброса"
        );
    }

    private static void fireResetAndAssertClean(
            Scene scene,
            TarotController controller,
            Messages messages,
            DeckKind expectedDeck,
            int totalDeckSize,
            String description
    ) throws Exception {
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
            ScenarioSupport.assertResetCleanInFx(scene, controller, messages, description);
            return null;
        });
        UiSmokeAssert.assertEquals(
                0,
                ScenarioSupport.positionLabels(scene).size(),
                description + ": подписи позиций удалены"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                messages.deckCounter(expectedDeck, totalDeckSize, totalDeckSize),
                description + ": счётчик активной колоды показывает полный размер"
        );
    }

    private static void assertInteractiveCursor(Node canvasNode, String description) throws Exception {
        Cursor cursor = FxDriver.onFxThread(canvasNode::getCursor);
        ScenarioSupport.assertInteractiveCursorValueInFx(cursor, description);
    }

    private static void assertQuestionFieldKeepsFocus(Scene scene, TarotController controller) throws Exception {
        boolean hasFocus = FxDriver.onFxThread(() -> scene.getFocusOwner() == controller.questionField
                || controller.questionField.isFocused());
        if (!hasFocus) {
            throw new IllegalStateException("Пустой вопрос не вернул фокус в поле вопроса");
        }
    }

    public static void runOneCard(ScenarioFixture fixture, String realLanguagePreferenceBefore) throws Exception {
        runOneCardFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.oracleService(),
                fixture.outputDirectory(),
                fixture.languagePreferences(),
                realLanguagePreferenceBefore,
                fixture.soundEffects()
        );
    }

    public static double runThreeCard(ScenarioFixture fixture, double oneCardHeight) throws Exception {
        return runThreeCardFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.oracleService(),
                fixture.outputDirectory(),
                oneCardHeight,
                fixture.soundEffects()
        );
    }

    public static void runMajorAndQuestion(ScenarioFixture fixture, double oneCardHeight) throws Exception {
        runMajorAndQuestionFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.english(),
                fixture.oracleService(),
                fixture.outputDirectory(),
                oneCardHeight
        );
    }

    public static void runNewSpreadCancellation(ScenarioFixture fixture) throws Exception {
        runNewSpreadCancellationFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.english(),
                fixture.oracleService(),
                fixture.outputDirectory(),
                fixture.soundEffects()
        );
    }

    public static void runReset(ScenarioFixture fixture) throws Exception {
        runResetFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.english(),
                fixture.oracleService(),
                fixture.outputDirectory(),
                fixture.languagePreferences(),
                fixture.soundPreferences(),
                fixture.soundEffects()
        );
    }

    private GameFlowScenario() {
    }
}
