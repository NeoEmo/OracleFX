package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Лица, причёски, бороды и украшения придворных карт.
 */
public final class CourtFaceArt {
    private CourtFaceArt() {
    }

    public static void drawCourtHead(GraphicsContext graphics, Card card, int rank, double cx, Color accent) {
        // Индивидуальный профиль лица: у каждой из 16 придворных карт своя внешность
        CourtProfile profile = CourtProfiles.COURT_PROFILES[CardRenderUtils.suit(card).ordinal()][rank];
        double headR = rank == 0 ? 24 : 26;
        double headY = rank == 0 ? 228 : 224;
        double faceWidth = headR * profile.face().widthFactor();
        double faceHeight = headR * profile.face().heightFactor();
        // Шея и голова
        graphics.setFill(CardRenderUtils.mix(profile.colors().skin(), Color.web("#6b3b2e"), 0.30));
        graphics.fillRoundRect(cx - 10, 246, 20, 34, 8, 8);
        graphics.setFill(profile.colors().skin());
        graphics.fillOval(cx - faceWidth, headY - faceHeight, faceWidth * 2, faceHeight * 2.1);
        // Лёгкая тень у лица
        graphics.setFill(CardRenderUtils.rgba(150, 85, 72, 0.16));
        graphics.fillOval(cx - faceWidth * 0.8, headY + 2, faceWidth * 1.6, faceHeight * 0.9);
        drawCourtFace(graphics, cx, headY, faceWidth, profile);
        // Причёска/головной убор по рангу
        switch (rank) {
            case 0 -> {
                // Паж: мягкий берет с пером и прядями волос
                if (profile.hair().style() == 2) {
                    drawSlimLocks(graphics, cx, headY, profile.colors().hair(), 294);
                }
                graphics.setFill(CardRenderUtils.mix(accent, Color.web("#2a1655"), 0.45));
                graphics.fillOval(cx - 28, headY - 38, 56, 26);
                graphics.setStroke(CardRenderUtils.gold(0.8));
                graphics.setLineWidth(2.0);
                graphics.strokeArc(cx - 28, headY - 36, 56, 26, 0, 180, ArcType.OPEN);
                CardRenderUtils.leaf(
                        graphics,
                        cx + 24,
                        headY - 34,
                        22,
                        -48,
                        CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.9)
                );
                CardRenderUtils.star(graphics, cx - 22, headY - 28, 4, 5, 1.3, 0, CardRenderUtils.gold(0.9));
                drawPageHair(graphics, cx, headY, profile);
            }
            case 1 -> {
                // Рыцарь: шлем с плюмажем
                if (profile.hair().style() == 4) {
                    drawSlimLocks(graphics, cx, headY, profile.colors().hair(), 288);
                }
                graphics.setFill(Color.web("#8c9ab8"));
                graphics.beginPath();
                graphics.moveTo(cx - 28, headY - 2);
                graphics.bezierCurveTo(cx - 32, headY - 40, cx + 32, headY - 40, cx + 28, headY - 2);
                graphics.lineTo(cx + 24, headY - 18);
                graphics.lineTo(cx - 24, headY - 18);
                graphics.closePath();
                graphics.fill();
                graphics.setStroke(CardRenderUtils.gold(0.8));
                graphics.setLineWidth(2.0);
                graphics.strokeArc(cx - 28, headY - 42, 56, 42, 0, 180, ArcType.OPEN);
                CardRenderUtils.line(graphics, cx, headY - 6, cx, headY + 6, 1.6, CardRenderUtils.gold(0.7));
                // Плюмаж
                graphics.setStroke(accent);
                graphics.setLineWidth(6);
                graphics.beginPath();
                graphics.moveTo(cx + 4, headY - 36);
                graphics.bezierCurveTo(cx + 24, headY - 58, cx + 44, headY - 44, cx + 46, headY - 20);
                graphics.stroke();
                drawBeard(graphics, cx, headY, faceWidth, profile);
            }
            case 2 -> {
                // Королева: корона и длинные волосы (лицо открыто)
                drawQueenHair(graphics, cx, headY, profile);
                CardRenderUtils.crown(
                        graphics,
                        cx,
                        headY - 36,
                        0.82,
                        CardRenderUtils.gold(0.96),
                        profile.colors().crownJewel(),
                        true
                );
            }
            case 3 -> {
                // Король: волосы, корона и борода
                graphics.setFill(profile.colors().hair());
                graphics.fillOval(cx - faceWidth * 1.03, headY - 33, faceWidth * 2.06, 22);
                CardRenderUtils.crown(
                        graphics,
                        cx,
                        headY - 36,
                        1.0,
                        CardRenderUtils.gold(0.98),
                        profile.colors().crownJewel(),
                        false
                );
                drawBeard(graphics, cx, headY, faceWidth, profile);
            }
            default -> {
                // nothing to draw
            }
        }
        drawCourtEarrings(graphics, cx, headY, faceWidth, profile);
    }

    static void drawCourtFace(GraphicsContext graphics, double cx, double headY, double faceWidth, CourtProfile profile) {
        // Румянец
        if (profile.details().blush()) {
            graphics.setFill(CardRenderUtils.rgba(230, 110, 120, 0.20));
            graphics.fillOval(cx - faceWidth * 0.88, headY + 2.6, 9.5, 5.5);
            graphics.fillOval(cx + faceWidth * 0.88 - 9.5, headY + 2.6, 9.5, 5.5);
        }
        // Веснушки
        if (profile.details().freckles()) {
            Color freckleColor =
                    CardRenderUtils.alpha(
                            CardRenderUtils.mix(profile.colors().skin(), Color.web("#9a5a3a"), 0.65),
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
            for (double[] q : freckles) {
                CardRenderUtils.dot(graphics, cx + q[0], headY + q[1], 0.8, freckleColor);
            }
        }
        // Нос
        graphics.setStroke(CardRenderUtils.alpha(
                CardRenderUtils.mix(profile.colors().skin(), Color.web("#6b3b2e"), 0.55),
                0.80
        ));
        graphics.setLineWidth(1.25);
        graphics.beginPath();
        graphics.moveTo(cx - 1.1, headY + 2.0);
        graphics.quadraticCurveTo(cx - 1.9, headY + 4.4, cx + 0.7, headY + 4.9);
        graphics.stroke();

        double ex = Math.min(10.6, faceWidth * 0.40);
        double ey = headY - 1.6;
        Color lineColor = CardRenderUtils.mix(profile.colors().skin(), Color.web("#2a1528"), 0.78);
        switch (profile.face().eyes()) {
            case 0 -> {
                drawOpenEye(graphics, cx - ex, ey, 4.6, 2.8, profile.colors().iris(), 0, lineColor);
                drawOpenEye(graphics, cx + ex, ey, 4.6, 2.8, profile.colors().iris(), 0, lineColor);
            }
            case 1 -> {
                drawOpenEye(graphics, cx - ex, ey, 5.2, 3.3, profile.colors().iris(), 0, lineColor);
                drawOpenEye(graphics, cx + ex, ey, 5.2, 3.3, profile.colors().iris(), 0, lineColor);
            }
            case 2 -> {
                drawClosedEye(graphics, cx - ex, ey, -1, lineColor);
                drawClosedEye(graphics, cx + ex, ey, 1, lineColor);
            }
            case 3 -> {
                drawSternEye(graphics, cx - ex, ey, -1, profile.colors().iris(), lineColor);
                drawSternEye(graphics, cx + ex, ey, 1, profile.colors().iris(), lineColor);
            }
            case 4 -> {
                drawOpenEye(graphics, cx - ex, ey, 4.8, 2.9, profile.colors().iris(), 1.7, lineColor);
                drawOpenEye(graphics, cx + ex, ey, 4.8, 2.9, profile.colors().iris(), 1.7, lineColor);
            }
            default -> {
                // nothing to draw
            }
        }
        // Брови
        Color browColor = CardRenderUtils.mix(profile.colors().hair(), Color.web("#1f1426"), 0.35);
        double by = headY - 7.3;
        switch (profile.face().brows()) {
            case 0 -> {
                drawBrow(graphics, cx - ex, by, -1, 0, browColor, 1.6);
                drawBrow(graphics, cx + ex, by, 1, 0, browColor, 1.6);
            }
            case 1 -> {
                drawBrow(graphics, cx - ex, by, -1, 1, browColor, 1.7);
                drawBrow(graphics, cx + ex, by, 1, 1, browColor, 1.7);
            }
            case 2 -> {
                drawBrow(graphics, cx - ex, by, -1, 2, browColor, 1.9);
                drawBrow(graphics, cx + ex, by, 1, 2, browColor, 1.9);
            }
            case 3 -> {
                drawBrow(graphics, cx - ex, by, -1, 1, browColor, 1.6);
                drawBrow(graphics, cx + ex, by - 2.4, 1, 0, browColor, 1.6);
            }
            case 4 -> {
                drawBrow(graphics, cx - ex, by + 0.3, -1, 4, browColor, 1.2);
                drawBrow(graphics, cx + ex, by + 0.3, 1, 4, browColor, 1.2);
            }
            default -> {
                // nothing to draw
            }
        }
        // Губы
        double my = headY + 9.3;
        Color lipLine = profile.colors().lips() != null
                ? CardRenderUtils.mix(profile.colors().lips(), Color.web("#3a1626"), 0.45)
                : CardRenderUtils.mix(profile.colors().skin(), Color.web("#7a2f3c"), 0.62);
        if (profile.colors().lips() != null && profile.face().mouth() != 4) {
            graphics.setFill(CardRenderUtils.alpha(profile.colors().lips(), 0.45));
            graphics.fillOval(cx - 3.2, my + 0.2, 6.4, 2.9);
        }
        graphics.setStroke(lipLine);
        graphics.setLineWidth(1.5);
        switch (profile.face().mouth()) {
            case 0 -> {
                graphics.beginPath();
                graphics.moveTo(cx - 4.8, my - 0.3);
                graphics.quadraticCurveTo(cx, my + 2.3, cx + 4.8, my - 0.3);
                graphics.stroke();
            }
            case 1 -> {
                graphics.beginPath();
                graphics.moveTo(cx - 6.2, my - 0.7);
                graphics.quadraticCurveTo(cx, my + 3.7, cx + 6.2, my - 0.7);
                graphics.stroke();
            }
            case 2 -> CardRenderUtils.line(graphics, cx - 4.2, my + 0.4, cx + 4.2, my + 0.4, 1.5, lipLine);
            case 3 -> {
                graphics.beginPath();
                graphics.moveTo(cx - 5.2, my + 0.9);
                graphics.quadraticCurveTo(cx + 1.2, my + 2.7, cx + 6.0, my - 1.4);
                graphics.stroke();
                CardRenderUtils.dot(graphics, cx + 6.4, my - 1.8, 0.8, lipLine);
            }
            case 4 -> {
                graphics.beginPath();
                graphics.moveTo(cx - 5.0, my + 1.5);
                graphics.quadraticCurveTo(cx, my - 1.0, cx + 5.0, my + 1.5);
                graphics.stroke();
            }
            default -> {
                // nothing to draw
            }
        }
        // Родинка
        if (profile.details().mole()) {
            CardRenderUtils.dot(
                    graphics,
                    cx + faceWidth * 0.44,
                    headY + 5.6,
                    0.95,
                    CardRenderUtils.rgba(70, 35, 45, 0.85)
            );
        }
    }

    static void drawOpenEye(
            GraphicsContext graphics,
            double x,
            double y,
            double halfWidth,
            double halfHeight,
            Color iris,
            double shift,
            Color lineColor
    ) {
        graphics.setFill(CardRenderUtils.rgba(252, 246, 240, 0.96));
        graphics.fillOval(x - halfWidth, y - halfHeight, halfWidth * 2, halfHeight * 2);
        double r = halfHeight * 0.80;
        double ix = x + shift;
        CardRenderUtils.dot(graphics, ix, y + 0.15, r, iris);
        CardRenderUtils.dot(graphics, ix, y + 0.15, r * 0.48, CardRenderUtils.rgba(22, 12, 30, 0.92));
        CardRenderUtils.dot(
                graphics,
                ix - r * 0.34,
                y - r * 0.30,
                Math.max(0.6, r * 0.30),
                CardRenderUtils.rgba(255, 255, 255, 0.92)
        );
        // Верхнее веко с ресничным контуром
        graphics.setStroke(lineColor);
        graphics.setLineWidth(1.45);
        graphics.beginPath();
        graphics.moveTo(x - halfWidth - 0.5, y + 0.2);
        graphics.quadraticCurveTo(x, y - halfHeight - 1.6, x + halfWidth + 0.5, y + 0.2);
        graphics.stroke();
        // Нижнее веко
        graphics.setStroke(CardRenderUtils.alpha(lineColor, 0.30));
        graphics.setLineWidth(0.9);
        graphics.beginPath();
        graphics.moveTo(x - halfWidth * 0.8, y + halfHeight * 0.75);
        graphics.quadraticCurveTo(x, y + halfHeight + 0.5, x + halfWidth * 0.8, y + halfHeight * 0.75);
        graphics.stroke();
    }

    static void drawClosedEye(GraphicsContext graphics, double x, double y, int side, Color lineColor) {
        graphics.setStroke(lineColor);
        graphics.setLineWidth(1.6);
        graphics.beginPath();
        graphics.moveTo(x - 5.0, y + 0.1);
        graphics.quadraticCurveTo(x, y + 3.2, x + 5.0, y + 0.1);
        graphics.stroke();
        // Ресничка у внешнего уголка
        CardRenderUtils.line(graphics, x + side * 5.0, y + 0.1, x + side * 6.6, y - 1.1, 1.2, lineColor);
    }

    static void drawSternEye(GraphicsContext graphics, double x, double y, int side, Color iris, Color lineColor) {
        graphics.setFill(CardRenderUtils.rgba(250, 244, 238, 0.95));
        graphics.fillOval(x - 4.8, y - 1.7, 9.6, 3.4);
        CardRenderUtils.dot(graphics, x, y + 0.1, 1.85, iris);
        CardRenderUtils.dot(graphics, x, y + 0.1, 0.9, CardRenderUtils.rgba(22, 12, 30, 0.92));
        CardRenderUtils.dot(graphics, x - 0.5, y - 0.35, 0.55, CardRenderUtils.rgba(255, 255, 255, 0.9));
        // Верхнее веко: внешний уголок выше внутреннего
        graphics.setStroke(lineColor);
        graphics.setLineWidth(1.6);
        graphics.beginPath();
        graphics.moveTo(x + side * 5.2, y - 0.9);
        graphics.quadraticCurveTo(x, y - 1.6, x - side * 5.2, y + 0.8);
        graphics.stroke();
    }

    static void drawBrow(GraphicsContext graphics, double x, double y, int side, int style, Color color, double lw) {
        graphics.setStroke(color);
        graphics.setLineWidth(lw);
        graphics.beginPath();
        switch (style) {
            case 0 -> {
                // мягкая дуга
                graphics.moveTo(x - 5.2, y + 0.9);
                graphics.quadraticCurveTo(x, y - 1.7, x + 5.2, y + 0.9);
            }
            case 1 -> {
                // спокойная прямая
                graphics.moveTo(x - 5.0, y + 0.3);
                graphics.quadraticCurveTo(x, y - 0.4, x + 5.0, y + 0.1);
            }
            case 2 -> {
                // суровая: внешний конец вверх, внутренний вниз
                graphics.moveTo(x + side * 5.4, y - 0.9);
                graphics.quadraticCurveTo(x, y + 0.1, x - side * 5.4, y + 1.6);
            }
            case 4 -> {
                // тонкая изящная дуга
                graphics.moveTo(x - side * 5.6, y + 1.2);
                graphics.quadraticCurveTo(x, y - 2.6, x + side * 5.6, y + 1.8);
            }
            default -> {
                graphics.moveTo(x - 5, y);
                graphics.lineTo(x + 5, y);
            }
        }
        graphics.stroke();
    }

    static void drawQueenHair(GraphicsContext graphics, double cx, double headY, CourtProfile profile) {
        Color hair = profile.colors().hair();
        boolean wavy = profile.hair().style() == 1 || profile.hair().style() == 2;
        int hairStyle = profile.hair().style();
        double[] hairSizes = switch (hairStyle) {
            case 2 -> new double[] {50, 42};
            case 1 -> new double[] {48, 40};
            default -> new double[] {44, 44};
        };
        double out = hairSizes[0];
        double mid = hairSizes[1];
        double end = profile.hair().style() == 2 ? 36 : 34;
        graphics.setFill(hair);
        // Левая прядь
        graphics.beginPath();
        graphics.moveTo(cx - 24, headY - 18);
        graphics.bezierCurveTo(cx - out, headY + 14, cx - mid, headY + 54, cx - end, 302);
        graphics.lineTo(cx - 16, 296);
        graphics.bezierCurveTo(cx - 24, headY + 42, cx - 22, headY + 10, cx - 13, headY - 16);
        graphics.closePath();
        graphics.fill();
        // Правая прядь
        graphics.beginPath();
        graphics.moveTo(cx + 24, headY - 18);
        graphics.bezierCurveTo(cx + out, headY + 14, cx + mid, headY + 54, cx + end, 302);
        graphics.lineTo(cx + 16, 296);
        graphics.bezierCurveTo(cx + 24, headY + 42, cx + 22, headY + 10, cx + 13, headY - 16);
        graphics.closePath();
        graphics.fill();
        if (profile.hair().style() == 2) {
            // Круглые завитки у плеч
            graphics.fillOval(cx - end - 8, 288, 16, 18);
            graphics.fillOval(cx + end - 8, 288, 16, 18);
        }
        // Шапочка волос надо лбом
        graphics.fillOval(cx - 27, headY - 35, 54, 24);
        // Блик на волосах
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.mix(hair, Color.WHITE, 0.45), 0.42));
        graphics.setLineWidth(1.5);
        graphics.beginPath();
        graphics.moveTo(cx - 16, headY - 26);
        graphics.quadraticCurveTo(cx, headY - 32, cx + 16, headY - 26);
        graphics.stroke();
        if (wavy) {
            graphics.beginPath();
            graphics.moveTo(cx - 31, headY + 12);
            graphics.quadraticCurveTo(cx - 37, headY + 30, cx - 32, headY + 46);
            graphics.stroke();
            graphics.beginPath();
            graphics.moveTo(cx + 31, headY + 12);
            graphics.quadraticCurveTo(cx + 37, headY + 30, cx + 32, headY + 46);
            graphics.stroke();
        }
    }

    static void drawSlimLocks(GraphicsContext graphics, double cx, double headY, Color hair, double endY) {
        graphics.setFill(hair);
        // Левая прядь
        graphics.beginPath();
        graphics.moveTo(cx - 23, headY - 16);
        graphics.bezierCurveTo(cx - 40, headY + 12, cx - 36, headY + 44, cx - 29, endY);
        graphics.lineTo(cx - 15, endY - 5);
        graphics.bezierCurveTo(cx - 21, headY + 36, cx - 21, headY + 8, cx - 12, headY - 15);
        graphics.closePath();
        graphics.fill();
        // Правая прядь
        graphics.beginPath();
        graphics.moveTo(cx + 23, headY - 16);
        graphics.bezierCurveTo(cx + 40, headY + 12, cx + 36, headY + 44, cx + 29, endY);
        graphics.lineTo(cx + 15, endY - 5);
        graphics.bezierCurveTo(cx + 21, headY + 36, cx + 21, headY + 8, cx + 12, headY - 15);
        graphics.closePath();
        graphics.fill();
    }

    static void drawPageHair(GraphicsContext graphics, double cx, double headY, CourtProfile profile) {
        graphics.setFill(profile.colors().hair());
        switch (profile.hair().style()) {
            case 0 -> {
                // короткие пряди у висков
                graphics.fillOval(cx - 27.5, headY - 11, 8.5, 17);
                graphics.fillOval(cx + 19, headY - 11, 8.5, 17);
            }
            case 1 -> {
                // зачёс набок
                graphics.beginPath();
                graphics.moveTo(cx - 21, headY - 13);
                graphics.quadraticCurveTo(cx - 2, headY - 15, cx + 16, headY - 10);
                graphics.quadraticCurveTo(cx + 23, headY - 8, cx + 26, headY - 1);
                graphics.quadraticCurveTo(cx + 12, headY - 7, cx - 4, headY - 8);
                graphics.quadraticCurveTo(cx - 14, headY - 9, cx - 22, headY - 5);
                graphics.closePath();
                graphics.fill();
                graphics.fillOval(cx - 27.5, headY - 10, 7.5, 12);
            }
            case 2 -> {
                // длинные локоны уже нарисованы; маленькие пряди у висков
                graphics.fillOval(cx - 27, headY - 11, 6.5, 12);
                graphics.fillOval(cx + 20.5, headY - 11, 6.5, 12);
            }
            case 3 -> {
                // «ветер» влево
                graphics.beginPath();
                graphics.moveTo(cx + 21, headY - 13);
                graphics.quadraticCurveTo(cx + 4, headY - 16, cx - 14, headY - 12);
                graphics.quadraticCurveTo(cx - 26, headY - 10, cx - 33, headY - 2);
                graphics.quadraticCurveTo(cx - 22, headY - 8, cx - 10, headY - 9.5);
                graphics.quadraticCurveTo(cx + 6, headY - 10.5, cx + 19, headY - 9.5);
                graphics.closePath();
                graphics.fill();
                graphics.fillOval(cx + 20.5, headY - 10, 6.5, 12);
            }
            default -> {
                // nothing to draw
            }
        }
    }

    static void drawBeard(GraphicsContext graphics, double cx, double headY, double faceWidth, CourtProfile profile) {
        if (profile.colors().beard() == null || profile.hair().beardLength() <= 0) {
            return;
        }
        // Короткая щетина (beardLength <= 0.32) — полупрозрачная, полноценная борода — плотная
        double opacity = profile.hair().beardLength() <= 0.32 ? 0.42 : 0.96;
        double halfWidth = faceWidth * 0.92;
        double beardLength = profile.hair().beardLength();
        double topY = headY + 10;
        graphics.setFill(CardRenderUtils.alpha(profile.colors().beard(), opacity));
        graphics.beginPath();
        graphics.moveTo(cx - halfWidth, topY);
        graphics.bezierCurveTo(
                cx - halfWidth * 1.12,
                topY + 44 * beardLength,
                cx - halfWidth * 0.42,
                topY + 66 * beardLength,
                cx,
                topY + 72 * beardLength
        );
        graphics.bezierCurveTo(
                cx + halfWidth * 0.42,
                topY + 66 * beardLength,
                cx + halfWidth * 1.12,
                topY + 44 * beardLength,
                cx + halfWidth,
                topY
        );
        graphics.bezierCurveTo(cx + halfWidth * 0.40, topY + 14, cx - halfWidth * 0.40, topY + 14, cx - halfWidth, topY);
        graphics.closePath();
        graphics.fill();
        // Пряди на длинной бороде
        if (beardLength >= 0.7) {
            Color strand = CardRenderUtils.alpha(
                    CardRenderUtils.mix(profile.colors().beard(), Color.web("#000000"), 0.25),
                    0.35 * opacity
            );
            graphics.setStroke(strand);
            graphics.setLineWidth(1.2);
            graphics.beginPath();
            graphics.moveTo(cx - halfWidth * 0.36, topY + 22);
            graphics.quadraticCurveTo(
                    cx - halfWidth * 0.32,
                    topY + 48 * beardLength,
                    cx - halfWidth * 0.10,
                    topY + 64 * beardLength
            );
            graphics.stroke();
            graphics.beginPath();
            graphics.moveTo(cx + halfWidth * 0.36, topY + 22);
            graphics.quadraticCurveTo(
                    cx + halfWidth * 0.32,
                    topY + 48 * beardLength,
                    cx + halfWidth * 0.10,
                    topY + 64 * beardLength
            );
            graphics.stroke();
            CardRenderUtils.line(
                    graphics,
                    cx,
                    topY + 28,
                    cx,
                    topY + 62 * beardLength,
                    1.1,
                    CardRenderUtils.alpha(
                            CardRenderUtils.mix(profile.colors().beard(), Color.web("#000000"), 0.22),
                            0.30 * opacity
                    )
            );
        }
        // Усы: под носом, кончиками к уголкам рта
        if (profile.hair().mustache()) {
            graphics.setStroke(CardRenderUtils.alpha(profile.colors().beard(), 0.92));
            graphics.setLineWidth(2.1);
            graphics.beginPath();
            graphics.moveTo(cx - 0.4, headY + 6.3);
            graphics.quadraticCurveTo(cx - 6, headY + 5.0, cx - 11.4, headY + 8.1);
            graphics.stroke();
            graphics.beginPath();
            graphics.moveTo(cx + 0.4, headY + 6.3);
            graphics.quadraticCurveTo(cx + 6, headY + 5.0, cx + 11.4, headY + 8.1);
            graphics.stroke();
        }
    }

    static void drawCourtEarrings(
            GraphicsContext graphics,
            double cx,
            double headY,
            double faceWidth,
            CourtProfile profile
    ) {
        if (profile.details().earringStyle() <= 0 || profile.colors().earring() == null) {
            return;
        }
        double x = faceWidth + 1.6;
        double y = headY + 7.5;
        for (int side = -1; side <= 1; side += 2) {
            double ex = cx + side * x;
            switch (profile.details().earringStyle()) {
                case 1 -> CardRenderUtils.dot(graphics, ex, y, 1.9, profile.colors().earring());
                case 2 -> {
                    CardRenderUtils.line(graphics, ex, y - 1, ex, y + 3.5, 1.0, CardRenderUtils.gold(0.85));
                    CardRenderUtils.dot(graphics, ex, y + 5.2, 2.4, profile.colors().earring());
                }
                case 3 -> CardRenderUtils.diamond(graphics, ex, y + 3.0, 2.6, 4.2, profile.colors().earring());
                case 4 -> {
                    CardRenderUtils.ring(graphics, ex, y + 2.4, 2.5, profile.colors().earring(), 1.3);
                    CardRenderUtils.dot(graphics, ex, y + 2.4, 1.1, CardRenderUtils.rgba(255, 255, 255, 0.85));
                }
                default -> {
                    // nothing to draw
                }
            }
        }
    }
}
