package org.fxstudy.oraclefx.ui.internal;

import java.util.List;
import org.fxstudy.oraclefx.ui.internal.art.TarotCardRenderer;

/**
 * Чистая геометрия карточной сцены: зона раскладки, размеры колоды и
 * размещение 1–3 карт с учётом отступов, поворотов и z-порядка.
 */
public record CardSceneLayout(double width, double height) {
    public static final double CARD_ASPECT_RATIO = TarotCardRenderer.CARD_ASPECT_RATIO;
    public static final double AURA_VERTICAL_SCALE = 0.92;
    private static final double MAX_LEFT_INSET = 470.0;
    private static final double LEFT_INSET_WIDTH_RATIO = 0.44;
    private static final double ZONE_RIGHT_PADDING = 10.0;
    private static final double MIN_ZONE_WIDTH = 80.0;
    private static final double VERTICAL_CHROME = 64.0;
    private static final double MIN_AVAILABLE_HEIGHT = 140.0;
    private static final double CENTER_Y_RATIO = 0.47;
    private static final double AURA_RADIUS_WIDTH_RATIO = 0.62;
    private static final double AURA_RADIUS_HEIGHT_RATIO = 0.42;
    private static final double DECK_ZONE_WIDTH_RATIO = 0.5;
    private static final double DECK_AVAILABLE_HEIGHT_RATIO = 0.48;
    private static final double MIN_DECK_WIDTH = 84.0;
    private static final double MAX_DECK_WIDTH = 230.0;
    private static final double SINGLE_ZONE_WIDTH_RATIO = 0.72;
    private static final double SINGLE_AVAILABLE_HEIGHT_RATIO = 0.76;
    private static final double MIN_SINGLE_CARD_WIDTH = 90.0;
    private static final double MAX_SINGLE_CARD_WIDTH = 330.0;
    private static final double SINGLE_ROTATION_DEGREES = -2.5;
    private static final double PAIR_WIDTH_PADDING = 26.0;
    private static final double PAIR_WIDTH_DIVISOR = 2.16;
    private static final double PAIR_AVAILABLE_HEIGHT_RATIO = 0.72;
    private static final double MIN_PAIR_CARD_WIDTH = 80.0;
    private static final double MAX_PAIR_CARD_WIDTH = 285.0;
    private static final double PAIR_STEP_RATIO = 0.56;
    private static final double PAIR_VERTICAL_OFFSET = 6.0;
    private static final double PAIR_ROTATION_DEGREES = 4.5;
    private static final double TRIPLE_WIDTH_PADDING = 14.0;
    private static final double TRIPLE_WIDTH_DIVISOR = 2.84;
    private static final double TRIPLE_AVAILABLE_HEIGHT_RATIO = 0.66;
    private static final double MIN_TRIPLE_CARD_WIDTH = 74.0;
    private static final double MAX_TRIPLE_CARD_WIDTH = 208.0;
    private static final double TRIPLE_STEP_RATIO = 0.94;
    private static final double TRIPLE_SIDE_OFFSET_Y = 14.0;
    private static final double TRIPLE_CENTER_OFFSET_Y = -10.0;
    private static final double TRIPLE_SIDE_ROTATION_DEGREES = 7.0;
    private static final int TRIPLE_LEFT_Z_ORDER = 1;
    private static final int TRIPLE_RIGHT_Z_ORDER = 2;
    private static final int TRIPLE_CENTER_Z_ORDER = 3;
    private static final int TRIPLE_CARD_COUNT = 3;

    public double leftInset() {
        return Math.min(MAX_LEFT_INSET, width * LEFT_INSET_WIDTH_RATIO);
    }

    public double zoneWidth() {
        return zoneWidthFor(width);
    }

    public double centerX() {
        return leftInset() + zoneWidth() * 0.5;
    }

    public double availableHeight() {
        return availableHeightFor(height);
    }

    public double centerY() {
        return height * CENTER_Y_RATIO;
    }

    public double auraRadius() {
        return Math.max(zoneWidth() * AURA_RADIUS_WIDTH_RATIO, height * AURA_RADIUS_HEIGHT_RATIO);
    }

    public double defaultDeckWidth() {
        double safeWidth = Math.max(1.0, width);
        double safeHeight = Math.max(1.0, height);
        double deckZoneWidth = zoneWidthFor(safeWidth);
        double deckAvailableHeight = availableHeightFor(safeHeight);
        double cardWidth = Math.min(
                deckZoneWidth * DECK_ZONE_WIDTH_RATIO,
                deckAvailableHeight * DECK_AVAILABLE_HEIGHT_RATIO * CARD_ASPECT_RATIO
        );
        return Math.max(MIN_DECK_WIDTH, Math.min(cardWidth, MAX_DECK_WIDTH));
    }

    public List<SlotPlacement> placements(int cardCount, double dealStaggerSeconds) {
        if (cardCount == 1) {
            return List.of(singlePlacement(dealStaggerSeconds));
        }
        if (cardCount == 2) {
            return pairPlacements(dealStaggerSeconds);
        }
        return triplePlacements(dealStaggerSeconds);
    }

    private SlotPlacement singlePlacement(double dealStaggerSeconds) {
        double cardWidth = Math.min(
                zoneWidth() * SINGLE_ZONE_WIDTH_RATIO,
                availableHeight() * SINGLE_AVAILABLE_HEIGHT_RATIO * CARD_ASPECT_RATIO
        );
        double clampedWidth = Math.max(MIN_SINGLE_CARD_WIDTH, Math.min(cardWidth, MAX_SINGLE_CARD_WIDTH));
        return new SlotPlacement(
                0,
                centerX(),
                centerY(),
                clampedWidth,
                clampedWidth / CARD_ASPECT_RATIO,
                SINGLE_ROTATION_DEGREES,
                1,
                0.0
        );
    }

    private List<SlotPlacement> pairPlacements(double dealStaggerSeconds) {
        double cardWidth = Math.min(
                (zoneWidth() - PAIR_WIDTH_PADDING) / PAIR_WIDTH_DIVISOR,
                availableHeight() * PAIR_AVAILABLE_HEIGHT_RATIO * CARD_ASPECT_RATIO
        );
        double clampedWidth = Math.max(MIN_PAIR_CARD_WIDTH, Math.min(cardWidth, MAX_PAIR_CARD_WIDTH));
        double cardHeight = clampedWidth / CARD_ASPECT_RATIO;
        double cardStep = clampedWidth * PAIR_STEP_RATIO;
        double pairCenterY = centerY() + PAIR_VERTICAL_OFFSET;
        return List.of(
                new SlotPlacement(
                        0,
                        centerX() - cardStep,
                        pairCenterY,
                        clampedWidth,
                        cardHeight,
                        -PAIR_ROTATION_DEGREES,
                        1,
                        0.0
                ),
                new SlotPlacement(
                        1,
                        centerX() + cardStep,
                        pairCenterY,
                        clampedWidth,
                        cardHeight,
                        PAIR_ROTATION_DEGREES,
                        2,
                        dealStaggerSeconds
                )
        );
    }

    private List<SlotPlacement> triplePlacements(double dealStaggerSeconds) {
        double cardWidth = Math.min(
                (zoneWidth() - TRIPLE_WIDTH_PADDING) / TRIPLE_WIDTH_DIVISOR,
                availableHeight() * TRIPLE_AVAILABLE_HEIGHT_RATIO * CARD_ASPECT_RATIO
        );
        double clampedWidth = Math.max(MIN_TRIPLE_CARD_WIDTH, Math.min(cardWidth, MAX_TRIPLE_CARD_WIDTH));
        double cardHeight = clampedWidth / CARD_ASPECT_RATIO;
        double cardStep = clampedWidth * TRIPLE_STEP_RATIO;
        double sideCenterY = centerY() + TRIPLE_SIDE_OFFSET_Y;
        double centerCardY = centerY() + TRIPLE_CENTER_OFFSET_Y;
        double centerCardX = centerX();
        int lastSlotIndex = TRIPLE_CARD_COUNT - 1;
        return List.of(
                new SlotPlacement(
                        0,
                        centerCardX - cardStep,
                        sideCenterY,
                        clampedWidth,
                        cardHeight,
                        -TRIPLE_SIDE_ROTATION_DEGREES,
                        TRIPLE_LEFT_Z_ORDER,
                        0.0
                ),
                new SlotPlacement(
                        1,
                        centerCardX,
                        centerCardY,
                        clampedWidth,
                        cardHeight,
                        0.0,
                        TRIPLE_CENTER_Z_ORDER,
                        dealStaggerSeconds
                ),
                new SlotPlacement(
                        2,
                        centerCardX + cardStep,
                        sideCenterY,
                        clampedWidth,
                        cardHeight,
                        TRIPLE_SIDE_ROTATION_DEGREES,
                        TRIPLE_RIGHT_Z_ORDER,
                        dealStaggerSeconds * lastSlotIndex
                )
        );
    }

    private static double zoneWidthFor(double canvasWidth) {
        double leftInset = Math.min(MAX_LEFT_INSET, canvasWidth * LEFT_INSET_WIDTH_RATIO);
        return Math.max(MIN_ZONE_WIDTH, canvasWidth - leftInset - ZONE_RIGHT_PADDING);
    }

    private static double availableHeightFor(double canvasHeight) {
        return Math.max(MIN_AVAILABLE_HEIGHT, canvasHeight - VERTICAL_CHROME);
    }
}
