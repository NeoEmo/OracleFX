package org.fxstudy.oraclefx.ui.internal;

import java.util.Objects;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.util.Duration;

/**
 * Постраничная прокрутка {@link ScrollPane} по клавишам {@code Page Up}/
 * {@code Page Down}: шаг почти равен высоте видимой области, а движение
 * анимируется с easing или выполняется мгновенно, если плавная прокрутка
 * отключена в настройках. Выбранный элемент при этом не меняется.
 */
public final class SmoothScroller {
    private static final double PAGE_OVERLAP_RATIO = 0.15;
    private static final Duration SCROLL_DURATION = Duration.millis(180.0);
    private static final double MIN_SCROLLABLE_HEIGHT = 1.0;
    private static final double TARGET_EPSILON = 0.0001;
    private final ScrollPane scrollPane;
    private Timeline timeline;
    private boolean smoothScrollEnabled;

    public SmoothScroller(ScrollPane scrollPane) {
        this(scrollPane, true);
    }

    public SmoothScroller(ScrollPane scrollPane, boolean smoothScrollEnabled) {
        this.scrollPane = Objects.requireNonNull(scrollPane, "scrollPane");
        this.smoothScrollEnabled = smoothScrollEnabled;
    }

    public void setSmoothScrollEnabled(boolean smoothScrollEnabled) {
        if (this.smoothScrollEnabled == smoothScrollEnabled) {
            return;
        }
        this.smoothScrollEnabled = smoothScrollEnabled;
        if (!smoothScrollEnabled) {
            stop();
        }
    }

    public boolean isSmoothScrollEnabled() {
        return smoothScrollEnabled;
    }

    public void scrollByPage(int pageDirection) {
        if (pageDirection == 0) {
            return;
        }
        Bounds viewportBounds = scrollPane.getViewportBounds();
        double viewportHeight = viewportBounds == null ? 0.0 : viewportBounds.getHeight();
        double contentHeight =
                scrollPane.getContent() == null ? 0.0 : scrollPane.getContent().getBoundsInLocal().getHeight();
        double scrollableHeight = contentHeight - viewportHeight;
        if (viewportHeight <= 0.0 || scrollableHeight <= MIN_SCROLLABLE_HEIGHT) {
            return;
        }
        double pagePixels = viewportHeight * (1.0 - PAGE_OVERLAP_RATIO);
        double currentValue = scrollPane.getVvalue();
        double deltaValue = Math.signum(pageDirection) * pagePixels / scrollableHeight;
        double targetValue = Math.clamp(currentValue + deltaValue, 0.0, 1.0);
        scrollTo(targetValue);
    }

    public void scrollToNode(Node node) {
        Objects.requireNonNull(node, "node");
        Node content = scrollPane.getContent();
        if (content == null || node.getScene() == null || content.getScene() != node.getScene()) {
            return;
        }
        Bounds viewportBounds = scrollPane.getViewportBounds();
        double viewportHeight = viewportBounds == null ? 0.0 : viewportBounds.getHeight();
        double contentHeight = content.getBoundsInLocal().getHeight();
        double scrollableHeight = contentHeight - viewportHeight;
        if (viewportHeight <= 0.0 || scrollableHeight <= MIN_SCROLLABLE_HEIGHT) {
            return;
        }
        Bounds nodeBounds = content.sceneToLocal(node.localToScene(node.getBoundsInLocal()));
        if (nodeBounds == null) {
            return;
        }
        double currentOffset = scrollPane.getVvalue() * scrollableHeight;
        double margin = Math.min(24.0, viewportHeight * 0.1);
        double nodeTop = nodeBounds.getMinY();
        double nodeBottom = nodeBounds.getMaxY();
        if (nodeTop >= currentOffset + margin && nodeBottom <= currentOffset + viewportHeight - margin) {
            return;
        }
        double targetOffset =
                nodeTop < currentOffset + margin ? nodeTop - margin * 2.0 : nodeBottom - viewportHeight + margin;
        scrollTo(Math.clamp(targetOffset / scrollableHeight, 0.0, 1.0));
    }

    public void stop() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }

    public void scrollToStart() {
        stop();
        scrollPane.setVvalue(0.0);
    }

    private void scrollTo(double targetValue) {
        stop();
        if (Math.abs(scrollPane.getVvalue() - targetValue) < TARGET_EPSILON) {
            return;
        }
        if (!smoothScrollEnabled) {
            scrollPane.setVvalue(targetValue);
            return;
        }
        timeline = new Timeline(
                new KeyFrame(
                        SCROLL_DURATION,
                        new KeyValue(scrollPane.vvalueProperty(), targetValue, Interpolator.EASE_BOTH)
                )
        );
        timeline.setOnFinished(event -> timeline = null);
        timeline.play();
    }
}
