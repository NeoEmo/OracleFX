package org.fxstudy.oraclefx.logic.service.i18n;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.service.content.TarotContentLoader;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MessagesTest {
    private static final String BUNDLE_NAME = ResourcePaths.MESSAGES_BUNDLE;

    @Test
    void formatsQuestionAnswerForRussian() {
        Messages messages = new Messages(InterfaceLanguage.RU);

        Assertions.assertEquals(
                "На вопрос \"Будет ли успех?\" карты отвечают: ответ",
                messages.questionAnswer("Будет ли успех?", "ответ")
        );
    }

    @Test
    void formatsQuestionAnswerForEnglish() {
        Messages messages = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals(
                "For the question \"Will it succeed?\" the cards answer: answer",
                messages.questionAnswer("Will it succeed?", "answer")
        );
    }

    @Test
    void exposesLocalizedDailySectionLabelsAndFormatsFiveSections() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);
        DailyPredictionVariant russianVariant =
                new DailyPredictionVariant("энергия", "внимание", "совет", "возможности", "урок");

        Assertions.assertEquals("Энергия", russian.dailyEnergyLabel());
        Assertions.assertEquals("Внимание", russian.dailyAttentionLabel());
        Assertions.assertEquals("Совет", russian.dailyAdviceLabel());
        Assertions.assertEquals("Возможности", russian.dailyPossibilitiesLabel());
        Assertions.assertEquals("Урок", russian.dailyLessonLabel());
        Assertions.assertEquals(
                "Энергия: энергия\n\n"
                + "Внимание: внимание\n\n"
                + "Совет: совет\n\n"
                + "Возможности: возможности\n\n"
                + "Урок: урок",
                russian.dailyPrediction(russianVariant)
        );

        DailyPredictionVariant englishVariant =
                new DailyPredictionVariant("energy", "attention", "advice", "possibilities", "lesson");
        Assertions.assertEquals("Energy", english.dailyEnergyLabel());
        Assertions.assertEquals("Attention", english.dailyAttentionLabel());
        Assertions.assertEquals("Advice", english.dailyAdviceLabel());
        Assertions.assertEquals("Possibilities", english.dailyPossibilitiesLabel());
        Assertions.assertEquals("Lesson", english.dailyLessonLabel());
        Assertions.assertEquals(
                "Energy: energy\n\n"
                + "Attention: attention\n\n"
                + "Advice: advice\n\n"
                + "Possibilities: possibilities\n\n"
                + "Lesson: lesson",
                english.dailyPrediction(englishVariant)
        );
        Assertions.assertThrows(NullPointerException.class, () -> russian.dailyPrediction(null));
    }

    @Test
    void substitutesUserNameInQuestionAnswerAndTemplates() {
        Messages russian = new Messages(InterfaceLanguage.RU, Optional.of("  Анна  "));
        Messages english = new Messages(InterfaceLanguage.EN).withUserName("Alex");

        Assertions.assertEquals(Optional.of("Анна"), russian.userName());
        Assertions.assertEquals(
                "Анна, на вопрос \"Будет ли успех?\" карты отвечают: ответ",
                russian.questionAnswer("Будет ли успех?", "ответ")
        );
        Assertions.assertEquals(
                "Alex, for the question \"Will it succeed?\" the cards answer: answer",
                english.questionAnswer("Will it succeed?", "answer")
        );
        Assertions.assertEquals("Анна, ты вновь пришёл...", russian.applyUserName("{name}, ты вновь пришёл..."));
        Assertions.assertEquals(
                "Ты вновь пришёл...",
                new Messages(InterfaceLanguage.RU).applyUserName("{name}, ты вновь пришёл...")
        );
        Assertions.assertEquals(
                "You have come to me once again...",
                new Messages(InterfaceLanguage.EN).applyUserName("{name}, you have come to me once again...")
        );
        Assertions.assertEquals("Без плейсхолдера", russian.applyUserName("Без плейсхолдера"));
        Assertions.assertEquals(
                "Я слышу твоё дыхание... Позволь картам заговорить.",
                new Messages(InterfaceLanguage.RU).applyUserName(
                        "Я слышу твоё дыхание, {name}... Позволь картам заговорить."
                )
        );
        Assertions.assertEquals(
                "I can hear your breath... Let the cards speak.",
                new Messages(InterfaceLanguage.EN).applyUserName(
                        "I can hear your breath, {name}... Let the cards speak."
                )
        );
        Assertions.assertThrows(IllegalArgumentException.class, () -> new Messages(
                InterfaceLanguage.RU,
                Optional.of("   ")
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new Messages(InterfaceLanguage.RU, null));
    }

    @Test
    void removesUserNamePlaceholderWithoutDanglingPunctuationInAllOracleVariants() {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            Messages messages = new Messages(language);
            OracleTextVariants variants = TarotContentLoader.loadOracleText(language);
            List<String> templates = new ArrayList<>();
            templates.addAll(variants.welcome());
            templates.addAll(variants.intro());
            templates.addAll(variants.drawPrompt());
            templates.addAll(variants.reshufflePhrase());
            for (SpreadPosition position : SpreadPosition.values()) {
                templates.addAll(variants.promptsForPosition(position));
            }
            for (String template : templates) {
                String applied = messages.applyUserName(template);
                Assertions.assertFalse(applied.contains("{name}"), applied);
                Assertions.assertFalse(applied.matches(".*\\s+[,.;:!?…].*"), applied);
                Assertions.assertFalse(applied.contains(", ..."), applied);
                Assertions.assertFalse(applied.contains(",, "), applied);
                Assertions.assertFalse(applied.contains("  "), applied);
                Assertions.assertEquals(applied.strip(), applied, applied);
                Assertions.assertFalse(applied.isBlank(), template);
            }
            for (String welcome : variants.welcome()) {
                String applied = messages.applyUserName(welcome);
                Assertions.assertFalse(applied.contains("{name}"), applied);
                Assertions.assertFalse(applied.matches(".*[,;:]\\s*\\.{3}.*"), applied);
            }
        }
    }

    @Test
    void exposesLocalizedUserNameStrings() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Имя пользователя", russian.settingsUserNameLabel());
        Assertions.assertEquals("User name", english.settingsUserNameLabel());
        Assertions.assertEquals("Знакомство с Оракулом", russian.userNameWindowTitle());
        Assertions.assertEquals("Meeting the Oracle", english.userNameWindowTitle());
        Assertions.assertEquals("Как к тебе обращаться?", russian.userNameHeading());
        Assertions.assertEquals("What should I call you?", english.userNameHeading());
        Assertions.assertEquals("Введи имя", russian.userNamePlaceholder());
        Assertions.assertEquals("Enter your name", english.userNamePlaceholder());
        Assertions.assertEquals("Продолжить", russian.userNameConfirmLabel());
        Assertions.assertEquals("Continue", english.userNameConfirmLabel());
        Assertions.assertTrue(russian.userNameIntro().contains("1 до 32"));
        Assertions.assertTrue(english.userNameIntro().contains("1 to 32"));
        Assertions.assertTrue(russian.userNameError().contains("32"));
        Assertions.assertTrue(english.userNameError().contains("32"));
    }

    @Test
    void exposesLocalizedDeckNamesAndCounter() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Полная колода", russian.deckName(DeckKind.FULL));
        Assertions.assertEquals("Старшие арканы", russian.deckName(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals("Полная колода: 76 / 78", russian.deckCounter(DeckKind.FULL, 76, 78));
        Assertions.assertEquals("Старшие арканы: 21 / 22", russian.deckCounter(DeckKind.MAJOR_ARCANA, 21, 22));

        Assertions.assertEquals("Full deck", english.deckName(DeckKind.FULL));
        Assertions.assertEquals("Major arcana", english.deckName(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals("Full deck: 76 / 78", english.deckCounter(DeckKind.FULL, 76, 78));
        Assertions.assertEquals("Major arcana: 21 / 22", english.deckCounter(DeckKind.MAJOR_ARCANA, 21, 22));
    }

    @Test
    void exposesLocalizedReadingRegistryAndButtonLabels() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Гадание на день", russian.readingName(ReadingId.DAILY));
        Assertions.assertEquals("Три карты", russian.readingName(ReadingId.THREE_CARD));
        Assertions.assertEquals("Да или Нет", russian.readingName(ReadingId.YES_NO));
        Assertions.assertEquals("Daily Reading", english.readingName(ReadingId.DAILY));
        Assertions.assertEquals("Three Cards", english.readingName(ReadingId.THREE_CARD));
        Assertions.assertEquals("Yes or No", english.readingName(ReadingId.YES_NO));
        Assertions.assertEquals("День", russian.readingShortName(ReadingId.DAILY));
        Assertions.assertEquals("3 карты", russian.readingShortName(ReadingId.THREE_CARD));
        Assertions.assertEquals("Да/Нет", russian.readingShortName(ReadingId.YES_NO));
        Assertions.assertEquals("Day", english.readingShortName(ReadingId.DAILY));
        Assertions.assertEquals("3 cards", english.readingShortName(ReadingId.THREE_CARD));
        Assertions.assertEquals("Yes/No", english.readingShortName(ReadingId.YES_NO));
        Assertions.assertEquals("Полная", russian.deckShortName(DeckKind.FULL));
        Assertions.assertEquals("Старшие", russian.deckShortName(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals("Full", english.deckShortName(DeckKind.FULL));
        Assertions.assertEquals("Major", english.deckShortName(DeckKind.MAJOR_ARCANA));

        Assertions.assertEquals(
                "День · Полная",
                russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL))
        );
        Assertions.assertEquals(
                "День · Старшие",
                russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.MAJOR_ARCANA))
        );
        Assertions.assertEquals(
                "3 карты · Полная",
                russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.FULL))
        );
        Assertions.assertEquals(
                "Day · Full",
                english.readingButtonLabel(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL))
        );
        Assertions.assertEquals(
                "3 cards · Major",
                english.readingButtonLabel(new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA))
        );
        Assertions.assertEquals("Кнопки гаданий", russian.readingButtonsLabel());
        Assertions.assertEquals("Reading buttons", english.readingButtonsLabel());
        Assertions.assertEquals("Кнопка 1", russian.readingSlotLabel(0));
        Assertions.assertEquals("Кнопка 4", russian.readingSlotLabel(3));
        Assertions.assertEquals("Button 1", english.readingSlotLabel(0));
        Assertions.assertEquals("Button 4", english.readingSlotLabel(3));
        Assertions.assertThrows(IllegalArgumentException.class, () -> russian.readingSlotLabel(-1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> russian.readingSlotLabel(4));
    }

    @Test
    void exposesLocalizedReadingSlotConflictMessages() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Полная колода (занято)", russian.readingSlotOccupiedOption("Полная колода"));
        Assertions.assertEquals("Full deck (occupied)", english.readingSlotOccupiedOption("Full deck"));
        Assertions.assertEquals("Три карты (нет свободной колоды)", russian.readingSlotNoFreeDeckOption("Три карты"));
        Assertions.assertEquals("Three Cards (no free deck)", english.readingSlotNoFreeDeckOption("Three Cards"));
        Assertions.assertFalse(russian.readingSlotOccupiedHint().isBlank());
        Assertions.assertFalse(english.readingSlotOccupiedHint().isBlank());
        Assertions.assertNotEquals(russian.readingSlotOccupiedHint(), english.readingSlotOccupiedHint());
        Assertions.assertFalse(russian.readingSlotNoFreeDeckHint().isBlank());
        Assertions.assertFalse(english.readingSlotNoFreeDeckHint().isBlank());
        Assertions.assertNotEquals(russian.readingSlotNoFreeDeckHint(), english.readingSlotNoFreeDeckHint());
        Assertions.assertFalse(russian.readingSlotIncompatiblePairHint().isBlank());
        Assertions.assertFalse(english.readingSlotIncompatiblePairHint().isBlank());
        Assertions.assertNotEquals(russian.readingSlotIncompatiblePairHint(), english.readingSlotIncompatiblePairHint());
    }

    @Test
    void exposesLocalizedMusicThemeNames() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Ночной ритуал", russian.musicThemeName(MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals("Комната гадалки", russian.musicThemeName(MusicTheme.FORTUNE_TELLERS_CHAMBER));
        Assertions.assertEquals("Nocturnal Ritual", english.musicThemeName(MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals("Fortune-Teller's Chamber", english.musicThemeName(MusicTheme.FORTUNE_TELLERS_CHAMBER));
        for (MusicTheme theme : MusicTheme.values()) {
            Assertions.assertFalse(russian.musicThemeName(theme).isBlank(), "musicThemeName RU " + theme);
            Assertions.assertFalse(english.musicThemeName(theme).isBlank(), "musicThemeName EN " + theme);
        }
    }

    @Test
    void exposesLocalizedLinkLabelsForEachExternalLink() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("GitHub проекта", russian.linkLabel(ExternalLink.GITHUB));
        Assertions.assertEquals("Telegram", russian.linkLabel(ExternalLink.TELEGRAM));
        Assertions.assertEquals("Email", russian.linkLabel(ExternalLink.EMAIL));
        Assertions.assertEquals("Project GitHub", english.linkLabel(ExternalLink.GITHUB));
        Assertions.assertEquals("Telegram", english.linkLabel(ExternalLink.TELEGRAM));
        Assertions.assertEquals("Email", english.linkLabel(ExternalLink.EMAIL));
        for (ExternalLink link : ExternalLink.values()) {
            Assertions.assertFalse(russian.linkLabel(link).isBlank(), "linkLabel RU " + link);
            Assertions.assertFalse(english.linkLabel(link).isBlank(), "linkLabel EN " + link);
        }
    }

    @Test
    void exposesLocalizedMenuAndSettingsWindowStrings() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Меню", russian.menuButtonLabel());
        Assertions.assertEquals("Menu", english.menuButtonLabel());
        Assertions.assertEquals("Настройки", russian.menuSettingsLabel());
        Assertions.assertEquals("Settings", english.menuSettingsLabel());
        Assertions.assertEquals("Выход", russian.exitLabel());
        Assertions.assertEquals("Exit", english.exitLabel());
        Assertions.assertEquals("Настройки", russian.settingsWindowTitle());
        Assertions.assertEquals("Settings", english.settingsWindowTitle());
        Assertions.assertEquals("Закрыть", russian.settingsCloseLabel());
        Assertions.assertEquals("Close", english.settingsCloseLabel());
        Assertions.assertEquals("Магические кнопки", russian.magicButtonsLabel());
        Assertions.assertEquals("Magic buttons", english.magicButtonsLabel());
        Assertions.assertEquals("Размер магических кнопок", russian.magicButtonsSizeLabel());
        Assertions.assertEquals("Magic button size", english.magicButtonsSizeLabel());
        Assertions.assertEquals("Звук", russian.settingsSoundTabLabel());
        Assertions.assertEquals("Sound", english.settingsSoundTabLabel());
        Assertions.assertEquals("Графика", russian.settingsGraphicsTabLabel());
        Assertions.assertEquals("Graphics", english.settingsGraphicsTabLabel());
        Assertions.assertEquals("Управление", russian.settingsControlsTabLabel());
        Assertions.assertEquals("Controls", english.settingsControlsTabLabel());
        Assertions.assertEquals("Приложение", russian.settingsApplicationTabLabel());
        Assertions.assertEquals("Application", english.settingsApplicationTabLabel());
        Assertions.assertEquals("Язык интерфейса", russian.languageLabel());
        Assertions.assertEquals("Interface language", english.languageLabel());
        Assertions.assertEquals("Скорость печати", russian.typingSpeedLabel());
        Assertions.assertEquals("Typing speed", english.typingSpeedLabel());
        Assertions.assertEquals("50 мс", russian.typingSpeedValue(50));
        Assertions.assertEquals("10 мс", russian.typingSpeedValue(10));
        Assertions.assertEquals("100 мс", russian.typingSpeedValue(100));
        Assertions.assertEquals("50 ms", english.typingSpeedValue(50));
        Assertions.assertEquals("10 ms", english.typingSpeedValue(10));
        Assertions.assertEquals("100 ms", english.typingSpeedValue(100));
        Assertions.assertEquals("Речь Оракула", russian.oracleSpeechLabel());
        Assertions.assertEquals("Oracle speech", english.oracleSpeechLabel());
    }

    @Test
    void exposesLocalizedGraphicsParticlesStrings() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Частицы", russian.particlesLabel());
        Assertions.assertEquals("Particles", english.particlesLabel());
    }

    @Test
    void exposesLocalizedInteractionToggleLabels() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Интерактивные объекты", russian.interactiveObjectsLabel());
        Assertions.assertEquals("Interactive objects", english.interactiveObjectsLabel());
        Assertions.assertEquals("Фоновые события", russian.backgroundEventsLabel());
        Assertions.assertEquals("Background events", english.backgroundEventsLabel());
    }

    @Test
    void exposesThreeLocalizedInteractionReactionsPerSubject() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        for (OracleInteractionSubject subject : OracleInteractionSubject.values()) {
            Set<String> russianVariants = new HashSet<>();
            Set<String> englishVariants = new HashSet<>();
            for (int variantIndex = 0; variantIndex < OracleInteractionSubject.VARIANT_COUNT; variantIndex++) {
                String russianText = russian.interactionReaction(subject, variantIndex);
                String englishText = english.interactionReaction(subject, variantIndex);
                Assertions.assertFalse(russianText.isBlank(), "RU реакция " + subject + " #" + variantIndex);
                Assertions.assertFalse(englishText.isBlank(), "EN реакция " + subject + " #" + variantIndex);
                Assertions.assertNotEquals(russianText, englishText, "перевод " + subject + " #" + variantIndex);
                russianVariants.add(russianText);
                englishVariants.add(englishText);
            }
            Assertions.assertEquals(
                    OracleInteractionSubject.VARIANT_COUNT,
                    russianVariants.size(),
                    "RU варианты " + subject
            );
            Assertions.assertEquals(
                    OracleInteractionSubject.VARIANT_COUNT,
                    englishVariants.size(),
                    "EN варианты " + subject
            );
            Assertions.assertThrows(IllegalArgumentException.class, () -> russian.interactionReaction(subject, -1));
            Assertions.assertThrows(IllegalArgumentException.class, () -> russian.interactionReaction(
                    subject,
                    OracleInteractionSubject.VARIANT_COUNT
            ));
            Assertions.assertThrows(NullPointerException.class, () -> russian.interactionReaction(null, 0));
        }
    }

    @Test
    void exposesLocalizedWindowModeStrings() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Максимизировано", russian.windowModeLabel(WindowMode.MAXIMIZED));
        Assertions.assertEquals("1280×720", russian.windowModeLabel(WindowMode.WINDOW_1280x720));
        Assertions.assertEquals("1600×900", russian.windowModeLabel(WindowMode.WINDOW_1600x900));
        Assertions.assertEquals("1920×1080", russian.windowModeLabel(WindowMode.WINDOW_1920x1080));
        Assertions.assertEquals("Полный экран", russian.windowModeLabel(WindowMode.FULLSCREEN));
        Assertions.assertEquals("Maximized", english.windowModeLabel(WindowMode.MAXIMIZED));
        Assertions.assertEquals("1280×720", english.windowModeLabel(WindowMode.WINDOW_1280x720));
        Assertions.assertEquals("1600×900", english.windowModeLabel(WindowMode.WINDOW_1600x900));
        Assertions.assertEquals("1920×1080", english.windowModeLabel(WindowMode.WINDOW_1920x1080));
        Assertions.assertEquals("Full screen", english.windowModeLabel(WindowMode.FULLSCREEN));
        Assertions.assertEquals("Полный экран", russian.keyBindingActionLabel(KeyBindingAction.TOGGLE_FULLSCREEN));
        Assertions.assertEquals("Full screen", english.keyBindingActionLabel(KeyBindingAction.TOGGLE_FULLSCREEN));
    }

    @Test
    void exposesLocalizedHistoryAndClearConfirmationStrings() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("История", russian.menuHistoryLabel());
        Assertions.assertEquals("History", english.menuHistoryLabel());
        Assertions.assertEquals("История", russian.historyWindowTitle());
        Assertions.assertEquals("History", english.historyWindowTitle());
        Assertions.assertEquals("Закрыть", russian.historyCloseLabel());
        Assertions.assertEquals("Close", english.historyCloseLabel());
        Assertions.assertEquals("Завершённых гаданий пока нет", russian.historyEmptyLabel());
        Assertions.assertEquals("No completed readings yet", english.historyEmptyLabel());
        Assertions.assertEquals("Дата и время", russian.historyDateLabel());
        Assertions.assertEquals("Date and time", english.historyDateLabel());
        Assertions.assertEquals("Вопрос", russian.historyQuestionLabel());
        Assertions.assertEquals("Question", english.historyQuestionLabel());
        Assertions.assertEquals("Карты", russian.historyCardsLabel());
        Assertions.assertEquals("Cards", english.historyCardsLabel());
        Assertions.assertEquals("Предсказание", russian.historyPredictionLabel());
        Assertions.assertEquals("Prediction", english.historyPredictionLabel());
        Assertions.assertEquals("1 карта", russian.spreadSizeLabel(SpreadSize.ONE));
        Assertions.assertEquals("3 карты", russian.spreadSizeLabel(SpreadSize.THREE));
        Assertions.assertEquals("1 card", english.spreadSizeLabel(SpreadSize.ONE));
        Assertions.assertEquals("3 cards", english.spreadSizeLabel(SpreadSize.THREE));
        Assertions.assertEquals("Полная колода · 3 карты", russian.historySpreadTitle(DeckKind.FULL, SpreadSize.THREE));
        Assertions.assertEquals(
                "Major arcana · 1 card",
                english.historySpreadTitle(DeckKind.MAJOR_ARCANA, SpreadSize.ONE)
        );
        Assertions.assertEquals(
                "Да или Нет · Полная колода",
                russian.historyReadingTitle(ReadingId.YES_NO, DeckKind.FULL)
        );
        Assertions.assertEquals(
                "Yes or No · Major arcana",
                english.historyReadingTitle(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA)
        );
        Assertions.assertEquals("Очистить историю", russian.clearHistoryLabel());
        Assertions.assertEquals("Clear history", english.clearHistoryLabel());
        Assertions.assertEquals("Очистить историю?", russian.clearHistoryConfirmTitle());
        Assertions.assertEquals("Clear history?", english.clearHistoryConfirmTitle());
        Assertions.assertEquals("Все сохранённые гадания будут удалены.", russian.clearHistoryConfirmMessage());
        Assertions.assertEquals("All saved readings will be removed.", english.clearHistoryConfirmMessage());
        Assertions.assertEquals("Очистить", russian.clearHistoryConfirmAcceptLabel());
        Assertions.assertEquals("Clear", english.clearHistoryConfirmAcceptLabel());
        Assertions.assertEquals("Отмена", russian.clearHistoryConfirmCancelLabel());
        Assertions.assertEquals("Cancel", english.clearHistoryConfirmCancelLabel());
    }

    @Test
    void exposesLocalizedPredictionExportAndCopyStrings() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Вопрос", russian.exportQuestionLabel());
        Assertions.assertEquals("Карты", russian.exportCardsLabel());
        Assertions.assertEquals("Предсказание", russian.exportPredictionLabel());
        Assertions.assertEquals("Question", english.exportQuestionLabel());
        Assertions.assertEquals("Cards", english.exportCardsLabel());
        Assertions.assertEquals("Prediction", english.exportPredictionLabel());

        Assertions.assertEquals("Копировать", russian.predictionCopyLabel());
        Assertions.assertEquals("Экспорт…", russian.predictionExportLabel());
        Assertions.assertEquals("Copy", english.predictionCopyLabel());
        Assertions.assertEquals("Export…", english.predictionExportLabel());

        Assertions.assertEquals("Предсказание скопировано", russian.predictionCopySuccess());
        Assertions.assertEquals("Prediction copied", english.predictionCopySuccess());
        Assertions.assertEquals("Не удалось скопировать предсказание в буфер обмена.", russian.predictionCopyError());
        Assertions.assertEquals("Could not copy the prediction to the clipboard.", english.predictionCopyError());
        Assertions.assertEquals("Экспорт предсказания", russian.predictionExportDialogTitle());
        Assertions.assertEquals("Export prediction", english.predictionExportDialogTitle());
        Assertions.assertEquals("Текстовые файлы (*.txt)", russian.predictionExportFilterLabel());
        Assertions.assertEquals("Text files (*.txt)", english.predictionExportFilterLabel());
        Assertions.assertEquals("Файл сохранён", russian.predictionExportSuccess());
        Assertions.assertEquals("File saved", english.predictionExportSuccess());
        Assertions.assertEquals(
                "Не удалось сохранить файл. Проверьте папку и права доступа.",
                russian.predictionExportError()
        );
        Assertions.assertEquals(
                "Could not save the file. Check the folder and permissions.",
                english.predictionExportError()
        );
    }

    @Test
    void exposesLocalizedKeyBindingControlsStrings() {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals("Магический слот 1", russian.keyBindingActionLabel(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals("Магический слот 9", russian.keyBindingActionLabel(KeyBindingAction.MAGIC_SLOT_9));
        Assertions.assertEquals("Магический слот 0", russian.keyBindingActionLabel(KeyBindingAction.MAGIC_SLOT_0));
        Assertions.assertEquals("Переход фокуса", russian.keyBindingActionLabel(KeyBindingAction.FOCUS_TRAVERSAL));
        Assertions.assertEquals("Назад", russian.keyBindingActionLabel(KeyBindingAction.BACK));
        Assertions.assertEquals("Подтвердить", russian.keyBindingActionLabel(KeyBindingAction.CONFIRM));
        Assertions.assertEquals("Magic slot 1", english.keyBindingActionLabel(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals("Magic slot 9", english.keyBindingActionLabel(KeyBindingAction.MAGIC_SLOT_9));
        Assertions.assertEquals("Magic slot 0", english.keyBindingActionLabel(KeyBindingAction.MAGIC_SLOT_0));
        Assertions.assertEquals("Focus traversal", english.keyBindingActionLabel(KeyBindingAction.FOCUS_TRAVERSAL));
        Assertions.assertEquals("Back", english.keyBindingActionLabel(KeyBindingAction.BACK));
        Assertions.assertEquals("Confirm", english.keyBindingActionLabel(KeyBindingAction.CONFIRM));

        Assertions.assertEquals("Не назначено", russian.keyBindingUnassigned());
        Assertions.assertEquals("Not assigned", english.keyBindingUnassigned());
        Assertions.assertEquals("Нажмите клавишу…", russian.keyBindingCapturePrompt());
        Assertions.assertEquals("Press a key…", english.keyBindingCapturePrompt());
        Assertions.assertEquals("Конфликт клавиш", russian.keyBindingConflictTitle());
        Assertions.assertEquals("Key conflict", english.keyBindingConflictTitle());
        Assertions.assertEquals(
                "Клавиша TAB уже назначена действию «Переход фокуса». Заменить?",
                russian.keyBindingConflictMessage("TAB", "Переход фокуса")
        );
        Assertions.assertEquals(
                "Key TAB is already assigned to \"Focus traversal\". Replace it?",
                english.keyBindingConflictMessage("TAB", "Focus traversal")
        );
        Assertions.assertEquals("Заменить", russian.keyBindingReplaceLabel());
        Assertions.assertEquals("Replace", english.keyBindingReplaceLabel());
        Assertions.assertEquals("Отмена", russian.keyBindingCancelLabel());
        Assertions.assertEquals("Cancel", english.keyBindingCancelLabel());
        Assertions.assertEquals("Сбросить по умолчанию", russian.keyBindingResetDefaultsLabel());
        Assertions.assertEquals("Reset to defaults", english.keyBindingResetDefaultsLabel());
    }

    @Test
    void exposesNonBlankInterfaceStringsForBothLanguages() {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            Messages messages = new Messages(language);
            Assertions.assertEquals(language, messages.language());
            Assertions.assertFalse(messages.questionPlaceholder().isBlank(), "questionPlaceholder: " + language);
            Assertions.assertFalse(messages.questionPrompt().isBlank(), "questionPrompt: " + language);
            Assertions.assertFalse(messages.questionAnswer("q", "p").isBlank(), "questionAnswer: " + language);
            Assertions.assertFalse(messages.oracleError().isBlank(), "oracleError: " + language);
            Assertions.assertFalse(messages.oracleErrorHint().isBlank(), "oracleErrorHint: " + language);
            Assertions.assertFalse(messages.fullDeckOneLabel().isBlank(), "fullDeckOneLabel: " + language);
            Assertions.assertFalse(messages.majorArcanaOneLabel().isBlank(), "majorArcanaOneLabel: " + language);
            Assertions.assertFalse(messages.fullDeckThreeLabel().isBlank(), "fullDeckThreeLabel: " + language);
            Assertions.assertFalse(messages.majorArcanaThreeLabel().isBlank(), "majorArcanaThreeLabel: " + language);
            Assertions.assertFalse(messages.resetDeckLabel().isBlank(), "resetDeckLabel: " + language);
            Assertions.assertFalse(messages.readingButtonsLabel().isBlank(), "readingButtonsLabel: " + language);
            Assertions.assertFalse(
                    messages.readingSlotOccupiedOption("X").isBlank(),
                    "readingSlotOccupiedOption: " + language
            );
            Assertions.assertFalse(
                    messages.readingSlotNoFreeDeckOption("X").isBlank(),
                    "readingSlotNoFreeDeckOption: " + language
            );
            Assertions.assertFalse(messages.readingSlotOccupiedHint().isBlank(), "readingSlotOccupiedHint: "
                    + language);
            Assertions.assertFalse(
                    messages.readingSlotNoFreeDeckHint().isBlank(),
                    "readingSlotNoFreeDeckHint: " + language
            );
            Assertions.assertFalse(
                    messages.readingSlotIncompatiblePairHint().isBlank(),
                    "readingSlotIncompatiblePairHint: " + language
            );
            for (ReadingId readingId : ReadingId.values()) {
                Assertions.assertFalse(
                        messages.readingName(readingId).isBlank(),
                        "readingName " + readingId + ": " + language
                );
                Assertions.assertFalse(
                        messages.readingShortName(readingId).isBlank(),
                        "readingShortName " + readingId + ": " + language
                );
                for (DeckKind deckKind : DeckKind.values()) {
                    Assertions.assertFalse(
                            messages.readingButtonLabel(new ReadingButtonBinding(readingId, deckKind)).isBlank(),
                            "readingButtonLabel " + readingId + "/" + deckKind + ": " + language
                    );
                }
            }
            for (int slotIndex = 0; slotIndex < 4; slotIndex++) {
                Assertions.assertFalse(
                        messages.readingSlotLabel(slotIndex).isBlank(),
                        "readingSlotLabel " + slotIndex + ": " + language
                );
            }
            Assertions.assertFalse(messages.dailyEnergyLabel().isBlank(), "dailyEnergyLabel: " + language);
            Assertions.assertFalse(messages.dailyAttentionLabel().isBlank(), "dailyAttentionLabel: " + language);
            Assertions.assertFalse(messages.dailyAdviceLabel().isBlank(), "dailyAdviceLabel: " + language);
            Assertions.assertFalse(messages.dailyPossibilitiesLabel().isBlank(), "dailyPossibilitiesLabel: "
                    + language);
            Assertions.assertFalse(messages.dailyLessonLabel().isBlank(), "dailyLessonLabel: " + language);
            Assertions.assertFalse(messages.menuButtonLabel().isBlank(), "menuButtonLabel: " + language);
            Assertions.assertFalse(messages.menuSettingsLabel().isBlank(), "menuSettingsLabel: " + language);
            Assertions.assertFalse(messages.exitLabel().isBlank(), "exitLabel: " + language);
            Assertions.assertFalse(messages.settingsWindowTitle().isBlank(), "settingsWindowTitle: " + language);
            Assertions.assertFalse(messages.settingsCloseLabel().isBlank(), "settingsCloseLabel: " + language);
            Assertions.assertFalse(messages.settingsSoundTabLabel().isBlank(), "settingsSoundTabLabel: " + language);
            Assertions.assertFalse(
                    messages.settingsGraphicsTabLabel().isBlank(),
                    "settingsGraphicsTabLabel: " + language
            );
            Assertions.assertFalse(
                    messages.settingsControlsTabLabel().isBlank(),
                    "settingsControlsTabLabel: " + language
            );
            Assertions.assertFalse(
                    messages.settingsApplicationTabLabel().isBlank(),
                    "settingsApplicationTabLabel: " + language
            );
            Assertions.assertFalse(messages.keyBindingUnassigned().isBlank(), "keyBindingUnassigned: " + language);
            Assertions.assertFalse(messages.keyBindingCapturePrompt().isBlank(), "keyBindingCapturePrompt: "
                    + language);
            Assertions.assertFalse(messages.keyBindingConflictTitle().isBlank(), "keyBindingConflictTitle: "
                    + language);
            Assertions.assertFalse(
                    messages.keyBindingConflictMessage("TAB", "action").isBlank(),
                    "keyBindingConflictMessage: " + language
            );
            Assertions.assertFalse(messages.keyBindingReplaceLabel().isBlank(), "keyBindingReplaceLabel: " + language);
            Assertions.assertFalse(messages.keyBindingCancelLabel().isBlank(), "keyBindingCancelLabel: " + language);
            Assertions.assertFalse(
                    messages.keyBindingResetDefaultsLabel().isBlank(),
                    "keyBindingResetDefaultsLabel: " + language
            );
            Assertions.assertFalse(messages.languageLabel().isBlank(), "languageLabel: " + language);
            Assertions.assertFalse(messages.typingSpeedLabel().isBlank(), "typingSpeedLabel: " + language);
            Assertions.assertFalse(messages.typingSpeedValue(50).isBlank(), "typingSpeedValue: " + language);
            Assertions.assertFalse(messages.settingsUserNameLabel().isBlank(), "settingsUserNameLabel: " + language);
            Assertions.assertFalse(messages.userNameWindowTitle().isBlank(), "userNameWindowTitle: " + language);
            Assertions.assertFalse(messages.userNameHeading().isBlank(), "userNameHeading: " + language);
            Assertions.assertFalse(messages.userNameIntro().isBlank(), "userNameIntro: " + language);
            Assertions.assertFalse(messages.userNamePlaceholder().isBlank(), "userNamePlaceholder: " + language);
            Assertions.assertFalse(messages.userNameConfirmLabel().isBlank(), "userNameConfirmLabel: " + language);
            Assertions.assertFalse(messages.userNameError().isBlank(), "userNameError: " + language);
            Assertions.assertFalse(messages.musicThemeLabel().isBlank(), "musicThemeLabel: " + language);
            Assertions.assertFalse(messages.musicVolumeLabel().isBlank(), "musicVolumeLabel: " + language);
            Assertions.assertFalse(messages.sfxVolumeLabel().isBlank(), "sfxVolumeLabel: " + language);
            Assertions.assertFalse(messages.muteLabel().isBlank(), "muteLabel: " + language);
            Assertions.assertFalse(messages.oracleSpeechLabel().isBlank(), "oracleSpeechLabel: " + language);
            Assertions.assertFalse(messages.githubLinkLabel().isBlank(), "githubLinkLabel: " + language);
            Assertions.assertFalse(messages.telegramLinkLabel().isBlank(), "telegramLinkLabel: " + language);
            Assertions.assertFalse(messages.emailLinkLabel().isBlank(), "emailLinkLabel: " + language);
            Assertions.assertFalse(messages.volumePercent(35).isBlank(), "volumePercent: " + language);
            for (MusicTheme theme : MusicTheme.values()) {
                Assertions.assertFalse(
                        messages.musicThemeName(theme).isBlank(),
                        "musicThemeName " + theme + ": " + language
                );
            }
            for (WindowMode windowMode : WindowMode.values()) {
                Assertions.assertFalse(
                        messages.windowModeLabel(windowMode).isBlank(),
                        "windowModeLabel " + windowMode + ": " + language
                );
            }
            for (KeyBindingAction action : KeyBindingAction.values()) {
                Assertions.assertFalse(
                        messages.keyBindingActionLabel(action).isBlank(),
                        "keyBindingActionLabel " + action + ": " + language
                );
            }
            for (ExternalLink link : ExternalLink.values()) {
                Assertions.assertFalse(messages.linkLabel(link).isBlank(), "linkLabel " + link + ": " + language);
            }
            Assertions.assertFalse(messages.deckName(DeckKind.FULL).isBlank(), "deckName FULL: " + language);
            Assertions.assertFalse(
                    messages.deckName(DeckKind.MAJOR_ARCANA).isBlank(),
                    "deckName MAJOR_ARCANA: " + language
            );
            Assertions.assertFalse(
                    messages.deckCounter(DeckKind.FULL, 78, 78).isBlank(),
                    "deckCounter FULL: " + language
            );
            Assertions.assertFalse(
                    messages.deckCounter(DeckKind.MAJOR_ARCANA, 22, 22).isBlank(),
                    "deckCounter MAJOR_ARCANA: " + language
            );
            Assertions.assertFalse(messages.menuHistoryLabel().isBlank(), "menuHistoryLabel: " + language);
            Assertions.assertFalse(messages.historyWindowTitle().isBlank(), "historyWindowTitle: " + language);
            Assertions.assertFalse(messages.historyCloseLabel().isBlank(), "historyCloseLabel: " + language);
            Assertions.assertFalse(messages.historyEmptyLabel().isBlank(), "historyEmptyLabel: " + language);
            Assertions.assertFalse(messages.historyDateLabel().isBlank(), "historyDateLabel: " + language);
            Assertions.assertFalse(messages.historyQuestionLabel().isBlank(), "historyQuestionLabel: " + language);
            Assertions.assertFalse(messages.historyCardsLabel().isBlank(), "historyCardsLabel: " + language);
            Assertions.assertFalse(messages.historyPredictionLabel().isBlank(), "historyPredictionLabel: " + language);
            Assertions.assertFalse(messages.exportQuestionLabel().isBlank(), "exportQuestionLabel: " + language);
            Assertions.assertFalse(messages.exportCardsLabel().isBlank(), "exportCardsLabel: " + language);
            Assertions.assertFalse(messages.exportPredictionLabel().isBlank(), "exportPredictionLabel: " + language);
            Assertions.assertFalse(messages.predictionCopyLabel().isBlank(), "predictionCopyLabel: " + language);
            Assertions.assertFalse(messages.predictionExportLabel().isBlank(), "predictionExportLabel: " + language);
            Assertions.assertFalse(messages.predictionCopySuccess().isBlank(), "predictionCopySuccess: " + language);
            Assertions.assertFalse(messages.predictionCopyError().isBlank(), "predictionCopyError: " + language);
            Assertions.assertFalse(
                    messages.predictionExportDialogTitle().isBlank(),
                    "predictionExportDialogTitle: " + language
            );
            Assertions.assertFalse(
                    messages.predictionExportFilterLabel().isBlank(),
                    "predictionExportFilterLabel: " + language
            );
            Assertions.assertFalse(messages.predictionExportSuccess().isBlank(), "predictionExportSuccess: "
                    + language);
            Assertions.assertFalse(messages.predictionExportError().isBlank(), "predictionExportError: " + language);
            for (SpreadSize spreadSize : SpreadSize.values()) {
                Assertions.assertFalse(
                        messages.spreadSizeLabel(spreadSize).isBlank(),
                        "spreadSizeLabel " + spreadSize + ": " + language
                );
                for (DeckKind deckKind : DeckKind.values()) {
                    Assertions.assertFalse(
                            messages.historySpreadTitle(deckKind, spreadSize).isBlank(),
                            "historySpreadTitle " + deckKind + "/" + spreadSize + ": " + language
                    );
                }
            }
            Assertions.assertFalse(messages.clearHistoryLabel().isBlank(), "clearHistoryLabel: " + language);
            Assertions.assertFalse(
                    messages.clearHistoryConfirmTitle().isBlank(),
                    "clearHistoryConfirmTitle: " + language
            );
            Assertions.assertFalse(
                    messages.clearHistoryConfirmMessage().isBlank(),
                    "clearHistoryConfirmMessage: " + language
            );
            Assertions.assertFalse(
                    messages.clearHistoryConfirmAcceptLabel().isBlank(),
                    "clearHistoryConfirmAcceptLabel: " + language
            );
            Assertions.assertFalse(
                    messages.clearHistoryConfirmCancelLabel().isBlank(),
                    "clearHistoryConfirmCancelLabel: " + language
            );
        }
    }

    @Test
    void bundlesContainTheSameNonBlankKeys() {
        ResourceBundle russian = ResourceBundle.getBundle(BUNDLE_NAME, Locale.ROOT);
        ResourceBundle english = ResourceBundle.getBundle(BUNDLE_NAME, Locale.ENGLISH);

        Set<String> russianKeys = new HashSet<>(russian.keySet());
        Set<String> englishKeys = new HashSet<>(english.keySet());
        Assertions.assertEquals(russianKeys, englishKeys);
        Assertions.assertFalse(russianKeys.isEmpty());

        for (String key : russianKeys) {
            Assertions.assertFalse(russian.getString(key).isBlank(), "RU key: " + key);
            Assertions.assertFalse(english.getString(key).isBlank(), "EN key: " + key);
        }
    }
}
