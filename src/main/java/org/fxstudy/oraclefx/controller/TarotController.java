package org.fxstudy.oraclefx.controller;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.util.Duration;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.service.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.Messages;
import org.fxstudy.oraclefx.logic.service.OracleTextService;
import org.fxstudy.oraclefx.logic.service.TarotService;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.ui.internal.AutoHeightTextArea;

public class TarotController {
    private static final int TYPING_FRAME_MILLIS = 50;
    private static final String LANGUAGE_ITEM_ID_PREFIX = "language-";
    public TextArea chat;
    public TextArea prediction;
    public TextArea card;
    public TextField questionField;
    @FXML
    public Button fullDeckOneButton;
    @FXML
    public Button majorArcanaOneButton;
    @FXML
    public Button fullDeckThreeButton;
    @FXML
    public Button majorArcanaThreeButton;
    @FXML
    public Button resetDeckButton;
    @FXML
    public MenuButton languageMenu;
    @FXML
    public Label deckCounter;
    @FXML
    public OracleView oracle;
    @FXML
    public TarotView tarot;
    private final TarotService tarotService = new TarotService();
    private final InterfaceLanguagePreferences languagePreferences;
    private final Map<InterfaceLanguage, RadioMenuItem> languageItems = new EnumMap<>(InterfaceLanguage.class);
    private final ToggleGroup languageToggleGroup = new ToggleGroup();
    private InterfaceLanguage language;
    private Messages messages;
    private OracleText oracleText;
    private Timeline activeTimeline;
    private AutoHeightTextArea cardAutoHeight;
    private DeckKind activeDeck = DeckKind.FULL;
    private boolean isQuestionPromptAccepted;

    public TarotController() {
        this(InterfaceLanguagePreferences.applicationDefaults());
    }

    public TarotController(InterfaceLanguagePreferences languagePreferences) {
        this.languagePreferences = Objects.requireNonNull(languagePreferences, "languagePreferences");
    }

    public void initialize() {
        language = languagePreferences.load();
        messages = new Messages(language);
        oracleText = OracleTextService.load(messages);
        configureLanguageMenu();
        installQuestionLengthLimit();
        refreshInterfaceTexts();
        cardAutoHeight = new AutoHeightTextArea(card);
        cardAutoHeight.install();
        welcome();
    }

    private void installQuestionLengthLimit() {
        questionField
            .textProperty()
            .addListener((observable, oldText, newText) -> {
                if (newText != null && newText.length() > QuestionText.MAX_LENGTH) {
                    questionField.setText(newText.substring(0, QuestionText.MAX_LENGTH));
                }
            });
    }

    private void configureLanguageMenu() {
        languageMenu.getItems().clear();
        languageItems.clear();
        for (InterfaceLanguage languageOption : InterfaceLanguage.values()) {
            RadioMenuItem item = new RadioMenuItem(languageOption.nativeName());
            item.setId(LANGUAGE_ITEM_ID_PREFIX + languageOption.code());
            item.setToggleGroup(languageToggleGroup);
            item.setOnAction(event -> changeLanguage(languageOption));
            languageItems.put(languageOption, item);
            languageMenu.getItems().add(item);
        }
    }

    private void changeLanguage(InterfaceLanguage selectedLanguage) {
        if (language == selectedLanguage) {
            refreshLanguageSelection();
            return;
        }
        language = selectedLanguage;
        messages = new Messages(language);
        oracleText = OracleTextService.load(messages);
        languagePreferences.save(language);
        refreshInterfaceTexts();
    }

    private void refreshInterfaceTexts() {
        fullDeckOneButton.setText(messages.fullDeckOneLabel());
        majorArcanaOneButton.setText(messages.majorArcanaOneLabel());
        fullDeckThreeButton.setText(messages.fullDeckThreeLabel());
        majorArcanaThreeButton.setText(messages.majorArcanaThreeLabel());
        resetDeckButton.setText(messages.resetDeckLabel());
        languageMenu.setText(messages.languageMenuLabel());
        refreshDeckCounter();
        refreshLanguageSelection();
        refreshQuestionPrompt();
    }

    private void refreshDeckCounter() {
        deckCounter.setText(messages.deckCounter(
                activeDeck,
                tarotService.remainingCardCount(activeDeck),
                tarotService.totalCardCount(activeDeck)
        ));
    }

    private void selectActiveDeck(DeckKind deckKind) {
        activeDeck = Objects.requireNonNull(deckKind, "deckKind");
        refreshDeckCounter();
    }

    private void refreshLanguageSelection() {
        for (Map.Entry<InterfaceLanguage, RadioMenuItem> entry : languageItems.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == language);
        }
    }

    private void refreshQuestionPrompt() {
        questionField.setPromptText(
                isQuestionPromptAccepted ? messages.questionPrompt() : messages.questionPlaceholder()
        );
    }

    private void animateText(TextArea targetTextArea, String fullText, Runnable onComplete) {
        if (activeTimeline != null) {
            activeTimeline.stop();
        }
        targetTextArea.clear();
        StringBuilder typedText = new StringBuilder();
        int[] characterIndex = {0};

        Timeline typingTimeline = new Timeline();
        KeyFrame typingFrame = new KeyFrame(Duration.millis(TYPING_FRAME_MILLIS), ignoredEvent -> {
            if (characterIndex[0] < fullText.length()) {
                typedText.append(fullText.charAt(characterIndex[0]++));
                targetTextArea.setText(typedText.toString());
                if (oracle != null) {
                    oracle.speak();
                }
                targetTextArea.setScrollTop(Double.MAX_VALUE);
            } else {
                typingTimeline.stop();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        typingTimeline.getKeyFrames().add(typingFrame);
        typingTimeline.setCycleCount(Timeline.INDEFINITE);
        activeTimeline = typingTimeline;
        typingTimeline.play();
    }

    private void animateIntro(Runnable onComplete) {
        animateText(chat, oracleText.intro(), onComplete);
    }

    @FXML
    protected void welcome() {
        chat.setEditable(false);
        animateText(chat, oracleText.welcome(), null);
    }

    private void presentReading(Supplier<Reading> readingSupplier) {
        animateIntro(() -> {
            Reading reading = readingSupplier.get();
            if (tarot != null) {
                tarot.show(reading.cards());
            }
            if (oracle != null) {
                oracle.vision();
            }
            animateText(card, reading.cardsText(), () -> animateText(prediction, reading.prediction(), null));
        });
    }

    @FXML
    protected void pressFullOne() {
        launchSpread(DeckKind.FULL, SpreadSize.ONE);
    }

    @FXML
    protected void pressMajorArcanaOne() {
        launchSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
    }

    @FXML
    protected void pressFullThree() {
        launchSpread(DeckKind.FULL, SpreadSize.THREE);
    }

    @FXML
    protected void pressMajorArcanaThree() {
        launchSpread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
    }

    private void launchSpread(DeckKind deckKind, SpreadSize spreadSize) {
        selectActiveDeck(deckKind);
        presentReading(() -> {
            Reading reading = tarotService.spread(deckKind, spreadSize);
            refreshDeckCounter();
            return reading;
        });
    }

    @FXML
    protected void pressResetDeck() {
        tarotService.resetDecks();
        refreshDeckCounter();
    }

    public void handleQuestion(ActionEvent event) {
        QuestionText question = QuestionText.fromInput(questionField.getText());
        if (question.isEmpty()) {
            questionField.requestFocus();
            return;
        }
        selectActiveDeck(DeckKind.FULL);
        questionField.clear();
        isQuestionPromptAccepted = true;
        questionField.setPromptText(messages.questionPrompt());
        Messages launchMessages = messages;
        presentReading(() -> {
            Reading reading = tarotService.ask(question.text(), launchMessages);
            refreshDeckCounter();
            return reading;
        });
    }
}
