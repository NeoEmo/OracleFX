package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;
import org.fxstudy.oraclefx.ui.internal.art.CardVisuals;

/**
 * Лица, причёски, бороды и украшения придворных карт.
 */
@Deprecated(forRemoval = true)
public final class CourtFaceArt {
    private CourtFaceArt() {
    }

    public static void drawCourtHead(GraphicsContext graphics, Card card, int courtRank, double centerX, Color accent) {
        // Индивидуальный профиль лица: у каждой из 16 придворных карт своя внешность
        CourtProfile profile = CourtProfiles.COURT_PROFILES[CardVisuals.cardSuit(card).ordinal()][courtRank];
        double headRadius = courtRank == 0 ? 24 : 26;
        double headY = courtRank == 0 ? 228 : 224;
        double faceWidth = headRadius * profile.face().widthFactor();
        double faceHeight = headRadius * profile.face().heightFactor();
        // Шея и голова
        graphics.setFill(CardPalette.mixColors(profile.colors().skinColor(), Color.web("#6b3b2e"), 0.30));
        graphics.fillRoundRect(centerX - 10, 246, 20, 34, 8, 8);
        graphics.setFill(profile.colors().skinColor());
        graphics.fillOval(centerX - faceWidth, headY - faceHeight, faceWidth * 2, faceHeight * 2.1);
        // Лёгкая тень у лица
        graphics.setFill(CardPalette.rgbaColor(150, 85, 72, 0.16));
        graphics.fillOval(centerX - faceWidth * 0.8, headY + 2, faceWidth * 1.6, faceHeight * 0.9);
        drawCourtFace(graphics, centerX, headY, faceWidth, profile);
        // Причёска/головной убор по рангу
        switch (courtRank) {
            case 0 -> {
                // Паж: мягкий берет с пером и прядями волос
                if (profile.hair().hairStyle() == 2) {
                    drawSlimLocks(graphics, centerX, headY, profile.colors().hairColor(), 294);
                }
                graphics.setFill(CardPalette.mixColors(accent, Color.web("#2a1655"), 0.45));
                graphics.fillOval(centerX - 28, headY - 38, 56, 26);
                graphics.setStroke(CardPalette.goldColor(0.8));
                graphics.setLineWidth(2.0);
                graphics.strokeArc(centerX - 28, headY - 36, 56, 26, 0, 180, ArcType.OPEN);
                CardDrawingPrimitives.drawLeaf(
                        graphics,
                        centerX + 24,
                        headY - 34,
                        22,
                        -48,
                        CardPalette.withAlpha(CardPalette.TEAL, 0.9)
                );
                CardDrawingPrimitives.drawStar(
                        graphics,
                        centerX - 22,
                        headY - 28,
                        4,
                        5,
                        1.3,
                        0,
                        CardPalette.goldColor(0.9)
                );
                drawPageHair(graphics, centerX, headY, profile);
            }
            case 1 -> {
                // Рыцарь: шлем с плюмажем
                if (profile.hair().hairStyle() == 4) {
                    drawSlimLocks(graphics, centerX, headY, profile.colors().hairColor(), 288);
                }
                graphics.setFill(Color.web("#8c9ab8"));
                graphics.beginPath();
                graphics.moveTo(centerX - 28, headY - 2);
                graphics.bezierCurveTo(centerX - 32, headY - 40, centerX + 32, headY - 40, centerX + 28, headY - 2);
                graphics.lineTo(centerX + 24, headY - 18);
                graphics.lineTo(centerX - 24, headY - 18);
                graphics.closePath();
                graphics.fill();
                graphics.setStroke(CardPalette.goldColor(0.8));
                graphics.setLineWidth(2.0);
                graphics.strokeArc(centerX - 28, headY - 42, 56, 42, 0, 180, ArcType.OPEN);
                CardDrawingPrimitives.drawLine(
                        graphics,
                        centerX,
                        headY - 6,
                        centerX,
                        headY + 6,
                        1.6,
                        CardPalette.goldColor(0.7)
                );
                // Плюмаж
                graphics.setStroke(accent);
                graphics.setLineWidth(6);
                graphics.beginPath();
                graphics.moveTo(centerX + 4, headY - 36);
                graphics.bezierCurveTo(centerX + 24, headY - 58, centerX + 44, headY - 44, centerX + 46, headY - 20);
                graphics.stroke();
                drawBeard(graphics, centerX, headY, faceWidth, profile);
            }
            case 2 -> {
                // Королева: корона и длинные волосы (лицо открыто)
                drawQueenHair(graphics, centerX, headY, profile);
                CardDrawingPrimitives.drawCrown(
                        graphics,
                        centerX,
                        headY - 36,
                        0.82,
                        CardPalette.goldColor(0.96),
                        profile.colors().crownJewelColor()
                );
            }
            case 3 -> {
                // Король: волосы, корона и борода
                graphics.setFill(profile.colors().hairColor());
                graphics.fillOval(centerX - faceWidth * 1.03, headY - 33, faceWidth * 2.06, 22);
                CardDrawingPrimitives.drawCrown(
                        graphics,
                        centerX,
                        headY - 36,
                        1.0,
                        CardPalette.goldColor(0.98),
                        profile.colors().crownJewelColor()
                );
                drawBeard(graphics, centerX, headY, faceWidth, profile);
            }
            default -> {
                // nothing to draw
            }
        }
        drawCourtEarrings(graphics, centerX, headY, faceWidth, profile);
    }

    static void drawCourtFace(
            GraphicsContext graphics,
            double centerX,
            double headY,
            double faceWidth,
            CourtProfile profile
    ) {
        // Румянец
        if (profile.details().hasBlush()) {
            graphics.setFill(CardPalette.rgbaColor(230, 110, 120, 0.20));
            graphics.fillOval(centerX - faceWidth * 0.88, headY + 2.6, 9.5, 5.5);
            graphics.fillOval(centerX + faceWidth * 0.88 - 9.5, headY + 2.6, 9.5, 5.5);
        }
        // Веснушки
        if (profile.details().hasFreckles()) {
            Color freckleColor =
                    CardPalette.withAlpha(
                            CardPalette.mixColors(profile.colors().skinColor(), Color.web("#9a5a3a"), 0.65),
                            0.60
            );
            double[][] freckles =
                    {
                    {-10.2, 0.7},
                    {-7.4, 2.5},
                    {-11.4, 2.9},
                    {0.8, 3.0},
                    {7.4, 2.5},
                    {10.2, 0.7},
                    {11.4, 2.9},
            };
            for (double[] freckle : freckles) {
                CardDrawingPrimitives.drawDot(graphics, centerX + freckle[0], headY + freckle[1], 0.8, freckleColor);
            }
        }
        // Нос
        graphics.setStroke(CardPalette.withAlpha(
                CardPalette.mixColors(profile.colors().skinColor(), Color.web("#6b3b2e"), 0.55),
                0.80
        ));
        graphics.setLineWidth(1.25);
        graphics.beginPath();
        graphics.moveTo(centerX - 1.1, headY + 2.0);
        graphics.quadraticCurveTo(centerX - 1.9, headY + 4.4, centerX + 0.7, headY + 4.9);
        graphics.stroke();

        double eyeOffsetX = Math.min(10.6, faceWidth * 0.40);
        double eyeOffsetY = headY - 1.6;
        Color lineColor = CardPalette.mixColors(profile.colors().skinColor(), Color.web("#2a1528"), 0.78);
        switch (profile.face().eyeStyle()) {
            case 0 -> {
                drawOpenEye(
                        graphics,
                        centerX - eyeOffsetX,
                        eyeOffsetY,
                        4.6,
                        2.8,
                        profile.colors().irisColor(),
                        0,
                        lineColor
                );
                drawOpenEye(
                        graphics,
                        centerX + eyeOffsetX,
                        eyeOffsetY,
                        4.6,
                        2.8,
                        profile.colors().irisColor(),
                        0,
                        lineColor
                );
            }
            case 1 -> {
                drawOpenEye(
                        graphics,
                        centerX - eyeOffsetX,
                        eyeOffsetY,
                        5.2,
                        3.3,
                        profile.colors().irisColor(),
                        0,
                        lineColor
                );
                drawOpenEye(
                        graphics,
                        centerX + eyeOffsetX,
                        eyeOffsetY,
                        5.2,
                        3.3,
                        profile.colors().irisColor(),
                        0,
                        lineColor
                );
            }
            case 2 -> {
                drawClosedEye(graphics, centerX - eyeOffsetX, eyeOffsetY, -1, lineColor);
                drawClosedEye(graphics, centerX + eyeOffsetX, eyeOffsetY, 1, lineColor);
            }
            case 3 -> {
                drawSternEye(graphics, centerX - eyeOffsetX, eyeOffsetY, -1, profile.colors().irisColor(), lineColor);
                drawSternEye(graphics, centerX + eyeOffsetX, eyeOffsetY, 1, profile.colors().irisColor(), lineColor);
            }
            case 4 -> {
                drawOpenEye(
                        graphics,
                        centerX - eyeOffsetX,
                        eyeOffsetY,
                        4.8,
                        2.9,
                        profile.colors().irisColor(),
                        1.7,
                        lineColor
                );
                drawOpenEye(
                        graphics,
                        centerX + eyeOffsetX,
                        eyeOffsetY,
                        4.8,
                        2.9,
                        profile.colors().irisColor(),
                        1.7,
                        lineColor
                );
            }
            default -> {
                // nothing to draw
            }
        }
        // Брови
        Color browColor = CardPalette.mixColors(profile.colors().hairColor(), Color.web("#1f1426"), 0.35);
        double browY = headY - 7.3;
        switch (profile.face().browStyle()) {
            case 0 -> {
                drawBrow(graphics, centerX - eyeOffsetX, browY, -1, 0, browColor, 1.6);
                drawBrow(graphics, centerX + eyeOffsetX, browY, 1, 0, browColor, 1.6);
            }
            case 1 -> {
                drawBrow(graphics, centerX - eyeOffsetX, browY, -1, 1, browColor, 1.7);
                drawBrow(graphics, centerX + eyeOffsetX, browY, 1, 1, browColor, 1.7);
            }
            case 2 -> {
                drawBrow(graphics, centerX - eyeOffsetX, browY, -1, 2, browColor, 1.9);
                drawBrow(graphics, centerX + eyeOffsetX, browY, 1, 2, browColor, 1.9);
            }
            case 3 -> {
                drawBrow(graphics, centerX - eyeOffsetX, browY, -1, 1, browColor, 1.6);
                drawBrow(graphics, centerX + eyeOffsetX, browY - 2.4, 1, 0, browColor, 1.6);
            }
            case 4 -> {
                drawBrow(graphics, centerX - eyeOffsetX, browY + 0.3, -1, 4, browColor, 1.2);
                drawBrow(graphics, centerX + eyeOffsetX, browY + 0.3, 1, 4, browColor, 1.2);
            }
            default -> {
                // nothing to draw
            }
        }
        // Губы
        double mouthY = headY + 9.3;
        Color lipLine = profile.colors().lipsColor() != null
                ? CardPalette.mixColors(profile.colors().lipsColor(), Color.web("#3a1626"), 0.45)
                : CardPalette.mixColors(profile.colors().skinColor(), Color.web("#7a2f3c"), 0.62);
        if (profile.colors().lipsColor() != null && profile.face().mouthStyle() != 4) {
            graphics.setFill(CardPalette.withAlpha(profile.colors().lipsColor(), 0.45));
            graphics.fillOval(centerX - 3.2, mouthY + 0.2, 6.4, 2.9);
        }
        graphics.setStroke(lipLine);
        graphics.setLineWidth(1.5);
        switch (profile.face().mouthStyle()) {
            case 0 -> {
                graphics.beginPath();
                graphics.moveTo(centerX - 4.8, mouthY - 0.3);
                graphics.quadraticCurveTo(centerX, mouthY + 2.3, centerX + 4.8, mouthY - 0.3);
                graphics.stroke();
            }
            case 1 -> {
                graphics.beginPath();
                graphics.moveTo(centerX - 6.2, mouthY - 0.7);
                graphics.quadraticCurveTo(centerX, mouthY + 3.7, centerX + 6.2, mouthY - 0.7);
                graphics.stroke();
            }
            case 2 -> CardDrawingPrimitives.drawLine(
                    graphics,
                    centerX - 4.2,
                    mouthY + 0.4,
                    centerX + 4.2,
                    mouthY + 0.4,
                    1.5,
                    lipLine
            );
            case 3 -> {
                graphics.beginPath();
                graphics.moveTo(centerX - 5.2, mouthY + 0.9);
                graphics.quadraticCurveTo(centerX + 1.2, mouthY + 2.7, centerX + 6.0, mouthY - 1.4);
                graphics.stroke();
                CardDrawingPrimitives.drawDot(graphics, centerX + 6.4, mouthY - 1.8, 0.8, lipLine);
            }
            case 4 -> {
                graphics.beginPath();
                graphics.moveTo(centerX - 5.0, mouthY + 1.5);
                graphics.quadraticCurveTo(centerX, mouthY - 1.0, centerX + 5.0, mouthY + 1.5);
                graphics.stroke();
            }
            default -> {
                // nothing to draw
            }
        }
        // Родинка
        if (profile.details().hasMole()) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    centerX + faceWidth * 0.44,
                    headY + 5.6,
                    0.95,
                    CardPalette.rgbaColor(70, 35, 45, 0.85)
            );
        }
    }

    static void drawOpenEye(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double halfWidth,
            double halfHeight,
            Color irisColor,
            double irisShift,
            Color lineColor
    ) {
        graphics.setFill(CardPalette.rgbaColor(252, 246, 240, 0.96));
        graphics.fillOval(centerX - halfWidth, centerY - halfHeight, halfWidth * 2, halfHeight * 2);
        double irisRadius = halfHeight * 0.80;
        double irisCenterX = centerX + irisShift;
        CardDrawingPrimitives.drawDot(graphics, irisCenterX, centerY + 0.15, irisRadius, irisColor);
        CardDrawingPrimitives.drawDot(
                graphics,
                irisCenterX,
                centerY + 0.15,
                irisRadius * 0.48,
                CardPalette.rgbaColor(22, 12, 30, 0.92)
        );
        CardDrawingPrimitives.drawDot(
                graphics,
                irisCenterX - irisRadius * 0.34,
                centerY - irisRadius * 0.30,
                Math.max(0.6, irisRadius * 0.30),
                CardPalette.rgbaColor(255, 255, 255, 0.92)
        );
        // Верхнее веко с ресничным контуром
        graphics.setStroke(lineColor);
        graphics.setLineWidth(1.45);
        graphics.beginPath();
        graphics.moveTo(centerX - halfWidth - 0.5, centerY + 0.2);
        graphics.quadraticCurveTo(centerX, centerY - halfHeight - 1.6, centerX + halfWidth + 0.5, centerY + 0.2);
        graphics.stroke();
        // Нижнее веко
        graphics.setStroke(CardPalette.withAlpha(lineColor, 0.30));
        graphics.setLineWidth(0.9);
        graphics.beginPath();
        graphics.moveTo(centerX - halfWidth * 0.8, centerY + halfHeight * 0.75);
        graphics.quadraticCurveTo(
                centerX,
                centerY + halfHeight + 0.5,
                centerX + halfWidth * 0.8,
                centerY + halfHeight * 0.75
        );
        graphics.stroke();
    }

    static void drawClosedEye(GraphicsContext graphics, double centerX, double centerY, int direction, Color lineColor) {
        graphics.setStroke(lineColor);
        graphics.setLineWidth(1.6);
        graphics.beginPath();
        graphics.moveTo(centerX - 5.0, centerY + 0.1);
        graphics.quadraticCurveTo(centerX, centerY + 3.2, centerX + 5.0, centerY + 0.1);
        graphics.stroke();
        // Ресничка у внешнего уголка
        CardDrawingPrimitives.drawLine(
                graphics,
                centerX + direction * 5.0,
                centerY + 0.1,
                centerX + direction * 6.6,
                centerY - 1.1,
                1.2,
                lineColor
        );
    }

    static void drawSternEye(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            int direction,
            Color irisColor,
            Color lineColor
    ) {
        graphics.setFill(CardPalette.rgbaColor(250, 244, 238, 0.95));
        graphics.fillOval(centerX - 4.8, centerY - 1.7, 9.6, 3.4);
        CardDrawingPrimitives.drawDot(graphics, centerX, centerY + 0.1, 1.85, irisColor);
        CardDrawingPrimitives.drawDot(graphics, centerX, centerY + 0.1, 0.9, CardPalette.rgbaColor(22, 12, 30, 0.92));
        CardDrawingPrimitives.drawDot(
                graphics,
                centerX - 0.5,
                centerY - 0.35,
                0.55,
                CardPalette.rgbaColor(255, 255, 255, 0.9)
        );
        // Верхнее веко: внешний уголок выше внутреннего
        graphics.setStroke(lineColor);
        graphics.setLineWidth(1.6);
        graphics.beginPath();
        graphics.moveTo(centerX + direction * 5.2, centerY - 0.9);
        graphics.quadraticCurveTo(centerX, centerY - 1.6, centerX - direction * 5.2, centerY + 0.8);
        graphics.stroke();
    }

    static void drawBrow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            int direction,
            int style,
            Color color,
            double lineWidth
    ) {
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
        graphics.beginPath();
        switch (style) {
            case 0 -> {
                // мягкая дуга
                graphics.moveTo(centerX - 5.2, centerY + 0.9);
                graphics.quadraticCurveTo(centerX, centerY - 1.7, centerX + 5.2, centerY + 0.9);
            }
            case 1 -> {
                // спокойная прямая
                graphics.moveTo(centerX - 5.0, centerY + 0.3);
                graphics.quadraticCurveTo(centerX, centerY - 0.4, centerX + 5.0, centerY + 0.1);
            }
            case 2 -> {
                // суровая: внешний конец вверх, внутренний вниз
                graphics.moveTo(centerX + direction * 5.4, centerY - 0.9);
                graphics.quadraticCurveTo(centerX, centerY + 0.1, centerX - direction * 5.4, centerY + 1.6);
            }
            case 4 -> {
                // тонкая изящная дуга
                graphics.moveTo(centerX - direction * 5.6, centerY + 1.2);
                graphics.quadraticCurveTo(centerX, centerY - 2.6, centerX + direction * 5.6, centerY + 1.8);
            }
            default -> {
                graphics.moveTo(centerX - 5, centerY);
                graphics.lineTo(centerX + 5, centerY);
            }
        }
        graphics.stroke();
    }

    static void drawQueenHair(GraphicsContext graphics, double centerX, double headY, CourtProfile profile) {
        Color hair = profile.colors().hairColor();
        boolean isWavy = profile.hair().hairStyle() == 1 || profile.hair().hairStyle() == 2;
        int hairStyle = profile.hair().hairStyle();
        double[] hairSizes = switch (hairStyle) {
            case 2 -> new double[] {50, 42};
            case 1 -> new double[] {48, 40};
            default -> new double[] {44, 44};
        };
        double outerHair = hairSizes[0];
        double middleHair = hairSizes[1];
        double lowerHair = profile.hair().hairStyle() == 2 ? 36 : 34;
        graphics.setFill(hair);
        // Левая прядь
        graphics.beginPath();
        graphics.moveTo(centerX - 24, headY - 18);
        graphics.bezierCurveTo(
                centerX - outerHair,
                headY + 14,
                centerX - middleHair,
                headY + 54,
                centerX - lowerHair,
                302
        );
        graphics.lineTo(centerX - 16, 296);
        graphics.bezierCurveTo(centerX - 24, headY + 42, centerX - 22, headY + 10, centerX - 13, headY - 16);
        graphics.closePath();
        graphics.fill();
        // Правая прядь
        graphics.beginPath();
        graphics.moveTo(centerX + 24, headY - 18);
        graphics.bezierCurveTo(
                centerX + outerHair,
                headY + 14,
                centerX + middleHair,
                headY + 54,
                centerX + lowerHair,
                302
        );
        graphics.lineTo(centerX + 16, 296);
        graphics.bezierCurveTo(centerX + 24, headY + 42, centerX + 22, headY + 10, centerX + 13, headY - 16);
        graphics.closePath();
        graphics.fill();
        if (profile.hair().hairStyle() == 2) {
            // Круглые завитки у плеч
            graphics.fillOval(centerX - lowerHair - 8, 288, 16, 18);
            graphics.fillOval(centerX + lowerHair - 8, 288, 16, 18);
        }
        // Шапочка волос надо лбом
        graphics.fillOval(centerX - 27, headY - 35, 54, 24);
        // Блик на волосах
        graphics.setStroke(CardPalette.withAlpha(CardPalette.mixColors(hair, Color.WHITE, 0.45), 0.42));
        graphics.setLineWidth(1.5);
        graphics.beginPath();
        graphics.moveTo(centerX - 16, headY - 26);
        graphics.quadraticCurveTo(centerX, headY - 32, centerX + 16, headY - 26);
        graphics.stroke();
        if (isWavy) {
            graphics.beginPath();
            graphics.moveTo(centerX - 31, headY + 12);
            graphics.quadraticCurveTo(centerX - 37, headY + 30, centerX - 32, headY + 46);
            graphics.stroke();
            graphics.beginPath();
            graphics.moveTo(centerX + 31, headY + 12);
            graphics.quadraticCurveTo(centerX + 37, headY + 30, centerX + 32, headY + 46);
            graphics.stroke();
        }
    }

    static void drawSlimLocks(GraphicsContext graphics, double centerX, double headY, Color hair, double endY) {
        graphics.setFill(hair);
        // Левая прядь
        graphics.beginPath();
        graphics.moveTo(centerX - 23, headY - 16);
        graphics.bezierCurveTo(centerX - 40, headY + 12, centerX - 36, headY + 44, centerX - 29, endY);
        graphics.lineTo(centerX - 15, endY - 5);
        graphics.bezierCurveTo(centerX - 21, headY + 36, centerX - 21, headY + 8, centerX - 12, headY - 15);
        graphics.closePath();
        graphics.fill();
        // Правая прядь
        graphics.beginPath();
        graphics.moveTo(centerX + 23, headY - 16);
        graphics.bezierCurveTo(centerX + 40, headY + 12, centerX + 36, headY + 44, centerX + 29, endY);
        graphics.lineTo(centerX + 15, endY - 5);
        graphics.bezierCurveTo(centerX + 21, headY + 36, centerX + 21, headY + 8, centerX + 12, headY - 15);
        graphics.closePath();
        graphics.fill();
    }

    static void drawPageHair(GraphicsContext graphics, double centerX, double headY, CourtProfile profile) {
        graphics.setFill(profile.colors().hairColor());
        switch (profile.hair().hairStyle()) {
            case 0 -> {
                // короткие пряди у висков
                graphics.fillOval(centerX - 27.5, headY - 11, 8.5, 17);
                graphics.fillOval(centerX + 19, headY - 11, 8.5, 17);
            }
            case 1 -> {
                // зачёс набок
                graphics.beginPath();
                graphics.moveTo(centerX - 21, headY - 13);
                graphics.quadraticCurveTo(centerX - 2, headY - 15, centerX + 16, headY - 10);
                graphics.quadraticCurveTo(centerX + 23, headY - 8, centerX + 26, headY - 1);
                graphics.quadraticCurveTo(centerX + 12, headY - 7, centerX - 4, headY - 8);
                graphics.quadraticCurveTo(centerX - 14, headY - 9, centerX - 22, headY - 5);
                graphics.closePath();
                graphics.fill();
                graphics.fillOval(centerX - 27.5, headY - 10, 7.5, 12);
            }
            case 2 -> {
                // длинные локоны уже нарисованы; маленькие пряди у висков
                graphics.fillOval(centerX - 27, headY - 11, 6.5, 12);
                graphics.fillOval(centerX + 20.5, headY - 11, 6.5, 12);
            }
            case 3 -> {
                // «ветер» влево
                graphics.beginPath();
                graphics.moveTo(centerX + 21, headY - 13);
                graphics.quadraticCurveTo(centerX + 4, headY - 16, centerX - 14, headY - 12);
                graphics.quadraticCurveTo(centerX - 26, headY - 10, centerX - 33, headY - 2);
                graphics.quadraticCurveTo(centerX - 22, headY - 8, centerX - 10, headY - 9.5);
                graphics.quadraticCurveTo(centerX + 6, headY - 10.5, centerX + 19, headY - 9.5);
                graphics.closePath();
                graphics.fill();
                graphics.fillOval(centerX + 20.5, headY - 10, 6.5, 12);
            }
            default -> {
                // nothing to draw
            }
        }
    }

    static void drawBeard(
            GraphicsContext graphics,
            double centerX,
            double headY,
            double faceWidth,
            CourtProfile profile
    ) {
        if (profile.colors().beardColor() == null || profile.hair().beardLength() <= 0) {
            return;
        }
        // Короткая щетина (beardLength <= 0.32) — полупрозрачная, полноценная борода — плотная
        double opacity = profile.hair().beardLength() <= 0.32 ? 0.42 : 0.96;
        double halfWidth = faceWidth * 0.92;
        double beardLength = profile.hair().beardLength();
        double beardTopY = headY + 10;
        graphics.setFill(CardPalette.withAlpha(profile.colors().beardColor(), opacity));
        graphics.beginPath();
        graphics.moveTo(centerX - halfWidth, beardTopY);
        graphics.bezierCurveTo(
                centerX - halfWidth * 1.12,
                beardTopY + 44 * beardLength,
                centerX - halfWidth * 0.42,
                beardTopY + 66 * beardLength,
                centerX,
                beardTopY + 72 * beardLength
        );
        graphics.bezierCurveTo(
                centerX + halfWidth * 0.42,
                beardTopY + 66 * beardLength,
                centerX + halfWidth * 1.12,
                beardTopY + 44 * beardLength,
                centerX + halfWidth,
                beardTopY
        );
        graphics.bezierCurveTo(
                centerX + halfWidth * 0.40,
                beardTopY + 14,
                centerX - halfWidth * 0.40,
                beardTopY + 14,
                centerX - halfWidth,
                beardTopY
        );
        graphics.closePath();
        graphics.fill();
        // Пряди на длинной бороде
        if (beardLength >= 0.7) {
            Color strand = CardPalette.withAlpha(
                    CardPalette.mixColors(profile.colors().beardColor(), Color.web("#000000"), 0.25),
                    0.35 * opacity
            );
            graphics.setStroke(strand);
            graphics.setLineWidth(1.2);
            graphics.beginPath();
            graphics.moveTo(centerX - halfWidth * 0.36, beardTopY + 22);
            graphics.quadraticCurveTo(
                    centerX - halfWidth * 0.32,
                    beardTopY + 48 * beardLength,
                    centerX - halfWidth * 0.10,
                    beardTopY + 64 * beardLength
            );
            graphics.stroke();
            graphics.beginPath();
            graphics.moveTo(centerX + halfWidth * 0.36, beardTopY + 22);
            graphics.quadraticCurveTo(
                    centerX + halfWidth * 0.32,
                    beardTopY + 48 * beardLength,
                    centerX + halfWidth * 0.10,
                    beardTopY + 64 * beardLength
            );
            graphics.stroke();
            CardDrawingPrimitives.drawLine(
                    graphics,
                    centerX,
                    beardTopY + 28,
                    centerX,
                    beardTopY + 62 * beardLength,
                    1.1,
                    CardPalette.withAlpha(
                            CardPalette.mixColors(profile.colors().beardColor(), Color.web("#000000"), 0.22),
                            0.30 * opacity
                    )
            );
        }
        // Усы: под носом, кончиками к уголкам рта
        if (profile.hair().hasMustache()) {
            graphics.setStroke(CardPalette.withAlpha(profile.colors().beardColor(), 0.92));
            graphics.setLineWidth(2.1);
            graphics.beginPath();
            graphics.moveTo(centerX - 0.4, headY + 6.3);
            graphics.quadraticCurveTo(centerX - 6, headY + 5.0, centerX - 11.4, headY + 8.1);
            graphics.stroke();
            graphics.beginPath();
            graphics.moveTo(centerX + 0.4, headY + 6.3);
            graphics.quadraticCurveTo(centerX + 6, headY + 5.0, centerX + 11.4, headY + 8.1);
            graphics.stroke();
        }
    }

    static void drawCourtEarrings(
            GraphicsContext graphics,
            double centerX,
            double headY,
            double faceWidth,
            CourtProfile profile
    ) {
        if (profile.details().earringStyle() <= 0 || profile.colors().earringColor() == null) {
            return;
        }
        double earringOffsetX = faceWidth + 1.6;
        double earringCenterY = headY + 7.5;
        for (int direction = -1; direction <= 1; direction += 2) {
            double earringX = centerX + direction * earringOffsetX;
            switch (profile.details().earringStyle()) {
                case 1 -> CardDrawingPrimitives.drawDot(
                        graphics,
                        earringX,
                        earringCenterY,
                        1.9,
                        profile.colors().earringColor()
                );
                case 2 -> {
                    CardDrawingPrimitives.drawLine(
                            graphics,
                            earringX,
                            earringCenterY - 1,
                            earringX,
                            earringCenterY + 3.5,
                            1.0,
                            CardPalette.goldColor(0.85)
                    );
                    CardDrawingPrimitives.drawDot(
                            graphics,
                            earringX,
                            earringCenterY + 5.2,
                            2.4,
                            profile.colors().earringColor()
                    );
                }
                case 3 -> CardDrawingPrimitives.drawDiamond(
                        graphics,
                        earringX,
                        earringCenterY + 3.0,
                        2.6,
                        4.2,
                        profile.colors().earringColor()
                );
                case 4 -> {
                    CardDrawingPrimitives.drawRing(
                            graphics,
                            earringX,
                            earringCenterY + 2.4,
                            2.5,
                            profile.colors().earringColor(),
                            1.3
                    );
                    CardDrawingPrimitives.drawDot(
                            graphics,
                            earringX,
                            earringCenterY + 2.4,
                            1.1,
                            CardPalette.rgbaColor(255, 255, 255, 0.85)
                    );
                }
                default -> {
                    // nothing to draw
                }
            }
        }
    }
}
