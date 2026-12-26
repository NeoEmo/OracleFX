package org.fxstudy.oraclefx.ui.internal.oracle;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.ui.internal.AppPalette;

/**
 * Дополнительные детальные слои сцены Оракула поверх базовых рендереров:
 * расширенная прорисовка волос, лица, одежды, украшений и реквизита.
 * Используется только Canvas-примитивы и уважает статичную позу, когда
 * анимация Оракула отключена (в этом случае все углы и фазы приходят нулевыми).
 */
public final class OracleDetailedRenderer {
    private static final Color HAIR_DARK = Color.web("#2b1223");
    private static final Color HAIR_MID = Color.web("#5b2650");
    private static final Color HAIR_LIGHT = Color.web("#b96aa6");
    private static final Color SKIN_SHADOW = Color.rgb(150, 92, 65, 0.22);
    private static final Color SKIN_HIGHLIGHT = Color.rgb(255, 240, 220, 0.22);

    private OracleDetailedRenderer() {
    }

    /**
     * Аура и лучи за фигурой Оракула в логических координатах сцены.
     */
    public static void drawAura(GraphicsContext graphics, double elapsedSeconds, double visionGlow) {
        graphics.save();
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        380,
                        420,
                        330,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(120, 90, 230, 0.20 + 0.08 * visionGlow)),
                        new Stop(0.55, Color.rgb(70, 170, 190, 0.10 + 0.10 * visionGlow)),
                        new Stop(1, Color.rgb(20, 10, 50, 0.0))
                )
        );
        graphics.fillOval(60, 90, 640, 700);
        double rayAlpha = 0.08 + 0.12 * visionGlow;
        graphics.setStroke(Color.rgb(170, 230, 255, rayAlpha));
        graphics.setLineWidth(1.4);
        for (int rayIndex = 0; rayIndex < 16; rayIndex++) {
            double angle = rayIndex * Math.PI * 2 / 16 + Math.sin(elapsedSeconds * 0.25 + rayIndex) * 0.04;
            double innerRadius = 150;
            double outerRadius = 300 + Math.sin(elapsedSeconds * 0.5 + rayIndex * 1.7) * 18 + visionGlow * 40;
            graphics.strokeLine(
                    380 + Math.cos(angle) * innerRadius,
                    420 + Math.sin(angle) * innerRadius,
                    380 + Math.cos(angle) * outerRadius,
                    420 + Math.sin(angle) * outerRadius
            );
        }
        if (visionGlow > 0.02) {
            graphics.setGlobalAlpha(Math.min(0.5, visionGlow * 0.5));
            graphics.setStroke(Color.web("#9ff7ee"));
            graphics.setLineWidth(2.2);
            graphics.strokeOval(110, 150, 540, 600);
            graphics.setGlobalAlpha(1.0);
        }
        graphics.restore();
    }

    public static void drawRobeDetails(GraphicsContext graphics, double visionGlow) {
        graphics.save();
        // Мягкий свет на левой стороне и глубокая тень справа
        graphics.setFill(Color.rgb(205, 170, 255, 0.10));
        graphics.beginPath();
        graphics.moveTo(280, 516);
        graphics.bezierCurveTo(258, 580, 248, 660, 252, 764);
        graphics.lineTo(274, 764);
        graphics.bezierCurveTo(268, 670, 276, 590, 296, 524);
        graphics.closePath();
        graphics.fill();
        graphics.setFill(Color.rgb(8, 3, 24, 0.20));
        graphics.beginPath();
        graphics.moveTo(480, 516);
        graphics.bezierCurveTo(502, 580, 512, 660, 508, 764);
        graphics.lineTo(486, 764);
        graphics.bezierCurveTo(492, 670, 484, 590, 464, 524);
        graphics.closePath();
        graphics.fill();
        // Дополнительные складки с тенью и бликами
        double[][] shadows = {
                {300, 520, 288, 600, 286, 700, 292, 766},
                {380, 512, 376, 590, 372, 660, 368, 766},
                {460, 520, 472, 600, 474, 700, 468, 766},
                {240, 560, 232, 640, 230, 710, 236, 770},
                {520, 560, 528, 640, 530, 710, 524, 770},
        };
        for (double[] fold : shadows) {
            graphics.setStroke(Color.rgb(10, 4, 28, 0.30));
            graphics.setLineWidth(2.0);
            graphics.beginPath();
            graphics.moveTo(fold[0], fold[1]);
            graphics.bezierCurveTo(fold[2], fold[3], fold[4], fold[5], fold[6], fold[7]);
            graphics.stroke();
            graphics.setStroke(Color.rgb(205, 170, 255, 0.13));
            graphics.setLineWidth(1.5);
            graphics.beginPath();
            graphics.moveTo(fold[0] - 6, fold[1] + 4);
            graphics.bezierCurveTo(fold[2] - 6, fold[3], fold[4] - 6, fold[5], fold[6] - 6, fold[7] - 4);
            graphics.stroke();
        }
        // Короткие заломы ткани у пояса
        graphics.setStroke(Color.rgb(12, 5, 30, 0.26));
        graphics.setLineWidth(1.8);
        graphics.beginPath();
        graphics.moveTo(330, 640);
        graphics.quadraticCurveTo(352, 652, 372, 646);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(390, 648);
        graphics.quadraticCurveTo(412, 656, 434, 640);
        graphics.stroke();
        // Золотая вышивка по вороту: параллельная внутренняя линия
        graphics.setStroke(OraclePrimitives.goldColor(0.32));
        graphics.setLineWidth(1.4);
        graphics.beginPath();
        graphics.moveTo(262, 516);
        graphics.bezierCurveTo(296, 480, 334, 460, 380, 456);
        graphics.bezierCurveTo(426, 460, 464, 480, 498, 516);
        graphics.stroke();
        // Орнаментальные полосы вдоль боков одежды
        drawRobeSideBand(graphics, 236, 250, 548, 772);
        drawRobeSideBand(graphics, 510, 524, 548, 772);
        // Мотивы на плечах и верхней части одежды
        OraclePrimitives.drawFourPointStar(graphics, 286, 540, 6.0, OraclePrimitives.goldColor(0.55));
        OraclePrimitives.drawFourPointStar(graphics, 474, 540, 6.0, OraclePrimitives.goldColor(0.55));
        OraclePrimitives.drawCrescent(graphics, 306, 582, 6.0, OraclePrimitives.goldColor(0.42));
        OraclePrimitives.drawCrescent(graphics, 454, 582, 6.0, OraclePrimitives.goldColor(0.42));
        OraclePrimitives.drawFourPointStar(graphics, 274, 668, 5.0, OraclePrimitives.goldColor(0.42));
        OraclePrimitives.drawFourPointStar(graphics, 486, 668, 5.0, OraclePrimitives.goldColor(0.42));
        OraclePrimitives.drawFourPointStar(graphics, 292, 712, 4.0, OraclePrimitives.goldColor(0.32));
        OraclePrimitives.drawFourPointStar(graphics, 468, 712, 4.0, OraclePrimitives.goldColor(0.32));
        // Центральная планка с рунами (видна между платком и шаром)
        graphics.setStroke(OraclePrimitives.goldColor(0.35));
        graphics.setLineWidth(1.6);
        graphics.strokeLine(366, 508, 364, 562);
        graphics.strokeLine(394, 508, 396, 562);
        OraclePrimitives.drawFourPointStar(graphics, 380, 536, 5.0, OraclePrimitives.goldColor(0.5));
        OraclePrimitives.drawFourPointStar(graphics, 380, 552, 3.5, OraclePrimitives.goldColor(0.4));

        if (visionGlow > 0.02) {
            graphics.setGlobalAlpha(Math.min(0.6, visionGlow * 0.6));
            graphics.setStroke(Color.web("#9ff7ee"));
            graphics.setLineWidth(2.4);
            graphics.beginPath();
            graphics.moveTo(380, 436);
            graphics.bezierCurveTo(330, 436, 298, 462, 258, 506);
            graphics.bezierCurveTo(224, 546, 208, 620, 212, 780);
            graphics.stroke();
            graphics.setGlobalAlpha(1.0);
        }
        graphics.restore();
    }

    private static void drawRobeSideBand(
            GraphicsContext graphics,
            double outerX,
            double innerX,
            double topY,
            double bottomY
    ) {
        graphics.setStroke(OraclePrimitives.goldColor(0.28));
        graphics.setLineWidth(1.2);
        graphics.strokeLine(outerX, topY, outerX, bottomY);
        graphics.strokeLine(innerX, topY, innerX, bottomY);
        double step = 28.0;
        for (double y = topY + 14; y < bottomY - 6; y += step) {
            double centerX = (outerX + innerX) * 0.5;
            OraclePrimitives.drawFourPointStar(graphics, centerX, y, 3.4, OraclePrimitives.goldColor(0.32));
        }
    }

    public static void drawNeckDetails(GraphicsContext graphics) {
        graphics.save();
        graphics.setFill(Color.rgb(120, 70, 55, 0.26));
        graphics.fillOval(360, 384, 40, 18);
        graphics.setFill(SKIN_HIGHLIGHT);
        graphics.fillOval(361, 398, 10, 36);
        graphics.restore();
    }

    public static void drawHeadDetails(GraphicsContext graphics, OraclePose pose, double elapsedSeconds) {
        double visionGlow = pose.visionEnvelope();
        graphics.save();
        graphics.translate(380 + pose.headOffsetX(), 342 + pose.headOffsetY());
        graphics.rotate(pose.headTiltDegrees());
        graphics.translate(-380, -342);
        drawFaceDetails(graphics, pose, elapsedSeconds);
        drawHoodDetails(graphics);
        drawHairDetails(graphics, elapsedSeconds);
        drawScarfDetails(graphics);
        drawLooseHairLocks(graphics, elapsedSeconds);
        drawDiadem(graphics);
        graphics.restore();
        double sway = Math.sin(elapsedSeconds * 1.55) * 9.0
                + Math.sin(elapsedSeconds * 2.3 + 1.0) * 4.0
                + visionGlow * Math.sin(elapsedSeconds * 5.0) * 10.0;
        drawEarringOverlay(graphics, 314 + pose.headOffsetX(), 372 + pose.headOffsetY(), sway);
        drawEarringOverlay(graphics, 446 + pose.headOffsetX(), 372 + pose.headOffsetY(), -sway);
    }

    private static void drawFaceDetails(GraphicsContext graphics, OraclePose pose, double elapsedSeconds) {
        double visionGlow = pose.visionEnvelope();
        graphics.save();
        // Тени и блики лица под клипом по овалу лица
        graphics.beginPath();
        graphics.arc(380, 334, 53, 63, 0, 360);
        graphics.closePath();
        graphics.clip();
        graphics.setFill(
                new LinearGradient(
                        352,
                        271,
                        432,
                        397,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(255, 236, 214, 0.0)),
                        new Stop(1, SKIN_SHADOW)
                )
        );
        graphics.fillRect(327, 271, 106, 126);
        graphics.setFill(SKIN_HIGHLIGHT);
        graphics.fillOval(350, 284, 46, 18);
        graphics.setFill(Color.rgb(255, 246, 228, 0.16));
        graphics.fillOval(339, 342, 17, 8);
        graphics.fillOval(404, 342, 17, 8);
        graphics.setFill(Color.rgb(176, 104, 82, 0.18));
        graphics.fillOval(343, 360, 16, 6);
        graphics.fillOval(401, 360, 16, 6);
        graphics.setFill(Color.rgb(255, 245, 226, 0.14));
        graphics.fillOval(372, 382, 16, 7);
        // Контур скул и тень у подбородка
        graphics.setStroke(Color.rgb(172, 104, 78, 0.34));
        graphics.setLineWidth(1.4);
        graphics.beginPath();
        graphics.moveTo(335, 352);
        graphics.quadraticCurveTo(344, 374, 364, 388);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(425, 352);
        graphics.quadraticCurveTo(416, 374, 396, 388);
        graphics.stroke();
        graphics.restore();
        // Блики и тени носа
        graphics.save();
        graphics.setStroke(Color.rgb(255, 240, 220, 0.20));
        graphics.setLineWidth(1.3);
        graphics.beginPath();
        graphics.moveTo(380, 320);
        graphics.quadraticCurveTo(379, 336, 380, 348);
        graphics.stroke();
        graphics.setStroke(Color.rgb(150, 92, 68, 0.30));
        graphics.setLineWidth(1.4);
        graphics.beginPath();
        graphics.moveTo(386, 337);
        graphics.quadraticCurveTo(388, 346, 385, 353);
        graphics.stroke();
        graphics.restore();

        drawDetailedEyes(graphics, pose, elapsedSeconds, visionGlow);
        drawDetailedBrows(graphics, pose, visionGlow);
        drawDetailedLips(graphics, 380, 368, pose.mouthOpenAmount());
    }

    private static void drawDetailedEyes(
            GraphicsContext graphics,
            OraclePose pose,
            double elapsedSeconds,
            double visionGlow
    ) {
        double eyeOpen = Math.max(0.0, 1.0 - pose.blinkAmount()) * (1.0 - 0.10 * visionGlow);
        double lookX = Math.sin(elapsedSeconds * 0.65) * 1.5;
        double lookY = Math.cos(elapsedSeconds * 0.83) * 0.5 - visionGlow * 0.8;
        drawDetailedEye(graphics, 356, 331, eyeOpen, false, lookX, lookY);
        drawDetailedEye(graphics, 404, 331, eyeOpen, true, lookX, lookY);
    }

    private static void drawDetailedEye(
            GraphicsContext graphics,
            double eyeX,
            double eyeY,
            double openAmount,
            boolean rightEye,
            double lookX,
            double lookY
    ) {
        graphics.save();
        // Тень века
        graphics.setFill(Color.rgb(140, 96, 190, 0.12));
        graphics.fillOval(eyeX - 12, eyeY - 12, 24, 11);
        double direction = rightEye ? 1 : -1;
        if (openAmount < 0.12) {
            // Дополнительные ресницы закрытого глаза
            graphics.setStroke(Color.web("#2b1224"));
            graphics.setLineWidth(1.5);
            for (int lashIndex = 0; lashIndex < 3; lashIndex++) {
                double lashX = eyeX + direction * (6 + lashIndex * 2.6);
                graphics.strokeLine(
                        lashX,
                        eyeY + lashIndex * 0.6,
                        lashX + direction * 2.6,
                        eyeY + 1.6 + lashIndex * 0.8
                );
            }
            graphics.restore();
            return;
        }
        double irisCenterX = eyeX + lookX;
        double irisCenterY = eyeY + lookY;
        // Лимбальное кольцо и радиальные штрихи радужки
        graphics.setStroke(Color.rgb(16, 58, 68, 0.55));
        graphics.setLineWidth(1.0);
        graphics.strokeOval(irisCenterX - 6.3, irisCenterY - 6.3, 12.6, 12.6);
        graphics.setStroke(Color.rgb(180, 255, 246, 0.45));
        graphics.setLineWidth(0.8);
        graphics.strokeOval(irisCenterX - 4.2, irisCenterY - 4.2, 8.4, 8.4);
        graphics.setFill(Color.rgb(255, 255, 255, 0.70));
        graphics.fillOval(irisCenterX + 1.8, irisCenterY + 1.4, 2.0, 2.0);
        // Складка верхнего века
        graphics.setStroke(Color.rgb(124, 70, 82, 0.48));
        graphics.setLineWidth(1.1);
        graphics.beginPath();
        graphics.moveTo(eyeX - 11, eyeY - 6.5);
        graphics.quadraticCurveTo(eyeX, eyeY - 11.5, eyeX + 11, eyeY - 6.5);
        graphics.stroke();
        // Нижнее веко
        graphics.setStroke(Color.rgb(170, 105, 90, 0.36));
        graphics.setLineWidth(0.9);
        graphics.beginPath();
        graphics.moveTo(eyeX - 10, eyeY + 2.2);
        graphics.quadraticCurveTo(eyeX, eyeY + 7.0, eyeX + 10, eyeY + 2.2);
        graphics.stroke();
        // Ресницы на внешнем уголке
        graphics.setStroke(Color.web("#2b1224"));
        graphics.setLineWidth(1.4);
        for (int lashIndex = 0; lashIndex < 3; lashIndex++) {
            double lashBaseX = eyeX + direction * (8.5 + lashIndex * 1.4);
            double lashBaseY = eyeY - 2.0 + lashIndex * 1.4;
            graphics.strokeLine(lashBaseX, lashBaseY, lashBaseX + direction * 3.0, lashBaseY - 3.2);
        }
        graphics.restore();
    }

    private static void drawDetailedBrows(GraphicsContext graphics, OraclePose pose, double visionGlow) {
        double browLift = 1.8 * visionGlow + (pose.isTalking() ? 0.9 : 0.0) + (pose.blinkAmount() > 0.3 ? -0.6 : 0.0);
        graphics.save();
        graphics.setStroke(Color.rgb(74, 32, 54, 0.55));
        graphics.setLineWidth(1.1);
        graphics.beginPath();
        graphics.moveTo(346, 313);
        graphics.quadraticCurveTo(356, 304.5 - browLift, 368, 310);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(392, 310);
        graphics.quadraticCurveTo(404, 304.5 - browLift, 414, 313);
        graphics.stroke();
        graphics.restore();
    }

    private static void drawDetailedLips(GraphicsContext graphics, double centerX, double centerY, double mouthOpen) {
        double shift = mouthOpen * 9.0;
        graphics.save();
        // Блик на верхней губе и тень в уголках
        graphics.setStroke(Color.rgb(255, 220, 228, 0.34));
        graphics.setLineWidth(1.0);
        graphics.beginPath();
        graphics.moveTo(centerX - 4, centerY - 4.2);
        graphics.quadraticCurveTo(centerX, centerY - 5.6, centerX + 4, centerY - 4.2);
        graphics.stroke();
        graphics.setStroke(Color.rgb(100, 30, 48, 0.42));
        graphics.setLineWidth(1.0);
        graphics.beginPath();
        graphics.moveTo(centerX - 12, centerY + 0.5);
        graphics.lineTo(centerX - 14.5, centerY - 0.4);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(centerX + 12, centerY + 0.5);
        graphics.lineTo(centerX + 14.5, centerY - 0.4);
        graphics.stroke();
        // Второй мягкий блик на нижней губе
        graphics.setStroke(Color.rgb(255, 215, 225, 0.30));
        graphics.setLineWidth(1.0);
        graphics.beginPath();
        graphics.moveTo(centerX - 3.2, centerY + 5.4 + shift * 0.76);
        graphics.quadraticCurveTo(centerX, centerY + 6.4 + shift * 0.8, centerX + 3.2, centerY + 5.4 + shift * 0.76);
        graphics.stroke();
        graphics.restore();
    }

    private static void drawHoodDetails(GraphicsContext graphics) {
        graphics.save();
        // Мягкий блик на левой стороне капюшона
        graphics.setStroke(Color.rgb(190, 150, 255, 0.16));
        graphics.setLineWidth(6.0);
        graphics.beginPath();
        graphics.moveTo(292, 332);
        graphics.bezierCurveTo(296, 282, 322, 240, 362, 224);
        graphics.stroke();
        // Декоративная строчка по краям капюшона
        graphics.setStroke(OraclePrimitives.goldColor(0.24));
        graphics.setLineWidth(1.2);
        graphics.beginPath();
        graphics.moveTo(288, 330);
        graphics.bezierCurveTo(290, 272, 314, 230, 362, 218);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(472, 330);
        graphics.bezierCurveTo(470, 272, 446, 230, 398, 218);
        graphics.stroke();
        for (int dotIndex = 0; dotIndex < 6; dotIndex++) {
            double dotY = 244.0 + dotIndex * 17.0;
            double offset = Math.sin(dotIndex * 0.8) * 3.0;
            graphics.setFill(OraclePrimitives.goldColor(0.26));
            graphics.fillOval(297 + offset, dotY, 3.0, 3.0);
            graphics.fillOval(460 - offset, dotY, 3.0, 3.0);
        }
        // Дополнительные звёзды и завитки у нижнего края
        OraclePrimitives.drawFourPointStar(graphics, 302, 412, 4.0, OraclePrimitives.goldColor(0.36));
        OraclePrimitives.drawFourPointStar(graphics, 458, 412, 4.0, OraclePrimitives.goldColor(0.36));
        graphics.setStroke(OraclePrimitives.goldColor(0.22));
        graphics.setLineWidth(1.2);
        graphics.beginPath();
        graphics.moveTo(300, 386);
        graphics.quadraticCurveTo(310, 394, 306, 404);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(460, 386);
        graphics.quadraticCurveTo(450, 394, 454, 404);
        graphics.stroke();
        graphics.restore();
    }

    private static void drawHairDetails(GraphicsContext graphics, double elapsedSeconds) {
        double sway = Math.sin(elapsedSeconds * 0.8) * 1.1;
        graphics.save();
        // Объём волос у лба под платком
        graphics.setFill(HAIR_DARK);
        graphics.beginPath();
        graphics.moveTo(331, 306);
        graphics.bezierCurveTo(327, 278, 349, 260, 380, 257);
        graphics.bezierCurveTo(411, 260, 433, 278, 429, 306);
        graphics.bezierCurveTo(423, 293, 405, 282, 380, 280);
        graphics.bezierCurveTo(355, 282, 337, 293, 331, 306);
        graphics.closePath();
        graphics.fill();
        // Пряди от пробора к вискам с бликами
        double[][] strands = {
                {380, 260, 358, 264, 340, 282, 333, 303},
                {380, 262, 398, 267, 414, 282, 421, 301},
                {374, 263, 355, 272, 342, 288, 337, 302},
                {386, 263, 405, 272, 418, 288, 423, 302},
        };
        for (int strandIndex = 0; strandIndex < strands.length; strandIndex++) {
            double[] strand = strands[strandIndex];
            graphics.setStroke(strandIndex < 2 ? HAIR_MID : HAIR_LIGHT);
            graphics.setGlobalAlpha(strandIndex < 2 ? 0.85 : 0.42);
            graphics.setLineWidth(strandIndex % 2 == 0 ? 1.8 : 1.2);
            graphics.beginPath();
            graphics.moveTo(strand[0], strand[1]);
            graphics.bezierCurveTo(strand[2], strand[3], strand[4], strand[5], strand[6], strand[7]);
            graphics.stroke();
        }
        graphics.setGlobalAlpha(1.0);
        // Боковые объёмные пряди и тонкие выбившиеся волоски
        drawSideLock(graphics, 332, 284, 323 + sway, 362, 329 + sway, 402, false);
        drawSideLock(graphics, 428, 284, 437 - sway, 362, 431 - sway, 402, true);
        graphics.setStroke(HAIR_LIGHT);
        graphics.setGlobalAlpha(0.34);
        graphics.setLineWidth(1.0);
        graphics.beginPath();
        graphics.moveTo(340, 290);
        graphics.bezierCurveTo(331, 306, 330, 322, 336, 336);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(420, 290);
        graphics.bezierCurveTo(429, 306, 430, 322, 424, 336);
        graphics.stroke();
        graphics.setGlobalAlpha(1.0);
        graphics.restore();
    }

    private static void drawSideLock(
            GraphicsContext graphics,
            double startX,
            double startY,
            double control1X,
            double control1Y,
            double control2X,
            double control2Y,
            boolean rightSide
    ) {
        double endX = rightSide ? control2X + 4 : control2X - 4;
        graphics.setFill(HAIR_DARK);
        graphics.beginPath();
        graphics.moveTo(startX, startY);
        graphics.bezierCurveTo(control1X, control1Y, control2X, control2Y, endX, 398);
        graphics.bezierCurveTo(
                control2X + (rightSide ? -8 : 8),
                control2Y,
                control1X + (rightSide ? -6 : 6),
                control1Y,
                startX + (rightSide ? 6 : -6),
                startY + 6
        );
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(HAIR_MID);
        graphics.setGlobalAlpha(0.7);
        graphics.setLineWidth(1.3);
        graphics.beginPath();
        graphics.moveTo(startX, startY + 8);
        graphics.bezierCurveTo(control1X, control1Y + 4, control2X, control2Y, endX, 390);
        graphics.stroke();
        graphics.setGlobalAlpha(1.0);
    }

    private static void drawScarfDetails(GraphicsContext graphics) {
        graphics.save();
        // Тени складок на передней драпировке платка
        graphics.setStroke(Color.rgb(18, 8, 44, 0.32));
        graphics.setLineWidth(1.8);
        graphics.beginPath();
        graphics.moveTo(312, 420);
        graphics.bezierCurveTo(326, 448, 352, 478, 380, 496);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(448, 420);
        graphics.bezierCurveTo(434, 448, 408, 478, 380, 496);
        graphics.stroke();
        // Внутренняя золотая окантовка
        graphics.setStroke(OraclePrimitives.goldColor(0.38));
        graphics.setLineWidth(1.3);
        graphics.beginPath();
        graphics.moveTo(294, 462);
        graphics.bezierCurveTo(326, 498, 434, 498, 466, 462);
        graphics.stroke();
        // Ряд золотых бусин по нижнему краю
        double[] xs = {304, 326, 348, 370, 390, 412, 434, 456};
        for (double beadX : xs) {
            double progress = (beadX - 286) / (474 - 286);
            double beadY = cubicBezier(470, 512, 512, 470, progress);
            graphics.setFill(OraclePrimitives.goldColor(0.5));
            graphics.fillOval(beadX - 1.8, beadY - 1.8, 3.6, 3.6);
        }
        // Брошь-самоцвет на груди
        graphics.setFill(OraclePrimitives.goldColor(0.85));
        graphics.fillOval(371, 443, 18, 18);
        graphics.setFill(AppPalette.TEAL);
        graphics.fillOval(374.5, 446.5, 11, 11);
        graphics.setFill(Color.rgb(255, 255, 255, 0.72));
        graphics.fillOval(377.5, 449, 3.2, 3.2);
        // Мелкие звёзды и полумесяцы на ткани
        OraclePrimitives.drawCrescent(graphics, 330, 430, 5.0, OraclePrimitives.goldColor(0.34));
        OraclePrimitives.drawCrescent(graphics, 430, 430, 5.0, OraclePrimitives.goldColor(0.34));
        OraclePrimitives.drawFourPointStar(graphics, 308, 444, 3.6, OraclePrimitives.goldColor(0.4));
        OraclePrimitives.drawFourPointStar(graphics, 452, 444, 3.6, OraclePrimitives.goldColor(0.4));
        graphics.restore();
    }

    private static void drawLooseHairLocks(GraphicsContext graphics, double elapsedSeconds) {
        double sway = Math.sin(elapsedSeconds * 0.9) * 1.4;
        graphics.save();
        graphics.setStroke(HAIR_DARK);
        graphics.setLineWidth(2.4);
        graphics.beginPath();
        graphics.moveTo(330, 374);
        graphics.bezierCurveTo(316 + sway, 396, 310 + sway, 420, 320 + sway, 444);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(334, 378);
        graphics.bezierCurveTo(324 + sway, 402, 322 + sway, 424, 330 + sway, 452);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(430, 374);
        graphics.bezierCurveTo(444 - sway, 396, 450 - sway, 420, 440 - sway, 444);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(426, 378);
        graphics.bezierCurveTo(436 - sway, 402, 438 - sway, 424, 430 - sway, 452);
        graphics.stroke();
        graphics.setStroke(HAIR_MID);
        graphics.setGlobalAlpha(0.7);
        graphics.setLineWidth(1.2);
        graphics.beginPath();
        graphics.moveTo(332, 380);
        graphics.bezierCurveTo(320 + sway, 402, 316 + sway, 422, 324 + sway, 448);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(428, 380);
        graphics.bezierCurveTo(440 - sway, 402, 444 - sway, 422, 436 - sway, 448);
        graphics.stroke();
        graphics.setGlobalAlpha(1.0);
        graphics.restore();
    }

    private static void drawDiadem(GraphicsContext graphics) {
        graphics.save();
        graphics.setStroke(OraclePrimitives.goldColor(0.82));
        graphics.setLineWidth(2.2);
        graphics.beginPath();
        graphics.moveTo(341, 292);
        graphics.quadraticCurveTo(380, 274, 419, 292);
        graphics.stroke();
        graphics.setStroke(OraclePrimitives.goldColor(0.42));
        graphics.setLineWidth(1.0);
        graphics.beginPath();
        graphics.moveTo(344, 296);
        graphics.quadraticCurveTo(380, 279, 416, 296);
        graphics.stroke();
        graphics.setFill(OraclePrimitives.goldColor(0.9));
        graphics.fillOval(373.5, 275.5, 13, 13);
        graphics.setFill(AppPalette.TEAL);
        graphics.fillOval(376.5, 278.5, 7, 7);
        graphics.setFill(Color.rgb(255, 255, 255, 0.8));
        graphics.fillOval(378.2, 279.8, 2.2, 2.2);
        OraclePrimitives.drawFourPointStar(graphics, 356, 285, 3.4, OraclePrimitives.goldColor(0.65));
        OraclePrimitives.drawFourPointStar(graphics, 404, 285, 3.4, OraclePrimitives.goldColor(0.65));
        graphics.restore();
    }

    private static void drawEarringOverlay(GraphicsContext graphics, double anchorX, double anchorY, double swayDegrees) {
        graphics.save();
        graphics.translate(anchorX, anchorY);
        graphics.rotate(swayDegrees);
        graphics.setFill(OraclePrimitives.goldColor(0.95));
        graphics.fillOval(-4.4, 20.4, 3.6, 3.6);
        graphics.setFill(AppPalette.TEAL);
        graphics.fillOval(-4.2, 24.4, 3.0, 3.0);
        graphics.fillOval(-1.4, 11.4, 2.2, 2.2);
        graphics.restore();
    }

    public static void drawNecklaceDetails(GraphicsContext graphics) {
        graphics.save();
        // Вторая тонкая цепочка
        graphics.setStroke(OraclePrimitives.goldColor(0.42));
        graphics.setLineWidth(1.1);
        graphics.beginPath();
        graphics.moveTo(342, 462);
        graphics.quadraticCurveTo(380, 520, 418, 462);
        graphics.stroke();
        for (int beadIndex = 1; beadIndex <= 5; beadIndex++) {
            double progress = beadIndex / 6.0;
            double inverse = 1.0 - progress;
            double beadX = inverse * inverse * 342 + 2 * inverse * progress * 380 + progress * progress * 418;
            double beadY = inverse * inverse * 462 + 2 * inverse * progress * 520 + progress * progress * 462;
            graphics.setFill(AppPalette.withAlpha(AppPalette.GOLD, 0.7));
            graphics.fillOval(beadX - 2.0, beadY - 2.0, 4.0, 4.0);
        }
        // Каплевидные подвески под бусинами основной цепочки
        double startX = 336;
        double startY = 458;
        double controlX = 380;
        double controlY = 532;
        double endX = 424;
        double endY = 458;
        for (int dropIndex : new int[] {2, 4, 6, 8}) {
            double progress = dropIndex / 9.0;
            double inverse = 1.0 - progress;
            double dropX = inverse * inverse * startX
                    + 2 * inverse * progress * controlX
                    + progress * progress * endX;
            double dropY = inverse * inverse * startY
                    + 2 * inverse * progress * controlY
                    + progress * progress * endY;
            graphics.setStroke(OraclePrimitives.goldColor(0.7));
            graphics.setLineWidth(1.0);
            graphics.strokeLine(dropX, dropY + 4.0, dropX, dropY + 8.0);
            graphics.setFill(OraclePrimitives.goldColor(0.9));
            graphics.fillOval(dropX - 2.4, dropY + 7.4, 4.8, 6.0);
            graphics.setFill(AppPalette.TEAL);
            graphics.fillOval(dropX - 1.4, dropY + 8.4, 2.8, 3.4);
        }
        // Оправка и подвеска центрального самоцвета
        graphics.setStroke(OraclePrimitives.goldColor(0.75));
        graphics.setLineWidth(1.4);
        graphics.beginPath();
        graphics.moveTo(366, 497);
        graphics.quadraticCurveTo(380, 517, 394, 497);
        graphics.stroke();
        graphics.setFill(OraclePrimitives.goldColor(0.92));
        graphics.fillOval(375.5, 512.0, 9.0, 9.0);
        graphics.setFill(AppPalette.TEAL);
        graphics.fillOval(377.5, 514.0, 5.0, 5.0);
        graphics.setFill(Color.rgb(255, 255, 255, 0.78));
        graphics.fillOval(378.6, 515.0, 1.8, 1.8);
        OraclePrimitives.drawFourPointStar(graphics, 350, 474, 3.4, OraclePrimitives.goldColor(0.5));
        OraclePrimitives.drawFourPointStar(graphics, 410, 474, 3.4, OraclePrimitives.goldColor(0.5));
        graphics.restore();
    }

    public static void drawArmDetails(GraphicsContext graphics, double elapsedSeconds, double visionGlow) {
        double hover = Math.sin(elapsedSeconds * 1.7) * 4.0 + Math.sin(elapsedSeconds * 0.9 + 1.0) * 2.0;
        double lift = visionGlow * 17.0;
        double inward = visionGlow * 7.0;
        double palmX = 290 - inward;
        double palmY = 594 - hover - lift;
        drawArmOverlay(graphics, palmX, palmY, elapsedSeconds);
        graphics.save();
        graphics.translate(OracleMetrics.LOGICAL_WIDTH, 0);
        graphics.scale(-1, 1);
        drawArmOverlay(graphics, palmX, palmY, elapsedSeconds);
        graphics.restore();
    }

    private static void drawArmOverlay(GraphicsContext graphics, double wristX, double wristY, double elapsedSeconds) {
        graphics.save();
        // Складки и вышивка на рукаве
        graphics.setStroke(Color.rgb(12, 5, 32, 0.28));
        graphics.setLineWidth(1.6);
        graphics.beginPath();
        graphics.moveTo(262, 514);
        graphics.quadraticCurveTo(248, 552, wristX - 14, wristY - 2);
        graphics.stroke();
        graphics.setStroke(Color.rgb(205, 170, 255, 0.14));
        graphics.setLineWidth(1.4);
        graphics.beginPath();
        graphics.moveTo(278, 514);
        graphics.quadraticCurveTo(wristX - 22, wristY - 42, wristX - 4, wristY - 20);
        graphics.stroke();
        // Вторая золотая линия манжеты
        graphics.setStroke(OraclePrimitives.goldColor(0.32));
        graphics.setLineWidth(1.2);
        graphics.beginPath();
        graphics.moveTo(wristX - 17, wristY + 3);
        graphics.lineTo(wristX + 11, wristY - 8);
        graphics.stroke();
        OraclePrimitives.drawCrescent(graphics, 270, 540, 5.0, OraclePrimitives.goldColor(0.36));
        OraclePrimitives.drawFourPointStar(graphics, 282, 566, 4.0, OraclePrimitives.goldColor(0.38));
        // Детали ладони: ногти и самоцветы на браслете
        graphics.translate(wristX, wristY);
        graphics.rotate(-8 + Math.sin(elapsedSeconds * 1.3) * 3);
        graphics.setFill(Color.rgb(255, 238, 222, 0.60));
        graphics.fillOval(-14.6, -35.2, 3.2, 4.2);
        graphics.fillOval(-7.2, -41.2, 3.2, 4.2);
        graphics.fillOval(1.4, -40.2, 3.2, 4.2);
        graphics.fillOval(9.6, -35.2, 3.2, 4.2);
        graphics.setStroke(Color.rgb(170, 110, 82, 0.30));
        graphics.setLineWidth(0.9);
        graphics.beginPath();
        graphics.moveTo(-6, 0);
        graphics.quadraticCurveTo(0, -4, 6, 0);
        graphics.stroke();
        for (int gemIndex = 0; gemIndex < 5; gemIndex++) {
            double progress = (gemIndex + 1) / 6.0;
            double inverse = 1.0 - progress;
            double gemX = inverse * inverse * -14 + 2 * inverse * progress * 0 + progress * progress * 14;
            double gemY = inverse * inverse * 14 + 2 * inverse * progress * 21 + progress * progress * 14;
            graphics.setFill(OraclePrimitives.goldColor(0.92));
            graphics.fillOval(gemX - 2.2, gemY - 2.2, 4.4, 4.4);
            if (gemIndex == 2) {
                graphics.setFill(AppPalette.TEAL);
                graphics.fillOval(gemX - 1.2, gemY - 1.2, 2.4, 2.4);
            }
        }
        graphics.restore();
    }

    public static void drawTableDetails(GraphicsContext graphics) {
        graphics.save();
        // Тени от шара и свечей на скатерти
        graphics.setFill(Color.rgb(6, 2, 18, 0.22));
        graphics.fillOval(270, 698, 220, 18);
        graphics.fillOval(166, 702, 52, 12);
        graphics.fillOval(548, 702, 52, 12);
        graphics.fillOval(208, 698, 44, 10);
        graphics.fillOval(512, 698, 44, 10);
        // Дополнительные складки скатерти
        double[] foldXs = {192, 284, 352, 408, 476, 568};
        for (int foldIndex = 0; foldIndex < foldXs.length; foldIndex++) {
            double foldX = foldXs[foldIndex];
            graphics.setStroke(foldIndex % 2 == 0 ? Color.rgb(8, 3, 22, 0.26) : Color.rgb(205, 170, 255, 0.10));
            graphics.setLineWidth(foldIndex % 2 == 0 ? 2.2 : 1.8);
            graphics.beginPath();
            graphics.moveTo(foldX, 732);
            graphics.bezierCurveTo(foldX - 8, 764, foldX - 10, 792, foldX - 6, 812);
            graphics.stroke();
        }
        // Орнаментальная золотая лента по верху скатерти
        graphics.setStroke(OraclePrimitives.goldColor(0.32));
        graphics.setLineWidth(1.4);
        graphics.beginPath();
        graphics.moveTo(158, 740);
        graphics.bezierCurveTo(258, 756, 502, 756, 602, 740);
        graphics.stroke();
        for (int dotIndex = 0; dotIndex < 9; dotIndex++) {
            double progress = (dotIndex + 1) / 10.0;
            double dotX = 158 + progress * (602 - 158);
            double dotY = 740 + Math.sin(progress * Math.PI) * 14.4;
            OraclePrimitives.drawFourPointStar(graphics, dotX, dotY, 3.2, OraclePrimitives.goldColor(0.34));
        }
        // Дополнительные мотивы вышивки по бокам
        OraclePrimitives.drawCrescent(graphics, 224, 762, 6.0, OraclePrimitives.goldColor(0.38));
        OraclePrimitives.drawCrescent(graphics, 536, 762, 6.0, OraclePrimitives.goldColor(0.38));
        OraclePrimitives.drawFourPointStar(graphics, 252, 792, 4.2, OraclePrimitives.goldColor(0.4));
        OraclePrimitives.drawFourPointStar(graphics, 508, 792, 4.2, OraclePrimitives.goldColor(0.4));
        OraclePrimitives.drawFourPointStar(graphics, 300, 810, 3.4, OraclePrimitives.goldColor(0.32));
        OraclePrimitives.drawFourPointStar(graphics, 460, 810, 3.4, OraclePrimitives.goldColor(0.32));
        // Золотая кайма по столешнице: внутренний тонкий контур
        graphics.setStroke(OraclePrimitives.goldColor(0.34));
        graphics.setLineWidth(1.0);
        graphics.strokeOval(164, 684, 432, 34);
        graphics.restore();
    }

    public static void drawCrystalBallDetails(GraphicsContext graphics, double elapsedSeconds, double visionGlow) {
        double centerX = 380;
        double centerY = 618;
        double radius = 58;
        graphics.save();
        // Внутренние детали шара под клипом
        graphics.save();
        graphics.beginPath();
        graphics.arc(centerX, centerY, radius, radius, 0, 360);
        graphics.closePath();
        graphics.clip();
        // Кольцо рун, медленно вращающееся при включённой анимации
        graphics.setStroke(Color.rgb(190, 245, 255, 0.24));
        graphics.setLineWidth(1.0);
        graphics.strokeOval(centerX - 43, centerY - 43, 86, 86);
        double runeRotation = elapsedSeconds * 10.0;
        for (int runeIndex = 0; runeIndex < 12; runeIndex++) {
            double angle = Math.toRadians(runeRotation + runeIndex * 30.0);
            double runeX = centerX + Math.cos(angle) * 43;
            double runeY = centerY + Math.sin(angle) * 43;
            OraclePrimitives.drawFourPointStar(
                    graphics,
                    runeX,
                    runeY,
                    runeIndex % 3 == 0 ? 3.4 : 2.4,
                    runeIndex % 3 == 0 ? OraclePrimitives.goldColor(0.55) : Color.rgb(180, 250, 245, 0.55)
            );
        }
        // Созвездие из соединённых звёзд
        double constellationRotation = elapsedSeconds * 4.0;
        double[][] constellationStars = new double[5][2];
        for (int starIndex = 0; starIndex < 5; starIndex++) {
            double angle = Math.toRadians(constellationRotation + starIndex * 72.0);
            double starRadius = 16.0 + (starIndex % 2) * 14.0;
            constellationStars[starIndex][0] = centerX + Math.cos(angle) * starRadius;
            constellationStars[starIndex][1] = centerY + Math.sin(angle) * starRadius * 0.7;
        }
        graphics.setStroke(Color.rgb(230, 232, 255, 0.20));
        graphics.setLineWidth(0.9);
        graphics.beginPath();
        graphics.moveTo(constellationStars[0][0], constellationStars[0][1]);
        for (int starIndex = 1; starIndex < constellationStars.length; starIndex++) {
            graphics.lineTo(constellationStars[starIndex][0], constellationStars[starIndex][1]);
        }
        graphics.closePath();
        graphics.stroke();
        for (double[] star : constellationStars) {
            graphics.setFill(Color.rgb(255, 245, 210, 0.72));
            graphics.fillOval(star[0] - 1.3, star[1] - 1.3, 2.6, 2.6);
        }
        // Дополнительные дуги преломления
        graphics.setStroke(Color.rgb(255, 255, 255, 0.14));
        graphics.setLineWidth(3.0);
        graphics.beginPath();
        graphics.arc(centerX, centerY, 49, 49, 200, 68);
        graphics.stroke();
        graphics.setLineWidth(1.6);
        graphics.beginPath();
        graphics.arc(centerX, centerY, 49, 49, 218, 38);
        graphics.stroke();
        // Нижнее внутреннее свечение
        graphics.setFill(Color.rgb(140, 247, 236, 0.16));
        graphics.fillOval(315, 640, 130, 30);
        if (visionGlow > 0.02) {
            graphics.setGlobalAlpha(Math.min(0.6, visionGlow * 0.6));
            graphics.setStroke(Color.web("#d9fffa"));
            graphics.setLineWidth(2.0);
            graphics.strokeOval(centerX - 52, centerY - 52, 104, 104);
            graphics.setGlobalAlpha(1.0);
        }
        graphics.restore();
        // Декор подставки: самоцвет и бусины
        graphics.setFill(OraclePrimitives.goldColor(0.85));
        graphics.fillOval(374.5, 685.0, 11.0, 7.0);
        graphics.setFill(AppPalette.TEAL);
        graphics.fillOval(377.0, 687.0, 6.0, 3.4);
        graphics.setFill(Color.rgb(255, 255, 255, 0.7));
        graphics.fillOval(378.2, 687.6, 1.8, 1.4);
        for (int beadIndex = 0; beadIndex < 4; beadIndex++) {
            graphics.setFill(OraclePrimitives.goldColor(0.65));
            graphics.fillOval(344 + beadIndex * 22.0, 678.5, 4.2, 4.2);
        }
        if (visionGlow > 0.02) {
            graphics.setStroke(OraclePrimitives.goldColor(0.5 * visionGlow));
            graphics.setLineWidth(1.2);
            graphics.strokeOval(centerX - radius - 8, centerY - radius - 8, (radius + 8) * 2, (radius + 8) * 2);
        }
        graphics.restore();
    }

    public static void drawCandleDetails(GraphicsContext graphics, double elapsedSeconds) {
        drawCandleOverlay(graphics, 188, 692, 62, 22, elapsedSeconds, 0.4);
        drawCandleOverlay(graphics, 230, 686, 38, 17, elapsedSeconds, 2.1);
        drawCandleOverlay(graphics, 572, 692, 62, 22, elapsedSeconds, 4.0);
        drawCandleOverlay(graphics, 530, 686, 38, 17, elapsedSeconds, 5.7);
    }

    private static void drawCandleOverlay(
            GraphicsContext graphics,
            double centerX,
            double baseY,
            double height,
            double width,
            double elapsedSeconds,
            double phaseSeed
    ) {
        double flicker = 0.84
                + 0.14 * Math.sin(elapsedSeconds * 11.0 + phaseSeed)
                + 0.08 * Math.sin(elapsedSeconds * 23.7 + phaseSeed * 1.7);
        double sway =
                Math.sin(elapsedSeconds * 3.4 + phaseSeed * 0.8) * 2.2
                + Math.sin(elapsedSeconds * 5.1 + phaseSeed) * 0.9;
        double candleTop = baseY - height;
        graphics.save();
        // Потёки воска по бокам свечи
        graphics.setFill(Color.rgb(248, 236, 212, 0.85));
        double leftDripHeight = 12.0 + 8.0 * (0.5 + 0.5 * Math.sin(phaseSeed * 2.4));
        double rightDripHeight = 9.0 + 7.0 * (0.5 + 0.5 * Math.cos(phaseSeed * 1.9));
        graphics.fillRoundRect(centerX - width * 0.42, candleTop + 4, width * 0.16, leftDripHeight, 4, 4);
        graphics.fillRoundRect(centerX + width * 0.26, candleTop + 2, width * 0.14, rightDripHeight, 4, 4);
        graphics.setFill(Color.rgb(255, 247, 230, 0.65));
        graphics.fillOval(centerX - width * 0.40, candleTop + 4, width * 0.10, 5);
        // Золотая руническая полоса вокруг свечи
        double bandY = candleTop + height * 0.56;
        graphics.setFill(OraclePrimitives.goldColor(0.30));
        graphics.fillRect(centerX - width * 0.45, bandY, width * 0.9, 3.0);
        OraclePrimitives.drawFourPointStar(graphics, centerX, bandY + 1.5, 3.2, OraclePrimitives.goldColor(0.55));
        // Тёплое кольцо и лучики вокруг пламени
        double flameX = centerX + sway;
        double flameHeight = 29 * flicker;
        double flameTop = candleTop - 8 - 21 * flicker;
        double flameCenterY = flameTop + flameHeight * 0.55;
        graphics.setStroke(Color.rgb(255, 214, 140, 0.12 + 0.10 * flicker));
        graphics.setLineWidth(1.6);
        graphics.strokeOval(flameX - 20, flameCenterY - 20, 40, 40);
        graphics.setStroke(Color.rgb(255, 232, 170, 0.10 + 0.08 * flicker));
        graphics.setLineWidth(1.0);
        graphics.strokeOval(flameX - 13, flameCenterY - 13, 26, 26);
        graphics.setStroke(Color.rgb(255, 240, 190, 0.35 * flicker));
        graphics.setLineWidth(1.2);
        double sparkY = flameTop - 5;
        graphics.strokeLine(flameX - 4, sparkY, flameX + 4, sparkY);
        graphics.strokeLine(flameX, sparkY - 4, flameX, sparkY + 4);
        // Дополнительный блик внутри пламени
        graphics.setFill(Color.rgb(255, 255, 245, 0.55 * flicker));
        graphics.fillOval(flameX - 1.4, flameTop + flameHeight * 0.62, 2.8, flameHeight * 0.22);
        graphics.restore();
    }

    private static double cubicBezier(double start, double control1, double control2, double end, double progress) {
        double inverse = 1.0 - progress;
        return inverse * inverse * inverse * start
                + 3 * inverse * inverse * progress * control1
                + 3 * inverse * progress * progress * control2
                + progress * progress * progress * end;
    }
}
