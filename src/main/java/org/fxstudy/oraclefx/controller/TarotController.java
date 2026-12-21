package org.fxstudy.oraclefx.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.Duration;
import org.fxstudy.oraclefx.logic.Reading;
import org.fxstudy.oraclefx.logic.TarotService;
import org.fxstudy.oraclefx.logic.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.SpreadSize;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotView;

public class TarotController {
	public TextArea chat;
	public TextArea prediction;
	public TextArea card;
	public TextField questionField;
	@FXML
	public OracleView oracle;
	@FXML
	public TarotView tarot;
	private final TarotService tarotService = new TarotService();
	private List<String> welcomeLines;
	private Timeline currentTimeLine;

	public void initialize() {
		try (InputStream is = getClass().getResourceAsStream("/org/fxstudy/oraclefx/fixtures/TextOracle")) {
			welcomeLines = new BufferedReader(new InputStreamReader(Objects.requireNonNull(is)))
				.lines()
			 .toList();
		} catch (NullPointerException | IOException e) {
			welcomeLines = List.of("Ошибка загрузки текста.");
		}
		welcome();
	}

	private void animateText(TextArea target, String text, Runnable onFinished) {
		if (currentTimeLine != null) {
			currentTimeLine.stop();
		}
		target.clear();
		StringBuilder current = new StringBuilder();
		int[] index = {0};

		Timeline timeline = new Timeline();
		KeyFrame keyFrame = new KeyFrame(Duration.millis(50), event -> {
			if (index[0] < text.length()) {
				current.append(text.charAt(index[0]++));
				target.setText(current.toString());
				if (oracle != null) {
					oracle.speak();
				}
				target.setScrollTop(Double.MAX_VALUE);
			} else {
				timeline.stop();
				if (onFinished != null) {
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
		animateText(chat, welcomeTxt, null);
	}

	private void present(Supplier<Reading> action) {
		animateIntro(() -> {
			Reading reading = action.get();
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
		present(() -> tarotService.spread(DeckKind.FULL, SpreadSize.ONE));
	}

	@FXML
	protected void pressMajorArcanaOne() {
		present(() -> tarotService.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE));
	}

	@FXML
	protected void pressFullThree() {
		present(() -> tarotService.spread(DeckKind.FULL, SpreadSize.THREE));
	}

	@FXML
	protected void pressMajorArcanaThree() {
		present(() -> tarotService.spread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE));
	}

	@FXML
	protected void pressResetDeck() {
		tarotService.resetDecks();
	}

	public void handleQuestion(ActionEvent event) {
		String userQuestion = questionField.getText();
		questionField.clear();
		questionField.setPromptText("Вопрос принят");
		present(() -> tarotService.ask(userQuestion));
	}
}
