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
public final class TemperanceArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 208, 132, 58, CardRenderUtils.HEX_FFE6A6, 0.4);
        CardRenderUtils.dot(graphics, 208, 134, 18, Color.web(CardRenderUtils.HEX_FFE6A6));
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5;
            CardRenderUtils.line(
                    graphics,
                    208 + Math.cos(a) * 22,
                    134 + Math.sin(a) * 22,
                    208 + Math.cos(a) * 32,
                    134 + Math.sin(a) * 32,
                    2,
                    CardRenderUtils.gold(0.5)
            );
        }
        CardRenderUtils.mountain(
                graphics,
                new double[] {100, 148, 186},
                new double[] {330, 262, 330},
                CardRenderUtils.rgba(110, 96, 180, 0.55)
        );
        // Поляна и водоём
        graphics.setFill(
                new LinearGradient(
                        0,
                        380,
                        0,
                        460,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2c5c56")),
                        new Stop(1, Color.web("#173038"))
                )
        );
        graphics.fillRect(22, 380, 256, 84);
        graphics.setFill(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.36));
        graphics.fillOval(156, 380, 130, 76);
        CardRenderUtils.wavyLine(
                graphics,
                172,
                410,
                276,
                410,
                5,
                26,
                CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.6),
                2.0
        );
        CardRenderUtils.wavyLine(
                graphics,
                160,
                428,
                264,
                428,
                5,
                26,
                CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.4),
                2.0
        );
        // Тропинка к солнцу
        CardRenderUtils.wavyLine(graphics, 180, 384, 210, 320, 4, 20, CardRenderUtils.gold(0.35), 3.0);
        // Ирисы слева
        for (int i = 0; i < 3; i++) {
            double x = 48.0 + i * 15.0;
            double y = 354.0 - i * 10.0;
            CardRenderUtils.line(
                    graphics,
                    x,
                    438,
                    x + i * 4,
                    y,
                    2.6,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.8)
            );
            CardRenderUtils.leaf(
                    graphics,
                    x + 2,
                    420,
                    22,
                    200.0 + i * 30.0,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.75)
            );
            for (int p = 0; p < 3; p++) {
                double a = -130.0 + p * 40.0;
                graphics.save();
                graphics.translate(x + i * 4, y);
                graphics.rotate(a + 90);
                graphics.setFill(CardRenderUtils.alpha(CardRenderUtils.VIOLET, 0.85));
                graphics.fillOval(-6, -20, 12, 22);
                graphics.restore();
            }
            CardRenderUtils.dot(graphics, x + i * 4, y - 2, 3.2, CardRenderUtils.gold(0.9));
        }
        // Крылья ангела
        graphics.setFill(
                new LinearGradient(
                        0,
                        150,
                        0,
                        290,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#f8f4ff")),
                        new Stop(1, Color.web("#b9c6f2"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(132, 232);
        graphics.bezierCurveTo(100, 170, 52, 138, 28, 158);
        graphics.bezierCurveTo(56, 166, 58, 190, 42, 204);
        graphics.bezierCurveTo(74, 206, 76, 234, 60, 250);
        graphics.bezierCurveTo(90, 246, 100, 270, 92, 286);
        graphics.bezierCurveTo(114, 274, 124, 258, 132, 248);
        graphics.closePath();
        graphics.fill();
        graphics.beginPath();
        graphics.moveTo(168, 232);
        graphics.bezierCurveTo(200, 170, 248, 138, 272, 158);
        graphics.bezierCurveTo(244, 166, 242, 190, 258, 204);
        graphics.bezierCurveTo(226, 206, 224, 234, 240, 250);
        graphics.bezierCurveTo(210, 246, 200, 270, 208, 286);
        graphics.bezierCurveTo(186, 274, 176, 258, 168, 248);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardRenderUtils.rgba(140, 150, 220, 0.45));
        graphics.setLineWidth(1.6);
        for (int i = 0; i < 3; i++) {
            graphics.strokeArc(50.0 - i * 6.0, 178.0 + i * 24.0, 70, 50, 190.0 + i * 8.0, 80, ArcType.OPEN);
            graphics.strokeArc(196.0 + i * 6.0, 178.0 + i * 24.0, 70, 50, 270.0 - i * 8.0, 80, ArcType.OPEN);
        }
        // Платье
        graphics.setFill(
                new LinearGradient(
                        0,
                        232,
                        0,
                        438,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#f6f2ff")),
                        new Stop(0.6, Color.web("#cfd8f6")),
                        new Stop(1, Color.web("#8b9bd6"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(128, 234);
        graphics.lineTo(172, 234);
        graphics.bezierCurveTo(190, 300, 204, 378, 208, 438);
        graphics.lineTo(92, 438);
        graphics.bezierCurveTo(98, 374, 110, 300, 128, 234);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardRenderUtils.gold(0.7));
        graphics.setLineWidth(2.2);
        graphics.strokeLine(150, 238, 150, 436);
        graphics.strokeLine(128, 306, 172, 306);
        // Треугольник в квадрате на груди
        graphics.setStroke(CardRenderUtils.TEAL);
        graphics.setLineWidth(2.4);
        graphics.strokeRect(134, 258, 32, 32);
        graphics.strokePolygon(new double[] {150, 164, 136}, new double[] {262, 286, 286}, 3);
        // Голова и волосы
        CardRenderUtils.dot(graphics, 150, 202, 18, CardRenderUtils.SKIN);
        graphics.setFill(Color.web(CardRenderUtils.HEX_E7B85C));
        graphics.beginPath();
        graphics.moveTo(131, 204);
        graphics.quadraticCurveTo(128, 174, 150, 178);
        graphics.quadraticCurveTo(172, 174, 169, 204);
        graphics.quadraticCurveTo(160, 190, 150, 190);
        graphics.quadraticCurveTo(140, 190, 131, 204);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.ring(graphics, 150, 200, 24, CardRenderUtils.gold(0.75), 2.0);
        // Руки с чашами
        CardRenderUtils.line(graphics, 130, 252, 112, 300, 8, Color.web("#f1edff"));
        CardRenderUtils.line(graphics, 112, 300, 108, 314, 6, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 170, 252, 190, 286, 8, Color.web("#f1edff"));
        CardRenderUtils.line(graphics, 190, 286, 194, 298, 6, CardRenderUtils.SKIN);
        CardRenderUtils.cupIcon(graphics, 102, 326, 7.5);
        CardRenderUtils.cupIcon(graphics, 200, 296, 7.5);
        // Поток воды между чашами
        CardRenderUtils.glow(graphics, 152, 304, 54, CardRenderUtils.HEX_TEAL, 0.25);
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.9));
        graphics.setLineWidth(4.2);
        graphics.beginPath();
        graphics.moveTo(198, 300);
        graphics.bezierCurveTo(188, 330, 140, 292, 112, 322);
        graphics.stroke();
        for (int i = 0; i < 5; i++) {
            CardRenderUtils.dot(
                    graphics,
                    188.0 - i * 18.0,
                    310.0 + (i % 2.0) * 10.0 + i * 2.0,
                    2.4,
                    CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.85)
            );
        }
        // Ноги: одна в воде, другая на земле
        CardRenderUtils.line(graphics, 140, 432, 180, 440, 8, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 128, 432, 100, 440, 8, CardRenderUtils.SKIN);
    }
}
