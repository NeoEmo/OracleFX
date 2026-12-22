package org.fxstudy.oraclefx.controller;

import java.util.function.Supplier;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.Duration;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.service.Messages;
import org.fxstudy.oraclefx.logic.service.OracleTextService;
import org.fxstudy.oraclefx.logic.service.TarotService;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotView;

public class TarotController {
    private static final int TYPING_FRAME_MILLIS = 50;
    public TextArea chat;
    public TextArea prediction;
    public TextArea card;
    public TextField questionField;
    @FXML
    public OracleView oracle;
    @FXML
    public TarotView tarot;
    private final TarotService tarotService = new TarotService();
    private OracleText oracleText;
    private Timeline activeTimeline;

    public void initialize() {
        oracleText = OracleTextService.load();
        welcome();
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
        presentReading(() -> tarotService.spread(DeckKind.FULL, SpreadSize.ONE));
    }

    @FXML
    protected void pressMajorArcanaOne() {
        presentReading(() -> tarotService.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE));
    }

    @FXML
    protected void pressFullThree() {
        presentReading(() -> tarotService.spread(DeckKind.FULL, SpreadSize.THREE));
    }

    @FXML
    protected void pressMajorArcanaThree() {
        presentReading(() -> tarotService.spread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE));
    }

    @FXML
    protected void pressResetDeck() {
        tarotService.resetDecks();
    }

    public void handleQuestion(ActionEvent event) {
        String questionText = questionField.getText();
        questionField.clear();
        questionField.setPromptText(Messages.questionPrompt());
        presentReading(() -> tarotService.ask(questionText));
    }
}
