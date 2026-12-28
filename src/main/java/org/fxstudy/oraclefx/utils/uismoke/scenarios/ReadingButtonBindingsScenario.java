package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.util.Optional;
import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * UI-smoke сценарий отката legacy-дубликатов привязок кнопок гаданий:
 * дублирующиеся пары в изолированном хранилище заменяются дефолтной
 * четвёркой, остальные настройки приложения и подписи кнопок сохраняются.
 */
public final class ReadingButtonBindingsScenario {
    private ReadingButtonBindingsScenario() {
    }

    public static void runLegacyDuplicateFallback() throws Exception {
        Preferences node = Preferences.userRoot().node("oraclefx-ui-smoke-reading-bindings-" + UUID.randomUUID());
        ControllerSession session = null;
        try {
            node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "65");
            node.put(ApplicationSettingsPreferences.USER_NAME_KEY, "Мария");
            node.put(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, "MAJOR_ARCANA");
            putStoredBinding(node, 0, "three_card", "FULL");
            putStoredBinding(node, 1, "daily", "MAJOR_ARCANA");
            putStoredBinding(node, 2, "three_card", "FULL");
            putStoredBinding(node, 3, "yes_no", "MAJOR_ARCANA");
            Messages russian = new Messages(InterfaceLanguage.RU, Optional.of("Мария"));

            session = ScenarioSupport.openIsolatedController(node, "OracleFX UI smoke — привязки кнопок");
            TarotController controller = session.controller();
            ApplicationSettings loaded = controller.applicationSettings();
            UiSmokeAssert.assertEquals(
                    ReadingButtonBindings.defaults(),
                    loaded.buttonBindings(),
                    "legacy-дубликаты привязок откатились к дефолтной четвёрке"
            );
            UiSmokeAssert.assertEquals(65, loaded.typingFrameMillis(), "скорость печати сохранилась");
            UiSmokeAssert.assertEquals(Optional.of("Мария"), loaded.userName(), "имя пользователя сохранилось");
            UiSmokeAssert.assertEquals(DeckKind.MAJOR_ARCANA, loaded.activeDeck(), "активная колода сохранилась");
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        russian.readingButtonLabel(ReadingButtonBindings.defaults().binding(0)),
                        controller.fullDeckOneButton.getText(),
                        "подпись кнопки слота 0 соответствует дефолтной привязке"
                );
                UiSmokeAssert.assertEquals(
                        russian.readingButtonLabel(ReadingButtonBindings.defaults().binding(1)),
                        controller.majorArcanaOneButton.getText(),
                        "подпись кнопки слота 1 соответствует дефолтной привязке"
                );
                UiSmokeAssert.assertEquals(
                        russian.readingButtonLabel(ReadingButtonBindings.defaults().binding(2)),
                        controller.fullDeckThreeButton.getText(),
                        "подпись кнопки слота 2 соответствует дефолтной привязке"
                );
                UiSmokeAssert.assertEquals(
                        russian.readingButtonLabel(ReadingButtonBindings.defaults().binding(3)),
                        controller.majorArcanaThreeButton.getText(),
                        "подпись кнопки слота 3 соответствует дефолтной привязке"
                );
                return null;
            });
        } finally {
            try {
                if (session != null) {
                    ScenarioSupport.closeIsolatedController(session);
                }
            } finally {
                try {
                    node.removeNode();
                } catch (BackingStoreException ignored) {
                    // Изолированный узел настроек мог не успеть создаться.
                }
            }
        }
    }

    private static void putStoredBinding(Preferences node, int slotIndex, String reading, String deck) {
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + slotIndex, reading);
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + slotIndex, deck);
    }
}
