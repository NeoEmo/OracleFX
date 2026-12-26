package org.fxstudy.oraclefx.ui.internal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Отрисовка кадра карточной сцены: аура и пульс фазы, колода, слоты в
 * z-порядке, раздача, переворот и раскрытые карты.
 */
public final class CardScenePainter {
    private static final double SHUFFLE_PULSE_BASE = 0.65;
    private static final double SHUFFLE_PULSE_AMOUNT = 0.35;
    private static final double DECK_LAYER_OFFSET_PIXELS = 5.0;
    private static final double DECK_LAYER_OFFSET_X_RATIO = 0.9;
    private static final double DECK_LAYER_OFFSET_Y_RATIO = 0.6;
    private static final double DECK_LAYER_ROTATION_DEGREES = 1.2;
    private static final double DECK_NON_FRONT_LAYER_ALPHA = 0.55;
    private static final int DECK_LAYER_COUNT = 3;
    private static final double EMPTY_DECK_ROTATION_DEGREES = -3.0;
    private static final double EMPTY_DECK_ALPHA = 0.62;
    private static final double EMPTY_DECK_GLOW_ALPHA = 0.5;
    private static final double DEAL_AURA_PULSE_START = 0.35;
    private static final double DEAL_AURA_PULSE_RATE = 1.2;
    private static final double DEAL_AURA_ALPHA = 0.20;
    private static final double DEAL_DECK_ALPHA = 0.8;
    private static final double DEAL_DECK_GLOW_ALPHA = 0.38;
    private static final double DEAL_DECK_GLOW_FADE_SECONDS = 0.35;
    private static final double DEAL_EASE_POWER = 3.0;
    private static final double DEAL_START_OFFSET_Y = 120.0;
    private static final double DEAL_START_ROTATION_OFFSET_DEGREES = 16.0;
    private static final double DEAL_START_SCALE = 0.66;
    private static final double DEAL_GLOW_BASE = 0.35;
    private static final double DEAL_GLOW_SWING = 0.65;
    private static final double DEAL_GLOW_FADE_START = 0.80;
    private static final double DEAL_GLOW_FADE_RANGE = 0.20;
    private static final double DEAL_GLOW_FADE_STRENGTH = 0.35;
    private static final double DEAL_SHADOW_RAMP = 1.4;
    private static final double REVEAL_AURA_ALPHA = 0.20;
    private static final double REVEAL_BURST_CENTER = 0.5;
    private static final double REVEAL_BURST_WIDTH = 0.18;
    private static final double REVEAL_GLOW_BASE = 0.55;
    private static final double REVEAL_GLOW_SWING = 0.75;
    private static final double REVEAL_GLOW_MAX = 1.3;
    private static final double REVEAL_SHADOW_BASE = 0.4;
    private static final double REVEAL_SHADOW_RAMP = 0.6;
    private static final double REVEAL_POP_SCALE_AMOUNT = 0.04;
    private static final double FLIP_MIN_SCALE = 0.045;
    private static final double FLIP_FACE_SWITCH_RATIO = 0.5;
    private static final double REVEAL_SPARKLE_START = 0.45;
    private static final double REVEAL_SPARKLE_END = 0.95;
    private static final double REVEAL_SPARKLE_PROGRESS_SPAN = REVEAL_SPARKLE_END - REVEAL_SPARKLE_START;
    private static final double IDLE_PULSE_BASE = 0.72;
    private static final double IDLE_PULSE_AMOUNT = 0.28;
    private static final double IDLE_PULSE_SPEED = 0.55;
    private static final double IDLE_AURA_ALPHA = 0.16;
    private static final double SETTLED_TWINKLE_BASE = 0.55;
    private static final double SETTLED_TWINKLE_AMOUNT = 0.35;
    private static final double SETTLED_TWINKLE_SPEED = 0.8;
    private static final double SETTLED_TWINKLE_PHASE_STEP = 1.7;
    private static final double SETTLED_HOVER_TWINKLE_DAMPING = 0.12;
    private static final double SETTLED_SHADOW_HOVER_DAMPING = 0.08;
    private static final double HOVER_GLOW_BOOST = 0.85;
    private static final double PRESS_GLOW_BOOST = 0.35;

    private CardScenePainter() {
    }

    public static void paint(
            GraphicsContext graphics,
            CardSceneLayout layout,
            CardImageCache imageCache,
            TarotMotion motion,
            TarotPhase phase,
            List<Slot> slots,
            double dealElapsedSeconds,
            double revealElapsedSeconds,
            double shuffleElapsedSeconds,
            double auraSeconds,
            int revealingSlotIndex,
            boolean particlesEnabled
    ) {
        double width = layout.width();
        double height = layout.height();
        if (width <= 1.0 || height <= 1.0) {
            return;
        }
        graphics.clearRect(0, 0, width, height);

        double centerX = layout.centerX();
        double centerY = layout.centerY();
        double pulse = switch (phase) {
            case SHUFFLING -> {
                double shuffleProgress = SceneMath.clamp01(shuffleElapsedSeconds / motion.shuffleDurationSeconds());
                yield SHUFFLE_PULSE_BASE + SHUFFLE_PULSE_AMOUNT * Math.sin(Math.PI * shuffleProgress);
            }
            case DEALING -> Math.min(1.0, DEAL_AURA_PULSE_START + dealElapsedSeconds * DEAL_AURA_PULSE_RATE);
            case REVEALING -> 1.0;
            default -> IDLE_PULSE_BASE + IDLE_PULSE_AMOUNT * Math.sin(auraSeconds * IDLE_PULSE_SPEED);
        };
        double auraAlpha = switch (phase) {
            case SHUFFLING -> ShuffleSceneRenderer.auraAlpha();
            case DEALING -> DEAL_AURA_ALPHA;
            case REVEALING -> REVEAL_AURA_ALPHA;
            default -> IDLE_AURA_ALPHA;
        };
        CardEffectRenderer.drawAura(graphics, centerX, centerY, layout.auraRadius(), Math.min(1.0, pulse), auraAlpha);

        if (phase == TarotPhase.SHUFFLING) {
            Image backImage = imageCache.backImage();
            if (backImage == null) {
                imageCache.ensureImages(slots, layout);
                backImage = imageCache.backImage();
            }
            if (backImage == null) {
                return;
            }
            ShuffleSceneRenderer.drawShuffleScene(graphics, layout, motion, shuffleElapsedSeconds, backImage);
            return;
        }
        if (slots.isEmpty()) {
            drawDeck(
                    graphics,
                    layout,
                    imageCache,
                    centerX,
                    centerY,
                    layout.defaultDeckWidth(),
                    EMPTY_DECK_ROTATION_DEGREES,
                    EMPTY_DECK_ALPHA,
                    EMPTY_DECK_GLOW_ALPHA
            );
            return;
        }
        if (phase == TarotPhase.DEALING) {
            drawDeck(
                    graphics,
                    layout,
                    imageCache,
                    centerX,
                    centerY,
                    layout.defaultDeckWidth(),
                    EMPTY_DECK_ROTATION_DEGREES,
                    DEAL_DECK_ALPHA,
                    DEAL_DECK_GLOW_ALPHA * Math.max(0.0, 1.0 - dealElapsedSeconds / DEAL_DECK_GLOW_FADE_SECONDS)
            );
        }

        Image backImage = imageCache.backImage();
        List<Slot> orderedSlots = new ArrayList<>(slots);
        orderedSlots.sort(Comparator.comparingInt(Slot::zOrder).thenComparingInt(Slot::slotIndex));
        for (Slot slot : orderedSlots) {
            if (phase == TarotPhase.DEALING) {
                drawDealingSlot(graphics, slot, centerX, centerY, dealElapsedSeconds, motion, backImage);
            } else if (phase == TarotPhase.REVEALING && slot.slotIndex() == revealingSlotIndex) {
                drawRevealingSlot(graphics, slot, revealElapsedSeconds, motion, backImage, particlesEnabled);
            } else {
                drawSettledSlot(graphics, slot, auraSeconds, backImage);
            }
        }
    }

    private static void drawDeck(
            GraphicsContext graphics,
            CardSceneLayout layout,
            CardImageCache imageCache,
            double centerX,
            double centerY,
            double cardWidth,
            double rotationDegrees,
            double alpha,
            double glowAlpha
    ) {
        Image backImage = imageCache.ensureBackImage(layout);
        double cardHeight = cardWidth / CardSceneLayout.CARD_ASPECT_RATIO;
        double previousAlpha = graphics.getGlobalAlpha();
        for (int layerIndex = DECK_LAYER_COUNT - 1; layerIndex >= 0; layerIndex--) {
            double offset = layerIndex * DECK_LAYER_OFFSET_PIXELS;
            double layerAlpha = alpha * (layerIndex == 0 ? 1.0 : DECK_NON_FRONT_LAYER_ALPHA);
            graphics.save();
            graphics.setGlobalAlpha(layerAlpha);
            graphics.translate(
                    centerX + offset * DECK_LAYER_OFFSET_X_RATIO,
                    centerY + offset * DECK_LAYER_OFFSET_Y_RATIO
            );
            graphics.rotate(rotationDegrees + layerIndex * DECK_LAYER_ROTATION_DEGREES);
            if (layerIndex == 0) {
                CardEffectRenderer.drawCardGlow(graphics, 0, 0, cardWidth, cardHeight, AppPalette.VIOLET, glowAlpha);
            }
            graphics.drawImage(backImage, -cardWidth * 0.5, -cardHeight * 0.5, cardWidth, cardHeight);
            graphics.restore();
        }
        graphics.setGlobalAlpha(previousAlpha);
    }

    private static void drawDealingSlot(
            GraphicsContext graphics,
            Slot slot,
            double deckCenterX,
            double deckCenterY,
            double dealElapsedSeconds,
            TarotMotion motion,
            Image backImage
    ) {
        double progress = SceneMath.clamp01((dealElapsedSeconds - slot.delaySeconds()) / motion.dealDurationSeconds());
        if (progress <= 0.0) {
            return;
        }
        double eased = 1.0 - Math.pow(1.0 - progress, DEAL_EASE_POWER);
        double startCenterX = deckCenterX;
        double startCenterY = deckCenterY + DEAL_START_OFFSET_Y;
        double startRotation = slot.rotationDegrees() - DEAL_START_ROTATION_OFFSET_DEGREES;

        double cardCenterX = startCenterX + (slot.centerX() - startCenterX) * eased;
        double cardCenterY = startCenterY + (slot.centerY() - startCenterY) * eased;
        double cardRotation = startRotation + (slot.rotationDegrees() - startRotation) * eased;
        double cardScale = DEAL_START_SCALE + (1.0 - DEAL_START_SCALE) * eased;
        double fadeProgress = SceneMath.clamp01((progress - DEAL_GLOW_FADE_START) / DEAL_GLOW_FADE_RANGE);
        double glowStrength = Math.min(
                1.0,
                (DEAL_GLOW_BASE + progress * DEAL_GLOW_SWING) * (1.0 - DEAL_GLOW_FADE_STRENGTH * fadeProgress)
        );
        Point2D cardCenter = new Point2D(cardCenterX, cardCenterY);

        CardEffectRenderer.drawCardShadow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * cardScale,
                slot.height() * cardScale,
                Math.min(1.0, progress * DEAL_SHADOW_RAMP)
        );
        CardEffectRenderer.drawCardGlow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * cardScale,
                slot.height() * cardScale,
                slot.accent(),
                glowStrength
        );
        drawCardImage(graphics, cardCenter, cardRotation, cardScale, cardScale, slot, backImage);
    }

    private static void drawRevealingSlot(
            GraphicsContext graphics,
            Slot slot,
            double revealElapsedSeconds,
            TarotMotion motion,
            Image backImage,
            boolean particlesEnabled
    ) {
        double progress = SceneMath.clamp01(revealElapsedSeconds / motion.revealDurationSeconds());
        double flipAngle = Math.PI * progress;
        boolean isFaceUp = flipAngle > Math.PI * FLIP_FACE_SWITCH_RATIO;
        double flipScale = Math.max(FLIP_MIN_SCALE, Math.abs(Math.cos(flipAngle)));
        double popScale = 1.0 + REVEAL_POP_SCALE_AMOUNT * Math.sin(Math.PI * progress);
        double burst = Math.exp(-Math.pow((progress - REVEAL_BURST_CENTER) / REVEAL_BURST_WIDTH, 2.0));
        double glowStrength = Math.min(REVEAL_GLOW_MAX, REVEAL_GLOW_BASE + REVEAL_GLOW_SWING * burst);
        double cardCenterX = slot.centerX();
        double cardCenterY = slot.centerY();

        CardEffectRenderer.drawCardShadow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * popScale,
                slot.height() * popScale,
                Math.min(1.0, REVEAL_SHADOW_BASE + progress * REVEAL_SHADOW_RAMP)
        );
        CardEffectRenderer.drawCardGlow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * popScale,
                slot.height() * popScale,
                slot.accent(),
                glowStrength
        );
        Image cardImage = isFaceUp ? slot.faceImage() : backImage;
        drawCardImage(
                graphics,
                new Point2D(cardCenterX, cardCenterY),
                slot.rotationDegrees(),
                flipScale * popScale,
                popScale,
                slot,
                cardImage
        );
        if (particlesEnabled && progress > REVEAL_SPARKLE_START && progress < REVEAL_SPARKLE_END) {
            CardEffectRenderer.drawSparkles(
                    graphics,
                    cardCenterX,
                    cardCenterY,
                    slot.width() * popScale,
                    slot.height() * popScale,
                    slot.accent(),
                    (progress - REVEAL_SPARKLE_START) / REVEAL_SPARKLE_PROGRESS_SPAN,
                    slot.slotIndex()
            );
        }
    }

    private static void drawSettledSlot(GraphicsContext graphics, Slot slot, double auraSeconds, Image backImage) {
        boolean isRevealed = slot.isRevealed();
        Image cardImage = isRevealed ? slot.faceImage() : backImage;
        double hoverAmount = slot.hoverAmount();
        double pressAmount = slot.pressAmount();
        double cardScale = slot.visualScale();
        double twinkle = SETTLED_TWINKLE_BASE
                + SETTLED_TWINKLE_AMOUNT * Math.sin(
                        auraSeconds * SETTLED_TWINKLE_SPEED + slot.dealOrder() * SETTLED_TWINKLE_PHASE_STEP
        );
        double glowStrength = twinkle + HOVER_GLOW_BOOST * hoverAmount - SETTLED_HOVER_TWINKLE_DAMPING * hoverAmount * twinkle
                + PRESS_GLOW_BOOST * pressAmount;
        double cardCenterX = slot.visualCenterX();
        double cardCenterY = slot.visualCenterY();
        double cardWidth = slot.width() * cardScale;
        double cardHeight = slot.height() * cardScale;
        CardEffectRenderer.drawCardShadow(
                graphics,
                slot.centerX(),
                slot.centerY(),
                cardWidth,
                cardHeight,
                1.0 - SETTLED_SHADOW_HOVER_DAMPING * hoverAmount
        );
        CardEffectRenderer.drawCardGlow(
                graphics,
                cardCenterX,
                cardCenterY,
                cardWidth,
                cardHeight,
                slot.accent(),
                glowStrength
        );
        drawCardImage(
                graphics,
                new Point2D(cardCenterX, cardCenterY),
                slot.rotationDegrees(),
                cardScale,
                cardScale,
                slot,
                cardImage
        );
    }

    private static void drawCardImage(
            GraphicsContext graphics,
            Point2D center,
            double rotationDegrees,
            double scaleX,
            double scaleY,
            Slot slot,
            Image image
    ) {
        if (image == null) {
            return;
        }
        graphics.save();
        graphics.translate(center.getX(), center.getY());
        graphics.rotate(rotationDegrees);
        graphics.scale(scaleX, scaleY);
        graphics.drawImage(image, -slot.width() * 0.5, -slot.height() * 0.5, slot.width(), slot.height());
        graphics.restore();
    }
}
