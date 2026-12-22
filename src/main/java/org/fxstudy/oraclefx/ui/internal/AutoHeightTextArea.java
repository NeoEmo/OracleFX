package org.fxstudy.oraclefx.ui.internal;

import javafx.application.Platform;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.TextArea;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;

/**
 * Подстраивает высоту {@link TextArea} под текст, шрифт, ширину и переносы,
 * отключая внутреннюю прокрутку.
 */
public final class AutoHeightTextArea {
    private static final double HEIGHT_SAFETY_MARGIN_PIXELS = 2.0;
    private static final double WIDTH_SAFETY_MARGIN_PIXELS = 1.0;
    private static final double HEIGHT_CHANGE_TOLERANCE_PIXELS = 0.5;
    private static final String EMPTY_TEXT_PLACEHOLDER = " ";
    private static final String SCROLL_PANE_SELECTOR = ".scroll-pane";
    private static final String CONTENT_SELECTOR = ".content";
    private final TextArea textArea;
    private final Text textMeasurement = new Text();
    private boolean isHeightUpdateScheduled;

    public AutoHeightTextArea(TextArea textArea) {
        this.textArea = textArea;
    }

    public void install() {
        textArea.setWrapText(true);
        textArea.setMinHeight(Region.USE_PREF_SIZE);
        textArea.setMaxHeight(Region.USE_PREF_SIZE);
        textArea.addEventFilter(ScrollEvent.SCROLL, Event::consume);
        textMeasurement.setTextOrigin(VPos.TOP);
        textMeasurement.setBoundsType(TextBoundsType.LOGICAL_VERTICAL_CENTER);
        textMeasurement.setLineSpacing(0.0);
        textArea
            .textProperty()
            .addListener((observable, oldText, newText) -> scheduleHeightUpdate());
        textArea
            .scrollTopProperty()
            .addListener((observable, oldScrollTop, newScrollTop) -> {
                if (newScrollTop.doubleValue() != 0.0) {
                    textArea.setScrollTop(0.0);
                }
            });
        textArea
            .widthProperty()
            .addListener((observable, oldWidth, newWidth) -> updateHeight());
        textArea
            .fontProperty()
            .addListener((observable, oldFont, newFont) -> scheduleHeightUpdate());
        textArea
            .skinProperty()
            .addListener((observable, oldSkin, newSkin) -> {
                configureScrollPane();
                scheduleHeightUpdate();
            });
        textArea
            .sceneProperty()
            .addListener((observable, oldScene, newScene) -> {
                if (newScene != null) {
                    configureScrollPane();
                    scheduleHeightUpdate();
                }
            });
        configureScrollPane();
        scheduleHeightUpdate();
    }

    private void scheduleHeightUpdate() {
        if (isHeightUpdateScheduled) {
            return;
        }
        isHeightUpdateScheduled = true;
        Platform.runLater(() -> {
            isHeightUpdateScheduled = false;
            updateHeight();
        });
    }

    private void configureScrollPane() {
        Node scrollPaneNode = textArea.lookup(SCROLL_PANE_SELECTOR);
        if (scrollPaneNode instanceof ScrollPane scrollPane) {
            scrollPane.setVbarPolicy(ScrollBarPolicy.NEVER);
            scrollPane.setHbarPolicy(ScrollBarPolicy.NEVER);
        }
    }

    private void updateHeight() {
        double availableWidth = textArea.getWidth();
        if (availableWidth <= 0.0) {
            return;
        }
        configureScrollPane();
        Insets textAreaInsets = textArea.getInsets();
        Insets contentInsets = contentInsets();
        Insets scrollPaneInsets = scrollPaneInsets();
        double wrappingWidth = availableWidth - textAreaInsets.getLeft() - textAreaInsets.getRight() - scrollPaneInsets.getLeft() - scrollPaneInsets.getRight() - contentInsets.getLeft() - contentInsets.getRight() - WIDTH_SAFETY_MARGIN_PIXELS;
        if (wrappingWidth <= 0.0) {
            return;
        }
        String text = textArea.getText();
        textMeasurement.setFont(textArea.getFont());
        textMeasurement.setWrappingWidth(wrappingWidth);
        textMeasurement.setText(text == null || text.isEmpty() ? EMPTY_TEXT_PLACEHOLDER : text);
        double textHeight = textMeasurement.getLayoutBounds().getHeight();
        double chromeHeight = textAreaInsets.getTop()
                + textAreaInsets.getBottom()
                + scrollPaneInsets.getTop()
                + scrollPaneInsets.getBottom()
                + contentInsets.getTop()
                + contentInsets.getBottom();
        double targetHeight = Math.ceil(textHeight + chromeHeight + HEIGHT_SAFETY_MARGIN_PIXELS);
        if (Math.abs(textArea.getPrefHeight() - targetHeight) > HEIGHT_CHANGE_TOLERANCE_PIXELS) {
            textArea.setPrefHeight(targetHeight);
        }
        textArea.setScrollTop(0.0);
    }

    private Insets contentInsets() {
        Node contentNode = textArea.lookup(CONTENT_SELECTOR);
        if (contentNode instanceof Region contentRegion) {
            return contentRegion.getInsets();
        }
        return Insets.EMPTY;
    }

    private Insets scrollPaneInsets() {
        Node scrollPaneNode = textArea.lookup(SCROLL_PANE_SELECTOR);
        if (scrollPaneNode instanceof Region scrollPaneRegion) {
            return scrollPaneRegion.getInsets();
        }
        return Insets.EMPTY;
    }
}
