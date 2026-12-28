package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.prefs.Preferences;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingDefinition;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Группа сценариев UI-smoke.
 */
public final class StartupMenuSettingsScenario {
    private static void runSettingsMenuFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            SoundSettingsPreferences isolatedSoundPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            String realLanguagePreferenceBefore,
            AtomicInteger exitRequests,
            Path outputDirectory
    ) throws Exception {
        SoundSettings defaults = SoundSettings.defaults();
        UiSmokeAssert.assertEquals(defaults, isolatedSoundPreferences.load(), "звуковые настройки по умолчанию");
        ScenarioSupport.assertSoundControls(controller, defaults, "стартовые настройки звука");
        UiSmokeAssert.assertEquals(
                controller.settingsMenu,
                FxDriver.onFxThread(() -> scene.lookup(".settings-menu")),
                "кнопка меню в верхней панели"
        );
        UiSmokeAssert.assertEquals(
                null,
                FxDriver.onFxThread(() -> scene.lookup(".language-menu")),
                "старое меню языка отсутствует"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertAppMenuStructureInFx(controller, russian);
            return null;
        });
        ScenarioSupport.openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            UiSmokeAssert.assertEquals(scene.getRoot(), menuPanel.getParent(), "панель меню находится в главной сцене");
            UiSmokeAssert.assertEquals(true, menuPanel.isVisible(), "панель меню видима после открытия");
            ScenarioSupport.assertNoShowingPopupWindowInFx("открытое меню приложения");
            return null;
        });
        Node settingsMenuItem = FxDriver.onFxThread(() -> ScenarioSupport.appMenuButtonInFx(
                controller,
                ScenarioSupport.MENU_SETTINGS_ITEM_ID
        ));
        Node historyMenuItem = FxDriver.onFxThread(() -> ScenarioSupport.appMenuButtonInFx(
                controller,
                ScenarioSupport.MENU_HISTORY_ITEM_ID
        ));
        Node exitMenuItem =
                FxDriver.onFxThread(() -> ScenarioSupport.appMenuButtonInFx(
                controller,
                ScenarioSupport.MENU_EXIT_ITEM_ID
        ));
        FxDriver.waitForFocus(scene, settingsMenuItem, "фокус на первом пункте открытого меню");
        FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        FxDriver.waitForFocus(scene, historyMenuItem, "стрелка вниз перевела фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        FxDriver.waitForFocus(scene, exitMenuItem, "вторая стрелка вниз перевела фокус на пункт Выход");
        FxDriver.fireSceneKey(scene, KeyCode.UP, false);
        FxDriver.waitForFocus(scene, historyMenuItem, "стрелка вверх перевела фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.UP, false);
        FxDriver.waitForFocus(scene, settingsMenuItem, "стрелка вверх вернула фокус на пункт Настройки");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, historyMenuItem, "TAB перевёл фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, exitMenuItem, "TAB перевёл фокус на пункт Выход");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, historyMenuItem, "SHIFT+TAB вернул фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, settingsMenuItem, "SHIFT+TAB вернул фокус на пункт Настройки");
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC");
        FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "меню открыто клавишей подтверждения",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, settingsMenuItem, "фокус на первом пункте меню после открытия с клавиатуры");
        FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        FxDriver.waitForFocus(scene, historyMenuItem, "стрелка вниз в меню работает и после открытия с клавиатуры");
        FxDriver.fireSceneKey(scene, KeyCode.UP, false);
        FxDriver.waitForFocus(scene, settingsMenuItem, "стрелка вверх вернула фокус на первый пункт меню");
        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane = controller.appMenu().scrollPane();
            scrollPane.setMaxHeight(80.0);
            scrollPane.setPrefViewportHeight(80.0);
            scrollPane.setVvalue(0.0);
            return null;
        });
        FxDriver.forceLayout(scene);
        FxDriver.waitUntil(
                "меню стало прокручиваемым для проверки Page Down",
                () -> FxDriver.onFxThread(() -> {
                    ScrollPane scrollPane = controller.appMenu().scrollPane();
                    return scrollPane.getViewportBounds().getHeight() > 0.0
                    && controller.appMenu().content().getBoundsInLocal().getHeight() > scrollPane
                                .getViewportBounds()
                                .getHeight()
                    + 5.0;
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.fireSceneKey(scene, KeyCode.PAGE_DOWN, false);
        Thread.sleep(60);
        double middleScroll = FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        FxDriver.waitUntil(
                "меню плавно прокрутилось вниз по Page Down",
                () -> FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue() > 0.35),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(160);
        double bottomScroll = FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        if (middleScroll <= 0.0 || middleScroll >= bottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Down прокрутил меню не плавно: middle=" + middleScroll + ", end=" + bottomScroll
            );
        }
        FxDriver.fireSceneKey(scene, KeyCode.PAGE_UP, false);
        Thread.sleep(60);
        double middleScrollUp = FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        FxDriver.waitUntil(
                "меню плавно прокрутилось вверх по Page Up",
                () -> FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue() < 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        if (middleScrollUp <= 0.0 || middleScrollUp >= bottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Up прокрутил меню не плавно: middle=" + middleScrollUp + ", start=" + bottomScroll
            );
        }
        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane = controller.appMenu().scrollPane();
            scrollPane.setMaxHeight(Region.USE_COMPUTED_SIZE);
            scrollPane.setPrefViewportHeight(Region.USE_COMPUTED_SIZE);
            return null;
        });
        FxDriver.forceLayout(scene);
        FxDriver.waitForFocus(scene, settingsMenuItem, "фокус остался на пункте меню после Page Up/Page Down");
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    scene.getRoot(),
                    FxDriver.createMouseEvent(
                            scene.getRoot(),
                            MouseEvent.MOUSE_PRESSED,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            MouseButton.PRIMARY,
                            true
                    )
            );
            return null;
        });
        FxDriver.waitUntil(
                "меню закрыто кликом вне панели",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после клика вне панели");
        ScenarioSupport.openAppMenu(controller);
        FxDriver.waitForFocus(scene, settingsMenuItem, "фокус на пункте Настройки перед ENTER");
        FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "окно настроек открыто по ENTER из меню",
                () -> FxDriver.onFxThread(() -> controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                "меню закрыто после выбора пункта Настройки",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            assertSettingsWindowShellInFx(controller, russian);
            return null;
        });
        SettingsWindow settingsWindow = FxDriver.onFxThread(() -> controller.settingsWindow());
        WritableImage settingsMenuFrame = FxDriver.onFxThread(() -> {
            Scene settingsScene = settingsWindow.scene();
            settingsScene.getRoot().applyCss();
            settingsScene.getRoot().layout();
            // Снимок делается прямо на FX-потоке: вложенный FxDriver.snapshot/onFxThread
            // заблокировал бы FX-поток на ожидании собственного завершения.
            return settingsScene.snapshot(null);
        });
        FxDriver.save(settingsMenuFrame, outputDirectory.resolve("17-settings-menu.png"));
        UiSmokeAssert.assertHasContent(settingsMenuFrame, "меню настроек");

        selectMusicTheme(controller, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        SoundSettings chamberDefaults = new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        UiSmokeAssert.assertEquals(
                chamberDefaults,
                isolatedSoundPreferences.load(),
                "выбранная музыкальная тема сохранена"
        );
        ScenarioSupport.assertSoundControls(controller, chamberDefaults, "смена музыкальной темы");

        ScenarioSupport.setMusicVolume(controller, 72);
        SoundSettings musicChanged = new SoundSettings(72, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        UiSmokeAssert.assertEquals(musicChanged, isolatedSoundPreferences.load(), "громкость музыки сохранена");
        ScenarioSupport.assertSoundControls(controller, musicChanged, "изменение громкости музыки");

        ScenarioSupport.setSfxVolume(controller, 48);
        SoundSettings selected = new SoundSettings(72, 48, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        UiSmokeAssert.assertEquals(selected, isolatedSoundPreferences.load(), "громкость эффектов сохранена");
        ScenarioSupport.assertSoundControls(controller, selected, "изменение громкости эффектов");

        ScenarioSupport.toggleMute(controller);
        SoundSettings muted = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        UiSmokeAssert.assertEquals(muted, isolatedSoundPreferences.load(), "mute сохранён");
        ScenarioSupport.assertSoundControls(controller, muted, "включение mute");

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "английский в окне настроек"
        );
        ScenarioSupport.assertSelectedLanguage(controller, InterfaceLanguage.EN);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "английский сохранён из окна настроек"
        );
        UiSmokeAssert.assertEquals(muted, isolatedSoundPreferences.load(), "смена языка не изменила настройки звука");
        ScenarioSupport.assertSoundControls(controller, muted, "настройки звука после переключения на английский");
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> controller.settingsWindow().isShowing()),
                "окно настроек осталось открытым после смены языка"
        );
        UiSmokeAssert.assertEquals(
                realLanguagePreferenceBefore,
                Preferences
                    .userNodeForPackage(InterfaceLanguagePreferences.class)
                    .get(InterfaceLanguagePreferences.LANGUAGE_KEY, null),
                "реальные настройки языка не изменены окном настроек"
        );

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "русский в окне настроек"
        );
        ScenarioSupport.assertSelectedLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "русский сохранён из окна настроек"
        );
        UiSmokeAssert.assertEquals(muted, isolatedSoundPreferences.load(), "возврат языка не изменил настройки звука");
        ScenarioSupport.assertSoundControls(controller, muted, "настройки звука после возврата русского");

        int exitsBeforeSettingsButton = exitRequests.get();
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsButtonInFx(controller, ScenarioSupport.SETTINGS_EXIT_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                exitsBeforeSettingsButton + 1,
                exitRequests.get(),
                "кнопка Выход в окне настроек вызывает действие завершения"
        );
        FxDriver.waitUntil(
                "окно настроек закрыто после выхода",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        int exitsBeforeCloseButton = exitRequests.get();
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsButtonInFx(controller, ScenarioSupport.SETTINGS_CLOSE_BUTTON_ID).fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто внутренней кнопкой закрытия",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                exitsBeforeCloseButton,
                exitRequests.get(),
                "внутренняя кнопка закрытия окна настроек не завершает приложение"
        );

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false)
            );
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        openLink(controller, ExternalLink.GITHUB);
        openLink(controller, ExternalLink.TELEGRAM);
        openLink(controller, ExternalLink.EMAIL);
        UiSmokeAssert.assertEquals(
                List.of(ExternalLink.GITHUB.url(), ExternalLink.TELEGRAM.url(), ExternalLink.EMAIL.url()),
                linkOpenerRecorder.openedLocations(),
                "opener получил точные URL ссылок"
        );
        UiSmokeAssert.assertEquals(
                List.of(),
                linkOpenerRecorder.fallbackLocations(),
                "успешные ссылки не уходят в fallback"
        );

        linkOpenerRecorder.setShouldFail(true);
        openLink(controller, ExternalLink.TELEGRAM);
        UiSmokeAssert.assertEquals(
                List.of(
                        ExternalLink.GITHUB.url(),
                        ExternalLink.TELEGRAM.url(),
                        ExternalLink.EMAIL.url(),
                        ExternalLink.TELEGRAM.url()
                ),
                linkOpenerRecorder.openedLocations(),
                "сбой opener получил точный URL"
        );
        UiSmokeAssert.assertEquals(
                List.of(ExternalLink.TELEGRAM.url()),
                linkOpenerRecorder.fallbackLocations(),
                "сбой opener передал точный URL в fallback"
        );
        linkOpenerRecorder.setShouldFail(false);

        ScenarioSupport.openAppMenu(controller);
        int exitsBeforeMenuExit = exitRequests.get();
        FxDriver.onFxThread(() -> {
            ScenarioSupport.appMenuButtonInFx(controller, ScenarioSupport.MENU_EXIT_ITEM_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                exitsBeforeMenuExit + 1,
                exitRequests.get(),
                "пункт Выход меню вызывает действие завершения"
        );
        FxDriver.waitUntil(
                "меню закрыто после выхода",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void runSettingsControlsFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            KeyBindingsPreferences isolatedKeyBindingsPreferences
    ) throws Exception {
        KeyBindings defaults = KeyBindings.defaults();
        AtomicInteger keyBindingChanges = new AtomicInteger();
        Consumer<KeyBindings> keyBindingsListener = bindings -> keyBindingChanges.incrementAndGet();
        FxDriver.onFxThread(() -> {
            controller.addKeyBindingsListener(keyBindingsListener);
            return null;
        });
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка клавиш по умолчанию в изолированном хранилище"
        );
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.CONTROLS);
            settingsWindow.scene().getRoot().applyCss();
            settingsWindow.scene().getRoot().layout();
            ScenarioSupport.assertKeyBindingsControlsInFx(
                    controller,
                    russian,
                    defaults,
                    "вкладка Управление по умолчанию"
            );
            return null;
        });

        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "окно настроек остаётся открытым при захвате"
            );
            UiSmokeAssert.assertEquals(
                    russian.keyBindingCapturePrompt(),
                    ScenarioSupport.controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "кнопка захватываемого действия показывает подсказку"
            );
            Label captureStatus = ScenarioSupport.labelInFx(controller, SettingsWindow.CONTROLS_CAPTURE_STATUS_ID);
            UiSmokeAssert.assertEquals(true, captureStatus.isVisible(), "статус захвата видим");
            UiSmokeAssert.assertEquals(russian.keyBindingCapturePrompt(), captureStatus.getText(), "статус захвата");
            UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "захват ещё не изменил раскладку");
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.SHIFT);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.UNDEFINED);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    russian.keyBindingCapturePrompt(),
                    ScenarioSupport.controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "модификатор и UNDEFINED игнорируются при захвате"
            );
            UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "игнорируемые клавиши не меняют раскладку");
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "ESC отменяет захват, не закрывая окно"
            );
            ScenarioSupport.assertKeyBindingsControlsInFx(controller, russian, defaults, "отмена захвата по ESC");
            UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "отмена захвата сохранила раскладку");
            return null;
        });
        UiSmokeAssert.assertEquals(defaults, isolatedKeyBindingsPreferences.load(), "отмена захвата ничего не записала");
        UiSmokeAssert.assertEquals(0, keyBindingChanges.get(), "отмена захвата не уведомляет слушателей раскладки");

        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.Q);
        KeyBindings slotOneRebound = defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        UiSmokeAssert.assertEquals(slotOneRebound, isolatedKeyBindingsPreferences.load(), "свободная клавиша сохранена");
        UiSmokeAssert.assertEquals(1, keyBindingChanges.get(), "назначение клавиши уведомило слушателя");
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertKeyBindingsControlsInFx(
                    controller,
                    russian,
                    slotOneRebound,
                    "назначение свободной клавиши"
            );
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "свободная клавиша применена сразу");
            return null;
        });

        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.TAB);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.TAB,
                    KeyBindingAction.FOCUS_TRAVERSAL,
                    "конфликт с переходом фокуса"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "окно настроек открыто при конфликте"
            );
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "конфликт не изменил раскладку");
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "ESC отменяет конфликт, не закрывая окно"
            );
            ScenarioSupport.assertKeyBindingsControlsInFx(controller, russian, slotOneRebound, "ESC отменил конфликт");
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "отмена конфликта сохранила раскладку");
            return null;
        });

        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.TAB);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.TAB,
                    KeyBindingAction.FOCUS_TRAVERSAL,
                    "конфликт перед отменой кнопкой"
            );
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_CANCEL_ID).fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertKeyBindingsControlsInFx(
                    controller,
                    russian,
                    slotOneRebound,
                    "кнопка Отмена сохранила раскладку"
            );
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "Отмена не изменила раскладку");
            return null;
        });
        UiSmokeAssert.assertEquals(1, keyBindingChanges.get(), "отмена конфликта не уведомляет слушателей раскладки");

        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.TAB);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.TAB,
                    KeyBindingAction.FOCUS_TRAVERSAL,
                    "конфликт перед заменой"
            );
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID).fire();
            return null;
        });
        KeyBindings replaced = slotOneRebound.withReplacedKey(KeyBindingAction.MAGIC_SLOT_2, KeyCode.TAB);
        UiSmokeAssert.assertEquals(replaced, isolatedKeyBindingsPreferences.load(), "замена конфликта сохранена");
        UiSmokeAssert.assertEquals(2, keyBindingChanges.get(), "замена конфликта уведомила слушателя");
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertKeyBindingsControlsInFx(controller, russian, replaced, "замена конфликта");
            UiSmokeAssert.assertEquals(replaced, controller.keyBindings(), "замена конфликта применена сразу");
            UiSmokeAssert.assertEquals(
                    russian.keyBindingUnassigned(),
                    ScenarioSupport.controlsKeyButtonInFx(controller, KeyBindingAction.FOCUS_TRAVERSAL).getText(),
                    "конфликтующее действие осталось без клавиши"
            );
            return null;
        });

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            ScenarioSupport.assertKeyBindingsControlsInFx(
                    controller,
                    english,
                    replaced,
                    "английская вкладка Управление"
            );
            UiSmokeAssert.assertEquals(
                    english.keyBindingUnassigned(),
                    ScenarioSupport.controlsKeyButtonInFx(controller, KeyBindingAction.FOCUS_TRAVERSAL).getText(),
                    "английская подпись Не назначено"
            );
            return null;
        });
        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    english.keyBindingCapturePrompt(),
                    ScenarioSupport.controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "английская подсказка захвата"
            );
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(true, controller.settingsWindow().isShowing(), "ESC отменяет английский захват");
            ScenarioSupport.assertKeyBindingsControlsInFx(controller, english, replaced, "английская отмена захвата");
            return null;
        });

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            ScenarioSupport.assertKeyBindingsControlsInFx(
                    controller,
                    russian,
                    replaced,
                    "русская вкладка Управление после смены языка"
            );
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "сброс раскладки по умолчанию сохранён"
        );
        UiSmokeAssert.assertEquals(3, keyBindingChanges.get(), "сброс раскладки уведомил слушателя");
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "окно настроек открыто после сброса"
            );
            ScenarioSupport.assertKeyBindingsControlsInFx(
                    controller,
                    russian,
                    defaults,
                    "сброс к раскладке по умолчанию"
            );
            UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "сброс применён сразу");
            controller.removeKeyBindingsListener(keyBindingsListener);
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто обычным ESC после сброса раскладки",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "сценарий управления вернул русский язык"
        );
    }

    private static void assertSettingsWindowShellInFx(TarotController controller, Messages messages) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        FxDriver.forceSettingsLayoutInFx(settingsWindow);
        Stage settingsStage = settingsWindow.stage();
        UiSmokeAssert.assertEquals(Modality.WINDOW_MODAL, settingsStage.getModality(), "модальность окна настроек");
        UiSmokeAssert.assertEquals(
                StageStyle.TRANSPARENT,
                settingsStage.getStyle(),
                "окно настроек без системной обёртки Windows"
        );
        UiSmokeAssert.assertEquals(
                controller.settingsMenu.getScene().getWindow(),
                settingsStage.getOwner(),
                "владелец окна настроек — главное окно"
        );
        UiSmokeAssert.assertEquals(messages.settingsWindowTitle(), settingsStage.getTitle(), "заголовок окна настроек");
        if (settingsStage.getWidth() < 680.0 - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                || settingsStage.getHeight() < 680.0 - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Окно настроек меньше ожидаемого размера 680x680: " + settingsStage.getWidth() + "x" + settingsStage.getHeight()
            );
        }
        UiSmokeAssert.assertEquals(
                messages.settingsWindowTitle(),
                ScenarioSupport.labelInFx(controller, ScenarioSupport.SETTINGS_WINDOW_TITLE_ID).getText(),
                "заголовок внутри окна настроек"
        );
        Button closeButton = ScenarioSupport.settingsButtonInFx(controller, ScenarioSupport.SETTINGS_CLOSE_BUTTON_ID);
        UiSmokeAssert.assertEquals(
                "",
                closeButton.getText(),
                "кнопка закрытия окна настроек использует векторную иконку"
        );
        Node closeIcon = closeButton.getGraphic();
        if (!(closeIcon instanceof SVGPath)) {
            throw new IllegalStateException("Кнопка закрытия должна иметь SVG-иконку крестика");
        }
        Bounds closeButtonBounds = ScenarioSupport.boundsInScene(closeButton);
        Bounds closeIconBounds = ScenarioSupport.boundsInScene(closeIcon);
        double closeButtonCenterX = closeButtonBounds.getMinX() + closeButtonBounds.getWidth() * 0.5;
        double closeButtonCenterY = closeButtonBounds.getMinY() + closeButtonBounds.getHeight() * 0.5;
        double closeIconCenterX = closeIconBounds.getMinX() + closeIconBounds.getWidth() * 0.5;
        double closeIconCenterY = closeIconBounds.getMinY() + closeIconBounds.getHeight() * 0.5;
        if (Math.abs(closeButtonCenterX - closeIconCenterX) > 0.5
                || Math.abs(closeButtonCenterY - closeIconCenterY) > 0.5) {
            throw new IllegalStateException(
                    "Крестик закрытия не отцентрирован относительно круглой кнопки: button="
                    + closeButtonBounds
                    + ", icon="
                    + closeIconBounds
            );
        }
        UiSmokeAssert.assertEquals(
                messages.settingsCloseLabel(),
                closeButton.getAccessibleText(),
                "доступная подпись кнопки закрытия окна настроек"
        );
        Button exitButton = ScenarioSupport.settingsButtonInFx(controller, ScenarioSupport.SETTINGS_EXIT_BUTTON_ID);
        UiSmokeAssert.assertEquals(
                Double.MAX_VALUE,
                exitButton.getMaxWidth(),
                "кнопка Выход растянута на всю ширину окна"
        );
        if (exitButton.getWidth() <= 0.0) {
            throw new IllegalStateException("Кнопка Выход ещё не разложена для проверки ширины");
        }
        Node footer = exitButton.getParent();
        if (footer == null
                || exitButton.getWidth() < footer.getLayoutBounds().getWidth() - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException("Кнопка Выход не занимает всю ширину футера окна настроек");
        }
        Node controlButtonsTab = settingsWindow.scene().getRoot().lookup(".control-buttons-tab");
        if (controlButtonsTab != null && controlButtonsTab.getOpacity() > 0.0) {
            throw new IllegalStateException("Стрелка overflow-меню вкладок должна быть скрыта");
        }
        for (SettingsTab tab : SettingsTab.values()) {
            Node tabHeader = settingsWindow.tabHeader(tab);
            if (tabHeader == null || !tabHeader.isVisible()) {
                throw new IllegalStateException("Заголовок вкладки настроек не виден: " + tab);
            }
            Bounds tabHeaderBounds = ScenarioSupport.boundsInScene(tabHeader);
            Bounds tabPaneBounds = ScenarioSupport.boundsInScene(settingsWindow.tabPane());
            if (tabHeaderBounds.getMinX() < tabPaneBounds.getMinX() - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                    || tabHeaderBounds.getMaxX() > tabPaneBounds.getMaxX() + ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException("Заголовок вкладки настроек обрезан: " + tab);
            }
        }
        Node tabHeaderArea = settingsWindow.scene().getRoot().lookup(".tab-header-area");
        Node tabContentArea = settingsWindow.scene().getRoot().lookup(".tab-content-area");
        if (tabHeaderArea != null && tabContentArea != null) {
            double gap = ScenarioSupport.boundsInScene(tabContentArea).getMinY() - ScenarioSupport
                .boundsInScene(tabHeaderArea)
                .getMaxY();
            if (gap > 1.5) {
                throw new IllegalStateException("Между вкладками и панелью контента остался зазор: " + gap + "px");
            }
        }
        TabPane tabPane = settingsWindow.tabPane();
        UiSmokeAssert.assertEquals(ScenarioSupport.SETTINGS_TABS_ID, tabPane.getId(), "идентификатор вкладок настроек");
        List<String> tabTexts = new ArrayList<>();
        for (Tab tab : tabPane.getTabs()) {
            tabTexts.add(tab.getText());
        }
        UiSmokeAssert.assertEquals(
                List.of(
                        messages.settingsSoundTabLabel(),
                        messages.settingsGraphicsTabLabel(),
                        messages.settingsControlsTabLabel(),
                        messages.settingsApplicationTabLabel()
                ),
                tabTexts,
                "вкладки окна настроек слева направо"
        );
        UiSmokeAssert.assertEquals(
                0,
                tabPane.getSelectionModel().getSelectedIndex(),
                "вкладка Звук открыта по умолчанию"
        );
        if (settingsWindow.soundTabContent().lookup("#" + ScenarioSupport.MUSIC_VOLUME_SLIDER_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + ScenarioSupport.SFX_VOLUME_SLIDER_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + ScenarioSupport.MUTE_ITEM_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + ScenarioSupport.ORACLE_SPEECH_ITEM_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + ScenarioSupport.MUSIC_THEME_CAPTION_ID) == null) {
            throw new IllegalStateException("Во вкладке Звук отсутствуют обязательные элементы звука");
        }
        if (settingsWindow.graphicsTabContent().lookup("#" + ScenarioSupport.PARTICLES_TOGGLE_ID) == null
                || settingsWindow.graphicsTabContent().lookup("#" + SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID) == null
                || settingsWindow.graphicsTabContent().lookup("#" + SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID) == null
                || settingsWindow.graphicsTabContent().lookup("#" + SettingsWindow.MAGIC_BUTTONS_SIZE_CAPTION_ID) == null
                || settingsWindow.graphicsTabContent().lookup("#" + SettingsWindow.MAGIC_BUTTONS_SIZE_VALUE_ID) == null) {
            throw new IllegalStateException("Во вкладке Графика отсутствуют элементы частиц или магических кнопок");
        }
        List<String> graphicsElementIds = List.of(
                SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID,
                SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID,
                SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID,
                SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID,
                SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID,
                SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID,
                SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID,
                SettingsWindow.ANIMATIONS_TOGGLE_GRID_ID,
                SettingsWindow.ORACLE_SECTION_CAPTION_ID,
                SettingsWindow.ORACLE_VARIANT_FAST_ID,
                SettingsWindow.ORACLE_VARIANT_DETAILED_ID,
                SettingsWindow.MAGIC_BUTTONS_SECTION_CAPTION_ID,
                SettingsWindow.WINDOW_SECTION_CAPTION_ID,
                SettingsWindow.WINDOW_MODE_MAXIMIZED_ID,
                SettingsWindow.WINDOW_MODE_1280X720_ID,
                SettingsWindow.WINDOW_MODE_1600X900_ID,
                SettingsWindow.WINDOW_MODE_1920X1080_ID,
                SettingsWindow.WINDOW_MODE_FULLSCREEN_ID
        );
        for (String elementId : graphicsElementIds) {
            ScenarioSupport.settingsNodeInFx(controller, elementId);
        }
        ScenarioSupport.assertGraphicsSectionOrderInFx(controller);
        assertSettingsTabScrollPaneInFx(
                settingsWindow.tabScrollPane(SettingsTab.SOUND),
                settingsWindow.soundTabContent(),
                "Звук"
        );
        assertSettingsTabScrollPaneInFx(
                settingsWindow.tabScrollPane(SettingsTab.GRAPHICS),
                settingsWindow.graphicsTabContent(),
                "Графика"
        );
        assertSettingsTabScrollPaneInFx(
                settingsWindow.tabScrollPane(SettingsTab.APPLICATION),
                settingsWindow.applicationTabContent(),
                "Приложение"
        );
        UiSmokeAssert.assertEquals(
                null,
                settingsWindow.tabScrollPane(SettingsTab.CONTROLS),
                "вкладка Управление сохраняет собственный список прокрутки"
        );
        if (settingsWindow.controlsTabContent().lookup("#" + SettingsWindow.CONTROLS_PANEL_ID) == null
                || settingsWindow.controlsTabContent().lookup("#" + SettingsWindow.CONTROLS_ACTION_LIST_ID) == null
                || settingsWindow.controlsTabContent().lookup("#" + SettingsWindow.CONTROLS_RESET_BUTTON_ID) == null) {
            throw new IllegalStateException("Во вкладке Управление отсутствуют элементы раскладки клавиш");
        }
        for (KeyBindingAction action : KeyBindingAction.values()) {
            if (settingsWindow
                .controlsTabContent()
                .lookup("#" + SettingsWindow.CONTROLS_ACTION_LABEL_ID_PREFIX + action.code()) == null
                    || settingsWindow
                .controlsTabContent()
                .lookup("#" + SettingsWindow.CONTROLS_KEY_BUTTON_ID_PREFIX + action.code()) == null) {
                throw new IllegalStateException("Во вкладке Управление отсутствует действие " + action);
            }
        }
        if (settingsWindow.applicationTabContent().lookup("#" + ScenarioSupport.LANGUAGE_CAPTION_ID) == null
                || settingsWindow.applicationTabContent().lookup("#" + ScenarioSupport.LANGUAGE_ITEM_ID_PREFIX + "ru") == null
                || settingsWindow.applicationTabContent().lookup("#" + ScenarioSupport.LANGUAGE_ITEM_ID_PREFIX + "en") == null) {
            throw new IllegalStateException("Во вкладке Приложение отсутствует выбор языка");
        }
        for (String elementId :
                List.of(
                        SettingsWindow.TYPING_SPEED_CAPTION_ID,
                        SettingsWindow.TYPING_SPEED_SLIDER_ID,
                        SettingsWindow.TYPING_SPEED_VALUE_ID,
                        SettingsWindow.USER_NAME_CAPTION_ID,
                        SettingsWindow.USER_NAME_FIELD_ID,
                        SettingsWindow.USER_NAME_ERROR_ID,
                        SettingsWindow.CLEAR_HISTORY_BUTTON_ID,
                        SettingsWindow.CLEAR_HISTORY_CONFIRM_OVERLAY_ID,
                        SettingsWindow.CLEAR_HISTORY_CONFIRM_TITLE_ID,
                        SettingsWindow.CLEAR_HISTORY_CONFIRM_MESSAGE_ID,
                        SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID,
                        SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID
        )) {
            ScenarioSupport.settingsNodeInFx(controller, elementId);
        }
        UiSmokeAssert.assertEquals(
                controller.settingsMenu.getScene().getStylesheets(),
                settingsWindow.scene().getStylesheets(),
                "окно настроек использует стили главного окна"
        );
        ScenarioSupport.assertSettingsWindowLabelsInFx(controller, messages, "оболочка окна настроек");
    }

    private static void assertSettingsTabScrollPaneInFx(ScrollPane scrollPane, VBox expectedContent, String description) {
        if (scrollPane == null) {
            throw new IllegalStateException(description + ": отсутствует ScrollPane вкладки");
        }
        UiSmokeAssert.assertEquals(
                expectedContent,
                scrollPane.getContent(),
                description + ": содержимое ScrollPane вкладки"
        );
        UiSmokeAssert.assertEquals(
                true,
                scrollPane.isFitToWidth(),
                description + ": ScrollPane вкладки растянут по ширине"
        );
        UiSmokeAssert.assertEquals(
                ScrollBarPolicy.NEVER,
                scrollPane.getHbarPolicy(),
                description + ": горизонтальная прокрутка скрыта"
        );
        UiSmokeAssert.assertEquals(
                ScrollBarPolicy.AS_NEEDED,
                scrollPane.getVbarPolicy(),
                description + ": вертикальная прокрутка по необходимости"
        );
        if (!scrollPane.getStyleClass().contains("settings-tab-scroll")) {
            throw new IllegalStateException(
                    description + ": у ScrollPane вкладки нет стилевого класса settings-tab-scroll"
            );
        }
    }

    private static void selectMusicTheme(TarotController controller, MusicTheme musicTheme) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            ScenarioSupport.settingsRadioButtonInFx(
                    controller,
                    ScenarioSupport.THEME_ITEM_ID_PREFIX + musicTheme.code()
            ).fire();
            return null;
        });
    }

    private static void openLink(TarotController controller, ExternalLink link) throws Exception {
        FxDriver.onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                ScenarioSupport.clickMenuTriggerInFx(controller);
            }
            ScenarioSupport.appMenuButtonInFx(controller, ScenarioSupport.LINK_ITEM_ID_PREFIX + link.code()).fire();
            return null;
        });
        FxDriver.waitUntil(
                "меню закрыто после перехода по ссылке",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static void runSettingsMenu(ScenarioFixture fixture, String realLanguagePreferenceBefore) throws Exception {
        runSettingsMenuFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.english(),
                fixture.languagePreferences(),
                fixture.soundPreferences(),
                fixture.linkOpenerRecorder(),
                realLanguagePreferenceBefore,
                fixture.exitRequests(),
                fixture.outputDirectory()
        );
    }

    public static void runSettingsControls(ScenarioFixture fixture) throws Exception {
        runSettingsControlsFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.english(),
                fixture.languagePreferences(),
                fixture.keyBindingsPreferences()
        );
    }

    public static void runReadingButtons(ScenarioFixture fixture) throws Exception {
        Scene scene = fixture.scene();
        TarotController controller = fixture.controller();
        Messages russian = fixture.russian();
        Messages english = fixture.english();
        ApplicationSettingsPreferences applicationPreferences = fixture.applicationPreferences();
        ReadingButtonBindings defaultBindings = ReadingButtonBindings.defaults();
        UiSmokeAssert.assertEquals(
                defaultBindings,
                applicationPreferences.load().buttonBindings(),
                "привязки кнопок гаданий по умолчанию"
        );
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.APPLICATION);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            UiSmokeAssert.assertEquals(
                    russian.readingButtonsLabel(),
                    ScenarioSupport.labelInFx(controller, SettingsWindow.READING_BUTTONS_CAPTION_ID).getText(),
                    "заголовок кнопок гаданий в настройках"
            );
            List<ReadingId> expectedReadings =
                    ReadingRegistry.standard().definitions().stream().map(ReadingDefinition::readingId).toList();
            for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
                ReadingButtonBinding expectedBinding = defaultBindings.binding(slotIndex);
                UiSmokeAssert.assertEquals(
                        russian.readingSlotLabel(slotIndex),
                        ScenarioSupport.labelInFx(controller, SettingsWindow.READING_SLOT_LABEL_ID_PREFIX + slotIndex).getText(),
                        "подпись слота кнопки " + slotIndex
                );
                ComboBox<ReadingId> readingCombo =
                        ScenarioSupport.comboBoxInFx(
                                controller,
                                SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX + slotIndex
                );
                ComboBox<DeckKind> deckCombo =
                        ScenarioSupport.comboBoxInFx(
                                controller,
                                SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + slotIndex
                );
                UiSmokeAssert.assertEquals(
                        expectedBinding.readingId(),
                        readingCombo.getValue(),
                        "гадание слота " + slotIndex + " по умолчанию"
                );
                UiSmokeAssert.assertEquals(
                        expectedBinding.deckKind(),
                        deckCombo.getValue(),
                        "колода слота " + slotIndex + " по умолчанию"
                );
                UiSmokeAssert.assertEquals(expectedReadings, readingCombo.getItems(), "список гаданий слота");
                UiSmokeAssert.assertEquals(
                        ReadingRegistry.standard().supportedDecks(expectedBinding.readingId()),
                        deckCombo.getItems(),
                        "совместимые колоды слота " + slotIndex
                );
                UiSmokeAssert.assertEquals(true, readingCombo.isFocusTraversable(), "фокус списка гаданий");
                UiSmokeAssert.assertEquals(true, deckCombo.isFocusTraversable(), "фокус списка колод");
                ScenarioSupport.assertInteractiveCursorValueInFx(
                        readingCombo.getCursor(),
                        "курсор списка гаданий слота " + slotIndex
                );
                ScenarioSupport.assertInteractiveCursorValueInFx(
                        deckCombo.getCursor(),
                        "курсор списка колод слота " + slotIndex
                );
            }
            ComboBox<ReadingId> slotZeroReading =
                    ScenarioSupport.comboBoxInFx(controller, SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX
                    + "0");
            ListCell<ReadingId> occupiedReadingOption = findOptionCellInFx(slotZeroReading, ReadingId.THREE_CARD);
            UiSmokeAssert.assertEquals(
                    true,
                    occupiedReadingOption.isDisabled(),
                    "гадание без свободной колоды помечено недоступным"
            );
            UiSmokeAssert.assertEquals(
                    russian.readingSlotNoFreeDeckOption(russian.readingName(ReadingId.THREE_CARD)),
                    occupiedReadingOption.getText(),
                    "локализованная пометка гадания без свободной колоды"
            );
            ComboBox<DeckKind> slotZeroDeck =
                    ScenarioSupport.comboBoxInFx(controller, SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + "0");
            ListCell<DeckKind> occupiedDeckOption = findOptionCellInFx(slotZeroDeck, DeckKind.MAJOR_ARCANA);
            UiSmokeAssert.assertEquals(
                    true,
                    occupiedDeckOption.isDisabled(),
                    "занятая пара колоды помечена недоступной"
            );
            UiSmokeAssert.assertEquals(
                    russian.readingSlotOccupiedOption(russian.deckName(DeckKind.MAJOR_ARCANA)),
                    occupiedDeckOption.getText(),
                    "локализованная пометка занятой пары"
            );
            List<Node> visitedFocusOwners = new ArrayList<>();
            settingsWindow.tabPane().requestFocus();
            for (int step = 0; step < 40; step++) {
                Event.fireEvent(
                        settingsWindow.scene().getRoot(),
                        new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, false, false, false, false)
                );
                Node focusOwner = settingsWindow.scene().getFocusOwner();
                if (focusOwner != null) {
                    visitedFocusOwners.add(focusOwner);
                }
            }
            for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
                Node readingCombo =
                        ScenarioSupport.comboBoxInFx(
                                controller,
                                SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX + slotIndex
                );
                Node deckCombo =
                        ScenarioSupport.comboBoxInFx(
                                controller,
                                SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + slotIndex
                );
                if (!visitedFocusOwners.contains(readingCombo) || !visitedFocusOwners.contains(deckCombo)) {
                    throw new IllegalStateException(
                            "Выпадающие списки слота " + slotIndex + " недоступны классическим TAB"
                    );
                }
            }
            return null;
        });

        selectReadingSlotValue(controller, 0, ReadingId.THREE_CARD);
        FxDriver.onFxThread(() -> {
            assertSlotValue(controller, 0, ReadingId.DAILY, DeckKind.FULL, "гадание без свободной колоды откатилось");
            assertReadingSlotMessageVisibleInFx(
                    controller,
                    russian.readingSlotNoFreeDeckHint(),
                    "сообщение при отсутствии свободной колоды"
            );
            return null;
        });
        UiSmokeAssert.assertEquals(
                defaultBindings,
                applicationPreferences.load().buttonBindings(),
                "запрещённый выбор гадания не изменил привязки"
        );

        selectDeckSlotValue(controller, 0, DeckKind.MAJOR_ARCANA);
        FxDriver.onFxThread(() -> {
            assertSlotValue(controller, 0, ReadingId.DAILY, DeckKind.FULL, "занятая колода откатилась");
            assertReadingSlotMessageVisibleInFx(
                    controller,
                    russian.readingSlotOccupiedHint(),
                    "сообщение при выборе занятой пары"
            );
            return null;
        });
        UiSmokeAssert.assertEquals(
                defaultBindings,
                applicationPreferences.load().buttonBindings(),
                "запрещённый выбор колоды не изменил привязки"
        );

        selectReadingSlotValue(controller, 3, ReadingId.YES_NO);
        FxDriver.onFxThread(() -> {
            assertSlotValue(
                    controller,
                    3,
                    ReadingId.YES_NO,
                    DeckKind.MAJOR_ARCANA,
                    "автоподбор сохранил свободную совместимую колоду"
            );
            assertReadingSlotMessageHiddenInFx(controller, "сообщение скрыто после корректного выбора");
            return null;
        });
        ReadingButtonBindings afterFirstAutoPick =
                defaultBindings.withBinding(3, new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA));
        UiSmokeAssert.assertEquals(
                afterFirstAutoPick,
                applicationPreferences.load().buttonBindings(),
                "автоподбор свободной колоды сохранён"
        );

        selectReadingSlotValue(controller, 1, ReadingId.YES_NO);
        FxDriver.onFxThread(() -> {
            assertSlotValue(
                    controller,
                    1,
                    ReadingId.YES_NO,
                    DeckKind.FULL,
                    "при занятой текущей колоде выбран первый свободный совместимый вариант"
            );
            return null;
        });
        selectReadingSlotValue(controller, 0, ReadingId.THREE_CARD);
        FxDriver.onFxThread(() -> {
            assertSlotValue(
                    controller,
                    0,
                    ReadingId.THREE_CARD,
                    DeckKind.MAJOR_ARCANA,
                    "автоподбор выбрал свободную колоду вместо занятой"
            );
            return null;
        });
        ReadingButtonBindings customBindings = new ReadingButtonBindings(List.of(
                new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA),
                new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL),
                new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.FULL),
                new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA)
        ));
        UiSmokeAssert.assertEquals(
                customBindings,
                applicationPreferences.load().buttonBindings(),
                "уникальные привязки четырёх слотов сохранены"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA)),
                    controller.fullDeckOneButton.getText(),
                    "короткая подпись кнопки слота 0 обновилась сразу"
            );
            UiSmokeAssert.assertEquals(
                    russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL)),
                    controller.majorArcanaOneButton.getText(),
                    "короткая подпись кнопки слота 1 обновилась сразу"
            );
            UiSmokeAssert.assertEquals(
                    russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.FULL)),
                    controller.fullDeckThreeButton.getText(),
                    "короткая подпись кнопки слота 2 обновилась сразу"
            );
            UiSmokeAssert.assertEquals(
                    russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA)),
                    controller.majorArcanaThreeButton.getText(),
                    "короткая подпись кнопки слота 3 обновилась сразу"
            );
            return null;
        });

        selectDeckSlotValue(controller, 2, DeckKind.MAJOR_ARCANA);
        FxDriver.onFxThread(() -> {
            assertSlotValue(controller, 2, ReadingId.THREE_CARD, DeckKind.FULL, "занятая колода слота 2 откатилась");
            assertReadingSlotMessageVisibleInFx(
                    controller,
                    russian.readingSlotOccupiedHint(),
                    "русское сообщение о занятой паре"
            );
            return null;
        });
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            assertEnglishReadingSettingsInFx(controller, english);
            assertReadingSlotMessageVisibleInFx(
                    controller,
                    english.readingSlotOccupiedHint(),
                    "английское сообщение о занятой паре обновилось на лету"
            );
            ComboBox<ReadingId> slotOneReading =
                    ScenarioSupport.comboBoxInFx(controller, SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX
                    + "1");
            ListCell<ReadingId> unavailableReading = findOptionCellInFx(slotOneReading, ReadingId.THREE_CARD);
            UiSmokeAssert.assertEquals(true, unavailableReading.isDisabled(), "английская недоступная опция гадания");
            UiSmokeAssert.assertEquals(
                    english.readingSlotNoFreeDeckOption(english.readingName(ReadingId.THREE_CARD)),
                    unavailableReading.getText(),
                    "английская пометка гадания без свободной колоды"
            );
            ComboBox<DeckKind> slotTwoDeck =
                    ScenarioSupport.comboBoxInFx(controller, SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + "2");
            ListCell<DeckKind> occupiedDeck = findOptionCellInFx(slotTwoDeck, DeckKind.MAJOR_ARCANA);
            UiSmokeAssert.assertEquals(true, occupiedDeck.isDisabled(), "английская занятая опция колоды");
            UiSmokeAssert.assertEquals(
                    english.readingSlotOccupiedOption(english.deckName(DeckKind.MAJOR_ARCANA)),
                    occupiedDeck.getText(),
                    "английская пометка занятой пары"
            );
            return null;
        });
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            assertReadingSlotMessageVisibleInFx(
                    controller,
                    russian.readingSlotOccupiedHint(),
                    "русское сообщение о занятой паре после возврата языка"
            );
            UiSmokeAssert.assertEquals(
                    russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA)),
                    controller.fullDeckOneButton.getText(),
                    "русская подпись кнопки слота 0 после возврата языка"
            );
            UiSmokeAssert.assertEquals(
                    russian.readingButtonsLabel(),
                    ScenarioSupport.labelInFx(controller, SettingsWindow.READING_BUTTONS_CAPTION_ID).getText(),
                    "русский заголовок кнопок гаданий после возврата языка"
            );
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после настройки кнопок гаданий",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "магический слот 0 маршрутизирует в три карты на старших арканах"
        );
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена гадания слота 0 после проверки маршрутизации",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        FxDriver.onFxThread(() -> {
            controller.majorArcanaThreeButton.fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "кнопка слота 3 маршрутизирует в «Да или Нет» на старших арканах"
        );
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена гадания слота 3 после проверки маршрутизации",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        selectReadingSlotValue(controller, 0, ReadingId.DAILY);
        selectDeckSlotValue(controller, 0, DeckKind.FULL);
        selectReadingSlotValue(controller, 1, ReadingId.DAILY);
        selectReadingSlotValue(controller, 3, ReadingId.THREE_CARD);
        UiSmokeAssert.assertEquals(
                defaultBindings,
                applicationPreferences.load().buttonBindings(),
                "привязки кнопок восстановлены к значениям по умолчанию"
        );
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после восстановления привязок",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            controller.fullDeckOneButton.fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "восстановленная кнопка слота 0 маршрутизирует в дневное гадание на полной колоде"
        );
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена проверки восстановленной кнопки слота 0",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            controller.resetDeckButton.fire();
            return null;
        });
        FxDriver.waitUntil(
                "колоды сброшены после сценария кнопок гаданий",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.EMPTY
                && !controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "интерфейс после восстановления кнопок гаданий"
        );
    }

    private static void assertSlotValue(
            TarotController controller,
            int slotIndex,
            ReadingId expectedReading,
            DeckKind expectedDeck,
            String description
    ) {
        ComboBox<ReadingId> readingCombo =
                ScenarioSupport.comboBoxInFx(
                        controller,
                        SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX + slotIndex
        );
        ComboBox<DeckKind> deckCombo =
                ScenarioSupport.comboBoxInFx(controller, SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + slotIndex);
        UiSmokeAssert.assertEquals(expectedReading, readingCombo.getValue(), description + ": гадание слота");
        UiSmokeAssert.assertEquals(expectedDeck, deckCombo.getValue(), description + ": колода слота");
    }

    private static void assertReadingSlotMessageVisibleInFx(
            TarotController controller,
            String expectedText,
            String description
    ) {
        Label message = ScenarioSupport.labelInFx(controller, SettingsWindow.READING_SLOT_MESSAGE_ID);
        UiSmokeAssert.assertEquals(true, message.isVisible(), description + ": видимость сообщения");
        UiSmokeAssert.assertEquals(true, message.isManaged(), description + ": сообщение участвует в раскладке");
        UiSmokeAssert.assertEquals(expectedText, message.getText(), description + ": текст сообщения");
    }

    private static void assertReadingSlotMessageHiddenInFx(TarotController controller, String description) {
        Label message = ScenarioSupport.labelInFx(controller, SettingsWindow.READING_SLOT_MESSAGE_ID);
        UiSmokeAssert.assertEquals(false, message.isVisible(), description + ": видимость сообщения");
        UiSmokeAssert.assertEquals(false, message.isManaged(), description + ": сообщение скрыто из раскладки");
    }

    private static <T> ListCell<T> findOptionCellInFx(ComboBox<T> combo, T expectedItem) {
        ListView<T> listView = new ListView<>(FXCollections.observableArrayList(combo.getItems()));
        listView.setCellFactory(combo.getCellFactory());
        listView.setPrefSize(240.0, 240.0);
        Scene listScene = new Scene(listView, 240.0, 240.0);
        listScene.getRoot().applyCss();
        listScene.getRoot().layout();
        for (Node node : listView.lookupAll(".list-cell")) {
            if (node instanceof ListCell<?> cell && expectedItem.equals(cell.getItem())) {
                @SuppressWarnings("unchecked")
                ListCell<T> typedCell = (ListCell<T>) cell;
                return typedCell;
            }
        }
        throw new IllegalStateException("Не найдена опция выпадающего списка: " + expectedItem);
    }

    private static void selectReadingSlotValue(TarotController controller, int slotIndex, ReadingId readingId)
            throws Exception {
        FxDriver.onFxThread(() -> {
            ComboBox<ReadingId> combo =
                    ScenarioSupport.comboBoxInFx(
                            controller,
                            SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX + slotIndex
            );
            combo.setValue(readingId);
            combo.fireEvent(new ActionEvent());
            return null;
        });
    }

    private static void selectDeckSlotValue(TarotController controller, int slotIndex, DeckKind deckKind)
            throws Exception {
        FxDriver.onFxThread(() -> {
            ComboBox<DeckKind> combo =
                    ScenarioSupport.comboBoxInFx(
                            controller,
                            SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + slotIndex
            );
            combo.setValue(deckKind);
            combo.fireEvent(new ActionEvent());
            return null;
        });
    }

    private static void assertEnglishReadingSettingsInFx(TarotController controller, Messages english) {
        UiSmokeAssert.assertEquals(
                english.readingButtonLabel(new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA)),
                controller.fullDeckOneButton.getText(),
                "английская подпись кнопки слота 0"
        );
        UiSmokeAssert.assertEquals(
                english.readingButtonLabel(new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA)),
                controller.majorArcanaThreeButton.getText(),
                "английская подпись кнопки слота 3"
        );
        UiSmokeAssert.assertEquals(
                english.readingButtonsLabel(),
                ScenarioSupport.labelInFx(controller, SettingsWindow.READING_BUTTONS_CAPTION_ID).getText(),
                "английский заголовок кнопок гаданий"
        );
        UiSmokeAssert.assertEquals(
                english.readingSlotLabel(0),
                ScenarioSupport.labelInFx(controller, SettingsWindow.READING_SLOT_LABEL_ID_PREFIX + "0").getText(),
                "английская подпись слота 0"
        );
        ComboBox<ReadingId> readingCombo =
                ScenarioSupport.comboBoxInFx(controller, SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX + "0");
        ComboBox<DeckKind> deckCombo =
                ScenarioSupport.comboBoxInFx(controller, SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + "0");
        UiSmokeAssert.assertEquals(
                english.readingName(ReadingId.THREE_CARD),
                readingCombo.getButtonCell().getText(),
                "английское название выбранного гадания"
        );
        UiSmokeAssert.assertEquals(
                english.deckName(DeckKind.MAJOR_ARCANA),
                deckCombo.getButtonCell().getText(),
                "английское название выбранной колоды"
        );
        UiSmokeAssert.assertEquals(
                ReadingRegistry
                    .standard()
                    .definitions()
                    .stream()
                    .map(definition -> english.readingName(definition.readingId()))
                    .toList(),
                readingCombo.getItems().stream().map(english::readingName).toList(),
                "английские названия гаданий в списке"
        );
    }

    private StartupMenuSettingsScenario() {
    }
}
