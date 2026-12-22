package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Иллюстрация старшего аркана.
 */
public final class DeathArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 214, 310, 60, "#ffe0a3", 0.34);
        // Солнце на горизонте и две башни
        CardRenderUtils.dot(graphics, 214, 312, 26, Color.web(CardRenderUtils.HEX_FFE6A6));
        graphics.setFill(Color.web("#2c2148"));
        graphics.fillRect(190, 250, 14, 62);
        graphics.fillRect(232, 250, 14, 62);
        CardRenderUtils.fillTriangle(graphics, 186, 250, 197, 232, 208, 250);
        CardRenderUtils.fillTriangle(graphics, 228, 250, 239, 232, 250, 250);
        CardRenderUtils.dot(graphics, 197, 266, 2.6, CardRenderUtils.gold(0.9));
        CardRenderUtils.dot(graphics, 239, 266, 2.6, CardRenderUtils.gold(0.9));
        // Земля и река
        graphics.setFill(Color.web("#1b1438"));
        graphics.fillRect(22, 366, 256, 96);
        graphics.setFill(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.20));
        graphics.beginPath();
        graphics.moveTo(30, 404);
        graphics.bezierCurveTo(88, 384, 130, 424, 184, 400);
        graphics.bezierCurveTo(214, 388, 244, 400, 270, 392);
        graphics.lineTo(270, 422);
        graphics.bezierCurveTo(220, 430, 170, 416, 120, 436);
        graphics.bezierCurveTo(84, 448, 50, 432, 30, 438);
        graphics.closePath();
        graphics.fill();
        // Конь
        graphics.setFill(
                new LinearGradient(
                        0,
                        326,
                        0,
                        400,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#f0f2fb")),
                        new Stop(1, Color.web("#b9c2dd"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(70, 356);
        graphics.bezierCurveTo(84, 322, 150, 318, 190, 346);
        graphics.bezierCurveTo(212, 360, 216, 380, 196, 394);
        graphics.bezierCurveTo(154, 408, 92, 402, 68, 384);
        graphics.bezierCurveTo(60, 374, 62, 364, 70, 356);
        graphics.closePath();
        graphics.fill();
        // Шея и голова коня
        graphics.setFill(Color.web("#e7ebf7"));
        graphics.beginPath();
        graphics.moveTo(176, 344);
        graphics.lineTo(202, 292);
        graphics.quadraticCurveTo(222, 284, 226, 306);
        graphics.lineTo(210, 346);
        graphics.closePath();
        graphics.fill();
        graphics.fillOval(200, 278, 36, 24);
        CardRenderUtils.fillTriangle(graphics, 222, 282, 234, 268, 236, 290);
        // Глаз, уздечка, грива
        CardRenderUtils.dot(graphics, 224, 290, 2.6, Color.web(CardRenderUtils.HEX_2A1A33));
        CardRenderUtils.line(graphics, 202, 292, 220, 314, 2.4, CardRenderUtils.gold(0.9));
        CardRenderUtils.line(graphics, 220, 300, 238, 294, 2.4, CardRenderUtils.gold(0.9));
        graphics.setStroke(Color.web("#c9cfe4"));
        graphics.setLineWidth(4);
        for (int i = 0; i < 4; i++) {
            graphics.strokeLine(184.0 + i * 5.0, 334.0 - i * 8.0, 206.0 + i * 4.0, 340.0 - i * 4.0);
        }
        // Ноги
        CardRenderUtils.line(graphics, 92, 392, 84, 436, 8, Color.web("#cdd4e8"));
        CardRenderUtils.line(graphics, 118, 398, 116, 438, 8, Color.web(CardRenderUtils.HEX_C3CADE));
        CardRenderUtils.line(graphics, 176, 398, 182, 436, 8, Color.web(CardRenderUtils.HEX_C3CADE));
        CardRenderUtils.line(graphics, 194, 388, 216, 424, 8, Color.web("#b9c2dd"));
        // Хвост
        graphics.setStroke(Color.web(CardRenderUtils.HEX_C3CADE));
        graphics.setLineWidth(7);
        graphics.beginPath();
        graphics.moveTo(72, 366);
        graphics.quadraticCurveTo(44, 368, 40, 402);
        graphics.stroke();
        // Всадник-Смерть
        graphics.setFill(Color.web("#211a36"));
        graphics.beginPath();
        graphics.moveTo(124, 250);
        graphics.lineTo(168, 250);
        graphics.bezierCurveTo(180, 286, 182, 320, 170, 350);
        graphics.lineTo(122, 350);
        graphics.bezierCurveTo(112, 312, 114, 280, 124, 250);
        graphics.closePath();
        graphics.fill();
        graphics.setFill(Color.web("#3a3156"));
        graphics.fillOval(108, 250, 34, 25);
        graphics.fillOval(152, 250, 34, 25);
        CardRenderUtils.strokeRoundRect(graphics, 108, 250, 34, 25, 12, 12, CardRenderUtils.gold(0.65), 1.6);
        CardRenderUtils.strokeRoundRect(graphics, 152, 250, 34, 25, 12, 12, CardRenderUtils.gold(0.65), 1.6);
        // Череп
        CardRenderUtils.dot(graphics, 150, 226, 20, CardRenderUtils.IVORY);
        graphics.setFill(Color.web(CardRenderUtils.HEX_2A1A33));
        graphics.fillOval(137, 220, 10, 12);
        graphics.fillOval(153, 220, 10, 12);
        graphics.fillPolygon(new double[] {146, 154, 150}, new double[] {234, 234, 240}, 3);
        for (int i = -2; i <= 2; i++) {
            CardRenderUtils.line(graphics, 150.0 + i * 4.0, 242.0, 150.0 + i * 4.0, 248.0, 1.4, Color.web("#6b5e58"));
        }
        // Знамя с белой розой
        CardRenderUtils.line(graphics, 178, 140, 178, 346, 5, Color.web(CardRenderUtils.HEX_2A1A33));
        graphics.setFill(Color.web("#1c1433"));
        graphics.beginPath();
        graphics.moveTo(178, 140);
        graphics.bezierCurveTo(210, 126, 234, 160, 262, 146);
        graphics.lineTo(258, 212);
        graphics.bezierCurveTo(234, 226, 206, 198, 178, 216);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.strokeRoundRect(graphics, 178, 140, 82, 78, 0, 0, CardRenderUtils.gold(0.25), 1.0);
        CardRenderUtils.glow(graphics, 218, 180, 34, "#ffffff", 0.25);
        CardRenderUtils.dot(graphics, 218, 180, 17, CardRenderUtils.IVORY);
        graphics.setStroke(CardRenderUtils.CRIMSON);
        graphics.setLineWidth(1.8);
        graphics.strokeArc(209, 171, 18, 18, 30, 290, ArcType.OPEN);
        graphics.strokeArc(213, 175, 10, 10, 190, 250, ArcType.OPEN);
        CardRenderUtils.leaf(graphics, 218, 196, 15, 60, CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.8));
        CardRenderUtils.leaf(graphics, 218, 196, 15, 120, CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.8));
        // Упавшая корона
        graphics.save();
        graphics.translate(92, 428);
        graphics.rotate(-24);
        CardRenderUtils.crown(graphics, 0, 0, 0.8, CardRenderUtils.gold(0.95), CardRenderUtils.CRIMSON, false);
        graphics.restore();
    }
}
