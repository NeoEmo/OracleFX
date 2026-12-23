package org.fxstudy.oraclefx.controller;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.Messages;
import org.fxstudy.oraclefx.logic.service.OracleTextService;
import org.fxstudy.oraclefx.logic.service.TarotService;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.ui.internal.AutoHeightTextArea;
import org.fxstudy.oraclefx.ui.internal.Typewriter;

public class TarotController {
    private static final long TYPING_FRAME_MILLIS = 50L;
    private static final String LANGUAGE_ITEM_ID_PREFIX = "language-";
    private static final String CARDS_TEXT_SEPARATOR = "\n\n";
    private static final String RESHUFFLE_PROMPT_SEPARATOR = " ";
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
    private final TarotService tarotService;
    private final long typingFrameMillis;
    private final InterfaceLanguagePreferences languagePreferences;
    private final Map<InterfaceLanguage, RadioMenuItem> languageItems = new EnumMap<>(InterfaceLanguage.class);
    private final ToggleGroup languageToggleGroup = new ToggleGroup();
    private InterfaceLanguage language;
    private Messages messages;
    private OracleText oracleText;
    private Typewriter chatTypewriter;
    private Typewriter cardTypewriter;
    private Typewriter predictionTypewriter;
    private DeckKind activeDeck = DeckKind.FULL;
    private SpreadSession currentSession;
    private long interactionGeneration;
    private boolean isQuestionPromptAccepted;

    public TarotController() {
        this(InterfaceLanguagePreferences.applicationDefaults());
    }

    public TarotController(InterfaceLanguagePreferences languagePreferences) {
        this(languagePreferences, new TarotService(), TYPING_FRAME_MILLIS);
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            TarotService tarotService,
            long typingFrameMillis
    ) {
        this.languagePreferences = Objects.requireNonNull(languagePreferences, "languagePreferences");
        this.tarotService = Objects.requireNonNull(tarotService, "tarotService");
        this.typingFrameMillis = typingFrameMillis;
    }

    public void initialize() {
        language = languagePreferences.load();
        messages = new Messages(language);
        oracleText = OracleTextService.load(messages);
        configureLanguageMenu();
        installQuestionLengthLimit();
        refreshInterfaceTexts();
        AutoHeightTextArea cardAutoHeight = new AutoHeightTextArea(card);
        cardAutoHeight.install();
        Runnable typingTick = oracle == null ? null : oracle::speak;
        chatTypewriter = new Typewriter(chat, typingTick, typingFrameMillis);
        cardTypewriter = new Typewriter(card, typingTick, typingFrameMillis);
        predictionTypewriter = new Typewriter(prediction, typingTick, typingFrameMillis);
        if (tarot != null) {
            tarot.setOnCardClicked(this::handleCardClicked);
        }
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
        if (questionField == null) {
            return;
        }
        questionField.setPromptText(
                isQuestionPromptAccepted ? messages.questionPrompt() : messages.questionPlaceholder()
        );
    }

    @FXML
    protected void welcome() {
        chat.setEditable(false);
        chatTypewriter.type(oracleText.welcome(), null);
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
        beginNewInteraction();
        SpreadSession session = tarotService.startSpread(deckKind, spreadSize);
        currentSession = session;
        refreshDeckCounter();
        String firstPrompt =
                spreadSize == SpreadSize.THREE
                ? oracleText.promptForPosition(SpreadPosition.PAST)
                : oracleText.drawPrompt();
        presentSession(session, spreadSize.count(), firstPrompt);
    }

    @FXML
    protected void pressResetDeck() {
        interactionGeneration++;
        currentSession = null;
        isQuestionPromptAccepted = false;
        if (tarot != null) {
            tarot.clear();
        }
        clearTypewriters();
        if (questionField != null) {
            questionField.clear();
        }
        refreshQuestionPrompt();
        tarotService.resetDecks();
        refreshDeckCounter();
        welcome();
        if (oracle != null) {
            oracle.reset();
        }
    }

    private void clearTypewriters() {
        if (chatTypewriter != null) {
            chatTypewriter.clear();
        }
        if (cardTypewriter != null) {
            cardTypewriter.clear();
        }
        if (predictionTypewriter != null) {
            predictionTypewriter.clear();
        }
    }

    @FXML
    protected void handleSceneClick(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || event.isConsumed()) {
            return;
        }
        if (languageMenu != null && languageMenu.isShowing()) {
            return;
        }
        if (!isFreeSpaceClickTarget(event.getTarget())) {
            return;
        }
        skipActiveTypewriters();
    }

    private boolean isFreeSpaceClickTarget(Object eventTarget) {
        if (!(eventTarget instanceof Node targetNode)) {
            return false;
        }
        for (Node currentNode = targetNode; currentNode != null; currentNode = currentNode.getParent()) {
            if (currentNode instanceof Control) {
                return false;
            }
        }
        return true;
    }

    private void skipActiveTypewriters() {
        boolean hasSkippedRun;
        do {
            boolean hasSkippedChat = skipIfTyping(chatTypewriter);
            boolean hasSkippedCard = skipIfTyping(cardTypewriter);
            boolean hasSkippedPrediction = skipIfTyping(predictionTypewriter);
            hasSkippedRun = hasSkippedChat || hasSkippedCard || hasSkippedPrediction;
        } while (hasSkippedRun);
    }

    private boolean skipIfTyping(Typewriter typewriter) {
        if (typewriter == null || !typewriter.isTyping()) {
            return false;
        }
        typewriter.skip();
        return true;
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
        beginNewInteraction();
        SpreadSession session = tarotService.startQuestion(question.text(), launchMessages);
        currentSession = session;
        refreshDeckCounter();
        presentSession(session, SpreadSize.ONE.count(), oracleText.drawPrompt());
    }

    private void presentSession(SpreadSession session, int cardCount, String firstPrompt) {
        long sessionGeneration = interactionGeneration;
        if (session.hasAutoShuffled() && tarot != null) {
            tarot.shuffle(() -> {
                if (sessionGeneration != interactionGeneration || currentSession != session) {
                    return;
                }
                dealAndPrompt(session, cardCount, firstPrompt);
            });
            return;
        }
        dealAndPrompt(session, cardCount, firstPrompt);
    }

    private void dealAndPrompt(SpreadSession session, int cardCount, String firstPrompt) {
        if (tarot != null) {
            tarot.dealFaceDown(cardCount);
        }
        String prompt = session.hasAutoShuffled()
                ? oracleText.reshufflePhrase() + RESHUFFLE_PROMPT_SEPARATOR + firstPrompt
                : firstPrompt;
        chatTypewriter.type(prompt, null);
    }

    private void beginNewInteraction() {
        interactionGeneration++;
        currentSession = null;
        if (chatTypewriter != null) {
            chatTypewriter.cancel();
        }
        if (cardTypewriter != null) {
            cardTypewriter.clear();
        }
        if (predictionTypewriter != null) {
            predictionTypewriter.clear();
        }
    }

    private void handleCardClicked(int slotIndex) {
        SpreadSession session = currentSession;
        if (session == null || session.isComplete()) {
            return;
        }
        long sessionGeneration = interactionGeneration;
        int positionIndex = session.nextPositionIndex();
        Card drawnCard = session.drawNext();
        refreshDeckCounter();
        updateChatPromptAfterDraw(session);

        RevealCoordinator revealCoordinator =
                new RevealCoordinator(() -> completeReveal(session, sessionGeneration, slotIndex, positionIndex));
        startCardReveal(session, sessionGeneration, slotIndex, drawnCard, revealCoordinator);
        appendDrawnCardName(session, sessionGeneration, positionIndex, drawnCard, revealCoordinator);
    }

    private void updateChatPromptAfterDraw(SpreadSession session) {
        chatTypewriter.cancel();
        if (session.isComplete()) {
            chatTypewriter.clear();
        } else {
            SpreadPosition nextPosition = SpreadPosition.byIndex(session.nextPositionIndex());
            chatTypewriter.type(oracleText.promptForPosition(nextPosition), null);
        }
    }

    private void completeReveal(SpreadSession session, long sessionGeneration, int slotIndex, int positionIndex) {
        if (isStaleInteraction(session, sessionGeneration)) {
            return;
        }
        if (tarot != null) {
            tarot.finishReveal();
            if (session.totalPositions() == SpreadSize.THREE.count()) {
                tarot.showPositionLabel(slotIndex, oracleText.labelForPosition(SpreadPosition.byIndex(positionIndex)));
            }
        }
        if (session.isComplete()) {
            completeReading(session);
        }
    }

    private void completeReading(SpreadSession session) {
        Reading reading = session.complete();
        if (oracle != null) {
            oracle.vision();
        }
        chatTypewriter.type(oracleText.intro(), null);
        predictionTypewriter.type(reading.prediction(), null);
    }

    private void startCardReveal(
            SpreadSession session,
            long sessionGeneration,
            int slotIndex,
            Card drawnCard,
            RevealCoordinator revealCoordinator
    ) {
        if (tarot == null) {
            revealCoordinator.markFlipFinished();
            return;
        }
        tarot.revealCard(slotIndex, drawnCard, () -> {
            if (!isStaleInteraction(session, sessionGeneration)) {
                revealCoordinator.markFlipFinished();
            }
        });
    }

    private void appendDrawnCardName(
            SpreadSession session,
            long sessionGeneration,
            int positionIndex,
            Card drawnCard,
            RevealCoordinator revealCoordinator
    ) {
        String cardName = tarotService.cardName(drawnCard);
        String namePrefix = positionIndex == SpreadPosition.PAST.index() ? "" : CARDS_TEXT_SEPARATOR;
        cardTypewriter.append(namePrefix + cardName, () -> {
            if (!isStaleInteraction(session, sessionGeneration)) {
                revealCoordinator.markNameFinished();
            }
        });
    }

    private boolean isStaleInteraction(SpreadSession session, long sessionGeneration) {
        return sessionGeneration != interactionGeneration || currentSession != session;
    }
}
