package org.fxstudy.oraclefx.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.Duration;
import org.fxstudy.oraclefx.logic.All;
import org.fxstudy.oraclefx.logic.Major;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotDeck;
import org.fxstudy.oraclefx.ui.TarotView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TarotController {
    public TextArea chat;
    public TextArea prediction;
    public TextArea card;
    public Label ascii1;
    public TextField questionField;
    public Label ascii2;
    public Label ascii3;
    @FXML
    public OracleView oracle;
    @FXML
    public TarotView tarot;
    private String userQuestion;
    private boolean tarotUpdateScheduled = false;

    private List<String> welcomeLines;
    Timeline currentTimeLine;

    public void initialize() {
        try (InputStream is = getClass().getResourceAsStream("/org/fxstudy/oraclefx/TextOracle")) {
            welcomeLines = new BufferedReader(new InputStreamReader(Objects.requireNonNull(is))).lines().toList();
        } catch (NullPointerException | IOException e) {
            welcomeLines = List.of("Ошибка загрузки текста.");
        }
        welcome();
        wireOracle();
    }

    private void wireOracle() {
        if (oracle == null) {
            return;
        }
        chat.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                oracle.speak();
            }
        });
        card.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                oracle.speak();
            }
        });
        prediction.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                oracle.speak();
            }
        });
        for (Label ascii : List.of(ascii1, ascii2, ascii3)) {
            ascii.textProperty().addListener((obs, oldValue, newValue) -> {
                if (newValue != null && !newValue.isEmpty() && !newValue.equals(oldValue)) {
                    oracle.vision();
                }
                scheduleTarotUpdate();
            });
        }
    }

    /** Старая логика меняет ascii1..3 по очереди; склеиваем изменения в один вызов на пульсе JavaFX. */
    private void scheduleTarotUpdate() {
        if (tarot == null || tarotUpdateScheduled) {
            return;
        }
        tarotUpdateScheduled = true;
        Platform.runLater(() -> {
            tarotUpdateScheduled = false;
            updateTarot();
        });
    }

    private void updateTarot() {
        if (tarot == null) {
            return;
        }
        List<Integer> ids = new ArrayList<>();
        for (Label ascii : List.of(ascii1, ascii2, ascii3)) {
            int id = TarotDeck.idForArt(ascii.getText());
            if (id >= 0) {
                ids.add(id);
            }
        }
        tarot.show(ids);
    }

    private void animateText(TextArea target, String text, Runnable onFinished) {
        if (currentTimeLine != null) {
            currentTimeLine.stop();
        }
        target.clear();
        StringBuilder current = new StringBuilder();
        int[] index = {0};

        Timeline timeline = new Timeline();
        KeyFrame keyFrame = new KeyFrame(Duration.millis(50), event ->{
            if (index[0] < text.length()) {
                current.append(text.charAt(index[0]++));
                target.setText(current.toString());
                target.setScrollTop(Double.MAX_VALUE);
            } else {
                timeline.stop();
                if(onFinished != null) {
                    onFinished.run();
                }
            }
        });
        timeline.getKeyFrames().add(keyFrame);
        timeline.setCycleCount(Timeline.INDEFINITE);
        currentTimeLine = timeline;
        timeline.play();
    }

    private void animateIntro(Runnable onFinished) {
        String introText = welcomeLines.get(1);
        animateText(chat, introText, onFinished);
    }

    @FXML
    protected void welcome() {
        String welcomeTxt = welcomeLines.getFirst();

        chat.setEditable(false);
        animateText(chat,welcomeTxt, null);
    }

    @FXML
    protected void pressAll() {
        animateIntro(() -> {
            All all = new All();
            String cardText = all.getAllCard();
            String predictionText = all.getAllPrediction();
            ascii1.setText("");
            ascii2.setText(all.getAsciiArt());
            ascii3.setText("");
            animateText(card, cardText, () -> {
                animateText(prediction, predictionText, null);
            });
        });
    }

    @FXML
    protected void pressMajor() {
        animateIntro(() -> {
            Major major = new Major();
            String cardText = major.getMajorCard();
            String predictionText = major.getMajorPrediction();
            ascii1.setText("");
            ascii2.setText(major.getAsciiArt());
            ascii3.setText("");
            animateText(card, cardText, () -> {
                animateText(prediction, predictionText, null);
            });
        });
    }

    public void handleQuestion(ActionEvent event) {
        userQuestion = questionField.getText();
        questionField.clear();
        questionField.setPromptText("Вопрос принят");
        animateIntro(() -> {
            All all = new All();
            String cardText = all.getAllCard();
            String userPredictionText = "На вопрос \"" + userQuestion + "\" карты отвечают: " + all.getAllUserPrediction();

            ascii1.setText("");
            ascii2.setText(all.getAsciiArt());
            ascii3.setText("");
            animateText(card, cardText, () -> {
                animateText(prediction, userPredictionText, null);
            });
        });
    }

    @FXML
    protected void pressAllX3() {
        animateIntro(() -> {
            All all = new All();
            String cardsText = all.getAllCardsX3();
            String predictionText = all.getAllPredictionsX3();
            ascii1.setText(all.getAllAsciiX3(1));
            ascii2.setText(all.getAllAsciiX3(2));
            ascii3.setText(all.getAllAsciiX3(3));
            animateText(card, cardsText, () -> {
                animateText(prediction, predictionText, null);
            });
        });
    }

    @FXML
    protected void pressMajorX3() {
        animateIntro(() -> {
            Major major = new Major();
            String cardsText = major.getMajorCardsX3();
            String predictionsText = major.getMajorPredictionsX3();
            ascii1.setText(major.getMajorAsciiX3(1));
            ascii2.setText(major.getMajorAsciiX3(2));
            ascii3.setText(major.getMajorAsciiX3(3));
            animateText(card, cardsText, () -> {
                animateText(prediction, predictionsText, null);
            });
        });
    }
}