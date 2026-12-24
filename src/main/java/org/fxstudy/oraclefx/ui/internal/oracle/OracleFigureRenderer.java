package org.fxstudy.oraclefx.ui.internal.oracle;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.ui.internal.AppPalette;

/**
 * Отрисовка фигуры Оракула: одежда, руки, голова, украшения.
 */
public final class OracleFigureRenderer {
    private OracleFigureRenderer() {
    }

    public static void drawRobe(GraphicsContext graphics, double visionGlow) {
        graphics.save();
        graphics.setFill(OraclePalette.ROBE);
        graphics.beginPath();
        graphics.moveTo(380, 436);
        graphics.bezierCurveTo(330, 436, 298, 462, 258, 506);
        graphics.bezierCurveTo(224, 546, 208, 620, 212, 780);
        graphics.lineTo(548, 780);
        graphics.bezierCurveTo(552, 620, 536, 546, 502, 506);
        graphics.bezierCurveTo(462, 462, 430, 436, 380, 436);
        graphics.closePath();
        graphics.fill();
        // Золотая отделка по вороту/плечам
        graphics.setStroke(OraclePrimitives.goldColor(0.42));
        graphics.setLineWidth(2.4);
        graphics.beginPath();
        graphics.moveTo(258, 506);
        graphics.bezierCurveTo(292, 468, 332, 448, 380, 444);
        graphics.bezierCurveTo(428, 448, 468, 468, 502, 506);
        graphics.stroke();
        // Складки ткани
        graphics.setStroke(Color.rgb(10, 4, 24, 0.35));
        graphics.setLineWidth(2.2);
        graphics.beginPath();
        graphics.moveTo(330, 520);
        graphics.bezierCurveTo(318, 590, 314, 660, 318, 760);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(430, 520);
        graphics.bezierCurveTo(442, 590, 446, 660, 442, 760);
        graphics.stroke();

        graphics.setStroke(Color.rgb(200, 150, 255, 0.10));
        graphics.setLineWidth(2.4);
        graphics.beginPath();
        graphics.moveTo(352, 520);
        graphics.bezierCurveTo(346, 600, 346, 670, 352, 760);
        graphics.stroke();
        // Звёзды на одежде
        OraclePrimitives.drawFourPointStar(graphics, 292, 566, 7, OraclePrimitives.goldColor(0.5));
        OraclePrimitives.drawFourPointStar(graphics, 468, 566, 7, OraclePrimitives.goldColor(0.5));
        OraclePrimitives.drawFourPointStar(graphics, 268, 630, 5, OraclePrimitives.goldColor(0.35));
        OraclePrimitives.drawFourPointStar(graphics, 492, 630, 5, OraclePrimitives.goldColor(0.35));
        OraclePrimitives.drawFourPointStar(graphics, 314, 640, 4, OraclePrimitives.goldColor(0.3));
        OraclePrimitives.drawFourPointStar(graphics, 446, 640, 4, OraclePrimitives.goldColor(0.3));

        if (visionGlow > 0.02) {
            graphics.setGlobalAlpha(Math.min(0.25, visionGlow * 0.25));
            graphics.setFill(Color.web("#9ff7ee"));
            graphics.fillOval(275, 480, 210, 200);
        }
        graphics.restore();
    }

    public static void drawNeck(GraphicsContext graphics) {
        graphics.save();
        graphics.setFill(OraclePalette.NECK);
        graphics.fillRoundRect(358, 382, 44, 84, 20, 20);
        graphics.setFill(Color.rgb(140, 84, 60, 0.35));
        graphics.fillOval(358, 386, 44, 22);
        graphics.restore();
    }

    public static void drawHead(
            GraphicsContext graphics,
            double headOffsetX,
            double headOffsetY,
            double tiltDegrees,
            double blink,
            double mouthOpen,
            double visionGlow,
            double elapsedSeconds,
            boolean isTalking
    ) {
        graphics.save();
        graphics.translate(380 + headOffsetX, 342 + headOffsetY);
        graphics.rotate(tiltDegrees);
        graphics.translate(-380, -342);
        // Внешняя часть платка/капюшона
        graphics.setFill(OraclePalette.HOOD);
        graphics.beginPath();
        graphics.moveTo(380, 214);
        graphics.bezierCurveTo(310, 214, 280, 268, 284, 340);
        graphics.bezierCurveTo(286, 382, 302, 412, 330, 434);
        graphics.lineTo(430, 434);
        graphics.bezierCurveTo(458, 412, 474, 382, 476, 340);
        graphics.bezierCurveTo(480, 268, 450, 214, 380, 214);
        graphics.closePath();
        graphics.fill();
        // Узор на платке: звёзды и полумесяц
        OraclePrimitives.drawFourPointStar(graphics, 302, 300, 6.5, OraclePrimitives.goldColor(0.55));
        OraclePrimitives.drawFourPointStar(graphics, 458, 300, 6.5, OraclePrimitives.goldColor(0.55));
        OraclePrimitives.drawFourPointStar(graphics, 294, 356, 4.5, OraclePrimitives.goldColor(0.4));
        OraclePrimitives.drawFourPointStar(graphics, 466, 356, 4.5, OraclePrimitives.goldColor(0.4));
        OraclePrimitives.drawFourPointStar(graphics, 318, 262, 4.0, OraclePrimitives.goldColor(0.4));
        OraclePrimitives.drawFourPointStar(graphics, 442, 262, 4.0, OraclePrimitives.goldColor(0.4));
        OraclePrimitives.drawFourPointStar(graphics, 316, 402, 3.5, OraclePrimitives.goldColor(0.35));
        OraclePrimitives.drawFourPointStar(graphics, 444, 402, 3.5, OraclePrimitives.goldColor(0.35));
        OraclePrimitives.drawCrescent(graphics, 380, 238, 8.5, OraclePrimitives.goldColor(0.62));
        // Золотой ободок вокруг лица
        graphics.setStroke(OraclePrimitives.goldColor(0.75));
        graphics.setLineWidth(3.0);
        graphics.strokeOval(318, 262, 124, 144);
        // Лицо
        graphics.setFill(OraclePalette.FACE);
        graphics.fillOval(327, 271, 106, 126);
        // Румянец
        graphics.setFill(Color.rgb(232, 120, 128, 0.16));
        graphics.fillOval(336, 348, 28, 16);
        graphics.fillOval(396, 348, 28, 16);
        // Волосы у висков
        graphics.setFill(Color.web("#2b1223"));
        graphics.beginPath();
        graphics.moveTo(337, 282);
        graphics.bezierCurveTo(321, 305, 321, 337, 334, 361);
        graphics.bezierCurveTo(328, 336, 331, 308, 347, 288);
        graphics.closePath();
        graphics.fill();
        graphics.beginPath();
        graphics.moveTo(423, 282);
        graphics.bezierCurveTo(439, 305, 439, 337, 426, 361);
        graphics.bezierCurveTo(432, 336, 429, 308, 413, 288);
        graphics.closePath();
        graphics.fill();
        // Брови
        double browLift = 1.8 * visionGlow + (isTalking ? 0.9 : 0.0) + (blink > 0.3 ? -0.6 : 0.0);
        graphics.setStroke(Color.web("#3a1b2d"));
        graphics.setLineWidth(2.8);
        graphics.beginPath();
        graphics.moveTo(344, 315);
        graphics.quadraticCurveTo(356, 306 - browLift, 369, 312);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(391, 312);
        graphics.quadraticCurveTo(404, 306 - browLift, 416, 315);
        graphics.stroke();
        // Глаза
        double eyeOpen = Math.max(0.0, 1.0 - blink) * (1.0 - 0.10 * visionGlow);
        double lookX = Math.sin(elapsedSeconds * 0.65) * 1.5;
        double lookY = Math.cos(elapsedSeconds * 0.83) * 0.5 - visionGlow * 0.8;
        drawEye(graphics, 356, 331, eyeOpen, false, lookX, lookY, visionGlow);
        drawEye(graphics, 404, 331, eyeOpen, true, lookX, lookY, visionGlow);
        // Нос
        graphics.setStroke(Color.rgb(176, 110, 82, 0.85));
        graphics.setLineWidth(1.8);
        graphics.beginPath();
        graphics.moveTo(381, 337);
        graphics.quadraticCurveTo(378, 347, 376, 352);
        graphics.quadraticCurveTo(380, 355, 384, 352);
        graphics.stroke();
        // Губы
        drawLips(graphics, 380, 368, mouthOpen);
        // Передняя драпировка платка на плечи
        graphics.setFill(OraclePalette.SCARF_FRONT);
        graphics.beginPath();
        graphics.moveTo(326, 394);
        graphics.bezierCurveTo(300, 412, 276, 438, 286, 470);
        graphics.bezierCurveTo(320, 512, 440, 512, 474, 470);
        graphics.bezierCurveTo(484, 438, 460, 412, 434, 394);
        graphics.closePath();
        graphics.fill();

        graphics.setStroke(OraclePrimitives.goldColor(0.6));
        graphics.setLineWidth(2.4);
        graphics.beginPath();
        graphics.moveTo(286, 470);
        graphics.bezierCurveTo(320, 512, 440, 512, 474, 470);
        graphics.stroke();
        OraclePrimitives.drawFourPointStar(graphics, 326, 446, 5, OraclePrimitives.goldColor(0.45));
        OraclePrimitives.drawFourPointStar(graphics, 434, 446, 5, OraclePrimitives.goldColor(0.45));

        graphics.restore();
        // Серьги-полумесяцы (качаются относительно головы)
        double sway = Math.sin(elapsedSeconds * 1.55) * 9.0
                + Math.sin(elapsedSeconds * 2.3 + 1.0) * 4.0
                + visionGlow * Math.sin(elapsedSeconds * 5.0) * 10.0;
        drawEarring(graphics, 314 + headOffsetX, 372 + headOffsetY, sway);
        drawEarring(graphics, 446 + headOffsetX, 372 + headOffsetY, -sway);
    }

    public static void drawEye(
            GraphicsContext graphics,
            double eyeX,
            double eyeY,
            double openAmount,
            boolean rightEye,
            double lookX,
            double lookY,
            double visionGlow
    ) {
        graphics.save();
        double halfWidth = 12.5;
        if (openAmount < 0.12) {
            // Закрытый глаз — изогнутая линия с ресницей
            graphics.setStroke(Color.web("#33152a"));
            graphics.setLineWidth(2.4);
            graphics.beginPath();
            graphics.moveTo(eyeX - halfWidth, eyeY);
            graphics.quadraticCurveTo(eyeX, eyeY + 4.5, eyeX + halfWidth, eyeY);
            graphics.stroke();
            double direction = rightEye ? 1 : -1;
            graphics.beginPath();
            graphics.moveTo(eyeX + direction * halfWidth, eyeY);
            graphics.lineTo(eyeX + direction * (halfWidth + 4), eyeY - 2.5);
            graphics.stroke();
            graphics.restore();
            return;
        }

        double halfHeight = 8.5 * openAmount;
        // Белок
        graphics.beginPath();
        graphics.moveTo(eyeX - halfWidth, eyeY);
        graphics.quadraticCurveTo(eyeX, eyeY - halfHeight, eyeX + halfWidth, eyeY);
        graphics.quadraticCurveTo(eyeX, eyeY + halfHeight * 0.85, eyeX - halfWidth, eyeY);
        graphics.closePath();
        graphics.setFill(Color.web("#fff8ef"));
        graphics.fill();
        // Радужка/зрачок под клипом по форме глаза
        graphics.save();
        graphics.beginPath();
        graphics.moveTo(eyeX - halfWidth, eyeY);
        graphics.quadraticCurveTo(eyeX, eyeY - halfHeight, eyeX + halfWidth, eyeY);
        graphics.quadraticCurveTo(eyeX, eyeY + halfHeight * 0.85, eyeX - halfWidth, eyeY);
        graphics.closePath();
        graphics.clip();

        double irisCenterX = eyeX + lookX;
        double irisCenterY = eyeY + lookY;

        if (visionGlow > 0.02) {
            graphics.setGlobalAlpha(Math.min(0.55, visionGlow * 0.7));
            graphics.setFill(Color.web("#7ff6ea"));
            graphics.fillOval(irisCenterX - 10, irisCenterY - 10, 20, 20);
            graphics.setGlobalAlpha(1.0);
        }
        graphics.setFill(Color.web("#1f8088"));
        graphics.fillOval(irisCenterX - 6.3, irisCenterY - 6.3, 12.6, 12.6);
        graphics.setFill(Color.web("#45d6c9"));
        graphics.fillOval(irisCenterX - 5.2, irisCenterY - 5.2, 10.4, 10.4);
        graphics.setFill(Color.web("#190d2b"));
        graphics.fillOval(irisCenterX - 2.7, irisCenterY - 2.7, 5.4, 5.4);
        graphics.setFill(Color.rgb(255, 255, 255, 0.92));
        graphics.fillOval(irisCenterX - 3.6, irisCenterY - 3.6, 2.8, 2.8);
        graphics.restore();
        // Верхнее веко с подводкой
        graphics.setStroke(Color.web("#2b1224"));
        graphics.setLineWidth(2.3);
        graphics.beginPath();
        graphics.moveTo(eyeX - halfWidth, eyeY);
        graphics.quadraticCurveTo(eyeX, eyeY - halfHeight, eyeX + halfWidth, eyeY);
        graphics.stroke();
        // Стрелка
        double direction = rightEye ? 1 : -1;
        graphics.setLineWidth(2.0);
        graphics.beginPath();
        graphics.moveTo(eyeX + direction * halfWidth, eyeY);
        graphics.lineTo(eyeX + direction * (halfWidth + 4.5), eyeY - 2.8);
        graphics.stroke();

        graphics.restore();
    }

    public static void drawLips(GraphicsContext graphics, double centerX, double centerY, double mouthOpen) {
        graphics.save();
        double shift = mouthOpen * 9.0;
        if (mouthOpen > 0.08) {
            graphics.setFill(Color.web("#3a1225"));
            graphics.fillOval(centerX - 10, centerY - 2, 20, 6 + shift * 0.9);
        }
        // Верхняя губа
        graphics.beginPath();
        graphics.moveTo(centerX - 14, centerY);
        graphics.bezierCurveTo(centerX - 9, centerY - 6, centerX - 3, centerY - 4, centerX, centerY - 3);
        graphics.bezierCurveTo(centerX + 3, centerY - 4, centerX + 9, centerY - 6, centerX + 14, centerY);
        graphics.bezierCurveTo(centerX + 8, centerY + 1.5, centerX + 4, centerY + 1.5, centerX, centerY + 1);
        graphics.bezierCurveTo(centerX - 4, centerY + 1.5, centerX - 8, centerY + 1.5, centerX - 14, centerY);
        graphics.closePath();
        graphics.setFill(Color.web("#b24a6b"));
        graphics.fill();
        // Нижняя губа (опускается при открытом рте)
        graphics.beginPath();
        graphics.moveTo(centerX - 13, centerY + 1.8);
        graphics.bezierCurveTo(
                centerX - 8,
                centerY + 9 + shift,
                centerX + 8,
                centerY + 9 + shift,
                centerX + 13,
                centerY + 1.8
        );
        graphics.bezierCurveTo(
                centerX + 6,
                centerY + 2.6 + shift * 0.85,
                centerX - 6,
                centerY + 2.6 + shift * 0.85,
                centerX - 13,
                centerY + 1.8
        );
        graphics.closePath();
        graphics.setFill(Color.web("#d45d82"));
        graphics.fill();
        // Блик на нижней губе
        graphics.setStroke(Color.rgb(255, 190, 205, 0.5));
        graphics.setLineWidth(1.2);
        graphics.beginPath();
        graphics.moveTo(centerX - 5, centerY + 4.6 + shift * 0.72);
        graphics.quadraticCurveTo(centerX, centerY + 5.8 + shift * 0.8, centerX + 5, centerY + 4.6 + shift * 0.72);
        graphics.stroke();
        graphics.restore();
    }

    public static void drawEarring(GraphicsContext graphics, double anchorX, double anchorY, double swayDegrees) {
        graphics.save();
        graphics.translate(anchorX, anchorY);
        graphics.rotate(swayDegrees);
        graphics.setStroke(OraclePrimitives.goldColor(0.85));
        graphics.setLineWidth(1.6);
        graphics.beginPath();
        graphics.moveTo(0, 0);
        graphics.lineTo(0, 13);
        graphics.stroke();
        graphics.setFill(OraclePrimitives.goldColor(0.95));
        graphics.fillOval(-2.6, 10, 5.2, 5.2);
        OraclePrimitives.drawCrescent(graphics, 0, 23, 8.0, OraclePrimitives.goldColor(0.95));
        graphics.restore();
    }

    public static void drawNecklace(GraphicsContext graphics) {
        graphics.save();
        double startX = 336, startY = 458, controlX = 380, controlY = 532, endX = 424, endY = 458;
        graphics.setStroke(OraclePrimitives.goldColor(0.75));
        graphics.setLineWidth(1.8);
        graphics.beginPath();
        graphics.moveTo(startX, startY);
        graphics.quadraticCurveTo(controlX, controlY, endX, endY);
        graphics.stroke();

        for (int beadIndex = 1; beadIndex <= 8; beadIndex++) {
            double progress = beadIndex / 9.0;
            double inverse = 1 - progress;
            double beadX = inverse * inverse * startX
                    + 2 * inverse * progress * controlX
                    + progress * progress * endX;
            double beadY = inverse * inverse * startY
                    + 2 * inverse * progress * controlY
                    + progress * progress * endY;
            graphics.setFill(OraclePrimitives.goldColor(0.95));
            graphics.fillOval(beadX - 4.2, beadY - 4.2, 8.4, 8.4);
            graphics.setStroke(Color.rgb(130, 90, 30, 0.75));
            graphics.setLineWidth(1.0);
            graphics.strokeOval(beadX - 4.2, beadY - 4.2, 8.4, 8.4);
            graphics.setFill(Color.rgb(255, 240, 190, 0.75));
            graphics.fillOval(beadX - 1.8, beadY - 2.2, 2.2, 2.2);
        }
        // Центральный самоцвет
        double gemX = 380, gemY = 498;
        graphics.setFill(OraclePrimitives.goldColor(0.95));
        graphics.fillOval(gemX - 8.5, gemY - 8.5, 17, 17);
        graphics.setFill(AppPalette.TEAL);
        graphics.fillOval(gemX - 4.8, gemY - 4.8, 9.6, 9.6);
        graphics.setFill(Color.rgb(255, 255, 255, 0.8));
        graphics.fillOval(gemX - 2.6, gemY - 3.0, 2.8, 2.8);
        graphics.restore();
    }

    public static void drawArms(GraphicsContext graphics, double elapsedSeconds, double visionGlow) {
        double hover = Math.sin(elapsedSeconds * 1.7) * 4.0 + Math.sin(elapsedSeconds * 0.9 + 1.0) * 2.0;
        double lift = visionGlow * 17.0;
        double inward = visionGlow * 7.0;
        double palmX = 290 - inward;
        double palmY = 594 - hover - lift;

        drawLeftArm(graphics, palmX, palmY, elapsedSeconds, visionGlow);
        graphics.save();
        graphics.translate(OracleMetrics.LOGICAL_WIDTH, 0);
        graphics.scale(-1, 1);
        drawLeftArm(graphics, palmX, palmY, elapsedSeconds, visionGlow);
        graphics.restore();
    }

    public static void drawLeftArm(
            GraphicsContext graphics,
            double wristX,
            double wristY,
            double elapsedSeconds,
            double visionGlow
    ) {
        graphics.save();
        // Рукав
        graphics.setFill(OraclePalette.ROBE_SLEEVE);
        graphics.beginPath();
        graphics.moveTo(258, 500);
        graphics.quadraticCurveTo(232, 560, wristX - 20, wristY + 8);
        graphics.lineTo(wristX + 15, wristY - 4);
        graphics.quadraticCurveTo(wristX - 6, wristY - 44, 294, 512);
        graphics.closePath();
        graphics.fill();
        // Золотая манжета
        graphics.setStroke(OraclePrimitives.goldColor(0.6));
        graphics.setLineWidth(3.4);
        graphics.beginPath();
        graphics.moveTo(wristX - 20, wristY + 8);
        graphics.lineTo(wristX + 15, wristY - 4);
        graphics.stroke();
        // Ладонь
        graphics.save();
        graphics.translate(wristX, wristY);
        graphics.rotate(-8 + Math.sin(elapsedSeconds * 1.3) * 3);
        Color skin = Color.web("#efc29b");
        Color skinShade = Color.rgb(196, 139, 102, 0.7);

        graphics.setStroke(skin);
        graphics.setLineWidth(6.6);
        // Четыре пальца
        double[][] fingers =
                {{-10, -8, -13, -33}, {-3.5, -10, -5.5, -39}, {3.5, -10, 3, -38}, {10, -8, 11, -33}};
        for (double[] finger : fingers) {
            graphics.beginPath();
            graphics.moveTo(finger[0], finger[1]);
            graphics.lineTo(finger[2], finger[3]);
            graphics.stroke();
        }
        // Большой палец (тянется к шару)
        graphics.beginPath();
        graphics.moveTo(10, 2);
        graphics.quadraticCurveTo(18, -4, 21, -12);
        graphics.stroke();
        // Ладонь поверх оснований пальцев
        graphics.setFill(skin);
        graphics.fillOval(-16, -15, 32, 36);
        // Лёгкая тень у большого пальца
        graphics.setStroke(skinShade);
        graphics.setLineWidth(1.4);
        graphics.beginPath();
        graphics.moveTo(8, -2);
        graphics.quadraticCurveTo(13, -4, 16, -10);
        graphics.stroke();
        // Браслеты
        graphics.setStroke(OraclePrimitives.goldColor(0.9));
        graphics.setLineWidth(3.4);
        graphics.beginPath();
        graphics.moveTo(-14, 14);
        graphics.quadraticCurveTo(0, 21, 14, 14);
        graphics.stroke();
        graphics.setStroke(OraclePrimitives.goldColor(0.55));
        graphics.setLineWidth(2.4);
        graphics.beginPath();
        graphics.moveTo(-15, 19);
        graphics.quadraticCurveTo(0, 26, 15, 19);
        graphics.stroke();

        if (visionGlow > 0.02) {
            graphics.setGlobalAlpha(Math.min(0.35, visionGlow * 0.4));
            graphics.setFill(Color.web("#9ff7ee"));
            graphics.fillOval(2, -18, 30, 30);
        }
        graphics.restore();
        graphics.restore();
    }
}
