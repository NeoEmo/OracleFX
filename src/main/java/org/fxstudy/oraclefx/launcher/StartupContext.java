package org.fxstudy.oraclefx.launcher;

import java.util.List;
import java.util.Objects;
import javafx.scene.image.Image;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.ui.AppIcon;

/**
 * Результаты подготовки запуска и безопасные значения по умолчанию, которые
 * сохраняются, если соответствующий этап завершился ошибкой.
 */
final class StartupContext {
    private InterfaceLanguage language = InterfaceLanguage.RU;
    private GraphicsSettings graphicsSettings = GraphicsSettings.defaults();
    private Messages messages;
    private YesNoContentRepository yesNoContentRepository;
    private ReadingHistoryService historyService;
    private List<Integer> historyCardIds = List.of();
    private String cardFontFamily;
    private List<Image> icons = List.of();

    InterfaceLanguage language() {
        return language;
    }

    void setLanguage(InterfaceLanguage language) {
        this.language = Objects.requireNonNull(language, "language");
    }

    GraphicsSettings graphicsSettings() {
        return graphicsSettings;
    }

    void setGraphicsSettings(GraphicsSettings graphicsSettings) {
        this.graphicsSettings = Objects.requireNonNull(graphicsSettings, "graphicsSettings");
    }

    Messages messages() {
        return messages;
    }

    void setMessages(Messages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    YesNoContentRepository yesNoContentRepository() {
        return yesNoContentRepository;
    }

    void setYesNoContentRepository(YesNoContentRepository yesNoContentRepository) {
        this.yesNoContentRepository = Objects.requireNonNull(yesNoContentRepository, "yesNoContentRepository");
    }

    ReadingHistoryService historyService() {
        return historyService;
    }

    void setHistoryService(ReadingHistoryService historyService) {
        this.historyService = Objects.requireNonNull(historyService, "historyService");
    }

    List<Integer> historyCardIds() {
        return historyCardIds;
    }

    void setHistoryCardIds(List<Integer> historyCardIds) {
        this.historyCardIds = List.copyOf(Objects.requireNonNull(historyCardIds, "historyCardIds"));
    }

    String cardFontFamily() {
        return cardFontFamily;
    }

    void setCardFontFamily(String cardFontFamily) {
        this.cardFontFamily = Objects.requireNonNull(cardFontFamily, "cardFontFamily");
    }

    List<Image> icons() {
        return icons;
    }

    /**
     * Создаёт набор иконок приложения один раз, если он ещё не готов;
     * вызывается на FX-потоке.
     */
    void ensureIcons() {
        if (icons.isEmpty()) {
            icons = List.copyOf(AppIcon.createIcons());
        }
    }
}
