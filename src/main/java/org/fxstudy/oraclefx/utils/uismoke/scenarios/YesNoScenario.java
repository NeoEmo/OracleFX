package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import org.fxstudy.oraclefx.controller.HistoryWindow;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoComposition;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;
import org.fxstudy.oraclefx.logic.service.content.YesNoComposer;
import org.fxstudy.oraclefx.logic.service.content.YesNoContent;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeed;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeedLoader;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryEntry;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Сценарий UI-smoke гадания «Да или Нет»: выбор через слот кнопки, порядок
 * трёх кликов и подписи позиций, блоки «Да/Нет/Итог/Рекомендация», смена языка,
 * история и пересоздание H2-базы контента.
 */
public final class YesNoScenario {
    private static final int YES_NO_CARD_COUNT = 3;
    private static final int FIRST_CARD_SLOT = 2;
    private static final int SECOND_CARD_SLOT = 0;
    private static final int THIRD_CARD_SLOT = 1;
    private static final int READING_SLOT = 0;

    private YesNoScenario() {
    }

    public static void run(ScenarioFixture fixture) throws Exception {
        Scene scene = fixture.scene();
        TarotController controller = fixture.controller();
        Messages russian = fixture.russian();
        Messages english = fixture.english();
        Path contentFile = fixture.contentFile();
        YesNoSeed seed = YesNoSeedLoader.loadStandard();

        resetToClean(fixture, "перед сценарием «Да или Нет»");
        configureReadingSlot(controller, fixture, ReadingId.YES_NO, DeckKind.MAJOR_ARCANA);
        UiSmokeAssert.assertEquals(
                new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA),
                fixture.applicationPreferences().load().buttonBindings().binding(READING_SLOT),
                "слот кнопки сохранён как «Да или Нет» на старших арканах"
        );
        UiSmokeAssert.assertEquals(
                russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA)),
                FxDriver.onFxThread(controller.fullDeckOneButton::getText),
                "подпись кнопки слота 0 обновилась на «Да/Нет · Старшие»"
        );

        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        ScenarioSupport.waitForAwaitingCovered(controller, YES_NO_CARD_COUNT);
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "счётчик старших арканов до выбора карт «Да или Нет»"
        );
        FxDriver.waitUntil(
                "H2-база контента ещё не создана до первого расклада «Да или Нет»",
                () -> !Files.exists(contentFile),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                0,
                ScenarioSupport.positionLabels(scene).size(),
                "до выбора карт подписей позиций «Да или Нет» нет"
        );

        FxDriver.fireSlotClick(scene, controller, FIRST_CARD_SLOT);
        ScenarioSupport.waitForRevealedAndAwaiting(controller, FIRST_CARD_SLOT);
        waitForPositionLabel(scene, seed.content(InterfaceLanguage.RU).labels().yesLabel());
        ScenarioSupport.assertPositionLabel(
                scene,
                controller,
                seed.content(InterfaceLanguage.RU).labels().yesLabel(),
                FIRST_CARD_SLOT
        );
        FxDriver.fireSlotClick(scene, controller, SECOND_CARD_SLOT);
        ScenarioSupport.waitForRevealedAndAwaiting(controller, SECOND_CARD_SLOT);
        waitForPositionLabel(scene, seed.content(InterfaceLanguage.RU).labels().noLabel());
        ScenarioSupport.assertPositionLabel(
                scene,
                controller,
                seed.content(InterfaceLanguage.RU).labels().noLabel(),
                SECOND_CARD_SLOT
        );
        FxDriver.fireSlotClick(scene, controller, THIRD_CARD_SLOT);
        FxDriver.waitUntil(
                "завершение выбора третьей карты «Да или Нет»",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForPositionLabel(scene, seed.content(InterfaceLanguage.RU).labels().recommendation());
        ScenarioSupport.assertPositionLabel(
                scene,
                controller,
                seed.content(InterfaceLanguage.RU).labels().recommendation(),
                THIRD_CARD_SLOT
        );
        FxDriver.waitUntil(
                "запись истории «Да или Нет»",
                () -> FxDriver.onFxThread(() -> {
                    List<ReadingHistoryEntry> entries = controller.historyService().entries();
                    return !entries.isEmpty()
                    && entries.getFirst().readingId().filter(ReadingId.YES_NO::equals).isPresent();
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ReadingHistoryEntry historyEntry = FxDriver.onFxThread(() -> controller.historyService().entries().getFirst());
        UiSmokeAssert.assertEquals(ReadingId.YES_NO, historyEntry.readingId().orElseThrow(), "readingId записи истории");
        UiSmokeAssert.assertEquals(3, historyEntry.cardIds().size(), "три карты в записи истории «Да или Нет»");
        UiSmokeAssert.assertEquals(true, Files.isRegularFile(contentFile), "H2-база контента создана в папке данных");

        YesNoContentRepository repository = YesNoContentRepository.embedded(contentFile);
        YesNoContent russianContent = repository.content(InterfaceLanguage.RU);
        YesNoContent englishContent = repository.content(InterfaceLanguage.EN);
        UiSmokeAssert.assertEquals(
                seed.content(InterfaceLanguage.RU),
                russianContent,
                "H2-контент RU совпадает с сидом"
        );
        UiSmokeAssert.assertEquals(
                seed.content(InterfaceLanguage.EN),
                englishContent,
                "H2-контент EN совпадает с сидом"
        );

        List<Integer> cardIds = historyEntry.cardIds();
        int variantIndex = historyEntry.variantIndices().at(0);
        UiSmokeAssert.assertEquals(
                YesNoComposer.variantIndexFor(cardIds),
                variantIndex,
                "вариант «Да или Нет» детерминированно выведен из упорядоченной тройки карт"
        );
        YesNoComposer composer = new YesNoComposer();
        YesNoComposition russianComposition = composer.compose(russianContent, cardIds, variantIndex);
        FxDriver.waitUntil(
                "предсказание «Да или Нет» напечатано полностью",
                () -> FxDriver
                    .onFxThread(() -> controller.prediction.getText())
                    .equals(russianComposition.fullText()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String russianPrediction = FxDriver.onFxThread(() -> controller.prediction.getText());
        String[] russianBlocks = russianPrediction.split("\n\n", -1);
        UiSmokeAssert.assertEquals(4, russianBlocks.length, "четыре блока предсказания «Да или Нет»");
        UiSmokeAssert.assertEquals(
                true,
                russianBlocks[0].startsWith(russianContent.labels().yesLabel() + "\n"),
                "первый блок предсказания — «Да»"
        );
        UiSmokeAssert.assertEquals(
                true,
                russianBlocks[1].startsWith(russianContent.labels().noLabel() + "\n"),
                "второй блок предсказания — «Нет»"
        );
        UiSmokeAssert.assertEquals(russianComposition.outcomeLine(), russianBlocks[2], "строка «Итог: …»");
        UiSmokeAssert.assertEquals(true, russianBlocks[2].startsWith("Итог: "), "строка итога начинается с «Итог:»");
        UiSmokeAssert.assertEquals(
                true,
                russianBlocks[3].startsWith(russianContent.labels().recommendation() + "\n"),
                "последний блок предсказания — «Рекомендация»"
        );
        String russianCardsText = FxDriver.onFxThread(() -> controller.card.getText());
        String[] russianCardNames = russianCardsText.split("\n\n", -1);
        UiSmokeAssert.assertEquals(3, russianCardNames.length, "три названия карт в области карт");
        for (int positionIndex = 0; positionIndex < YES_NO_CARD_COUNT; positionIndex++) {
            int cardId = ScenarioSupport.cardIdByName(ScenarioSupport.RUSSIAN_CATALOG, russianCardNames[positionIndex]);
            UiSmokeAssert.assertEquals(
                    cardIds.get(positionIndex),
                    cardId,
                    "порядок карт в области карт совпадает с порядком кликов, позиция " + positionIndex
            );
        }
        UiSmokeAssert.assertEquals(
                true,
                russianComposition.yesBlock().contains(ScenarioSupport.RUSSIAN_CATALOG.cardName(cardIds.get(0))),
                "блок «Да» относится к первой выбранной карте"
        );
        UiSmokeAssert.assertEquals(
                true,
                russianComposition.noBlock().contains(ScenarioSupport.RUSSIAN_CATALOG.cardName(cardIds.get(1))),
                "блок «Нет» относится ко второй выбранной карте"
        );
        for (int cardId : cardIds) {
            UiSmokeAssert.assertEquals(
                    true,
                    russianComposition.recommendationText().contains(ScenarioSupport.RUSSIAN_CATALOG.cardName(cardId)),
                    "рекомендация учитывает карту " + cardId
            );
        }
        UiSmokeAssert.assertEquals(
                false,
                        russianPrediction.contains("Прошлое")
                || russianPrediction.contains("Настоящее")
                || russianPrediction.contains("Будущее"),
                "предсказание «Да или Нет» не использует позиции трёх карт"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE - 3,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "счётчик старших арканов в завершённом «Да или Нет»"
        );

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        YesNoComposition englishComposition = composer.compose(englishContent, cardIds, variantIndex);
        String expectedEnglishCardsText = cardIds
            .stream()
            .map(cardId -> ScenarioSupport.ENGLISH_CATALOG.cardName(cardId))
            .collect(Collectors.joining("\n\n"));
        UiSmokeAssert.assertEquals(
                expectedEnglishCardsText,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карты «Да или Нет» переведены на английский в порядке выбора"
        );
        UiSmokeAssert.assertEquals(
                englishComposition.fullText(),
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание «Да или Нет» переведено с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                true,
                FxDriver
                    .onFxThread(() -> controller.prediction.getText())
                    .contains("Outcome: "),
                "английская строка итога"
        );
        ScenarioSupport.assertPositionLabel(scene, controller, englishContent.labels().yesLabel(), FIRST_CARD_SLOT);
        ScenarioSupport.assertPositionLabel(scene, controller, englishContent.labels().noLabel(), SECOND_CARD_SLOT);
        ScenarioSupport.assertPositionLabel(
                scene,
                controller,
                englishContent.labels().recommendation(),
                THIRD_CARD_SLOT
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                english.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE - 3,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "английский счётчик старших арканов"
        );

        openHistoryWindow(controller);
        FxDriver.onFxThread(() -> {
            HistoryWindow historyWindow = controller.historyWindow();
            UiSmokeAssert.assertEquals(historyEntry, historyWindow.selectedEntry(), "выбрана запись «Да или Нет»");
            UiSmokeAssert.assertEquals(
                    Optional.of(ReadingId.YES_NO),
                    historyWindow.selectedEntry().readingId(),
                    "readingId сохранён в окне истории"
            );
            UiSmokeAssert.assertEquals(
                    englishComposition.fullText(),
                    ((Label) historyWindow.findNodeById(HistoryWindow.DETAILS_PREDICTION_ID)).getText(),
                    "окно истории показывает английское предсказание «Да или Нет»"
            );
            UiSmokeAssert.assertEquals(
                    expectedEnglishCardsText,
                    ((Label) historyWindow.findNodeById(HistoryWindow.DETAILS_CARDS_ID)).getText(),
                    "окно истории показывает английские карты «Да или Нет»"
            );
            Button entryButton = historyWindow.entryButtons().getFirst();
            UiSmokeAssert.assertEquals(
                    true,
                    entryButton.getText().contains(english.historyReadingTitle(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA)),
                    "заголовок записи истории содержит название гадания: " + entryButton.getText()
            );
            return null;
        });
        FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "окно истории закрыто после проверки «Да или Нет»",
                () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после истории");

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                russianCardsText,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "русские названия карт восстановлены после смены языка"
        );
        UiSmokeAssert.assertEquals(
                russianComposition.fullText(),
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "русское предсказание восстановлено с тем же вариантом"
        );
        ScenarioSupport.assertPositionLabel(scene, controller, russianContent.labels().yesLabel(), FIRST_CARD_SLOT);
        ScenarioSupport.assertPositionLabel(scene, controller, russianContent.labels().noLabel(), SECOND_CARD_SLOT);
        ScenarioSupport.assertPositionLabel(
                scene,
                controller,
                russianContent.labels().recommendation(),
                THIRD_CARD_SLOT
        );

        Files.writeString(contentFile, "повреждённая H2-база", StandardCharsets.UTF_8);
        YesNoContentRepository recreatedRepository = YesNoContentRepository.embedded(contentFile);
        YesNoContent recreatedContent = recreatedRepository.content(InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                seed.content(InterfaceLanguage.RU),
                recreatedContent,
                "повреждённая H2-база пересоздана из сида"
        );
        UiSmokeAssert.assertEquals(true, Files.size(contentFile) > 100L, "файл H2-базы пересоздан непустым");

        configureReadingSlot(controller, fixture, ReadingId.DAILY, DeckKind.FULL);
        UiSmokeAssert.assertEquals(
                ReadingButtonBindings.defaults().binding(READING_SLOT),
                fixture.applicationPreferences().load().buttonBindings().binding(READING_SLOT),
                "слот кнопки возвращён к значению по умолчанию"
        );
        resetToClean(fixture, "после сценария «Да или Нет»");
    }

    private static void configureReadingSlot(
            TarotController controller,
            ScenarioFixture fixture,
            ReadingId readingId,
            DeckKind deckKind
    ) throws Exception {
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.APPLICATION);
            FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
            ComboBox<ReadingId> readingCombo =
                    ScenarioSupport.comboBoxInFx(
                            controller,
                            SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX + READING_SLOT
            );
            UiSmokeAssert.assertEquals(
                    ReadingRegistry
                        .standard()
                        .definitions()
                        .stream()
                        .map(definition -> definition.readingId())
                        .toList(),
                    readingCombo.getItems(),
                    "в настройках слота доступно гадание «Да или Нет»"
            );
            readingCombo.setValue(readingId);
            readingCombo.fireEvent(new ActionEvent());
            ComboBox<DeckKind> deckCombo =
                    ScenarioSupport.comboBoxInFx(
                            controller,
                            SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + READING_SLOT
            );
            UiSmokeAssert.assertEquals(
                    List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA),
                    deckCombo.getItems(),
                    "совместимые колоды «Да или Нет»"
            );
            deckCombo.setValue(deckKind);
            deckCombo.fireEvent(new ActionEvent());
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после выбора слота «Да или Нет»",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void openHistoryWindow(TarotController controller) throws Exception {
        ScenarioSupport.openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.appMenuButtonInFx(controller, ScenarioSupport.MENU_HISTORY_ITEM_ID).fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно истории открыто для «Да или Нет»",
                () -> FxDriver.onFxThread(() -> controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void waitForPositionLabel(Scene scene, String expectedText) throws Exception {
        FxDriver.waitUntil(
                "парящая подпись позиции «" + expectedText + "»",
                () -> ScenarioSupport
                    .positionLabels(scene)
                    .stream()
                    .anyMatch(label -> expectedText.equals(label.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void resetToClean(ScenarioFixture fixture, String description) throws Exception {
        TarotController controller = fixture.controller();
        FxDriver.onFxThread(() -> {
            controller.resetDeckButton.fire();
            return null;
        });
        FxDriver.waitUntil(
                "колоды и сцена очищены " + description,
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.EMPTY
                && !controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }
}
