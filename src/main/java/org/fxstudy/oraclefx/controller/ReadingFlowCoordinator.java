package org.fxstudy.oraclefx.controller;

import java.util.Objects;
import javafx.scene.control.TextArea;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.ui.internal.Typewriter;

/**
 * Сценарий гадания: активная колода, текущий ход, поколение взаимодействия,
 * независимые typewriter'ы чата/карт/предсказания и раскрытие карт.
 */
final class ReadingFlowCoordinator {
    private static final String CARDS_TEXT_SEPARATOR = "\n\n";
    private static final String RESHUFFLE_PROMPT_SEPARATOR = " ";
    private final TarotService tarotService;
    private final SoundEffects soundEffects;
    private final OracleView oracle;
    private final TarotView tarot;
    private final TextArea chatArea;
    private final ReadingFlowActions actions;
    private final OracleBlipSpeaker blipSpeaker;
    private final Typewriter chatTypewriter;
    private final Typewriter cardTypewriter;
    private final Typewriter predictionTypewriter;
    private final OracleTextService oracleTextService;
    private Messages messages;
    private DeckKind activeDeck = DeckKind.FULL;
    private SpreadSession currentSession;
    private long interactionGeneration;
    private boolean isQuestionPromptAccepted;

    ReadingFlowCoordinator(
            TarotControllerDependencies dependencies,
            ReadingFlowActions actions,
            OracleView oracle,
            TarotView tarot,
            TextArea chat,
            TextArea card,
            TextArea prediction,
            Messages messages,
            OracleTextService oracleTextService
    ) {
        Objects.requireNonNull(dependencies, "dependencies");
        this.tarotService = dependencies.tarotService();
        this.soundEffects = dependencies.soundEffects();
        this.actions = Objects.requireNonNull(actions, "actions");
        this.oracle = oracle;
        this.tarot = tarot;
        this.chatArea = chat;
        this.messages = Objects.requireNonNull(messages, "messages");
        this.oracleTextService = Objects.requireNonNull(oracleTextService, "oracleTextService");
        this.blipSpeaker = new OracleBlipSpeaker(soundEffects);
        Runnable typingTick = oracle == null ? null : oracle::speak;
        this.chatTypewriter = new Typewriter(chat, this::onChatTypingTick, dependencies.typingFrameMillis());
        this.cardTypewriter = new Typewriter(card, typingTick, dependencies.typingFrameMillis());
        this.predictionTypewriter = new Typewriter(prediction, typingTick, dependencies.typingFrameMillis());
        if (tarot != null) {
            tarot.setOnCardClicked(this::handleCardClicked);
            tarot.setOnCardDealt(slotIndex -> soundEffects.playCardDrop());
        }
    }

    void updateTexts(Messages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    void welcome() {
        chatArea.setEditable(false);
        startOracleSpeech(oracleTextService.welcome(messages.language()));
    }

    void launchSpread(DeckKind deckKind, SpreadSize spreadSize) {
        selectActiveDeck(deckKind);
        beginNewInteraction();
        SpreadSession session = tarotService.startSpread(deckKind, spreadSize);
        currentSession = session;
        actions.refreshDeckCounter(activeDeck);
        String firstPrompt = selectFirstPrompt(spreadSize);
        presentSession(session, spreadSize.count(), firstPrompt);
    }

    void askQuestion(QuestionText question) {
        Objects.requireNonNull(question, "question");
        selectActiveDeck(DeckKind.FULL);
        actions.clearQuestionInput();
        isQuestionPromptAccepted = true;
        actions.refreshQuestionPrompt();
        Messages launchMessages = messages;
        beginNewInteraction();
        SpreadSession session = tarotService.startQuestion(question.text(), launchMessages);
        currentSession = session;
        actions.refreshDeckCounter(activeDeck);
        presentSession(session, SpreadSize.ONE.count(), oracleTextService.drawPrompt(messages.language()));
    }

    void resetDeck() {
        soundEffects.stopCardShuffle();
        interactionGeneration++;
        currentSession = null;
        isQuestionPromptAccepted = false;
        if (tarot != null) {
            tarot.clear();
        }
        clearTypewriters();
        actions.clearQuestionInput();
        actions.refreshQuestionPrompt();
        tarotService.resetDecks();
        actions.refreshDeckCounter(activeDeck);
        welcome();
        if (oracle != null) {
            oracle.reset();
        }
    }

    void skipActiveTypewriters() {
        boolean hasSkippedRun;
        do {
            boolean hasSkippedChat = skipIfTyping(chatTypewriter);
            boolean hasSkippedCard = skipIfTyping(cardTypewriter);
            boolean hasSkippedPrediction = skipIfTyping(predictionTypewriter);
            hasSkippedRun = hasSkippedChat || hasSkippedCard || hasSkippedPrediction;
        } while (hasSkippedRun);
    }

    DeckKind activeDeck() {
        return activeDeck;
    }

    boolean questionPromptAccepted() {
        return isQuestionPromptAccepted;
    }

    private void onChatTypingTick() {
        if (oracle != null) {
            oracle.speak();
        }
        blipSpeaker.onTypedCharacter();
    }

    private void startOracleSpeech(String text) {
        blipSpeaker.reset();
        chatTypewriter.type(text, null);
    }

    private void clearTypewriters() {
        chatTypewriter.clear();
        cardTypewriter.clear();
        predictionTypewriter.clear();
        blipSpeaker.reset();
    }

    private boolean skipIfTyping(Typewriter typewriter) {
        if (!typewriter.isTyping()) {
            return false;
        }
        typewriter.skip();
        if (typewriter == chatTypewriter) {
            blipSpeaker.reset();
        }
        return true;
    }

    private void selectActiveDeck(DeckKind deckKind) {
        activeDeck = Objects.requireNonNull(deckKind, "deckKind");
        actions.refreshDeckCounter(activeDeck);
    }

    private void handleCardClicked(int slotIndex) {
        SpreadSession session = currentSession;
        if (session == null || session.isComplete()) {
            return;
        }
        soundEffects.playCardPick();
        long sessionGeneration = interactionGeneration;
        int positionIndex = session.nextPositionIndex();
        Card drawnCard = session.drawNext();
        actions.refreshDeckCounter(activeDeck);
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
            blipSpeaker.reset();
        } else {
            SpreadPosition nextPosition = SpreadPosition.byIndex(session.nextPositionIndex());
            startOracleSpeech(oracleTextService.positionPrompt(messages.language(), nextPosition));
        }
    }

    private String selectFirstPrompt(SpreadSize spreadSize) {
        return spreadSize == SpreadSize.THREE
                ? oracleTextService.positionPrompt(messages.language(), SpreadPosition.PAST)
                : oracleTextService.drawPrompt(messages.language());
    }

    private void presentSession(SpreadSession session, int cardCount, String firstPrompt) {
        long sessionGeneration = interactionGeneration;
        if (session.hasAutoShuffled() && tarot != null) {
            tarot.shuffle(() -> {
                if (sessionGeneration != interactionGeneration || currentSession != session) {
                    return;
                }
                soundEffects.stopCardShuffle();
                dealAndPrompt(session, cardCount, firstPrompt);
            });
            soundEffects.playCardShuffle(TarotView.SHUFFLE_DURATION_SECONDS);
            return;
        }
        dealAndPrompt(session, cardCount, firstPrompt);
    }

    private void dealAndPrompt(SpreadSession session, int cardCount, String firstPrompt) {
        if (tarot != null) {
            tarot.dealFaceDown(cardCount);
        }
        String prompt = session.hasAutoShuffled()
                ? oracleTextService.reshufflePhrase(messages.language()) + RESHUFFLE_PROMPT_SEPARATOR + firstPrompt
                : firstPrompt;
        startOracleSpeech(prompt);
    }

    private void beginNewInteraction() {
        interactionGeneration++;
        currentSession = null;
        soundEffects.stopCardShuffle();
        chatTypewriter.cancel();
        blipSpeaker.reset();
        cardTypewriter.clear();
        predictionTypewriter.clear();
    }

    private void completeReveal(SpreadSession session, long sessionGeneration, int slotIndex, int positionIndex) {
        if (isStaleInteraction(session, sessionGeneration)) {
            return;
        }
        if (tarot != null) {
            tarot.finishReveal();
            if (session.totalPositions() == SpreadSize.THREE.count()) {
                tarot.showPositionLabel(
                        slotIndex,
                        oracleTextService.positionLabel(messages.language(), SpreadPosition.byIndex(positionIndex))
                );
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
        soundEffects.playPredictionReveal();
        startOracleSpeech(oracleTextService.intro(messages.language()));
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
        soundEffects.playCardFlip();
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
