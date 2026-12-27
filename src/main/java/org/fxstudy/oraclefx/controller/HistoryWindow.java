package org.fxstudy.oraclefx.controller;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryEntry;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryView;
import org.fxstudy.oraclefx.logic.service.history.ReadingKind;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.magic.KeyboardNavigationService;

/**
 * Модальное окно истории гаданий с владельцем — главным окном: список
 * завершённых гаданий (новые сверху), панель деталей выбранной записи на
 * текущем языке и пустое состояние. Классическая клавиатурная навигация без
 * магических кнопок, закрытие кнопкой и клавишей «назад» (ESC).
 */
public final class HistoryWindow {
    public static final String ROOT_ID = "history-window-root";
    public static final String HEADER_ID = "history-window-title";
    public static final String CLOSE_BUTTON_ID = "history-close-button";
    public static final String LIST_ID = "history-list";
    public static final String DETAILS_ID = "history-details";
    public static final String DETAILS_DATE_ID = "history-details-date";
    public static final String DETAILS_QUESTION_ID = "history-details-question";
    public static final String DETAILS_CARDS_ID = "history-details-cards";
    public static final String DETAILS_PREDICTION_ID = "history-details-prediction";
    public static final String EMPTY_ID = "history-empty";
    public static final String EMPTY_LABEL_ID = "history-empty-label";
    public static final String ENTRY_ID_PREFIX = "history-entry-";
    private static final String WINDOW_STYLE_CLASS = "settings-window-root";
    private static final String HISTORY_WINDOW_STYLE_CLASS = "history-window-root";
    private static final String HEADER_BAR_STYLE_CLASS = "settings-window-header-bar";
    private static final String HEADER_STYLE_CLASS = "settings-window-header";
    private static final String CLOSE_BUTTON_STYLE_CLASS = "settings-window-close-button";
    private static final String CLOSE_ICON_STYLE_CLASS = "settings-window-close-icon";
    private static final String BODY_STYLE_CLASS = "history-body";
    private static final String LIST_PANE_STYLE_CLASS = "history-list-pane";
    private static final String LIST_STYLE_CLASS = "history-list";
    private static final String SCROLL_STYLE_CLASS = "history-scroll";
    private static final String ENTRY_STYLE_CLASS = "history-entry";
    private static final String SELECTED_STYLE_CLASS = "selected";
    private static final String DETAILS_PANE_STYLE_CLASS = "history-details-pane";
    private static final String DETAILS_STYLE_CLASS = "history-details";
    private static final String DETAIL_CAPTION_STYLE_CLASS = "history-details-caption";
    private static final String DETAIL_VALUE_STYLE_CLASS = "history-details-value";
    private static final String EMPTY_STYLE_CLASS = "history-empty";
    private static final String EMPTY_LABEL_STYLE_CLASS = "history-empty-label";
    private static final double WINDOW_WIDTH = 840.0;
    private static final double WINDOW_HEIGHT = 620.0;
    private static final double MIN_WINDOW_WIDTH = 680.0;
    private static final double MIN_WINDOW_HEIGHT = 440.0;
    private static final double LIST_PANE_WIDTH = 270.0;
    private static final double LIST_PANE_MIN_WIDTH = 230.0;
    private static final double LIST_PANE_MAX_WIDTH = 300.0;
    private static final double CLOSE_BUTTON_DIAMETER = 32.0;
    private static final double CLOSE_ICON_ARM_RADIUS = 6.0;
    private static final double CLOSE_ICON_STROKE_WIDTH = 2.2;
    private static final int SHORT_TITLE_LIMIT = 44;
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT).withZone(ZoneId.systemDefault());
    private final ReadingHistoryService historyService;
    private final TarotService tarotService;
    private final Supplier<KeyBindings> keyBindingsSupplier;
    private final Stage stage;
    private final Scene scene;
    private final VBox root;
    private final Label headerLabel;
    private final Button closeButton;
    private final HBox entriesPane;
    private final VBox entriesList;
    private final VBox emptyPane;
    private final Label emptyLabel;
    private final VBox detailsPanel;
    private final Label dateCaption;
    private final Label dateValue;
    private final VBox questionBlock;
    private final Label questionCaption;
    private final Label questionValue;
    private final Label cardsCaption;
    private final Label cardsValue;
    private final Label predictionCaption;
    private final Label predictionValue;
    private final List<Button> entryButtons = new ArrayList<>();
    private Messages messages;
    private ReadingHistoryEntry selectedEntry;
    private boolean ownerInitialized;
    private boolean positionInitialized;
    private double dragOffsetX;
    private double dragOffsetY;
    private Runnable onHidden = () -> {};

    HistoryWindow(
            ReadingHistoryService historyService,
            TarotService tarotService,
            Messages initialMessages,
            Supplier<KeyBindings> keyBindingsSupplier
    ) {
        this.historyService = Objects.requireNonNull(historyService, "historyService");
        this.tarotService = Objects.requireNonNull(tarotService, "tarotService");
        this.messages = Objects.requireNonNull(initialMessages, "initialMessages");
        this.keyBindingsSupplier = Objects.requireNonNull(keyBindingsSupplier, "keyBindingsSupplier");
        root = new VBox();
        root.setId(ROOT_ID);
        root.getStyleClass().addAll(WINDOW_STYLE_CLASS, HISTORY_WINDOW_STYLE_CLASS);
        headerLabel = new Label();
        headerLabel.setId(HEADER_ID);
        headerLabel.getStyleClass().add(HEADER_STYLE_CLASS);
        headerLabel.setMaxWidth(Double.MAX_VALUE);
        headerLabel.setAlignment(Pos.CENTER);
        closeButton = new Button();
        closeButton.setId(CLOSE_BUTTON_ID);
        closeButton.getStyleClass().add(CLOSE_BUTTON_STYLE_CLASS);
        closeButton.setGraphic(createCloseIcon());
        closeButton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        closeButton.setFocusTraversable(true);
        closeButton.setMinSize(CLOSE_BUTTON_DIAMETER, CLOSE_BUTTON_DIAMETER);
        closeButton.setPrefSize(CLOSE_BUTTON_DIAMETER, CLOSE_BUTTON_DIAMETER);
        closeButton.setOnAction(event -> hide());
        AppCursors.applyInteractiveCursor(closeButton);
        StackPane headerBar = new StackPane(headerLabel, closeButton);
        headerBar.getStyleClass().add(HEADER_BAR_STYLE_CLASS);
        headerBar.setAlignment(Pos.CENTER);
        StackPane.setAlignment(headerLabel, Pos.CENTER);
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        headerBar.setOnMousePressed(this::handleHeaderMousePressed);
        headerBar.setOnMouseDragged(this::handleHeaderMouseDragged);
        entriesList = new VBox();
        entriesList.setId(LIST_ID);
        entriesList.getStyleClass().add(LIST_STYLE_CLASS);
        ScrollPane listScroll = new ScrollPane(entriesList);
        listScroll.getStyleClass().add(SCROLL_STYLE_CLASS);
        listScroll.setFitToWidth(true);
        listScroll.setFitToHeight(true);
        listScroll.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        listScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        listScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(listScroll, Priority.ALWAYS);
        VBox listPane = new VBox(listScroll);
        listPane.getStyleClass().add(LIST_PANE_STYLE_CLASS);
        listPane.setMinWidth(LIST_PANE_MIN_WIDTH);
        listPane.setPrefWidth(LIST_PANE_WIDTH);
        listPane.setMaxWidth(LIST_PANE_MAX_WIDTH);
        listPane.setMaxHeight(Double.MAX_VALUE);
        dateCaption = createCaption();
        dateValue = createValue(DETAILS_DATE_ID);
        questionCaption = createCaption();
        questionValue = createValue(DETAILS_QUESTION_ID);
        questionBlock = new VBox(2.0, questionCaption, questionValue);
        questionBlock.getStyleClass().add("history-details-block");
        cardsCaption = createCaption();
        cardsValue = createValue(DETAILS_CARDS_ID);
        predictionCaption = createCaption();
        predictionValue = createValue(DETAILS_PREDICTION_ID);
        detailsPanel = new VBox(
                10.0,
                dateCaption,
                dateValue,
                questionBlock,
                cardsCaption,
                cardsValue,
                predictionCaption,
                predictionValue
        );
        detailsPanel.setId(DETAILS_ID);
        detailsPanel.getStyleClass().add(DETAILS_STYLE_CLASS);
        ScrollPane detailsScroll = new ScrollPane(detailsPanel);
        detailsScroll.getStyleClass().addAll(SCROLL_STYLE_CLASS, DETAILS_PANE_STYLE_CLASS);
        detailsScroll.setFitToWidth(true);
        detailsScroll.setFitToHeight(true);
        detailsScroll.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        detailsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        detailsScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        HBox.setHgrow(detailsScroll, Priority.ALWAYS);
        entriesPane = new HBox(14.0, listPane, detailsScroll);
        entriesPane.getStyleClass().add(BODY_STYLE_CLASS);
        entriesPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        emptyLabel = new Label();
        emptyLabel.setId(EMPTY_LABEL_ID);
        emptyLabel.getStyleClass().add(EMPTY_LABEL_STYLE_CLASS);
        emptyLabel.setWrapText(true);
        emptyLabel.setMaxWidth(420.0);
        emptyLabel.setAlignment(Pos.CENTER);
        emptyPane = new VBox(emptyLabel);
        emptyPane.setId(EMPTY_ID);
        emptyPane.getStyleClass().add(EMPTY_STYLE_CLASS);
        emptyPane.setAlignment(Pos.CENTER);
        emptyPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox body = new VBox(entriesPane, emptyPane);
        VBox.setVgrow(entriesPane, Priority.ALWAYS);
        VBox.setVgrow(emptyPane, Priority.ALWAYS);
        VBox.setVgrow(body, Priority.ALWAYS);
        root.getChildren().addAll(headerBar, body);
        scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        AppCursors.applyDefaultCursor(scene);
        new KeyboardNavigationService(scene, keyBindingsSupplier, slotIndex -> false, this::focusTargets, this::handleBack, node -> false, event -> false);
        stage = new Stage(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.setWidth(WINDOW_WIDTH);
        stage.setHeight(WINDOW_HEIGHT);
        stage.setMinWidth(MIN_WINDOW_WIDTH);
        stage.setMinHeight(MIN_WINDOW_HEIGHT);
        stage.setOnCloseRequest(event -> hide());
        refresh(messages);
    }

    public void show(Window owner) {
        Objects.requireNonNull(owner, "owner");
        if (!ownerInitialized) {
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
            ownerInitialized = true;
        }
        copyOwnerStylesheets(owner);
        selectedEntry = null;
        refresh(messages);
        if (!stage.isShowing()) {
            if (!positionInitialized) {
                centerOnOwner(owner);
                positionInitialized = true;
            }
            stage.show();
            stage.toFront();
            root.applyCss();
            root.layout();
            focusInitialTarget();
        } else {
            stage.toFront();
        }
    }

    public void hide() {
        if (stage.isShowing()) {
            stage.hide();
            onHidden.run();
        }
    }

    public void close() {
        hide();
    }

    void setOnHidden(Runnable listener) {
        onHidden = Objects.requireNonNull(listener, "listener");
    }

    public boolean isShowing() {
        return stage.isShowing();
    }

    public Stage stage() {
        return stage;
    }

    public Scene scene() {
        return scene;
    }

    public List<Button> entryButtons() {
        return List.copyOf(entryButtons);
    }

    public ReadingHistoryEntry selectedEntry() {
        return selectedEntry;
    }

    public Node findNodeById(String nodeId) {
        Objects.requireNonNull(nodeId, "nodeId");
        return root.lookup("#" + nodeId);
    }

    /**
     * Применяет язык интерфейса к заголовкам, пустому состоянию и списку записей.
     */
    public void refresh(Messages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
        stage.setTitle(messages.historyWindowTitle());
        headerLabel.setText(messages.historyWindowTitle());
        closeButton.setAccessibleText(messages.historyCloseLabel());
        closeButton.setTooltip(new Tooltip(messages.historyCloseLabel()));
        dateCaption.setText(messages.historyDateLabel());
        questionCaption.setText(messages.historyQuestionLabel());
        cardsCaption.setText(messages.historyCardsLabel());
        predictionCaption.setText(messages.historyPredictionLabel());
        emptyLabel.setText(messages.historyEmptyLabel());
        rebuildEntries();
        if (stage.isShowing()) {
            root.applyCss();
            root.layout();
        }
    }

    private void rebuildEntries() {
        List<ReadingHistoryEntry> entries = historyService.entries();
        ReadingHistoryEntry previousSelected = selectedEntry;
        entryButtons.clear();
        entriesList.getChildren().clear();
        if (entries.isEmpty()) {
            selectedEntry = null;
            entriesPane.setVisible(false);
            entriesPane.setManaged(false);
            emptyPane.setVisible(true);
            emptyPane.setManaged(true);
            if (stage.isShowing() && closeButton.getScene() != null) {
                closeButton.requestFocus();
            }
            return;
        }
        entriesPane.setVisible(true);
        entriesPane.setManaged(true);
        emptyPane.setVisible(false);
        emptyPane.setManaged(false);
        int selectedIndex = 0;
        if (previousSelected != null) {
            int previousIndex = entries.indexOf(previousSelected);
            if (previousIndex >= 0) {
                selectedIndex = previousIndex;
            }
        }
        for (int entryIndex = 0; entryIndex < entries.size(); entryIndex++) {
            ReadingHistoryEntry entry = entries.get(entryIndex);
            Button item = new Button(entryListText(entry));
            item.setId(ENTRY_ID_PREFIX + entryIndex);
            item.getStyleClass().add(ENTRY_STYLE_CLASS);
            item.setMaxWidth(Double.MAX_VALUE);
            item.setAlignment(Pos.CENTER_LEFT);
            item.setTooltip(new Tooltip(entryTooltipText(entry)));
            AppCursors.applyInteractiveCursor(item);
            item.setOnAction(event -> selectEntry(entry, item));
            item
                .focusedProperty()
                .addListener((observable, wasFocused, isFocused) -> {
                    if (isFocused && stage.isShowing() && entryButtons.contains(item)) {
                        selectEntry(entry, item);
                    }
                });
            item.setUserData(entry);
            entryButtons.add(item);
            entriesList.getChildren().add(item);
        }
        selectEntry(entries.get(selectedIndex), entryButtons.get(selectedIndex));
    }

    private void selectEntry(ReadingHistoryEntry entry, Button source) {
        selectedEntry = entry;
        for (Button button : entryButtons) {
            if (button == source) {
                if (!button.getStyleClass().contains(SELECTED_STYLE_CLASS)) {
                    button.getStyleClass().add(SELECTED_STYLE_CLASS);
                }
            } else {
                button.getStyleClass().remove(SELECTED_STYLE_CLASS);
            }
        }
        updateDetails(entry);
    }

    private void updateDetails(ReadingHistoryEntry entry) {
        dateValue.setText(formatTimestamp(entry.timestamp()));
        if (entry.question().isPresent()) {
            questionBlock.setVisible(true);
            questionBlock.setManaged(true);
            questionValue.setText(entry.question().get());
        } else {
            questionBlock.setVisible(false);
            questionBlock.setManaged(false);
            questionValue.setText("");
        }
        ReadingHistoryView view = historyService.viewOf(entry, tarotService, messages);
        cardsValue.setText(view.cardsText());
        predictionValue.setText(view.prediction());
    }

    private String entryListText(ReadingHistoryEntry entry) {
        String timestamp = formatTimestamp(entry.timestamp());
        return timestamp + " · " + shorten(entryTitle(entry), SHORT_TITLE_LIMIT);
    }

    private String entryTooltipText(ReadingHistoryEntry entry) {
        String timestamp = formatTimestamp(entry.timestamp());
        return timestamp + "\n" + entryTitle(entry);
    }

    private String entryTitle(ReadingHistoryEntry entry) {
        if (entry.kind() == ReadingKind.QUESTION) {
            return entry.question().orElse("");
        }
        if (entry.readingId().isPresent()) {
            return messages.historyReadingTitle(entry.readingId().get(), entry.deckKind());
        }
        return messages.historySpreadTitle(entry.deckKind(), entry.spreadSize());
    }

    private List<Node> focusTargets() {
        List<Node> targets = new ArrayList<>(entryButtons);
        targets.add(closeButton);
        return List.copyOf(targets);
    }

    private boolean handleBack() {
        hide();
        return true;
    }

    private void focusInitialTarget() {
        if (entryButtons.isEmpty()) {
            if (closeButton.getScene() != null) {
                closeButton.requestFocus();
            }
            return;
        }
        int selectedIndex = 0;
        if (selectedEntry != null) {
            for (int buttonIndex = 0; buttonIndex < entryButtons.size(); buttonIndex++) {
                if (entryButtons.get(buttonIndex).getUserData() == selectedEntry) {
                    selectedIndex = buttonIndex;
                    break;
                }
            }
        }
        int targetIndex = selectedIndex;
        Button targetButton = entryButtons.get(targetIndex);
        targetButton.requestFocus();
        Platform.runLater(() -> {
            if (stage.isShowing() && entryButtons.contains(targetButton)) {
                targetButton.requestFocus();
                if (targetButton.getUserData() instanceof ReadingHistoryEntry entry) {
                    selectEntry(entry, targetButton);
                }
            }
        });
    }

    private Label createCaption() {
        Label caption = new Label();
        caption.getStyleClass().add(DETAIL_CAPTION_STYLE_CLASS);
        caption.setMaxWidth(Double.MAX_VALUE);
        return caption;
    }

    private Label createValue(String valueId) {
        Label value = new Label();
        value.setId(valueId);
        value.getStyleClass().add(DETAIL_VALUE_STYLE_CLASS);
        value.setWrapText(true);
        value.setMaxWidth(Double.MAX_VALUE);
        return value;
    }

    private void copyOwnerStylesheets(Window owner) {
        if (owner.getScene() == null) {
            return;
        }
        for (String stylesheet : owner.getScene().getStylesheets()) {
            if (!scene.getStylesheets().contains(stylesheet)) {
                scene.getStylesheets().add(stylesheet);
            }
        }
    }

    private void centerOnOwner(Window owner) {
        double ownerX = owner.getX();
        double ownerY = owner.getY();
        double ownerWidth = owner.getWidth();
        double ownerHeight = owner.getHeight();
        if (ownerWidth <= 0.0 || ownerHeight <= 0.0) {
            stage.centerOnScreen();
            return;
        }
        stage.setX(ownerX + (ownerWidth - stage.getWidth()) * 0.5);
        stage.setY(ownerY + (ownerHeight - stage.getHeight()) * 0.5);
    }

    private void handleHeaderMousePressed(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || event.getTarget() == closeButton) {
            return;
        }
        dragOffsetX = stage.getX() - event.getScreenX();
        dragOffsetY = stage.getY() - event.getScreenY();
    }

    private void handleHeaderMouseDragged(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || !stage.isShowing()) {
            return;
        }
        stage.setX(event.getScreenX() + dragOffsetX);
        stage.setY(event.getScreenY() + dragOffsetY);
    }

    private static String formatTimestamp(Instant timestamp) {
        return TIMESTAMP_FORMATTER.format(timestamp);
    }

    private static String shorten(String text, int limit) {
        String normalized = text == null ? "" : text.strip();
        if (normalized.length() <= limit) {
            return normalized;
        }
        return normalized.substring(0, Math.max(0, limit - 1)).stripTrailing() + "…";
    }

    private static SVGPath createCloseIcon() {
        double armRadius = CLOSE_ICON_ARM_RADIUS;
        SVGPath icon = new SVGPath();
        icon.setContent(String.format(
                Locale.ROOT,
                "M %.2f %.2f L %.2f %.2f M %.2f %.2f L %.2f %.2f",
                -armRadius,
                -armRadius,
                armRadius,
                armRadius,
                armRadius,
                -armRadius,
                -armRadius,
                armRadius
        ));
        icon.getStyleClass().add(CLOSE_ICON_STYLE_CLASS);
        icon.setFill(Color.TRANSPARENT);
        icon.setStrokeWidth(CLOSE_ICON_STROKE_WIDTH);
        icon.setStrokeLineCap(StrokeLineCap.ROUND);
        icon.setStrokeLineJoin(StrokeLineJoin.ROUND);
        icon.setMouseTransparent(true);
        return icon;
    }
}
