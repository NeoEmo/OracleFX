package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Иллюстрация старшего аркана.
 */
public final class TowerArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 220, 120, CardRenderUtils.HEX_EMBER, 0.34);
        // Грозовые тучи
        CardRenderUtils.cloudPuff(graphics, 72, 108, 40, CardRenderUtils.rgba(86, 70, 140, 0.55));
        CardRenderUtils.cloudPuff(graphics, 226, 108, 40, CardRenderUtils.rgba(86, 70, 140, 0.55));
        CardRenderUtils.cloudPuff(graphics, 150, 96, 34, CardRenderUtils.rgba(70, 56, 120, 0.55));
        // Дождь
        for (int i = 0; i < 18; i++) {
            double x = 34.0 + (i * 47.0 % 230.0);
            double y = 118.0 + (i * 29.0 % 210.0);
            CardRenderUtils.line(graphics, x, y, x - 5, y + 16, 1.4, CardRenderUtils.alpha(CardRenderUtils.STEEL, 0.28));
        }
        // Молния
        CardRenderUtils.glow(graphics, 96, 128, 50, CardRenderUtils.HEX_FFF3C4, 0.5);
        graphics.setStroke(Color.web(CardRenderUtils.HEX_FFF3C4));
        graphics.setLineWidth(5.5);
        graphics.beginPath();
        graphics.moveTo(44, 86);
        graphics.lineTo(86, 126);
        graphics.lineTo(68, 134);
        graphics.lineTo(122, 186);
        graphics.stroke();
        CardRenderUtils.line(graphics, 86, 126, 102, 108, 3.0, Color.web(CardRenderUtils.HEX_FFE08A));
        // Башня
        graphics.setFill(
                new LinearGradient(
                        0,
                        170,
                        0,
                        424,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#7a709c")),
                        new Stop(0.5, Color.web("#4c456b")),
                        new Stop(1, Color.web("#2a2448"))
                )
        );
        graphics.fillRect(118, 174, 64, 250);
        CardRenderUtils.strokeRoundRect(graphics, 118, 174, 64, 250, 0, 0, CardRenderUtils.gold(0.5), 2.0);
        // Зубцы
        for (int i = 0; i < 4; i++) {
            graphics.fillRect(112.0 + i * 18.0, 158, 12, 18);
        }
        // Камни
        graphics.setStroke(CardRenderUtils.rgba(20, 14, 44, 0.35));
        graphics.setLineWidth(1.4);
        for (int i = 0; i < 7; i++) {
            double y = 208.0 + i * 28.0;
            graphics.strokeLine(120, y, 180, y);
            graphics.strokeLine(138.0 + (i % 2) * 22.0, y, 138.0 + (i % 2) * 22.0, y + 28.0);
        }
        // Окна с пламенем
        for (double[] w : new double[][] {{140, 268}, {140, 336}}) {
            CardRenderUtils.glow(graphics, w[0], w[1], 28, "#ffb057", 0.6);
            graphics.setFill(Color.web("#ffcf6b"));
            graphics.fillRoundRect(w[0] - 9, w[1] - 16, 18, 32, 9, 9);
            CardRenderUtils.flameShape(graphics, w[0], w[1] - 8, 18, 34, CardRenderUtils.EMBER, Color.web("#fff0b0"));
        }
        // Дверь
        graphics.setFill(Color.web("#1a1234"));
        graphics.fillRoundRect(138, 378, 24, 46, 12, 12);
        // Пламя на крыше и справа
        CardRenderUtils.flameShape(
                graphics,
                150,
                186,
                46,
                76,
                CardRenderUtils.EMBER,
                Color.web(CardRenderUtils.HEX_FFE08A)
        );
        CardRenderUtils.flameShape(
                graphics,
                122,
                200,
                26,
                46,
                Color.web("#ff7a4d"),
                Color.web(CardRenderUtils.HEX_FFE08A)
        );
        CardRenderUtils.flameShape(
                graphics,
                184,
                192,
                32,
                58,
                Color.web("#ff7a4d"),
                Color.web(CardRenderUtils.HEX_FFE08A)
        );
        CardRenderUtils.flameShape(
                graphics,
                192,
                300,
                28,
                52,
                CardRenderUtils.EMBER,
                Color.web(CardRenderUtils.HEX_FFE08A)
        );
        CardRenderUtils.flameShape(
                graphics,
                108,
                270,
                20,
                38,
                CardRenderUtils.EMBER,
                Color.web(CardRenderUtils.HEX_FFE08A)
        );
        for (int i = 0; i < 10; i++) {
            CardRenderUtils.dot(
                    graphics,
                    106.0 + (i * 43.0 % 100.0),
                    140.0 + (i * 37.0 % 120.0),
                    2.2,
                    CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.75)
            );
        }
        // Слетевшая корона
        graphics.save();
        graphics.translate(214, 124);
        graphics.rotate(28);
        CardRenderUtils.crown(graphics, 0, 0, 0.9, CardRenderUtils.gold(0.98), CardRenderUtils.CRIMSON, false);
        graphics.restore();
        // Падающие фигуры
        MajorArcanaHelpers.fallingFigure(graphics, 86, 230, 150, Color.web("#c94b63"));
        MajorArcanaHelpers.fallingFigure(graphics, 218, 262, -40, Color.web("#b9c8f2"));
        MajorArcanaHelpers.fallingFigure(graphics, 106, 210, 120, Color.web("#e9dcc5"));
        // Скала
        CardRenderUtils.mountain(
                graphics,
                new double[] {30, 96, 150, 204, 270},
                new double[] {458, 412, 426, 404, 458},
                Color.web("#211a3d")
        );
        CardRenderUtils.line(graphics, 30, 458, 96, 412, 2.0, CardRenderUtils.gold(0.35));
    }
}
