package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Отрисовка анимации перемешивания колоды: две пачки обложек с разлётом,
 * чередованием, дугами и свечением.
 */
public final class ShuffleSceneRenderer {
    private static final double SPLIT_END_PROGRESS = 0.18;
    private static final double INTERLEAVE_END_PROGRESS = 0.78;
    private static final double SWAP_CYCLES = 2.0;
    private static final double PACKET_SCALE = 0.86;
    private static final double PACKET_SEPARATION_RATIO = 0.78;
    private static final double ARC_HEIGHT_RATIO = 0.22;
    private static final double PACKET_ROTATION_DEGREES = 7.0;
    private static final double STACK_CARD_OFFSET_X = 2.4;
    private static final double STACK_CARD_OFFSET_Y = 1.8;
    private static final double FAN_OFFSET_RATIO = 0.16;
    private static final double FAN_OFFSET_Y_RATIO = 0.045;
    private static final double FAN_ROTATION_DEGREES = 4.5;
    private static final int PACKET_CARD_COUNT = 4;
    private static final int PACKET_COUNT = 2;
    private static final double AURA_ALPHA = 0.26;
    private static final double GLOW_SWING_ALPHA = 0.62;
    private static final double SECOND_PACKET_ARC_RATIO = 0.38;
    private static final double TILT_BASE = 0.35;
    private static final double TILT_SWAP_WEIGHT = 0.65;
    private static final double PACKET_GLOW_BASE = 0.75;
    private static final double PACKET_GLOW_SWING = 0.25;
    private static final double SECOND_PACKET_GLOW_BIAS = -0.35;
    private static final double LAYER_ROTATION_DEGREES = 0.9;
    private static final double SCALE_SPLIT_BASE = 0.35;
    private static final double SCALE_SPLIT_RANGE = 0.65;
    private static final double SCALE_GATHER_SHRINK = 0.35;
    private static final double SHADOW_BASE_ALPHA = 0.55;
    private static final double SHADOW_SWING_ALPHA = 0.35;

    private ShuffleSceneRenderer() {
    }

    static double auraAlpha() {
        return AURA_ALPHA;
    }

    public static void drawShuffleScene(
            GraphicsContext graphics,
            CardSceneLayout layout,
            TarotMotion motion,
            double shuffleElapsedSeconds,
            Image backImage
    ) {
        if (backImage == null) {
            return;
        }
        double centerX = layout.centerX();
        double centerY = layout.centerY();
        double progress = clamp(shuffleElapsedSeconds / motion.shuffleDurationSeconds());
        double cardWidth = layout.defaultDeckWidth() * PACKET_SCALE;
        double cardHeight = cardWidth / CardSceneLayout.CARD_ASPECT_RATIO;
        double separation = cardWidth * PACKET_SEPARATION_RATIO;
        double arcHeight = cardHeight * ARC_HEIGHT_RATIO;
        double splitProgress = smoothStep(0.0, SPLIT_END_PROGRESS, progress);
        double gatherProgress = smoothStep(INTERLEAVE_END_PROGRESS, 1.0, progress);
        double interleaveProgress =
                clamp((progress - SPLIT_END_PROGRESS) / (INTERLEAVE_END_PROGRESS - SPLIT_END_PROGRESS));
        double interleaveStrength = Math.sin(Math.PI * interleaveProgress);
        double glowStrength = AURA_ALPHA + GLOW_SWING_ALPHA * Math.sin(Math.PI * progress);

        double swapPhase = interleaveProgress * Math.PI * 2.0 * SWAP_CYCLES;
        for (int packetIndex = 0; packetIndex < PACKET_COUNT; packetIndex++) {
            double stackDirection = packetDirection(packetIndex);
            double swapWave = Math.cos(swapPhase);
            double crossingArc = Math.abs(Math.sin(swapPhase));
            double packetOffsetX = stackDirection * separation * splitProgress * (1.0 - gatherProgress) * swapWave;
            double packetArcY =
                    packetArcOffset(packetIndex, arcHeight, crossingArc) * splitProgress * (1.0 - gatherProgress);
            double packetCenterX = centerX + packetOffsetX;
            double packetCenterY = centerY + packetArcY;
            double packetTilt = stackDirection * PACKET_ROTATION_DEGREES * splitProgress * (1.0 - gatherProgress) * (TILT_BASE
                    + TILT_SWAP_WEIGHT * Math.abs(swapWave));
            double packetGlowStrength = computePacketGlowStrength(packetIndex, glowStrength);

            for (int layerIndex = 0; layerIndex < PACKET_CARD_COUNT; layerIndex++) {
                double stackOffsetX = layerIndex * STACK_CARD_OFFSET_X * stackDirection;
                double stackOffsetY = layerIndex * STACK_CARD_OFFSET_Y;
                double fanDirection = layerFanDirection(layerIndex);
                double fanOffsetX =
                        fanDirection * cardWidth * FAN_OFFSET_RATIO * interleaveStrength * stackDirection * (1.0 - gatherProgress);
                double fanOffsetY =
                        fanDirection * cardHeight * FAN_OFFSET_Y_RATIO * interleaveStrength * (1.0 - gatherProgress);
                double cardRotation = packetTilt
                        + stackDirection * FAN_ROTATION_DEGREES * interleaveStrength * fanDirection * (1.0 - gatherProgress)
                        + layerIndex * LAYER_ROTATION_DEGREES * (1.0 - gatherProgress);
                double cardCenterX = packetCenterX + stackOffsetX + fanOffsetX;
                double cardCenterY = packetCenterY + stackOffsetY + fanOffsetY;
                double cardScale = PACKET_SCALE
                        + (1.0 - PACKET_SCALE) * (SCALE_SPLIT_BASE + SCALE_SPLIT_RANGE * splitProgress) * (1.0 - SCALE_GATHER_SHRINK * gatherProgress);
                CardEffectRenderer.drawCardShadow(
                        graphics,
                        cardCenterX,
                        cardCenterY,
                        cardWidth,
                        cardHeight,
                        SHADOW_BASE_ALPHA + SHADOW_SWING_ALPHA * interleaveStrength
                );
                if (layerIndex == PACKET_CARD_COUNT - 1) {
                    CardEffectRenderer.drawCardGlow(
                            graphics,
                            cardCenterX,
                            cardCenterY,
                            cardWidth,
                            cardHeight,
                            AppPalette.VIOLET,
                            packetGlowStrength
                    );
                }
                drawBackAt(
                        graphics,
                        cardCenterX,
                        cardCenterY,
                        cardWidth,
                        cardHeight,
                        cardRotation,
                        cardScale,
                        backImage
                );
            }
        }
    }

    private static double packetDirection(int packetIndex) {
        return packetIndex == 0 ? -1.0 : 1.0;
    }

    private static double packetArcOffset(int packetIndex, double arcHeight, double crossingArc) {
        return packetIndex == 0 ? -arcHeight * crossingArc : arcHeight * SECOND_PACKET_ARC_RATIO * crossingArc;
    }

    private static double computePacketGlowStrength(int packetIndex, double glowStrength) {
        return glowStrength * (PACKET_GLOW_BASE
                + PACKET_GLOW_SWING * (packetIndex == 0 ? 1.0 : SECOND_PACKET_GLOW_BIAS));
    }

    private static double layerFanDirection(int layerIndex) {
        return layerIndex % 2 == 0 ? -1.0 : 1.0;
    }

    private static void drawBackAt(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            double rotationDegrees,
            double scale,
            Image backImage
    ) {
        if (backImage == null) {
            return;
        }
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        graphics.scale(scale, scale);
        graphics.drawImage(backImage, -width * 0.5, -height * 0.5, width, height);
        graphics.restore();
    }

    private static double smoothStep(double edgeStart, double edgeEnd, double value) {
        if (edgeEnd <= edgeStart) {
            return value >= edgeEnd ? 1.0 : 0.0;
        }
        double normalized = clamp((value - edgeStart) / (edgeEnd - edgeStart));
        return normalized * normalized * (3.0 - 2.0 * normalized);
    }

    private static double clamp(double value) {
        return Math.clamp(value, 0.0, 1.0);
    }
}
