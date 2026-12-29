package org.fxstudy.oraclefx.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import javafx.scene.control.TextArea;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingDefinition;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoPosition;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.history.ReadingKind;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.ui.OracleSpeechBubble;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.ui.internal.Typewriter;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleReaction;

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
    private final OracleSpeechBubble speechBubble;
    private final TextArea cardArea;
    private final TextArea predictionArea;
    private final ReadingFlowActions actions;
    private final OracleBlipSpeaker blipSpeaker;
    private final Typewriter chatTypewriter;
    private final Typewriter cardTypewriter;
    private final Typewriter predictionTypewriter;
    private final OracleTextService oracleTextService;
    private final ReadingHistoryService historyService;
    private final Map<Integer, SpreadPosition> positionBySlot = new LinkedHashMap<>();
    private final Map<Integer, YesNoPosition> yesNoPositionBySlot = new LinkedHashMap<>();
    private Messages messages;
    private DeckKind activeDeck;
    private SpreadSession currentSession;
    private long interactionGeneration;
    private boolean isQuestionPromptAccepted;
    private List<SpeechPart> currentSpeech = List.of();
    private OracleReaction activeReaction;
    private PendingCardReveal pendingCardReveal;

    ReadingFlowCoordinator(
            TarotControllerDependencies dependencies,
            ReadingFlowActions actions,
            OracleView oracle,
            TarotView tarot,
            OracleSpeechBubble chat,
            TextArea card,
            TextArea prediction,
            Messages messages,
            OracleTextService oracleTextService,
            ReadingHistoryService historyService
    ) {
        this(
                dependencies,
                actions,
                oracle,
                tarot,
                chat,
                card,
                prediction,
                messages,
                oracleTextService,
                historyService,
                dependencies.typingFrameMillis()
        );
    }

    ReadingFlowCoordinator(
            TarotControllerDependencies dependencies,
            ReadingFlowActions actions,
            OracleView oracle,
            TarotView tarot,
            OracleSpeechBubble chat,
            TextArea card,
            TextArea prediction,
            Messages messages,
            OracleTextService oracleTextService,
            ReadingHistoryService historyService,
            long typingFrameMillis
    ) {
        this(
                dependencies,
                actions,
                oracle,
                tarot,
                chat,
                card,
                prediction,
                messages,
                oracleTextService,
                historyService,
                typingFrameMillis,
                DeckKind.FULL
        );
    }

    ReadingFlowCoordinator(
            TarotControllerDependencies dependencies,
            ReadingFlowActions actions,
            OracleView oracle,
            TarotView tarot,
            OracleSpeechBubble chat,
            TextArea card,
            TextArea prediction,
            Messages messages,
            OracleTextService oracleTextService,
            ReadingHistoryService historyService,
            long typingFrameMillis,
            DeckKind initialActiveDeck
    ) {
        Objects.requireNonNull(dependencies, "dependencies");
        this.activeDeck = Objects.requireNonNull(initialActiveDeck, "initialActiveDeck");
        this.tarotService = dependencies.tarotService();
        this.soundEffects = dependencies.soundEffects();
        this.actions = Objects.requireNonNull(actions, "actions");
        this.oracle = oracle;
        this.tarot = tarot;
        this.speechBubble = chat;
        this.cardArea = card;
        this.predictionArea = prediction;
        this.messages = Objects.requireNonNull(messages, "messages");
        this.oracleTextService = Objects.requireNonNull(oracleTextService, "oracleTextService");
        this.historyService = Objects.requireNonNull(historyService, "historyService");
        this.blipSpeaker = new OracleBlipSpeaker(soundEffects);
        Runnable typingTick = oracle == null ? null : oracle::speak;
        this.chatTypewriter = new Typewriter(speechBubble, this::onChatTypingTick, typingFrameMillis);
        this.cardTypewriter = new Typewriter(card, typingTick, typingFrameMillis);
        this.predictionTypewriter = new Typewriter(prediction, typingTick, typingFrameMillis);
        if (tarot != null) {
            tarot.setOnCardClicked(this::handleCardClicked);
            tarot.setOnCardDealt(slotIndex -> soundEffects.playCardDrop());
        }
    }

    /**
     * Переводит текущее состояние сценария на новый язык: сохраняет карты,
     * колоду, счётчик и вопрос, пересобирает завершённый расклад с теми же
     * индексами вариантов и обновляет видимые тексты и подписи.
     */
    void relocalize(Messages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
        boolean wasCardNameTyping = cardTypewriter.isTyping();
        boolean wasChatTyping = chatTypewriter.isTyping();
        cancelActiveTypewriters();
        if (currentSession != null) {
            tarotService.relocalize(currentSession, this.messages);
        }
        updateChatForLanguage(wasChatTyping);
        String cardText = renderCardText();
        PendingCardReveal pendingReveal = pendingCardReveal;
        if (wasCardNameTyping && pendingReveal != null && !cardText.isEmpty()) {
            cardTypewriter.type(cardText, () -> markNameFinished(pendingReveal));
        } else {
            cardArea.setText(cardText);
        }
        updatePredictionForLanguage();
        updatePositionLabelsForLanguage();
        blipSpeaker.reset();
        actions.refreshReadingExportAvailability();
    }

    void welcome() {
        startOracleSpeech(List.of(pickSpeechPart(SpeechKind.WELCOME, null)));
        actions.refreshReadingExportAvailability();
    }

    void launchReading(ReadingButtonBinding binding) {
        runReadingOperation("Не удалось начать гадание", () -> {
            Objects.requireNonNull(binding, "binding");
            ReadingDefinition definition = ReadingRegistry.standard().require(binding.readingId());
            DeckKind deckKind = binding.deckKind();
            selectActiveDeck(deckKind);
            beginNewInteraction();
            SpreadSession session = tarotService.startReading(binding.readingId(), deckKind);
            currentSession = session;
            actions.refreshDeckCounter(activeDeck);
            SpeechPart firstPrompt = selectFirstPrompt(binding.readingId(), definition.cardCount());
            presentSession(session, definition.cardCount(), firstPrompt);
        });
    }

    void askQuestion(QuestionText question) {
        runReadingOperation("Не удалось принять вопрос", () -> {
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
            presentSession(session, SpreadSize.ONE.count(), pickSpeechPart(SpeechKind.DRAW_PROMPT, null));
        });
    }

    void resetDeck() {
        runReadingOperation("Не удалось сбросить колоду", () -> {
            clearInteractionForReset();
            tarotService.resetDecks();
            finishResetToWelcome();
        });
    }

    /**
     * Есть ли незавершённый активный ход расклада или вопроса.
     */
    public boolean hasActiveReading() {
        return currentSession != null && !currentSession.hasCompletedReading();
    }

    /**
     * Есть ли текущее завершённое гадание, готовое к копированию и экспорту.
     */
    public boolean hasCompletedReading() {
        return currentSession != null && currentSession.hasCompletedReading();
    }

    /**
     * Предсказание текущего завершённого гадания; пусто, пока гадание не завершено.
     */
    public Optional<Reading> currentReading() {
        if (!hasCompletedReading()) {
            return Optional.empty();
        }
        return Optional.of(currentSession.complete());
    }

    /**
     * Вопрос текущего завершённого гадания; пусто для расклада без вопроса и
     * пока гадание не завершено.
     */
    public Optional<String> currentQuestion() {
        if (!hasCompletedReading()) {
            return Optional.empty();
        }
        return currentSession.question();
    }

    /**
     * Отменяет текущее незавершённое гадание без сброса колод: останавливает
     * печать, анимации и звук перемешивания, очищает сцену и тексты, возвращает
     * приветствие Оракула и сохраняет активную колоду и израсходованные карты.
     */
    public boolean cancelActiveReading() {
        return runReadingOperation("Не удалось отменить гадание", () -> {
            if (!hasActiveReading()) {
                return false;
            }
            clearInteractionForReset();
            finishResetToWelcome();
            return true;
        });
    }

    private void clearInteractionForReset() {
        soundEffects.stopCardShuffle();
        interactionGeneration++;
        currentSession = null;
        pendingCardReveal = null;
        isQuestionPromptAccepted = false;
        positionBySlot.clear();
        yesNoPositionBySlot.clear();
        currentSpeech = List.of();
        if (tarot != null) {
            tarot.clear();
        }
        clearTypewriters();
        actions.clearQuestionInput();
        actions.refreshQuestionPrompt();
        actions.refreshReadingExportAvailability();
    }

    private void finishResetToWelcome() {
        actions.refreshDeckCounter(activeDeck);
        welcome();
        if (oracle != null) {
            oracle.reset();
        }
    }

    void skipActiveTypewriters() {
        boolean hasSkippedAny = false;
        boolean hasSkippedRun;
        do {
            boolean hasSkippedChat = skipIfTyping(chatTypewriter);
            boolean hasSkippedCard = skipIfTyping(cardTypewriter);
            boolean hasSkippedPrediction = skipIfTyping(predictionTypewriter);
            hasSkippedRun = hasSkippedChat || hasSkippedCard || hasSkippedPrediction;
            hasSkippedAny = hasSkippedAny || hasSkippedRun;
        } while (hasSkippedRun);
        if (hasSkippedAny) {
            blipSpeaker.reset();
        }
    }

    DeckKind activeDeck() {
        return activeDeck;
    }

    boolean questionPromptAccepted() {
        return isQuestionPromptAccepted;
    }

    /**
     * Включает или выключает blip-речь Оракула; выключение сразу сбрасывает
     * ритм и останавливает звучащий blip.
     */
    void setOracleSpeechEnabled(boolean enabled) {
        blipSpeaker.setEnabled(enabled);
    }

    /**
     * Идёт ли сейчас печать любой из трёх текстовых машин (реплика Оракула,
     * название карты или предсказание).
     */
    boolean isTyping() {
        return chatTypewriter.isTyping() || cardTypewriter.isTyping() || predictionTypewriter.isTyping();
    }

    /**
     * Показывает короткую реакцию объекта сцены в существующем речевом облаке
     * с печатью, blip-речью и таймером скрытия. Обычная реплика сценария
     * уступает место реакции до следующей реплики Оракула.
     */
    void showInteractionReaction(OracleReaction reaction, String text) {
        Objects.requireNonNull(reaction, "reaction");
        Objects.requireNonNull(text, "text");
        currentSpeech = List.of();
        activeReaction = reaction;
        blipSpeaker.reset();
        speechBubble.beginSpeech(text);
        chatTypewriter.type(text, speechBubble::completeSpeech);
    }

    /**
     * Применяет новый интервал печати ко всем трём печатным машинам, включая
     * активные: идущая печать продолжается с новым темпом без сброса прогресса.
     */
    void setTypingFrameMillis(long frameMillis) {
        chatTypewriter.setFrameMillis(frameMillis);
        cardTypewriter.setFrameMillis(frameMillis);
        predictionTypewriter.setFrameMillis(frameMillis);
    }

    private void updateChatForLanguage(boolean wasChatTyping) {
        String chatText = renderCurrentChatText();
        if (chatText == null) {
            chatText = "";
        }
        speechBubble.setText(chatText);
        if (chatText.isEmpty()) {
            speechBubble.hideImmediately();
        } else if (wasChatTyping) {
            speechBubble.completeSpeech();
        }
    }

    private String renderCardText() {
        if (currentSession == null) {
            return "";
        }
        return currentSession
            .drawnCards()
            .stream()
            .map(tarotService::cardName)
            .collect(Collectors.joining(CARDS_TEXT_SEPARATOR));
    }

    private void updatePredictionForLanguage() {
        if (currentSession == null) {
            return;
        }
        String predictionText = currentSession.hasCompletedReading() ? currentSession.complete().prediction() : "";
        predictionArea.setText(predictionText);
    }

    private void updatePositionLabelsForLanguage() {
        if (tarot == null) {
            return;
        }
        for (Map.Entry<Integer, SpreadPosition> entry : positionBySlot.entrySet()) {
            tarot.updatePositionLabel(
                    entry.getKey(),
                    oracleTextService.positionLabel(messages.language(), entry.getValue())
            );
        }
        for (Map.Entry<Integer, YesNoPosition> entry : yesNoPositionBySlot.entrySet()) {
            tarot.updatePositionLabel(entry.getKey(), yesNoPositionLabel(messages.language(), entry.getValue()));
        }
    }

    private String yesNoPositionLabel(InterfaceLanguage language, YesNoPosition position) {
        return position.label(tarotService.yesNoLabels(language));
    }

    private void onChatTypingTick() {
        if (oracle != null) {
            oracle.speak();
        }
        blipSpeaker.onTypedCharacter();
    }

    private String renderCurrentChatText() {
        if (activeReaction != null) {
            return messages.interactionReaction(activeReaction.subject(), activeReaction.variantIndex());
        }
        return currentSpeech.isEmpty() ? "" : renderSpeech(currentSpeech);
    }

    private void startOracleSpeech(List<SpeechPart> speechParts) {
        currentSpeech = List.copyOf(Objects.requireNonNull(speechParts, "speechParts"));
        activeReaction = null;
        blipSpeaker.reset();
        String speechText = renderSpeech(currentSpeech);
        speechBubble.beginSpeech(speechText);
        chatTypewriter.type(speechText, speechBubble::completeSpeech);
    }

    private void clearTypewriters() {
        chatTypewriter.clear();
        activeReaction = null;
        speechBubble.hideImmediately();
        cardTypewriter.clear();
        predictionTypewriter.clear();
        blipSpeaker.reset();
    }

    private void cancelActiveTypewriters() {
        chatTypewriter.cancel();
        cardTypewriter.cancel();
        predictionTypewriter.cancel();
    }

    private boolean skipIfTyping(Typewriter typewriter) {
        if (!typewriter.isTyping()) {
            return false;
        }
        typewriter.skip();
        return true;
    }

    private void markNameFinished(PendingCardReveal pendingReveal) {
        if (!isStaleInteraction(pendingReveal.session(), pendingReveal.sessionGeneration())) {
            pendingReveal.revealCoordinator().markNameFinished();
        }
    }

    private void selectActiveDeck(DeckKind deckKind) {
        activeDeck = Objects.requireNonNull(deckKind, "deckKind");
        actions.onActiveDeckChanged(activeDeck);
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
        PendingCardReveal pendingReveal =
                new PendingCardReveal(session, sessionGeneration, slotIndex, positionIndex, revealCoordinator);
        pendingCardReveal = pendingReveal;
        startCardReveal(session, sessionGeneration, slotIndex, drawnCard, revealCoordinator);
        appendDrawnCardName(pendingReveal, drawnCard);
    }

    private void updateChatPromptAfterDraw(SpreadSession session) {
        chatTypewriter.cancel();
        if (session.isComplete()) {
            chatTypewriter.clear();
            speechBubble.hideImmediately();
            currentSpeech = List.of();
            activeReaction = null;
            blipSpeaker.reset();
        } else if (isYesNo(session)) {
            startOracleSpeech(List.of(pickSpeechPart(SpeechKind.DRAW_PROMPT, null)));
        } else {
            SpreadPosition nextPosition = SpreadPosition.byIndex(session.nextPositionIndex());
            startOracleSpeech(List.of(pickSpeechPart(SpeechKind.POSITION_PROMPT, nextPosition)));
        }
    }

    private SpeechPart selectFirstPrompt(ReadingId readingId, int cardCount) {
        boolean usesSpreadPositions = readingId != ReadingId.YES_NO && cardCount > SpreadSize.ONE.count();
        return usesSpreadPositions
                ? pickSpeechPart(SpeechKind.POSITION_PROMPT, SpreadPosition.PAST)
                : pickSpeechPart(SpeechKind.DRAW_PROMPT, null);
    }

    private void presentSession(SpreadSession session, int cardCount, SpeechPart firstPrompt) {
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

    private void dealAndPrompt(SpreadSession session, int cardCount, SpeechPart firstPrompt) {
        if (tarot != null) {
            tarot.dealFaceDown(cardCount);
        }
        List<SpeechPart> speechParts = new ArrayList<>();
        if (session.hasAutoShuffled()) {
            speechParts.add(pickSpeechPart(SpeechKind.RESHUFFLE, null));
        }
        speechParts.add(firstPrompt);
        startOracleSpeech(speechParts);
    }

    private void beginNewInteraction() {
        interactionGeneration++;
        currentSession = null;
        pendingCardReveal = null;
        positionBySlot.clear();
        yesNoPositionBySlot.clear();
        soundEffects.stopCardShuffle();
        chatTypewriter.clear();
        speechBubble.hideImmediately();
        currentSpeech = List.of();
        activeReaction = null;
        blipSpeaker.reset();
        cardTypewriter.clear();
        predictionTypewriter.clear();
        actions.refreshReadingExportAvailability();
    }

    private void completeReveal(SpreadSession session, long sessionGeneration, int slotIndex, int positionIndex) {
        if (isStaleInteraction(session, sessionGeneration)) {
            return;
        }
        PendingCardReveal pendingReveal = pendingCardReveal;
        if (pendingReveal != null && pendingReveal.session() == session && pendingReveal.slotIndex() == slotIndex) {
            pendingCardReveal = null;
        }
        if (tarot != null) {
            tarot.finishReveal();
            if (isYesNo(session)) {
                YesNoPosition position = YesNoPosition.fromIndex(positionIndex);
                yesNoPositionBySlot.put(slotIndex, position);
                tarot.showPositionLabel(slotIndex, yesNoPositionLabel(messages.language(), position));
            } else if (session.totalPositions() == SpreadSize.THREE.count()) {
                SpreadPosition position = SpreadPosition.byIndex(positionIndex);
                positionBySlot.put(slotIndex, position);
                tarot.showPositionLabel(slotIndex, oracleTextService.positionLabel(messages.language(), position));
            }
        }
        if (session.isComplete()) {
            completeReading(session);
        }
    }

    private void completeReading(SpreadSession session) {
        runReadingOperation("Не удалось завершить гадание", () -> {
            Reading reading = session.complete();
            recordCompletedReading(session, reading);
            if (oracle != null) {
                oracle.vision();
            }
            soundEffects.playPredictionReveal();
            startOracleSpeech(List.of(pickSpeechPart(SpeechKind.INTRO, null)));
            predictionTypewriter.type(reading.prediction(), null);
            actions.refreshReadingExportAvailability();
        });
    }

    private static void runReadingOperation(String safeMessage, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException exception) {
            AppLog.errorRedacted(AppLog.COMPONENT_READING, safeMessage, exception);
            throw exception;
        }
    }

    private static boolean runReadingOperation(String safeMessage, BooleanSupplier operation) {
        try {
            return operation.getAsBoolean();
        } catch (RuntimeException exception) {
            AppLog.errorRedacted(AppLog.COMPONENT_READING, safeMessage, exception);
            throw exception;
        }
    }

    private void recordCompletedReading(SpreadSession session, Reading reading) {
        ReadingKind kind = session.isQuestion() ? ReadingKind.QUESTION : ReadingKind.SPREAD;
        SpreadSize spreadSize = session.totalPositions() == SpreadSize.THREE.count() ? SpreadSize.THREE : SpreadSize.ONE;
        try {
            historyService.recordCompletedReading(
                    kind,
                    session.deckKind(),
                    spreadSize,
                    session.question(),
                    reading,
                    messages.language(),
                    session.readingId()
            );
        } catch (RuntimeException exception) {
            // Ошибка сохранения истории не должна прерывать завершённое гадание.
            AppLog.errorRedacted(
                    AppLog.COMPONENT_HISTORY,
                    "Не удалось сохранить завершённое гадание в историю",
                    exception
            );
        }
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

    private void appendDrawnCardName(PendingCardReveal pendingReveal, Card drawnCard) {
        String cardName = tarotService.cardName(drawnCard);
        String namePrefix = pendingReveal.positionIndex() == SpreadPosition.PAST.index() ? "" : CARDS_TEXT_SEPARATOR;
        cardTypewriter.append(namePrefix + cardName, () -> markNameFinished(pendingReveal));
    }

    private static boolean isYesNo(SpreadSession session) {
        return ReadingId.YES_NO.equals(session.readingId().orElse(null));
    }

    private boolean isStaleInteraction(SpreadSession session, long sessionGeneration) {
        return sessionGeneration != interactionGeneration || currentSession != session;
    }

    private SpeechPart pickSpeechPart(SpeechKind kind, SpreadPosition position) {
        OracleTextVariants variants = oracleTextService.variants(messages.language());
        int variantCount = switch (kind) {
            case WELCOME -> variants.welcome().size();
            case INTRO -> variants.intro().size();
            case DRAW_PROMPT -> variants.drawPrompt().size();
            case POSITION_PROMPT -> variants.promptsForPosition(position).size();
            case RESHUFFLE -> variants.reshufflePhrase().size();
        };
        return new SpeechPart(kind, position, oracleTextService.pickVariantIndex(variantCount));
    }

    private String renderSpeech(List<SpeechPart> speechParts) {
        InterfaceLanguage language = messages.language();
        return speechParts
            .stream()
            .map(part -> renderSpeechPart(part, language))
            .collect(Collectors.joining(RESHUFFLE_PROMPT_SEPARATOR));
    }

    private String renderSpeechPart(SpeechPart part, InterfaceLanguage language) {
        String template = switch (part.kind()) {
            case WELCOME -> oracleTextService.welcome(language, part.variantIndex());
            case INTRO -> oracleTextService.intro(language, part.variantIndex());
            case DRAW_PROMPT -> oracleTextService.drawPrompt(language, part.variantIndex());
            case POSITION_PROMPT -> oracleTextService.positionPrompt(language, part.position(), part.variantIndex());
            case RESHUFFLE -> oracleTextService.reshufflePhrase(language, part.variantIndex());
        };
        return messages.applyUserName(template);
    }
}
