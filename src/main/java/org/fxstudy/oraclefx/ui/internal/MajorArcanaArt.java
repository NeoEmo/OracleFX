package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.FontWeight;

final class MajorArcanaArt {
    private MajorArcanaArt() {
    }

    static void drawMajor(GraphicsContext gc, int number) {
        switch (number) {
            case 0 -> majorFool(gc);
            case 1 -> majorMagician(gc);
            case 2 -> majorPriestess(gc);
            case 3 -> majorEmpress(gc);
            case 4 -> majorEmperor(gc);
            case 5 -> majorHierophant(gc);
            case 6 -> majorLovers(gc);
            case 7 -> majorChariot(gc);
            case 8 -> majorStrength(gc);
            case 9 -> majorHermit(gc);
            case 10 -> majorWheel(gc);
            case 11 -> majorJustice(gc);
            case 12 -> majorHangedMan(gc);
            case 13 -> majorDeath(gc);
            case 14 -> majorTemperance(gc);
            case 15 -> majorDevil(gc);
            case 16 -> majorTower(gc);
            case 17 -> majorStar(gc);
            case 18 -> majorMoon(gc);
            case 19 -> majorSun(gc);
            case 20 -> majorJudgement(gc);
            case 21 -> majorWorld(gc);
            default -> {
                // nothing to draw
            }
        }
    }

    // ---------------------------------------------------------------- 0 Шут
    static void majorFool(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 216, 126, 82, TarotCardRenderer.HEX_FFD166, 0.42);
        // Солнце
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            TarotCardRenderer.line(
                    gc,
                    216 + Math.cos(a) * 32,
                    126 + Math.sin(a) * 32,
                    216 + Math.cos(a) * 44,
                    126 + Math.sin(a) * 44,
                    2.4,
                    TarotCardRenderer.gold(0.55)
            );
        }
        TarotCardRenderer.dot(gc, 216, 126, 27, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 216, 126, 20, Color.web(TarotCardRenderer.HEX_FFE6A6));
        // Горы вдали
        TarotCardRenderer.mountain(
                gc,
                new double[] {22, 84, 132, 188, 250, 278},
                new double[] {336, 272, 312, 248, 300, 336},
                TarotCardRenderer.rgba(96, 78, 160, 0.55)
        );
        TarotCardRenderer.mountain(
                gc,
                new double[] {60, 122, 168, 218, 278},
                new double[] {336, 286, 320, 276, 336},
                TarotCardRenderer.rgba(150, 126, 220, 0.38)
        );
        // Обрыв
        gc.setFill(
                new LinearGradient(
                        0,
                        330,
                        0,
                        460,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#3c2d63")),
                        new Stop(1, Color.web("#17102f"))
                )
        );
        gc.beginPath();
        gc.moveTo(22, 336);
        gc.lineTo(132, 328);
        gc.lineTo(126, 372);
        gc.lineTo(112, 400);
        gc.lineTo(118, 440);
        gc.lineTo(22, 456);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.line(gc, 22, 336, 132, 328, 3, TarotCardRenderer.gold(0.65));
        TarotCardRenderer.line(gc, 132, 328, 126, 372, 2.2, TarotCardRenderer.gold(0.45));
        // Фигура странника
        // Плащ
        gc.setFill(Color.web("#4b2c88"));
        gc.beginPath();
        gc.moveTo(116, 250);
        gc.bezierCurveTo(96, 268, 86, 308, 82, 346);
        gc.lineTo(118, 348);
        gc.closePath();
        gc.fill();
        // Ноги
        TarotCardRenderer.line(gc, 112, 330, 104, 360, 6, Color.web("#e9dcc5"));
        TarotCardRenderer.line(gc, 124, 330, 130, 356, 6, Color.web("#d6c6ad"));
        // Туника
        gc.setFill(Color.web(TarotCardRenderer.HEX_F0E6D2));
        gc.beginPath();
        gc.moveTo(110, 250);
        gc.lineTo(132, 250);
        gc.lineTo(140, 332);
        gc.lineTo(104, 332);
        gc.closePath();
        gc.fill();
        // Узор на тунике
        TarotCardRenderer.dot(gc, 114, 274, 3.2, TarotCardRenderer.CRIMSON);
        TarotCardRenderer.dot(gc, 124, 290, 2.6, TarotCardRenderer.TEAL);
        TarotCardRenderer.dot(gc, 112, 306, 2.8, TarotCardRenderer.gold(0.9));
        // Голова
        TarotCardRenderer.dot(gc, 122, 232, 16, TarotCardRenderer.SKIN);
        // Волосы и колпак
        gc.setFill(Color.web("#5a3a2a"));
        gc.fillOval(108, 214, 28, 17);
        gc.setFill(Color.web("#7d4fc0"));
        gc.beginPath();
        gc.moveTo(104, 224);
        gc.quadraticCurveTo(122, 198, 142, 222);
        gc.lineTo(139, 228);
        gc.lineTo(106, 230);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.leaf(gc, 132, 212, 22, -52, TarotCardRenderer.alpha(TarotCardRenderer.CRIMSON, 0.9));
        TarotCardRenderer.dot(gc, 122, 232, 2.2, Color.web(TarotCardRenderer.HEX_3A2233));
        // Посох через плечо
        TarotCardRenderer.line(gc, 100, 272, 176, 212, 4, Color.web("#9a6a3a"));
        TarotCardRenderer.dot(gc, 179, 210, 13, Color.web("#3b8f8a"));
        TarotCardRenderer.ring(gc, 179, 210, 13, TarotCardRenderer.gold(0.8), 2);
        TarotCardRenderer.dot(gc, 179, 210, 3.5, TarotCardRenderer.gold(0.95));
        // Рука к посоху
        TarotCardRenderer.line(gc, 130, 258, 160, 230, 6, TarotCardRenderer.SKIN);
        // Вторая рука с белой розой
        TarotCardRenderer.line(gc, 108, 268, 86, 288, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 86, 288, 82, 274, 2.2, TarotCardRenderer.EMERALD);
        TarotCardRenderer.dot(gc, 82, 268, 9, TarotCardRenderer.IVORY);
        TarotCardRenderer.dot(gc, 82, 268, 4, Color.web(TarotCardRenderer.HEX_FFD9E2));
        // Собачка
        gc.setFill(TarotCardRenderer.IVORY);
        gc.fillOval(180, 350, 42, 22);
        TarotCardRenderer.dot(gc, 220, 346, 11, TarotCardRenderer.IVORY);
        gc.fillPolygon(new double[] {212, 218, 222}, new double[] {338, 326, 340}, 3);
        gc.fillPolygon(new double[] {224, 232, 230}, new double[] {338, 328, 342}, 3);
        TarotCardRenderer.line(gc, 186, 368, 184, 386, 5, TarotCardRenderer.IVORY);
        TarotCardRenderer.line(gc, 208, 368, 210, 386, 5, TarotCardRenderer.IVORY);
        TarotCardRenderer.line(gc, 182, 360, 168, 350, 4, TarotCardRenderer.IVORY);
        TarotCardRenderer.line(gc, 214, 362, 226, 362, 2.4, TarotCardRenderer.CRIMSON);
        TarotCardRenderer.dot(gc, 225, 347, 2.2, Color.web(TarotCardRenderer.HEX_2A1A33));
        // Край бездны
        TarotCardRenderer.wavyLine(gc, 150, 404, 262, 416, 7, 28, TarotCardRenderer.rgba(190, 170, 250, 0.22), 2.0);
    }

    // ---------------------------------------------------------------- I Маг
    static void majorMagician(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 202, 120, TarotCardRenderer.HEX_TEAL, 0.26);
        // Гирлянда из роз сверху
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.55));
        gc.setLineWidth(4);
        gc.beginPath();
        gc.moveTo(44, 100);
        gc.quadraticCurveTo(150, 140, 256, 100);
        gc.stroke();
        for (int i = 0; i < 9; i++) {
            double u = i / 8.0;
            double x = 44 + 212 * u;
            double y = 100 + 4 * 20 * u * (1 - u);
            TarotCardRenderer.leaf(
                    gc,
                    x - 10,
                    y,
                    14,
                    200.0 + (i % 2.0) * 40.0,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.8)
            );
            TarotCardRenderer.dot(
                    gc,
                    x,
                    y + 2,
                    4.2,
                    i % 2 == 0 ? TarotCardRenderer.CRIMSON : Color.web(TarotCardRenderer.HEX_FFD9E2)
            );
        }
        // Знак бесконечности
        TarotCardRenderer.glow(gc, 150, 112, 44, TarotCardRenderer.HEX_TEAL, 0.35);
        gc.setStroke(TarotCardRenderer.TEAL);
        gc.setLineWidth(4.2);
        gc.strokeOval(104, 100, 48, 24);
        gc.strokeOval(148, 100, 48, 24);
        // Стол
        gc.setFill(Color.web("#2a1650"));
        gc.fillOval(64, 350, 172, 34);
        gc.setStroke(TarotCardRenderer.gold(0.8));
        gc.setLineWidth(2.4);
        gc.strokeOval(64, 350, 172, 34);
        TarotCardRenderer.line(gc, 84, 372, 80, 430, 7, Color.web("#1a0f38"));
        TarotCardRenderer.line(gc, 216, 372, 220, 430, 7, Color.web("#1a0f38"));
        // Мантия
        gc.setFill(
                new LinearGradient(
                        0,
                        206,
                        0,
                        368,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#f7f0e2")),
                        new Stop(1, Color.web("#b9a8dc"))
                )
        );
        gc.beginPath();
        gc.moveTo(128, 210);
        gc.lineTo(172, 210);
        gc.bezierCurveTo(188, 250, 198, 310, 208, 360);
        gc.lineTo(92, 360);
        gc.bezierCurveTo(102, 310, 112, 250, 128, 210);
        gc.closePath();
        gc.fill();
        // Лента-пояс
        gc.setStroke(TarotCardRenderer.CRIMSON);
        gc.setLineWidth(6);
        gc.strokeLine(118, 262, 182, 330);
        gc.strokeLine(182, 262, 118, 330);
        // Голова
        TarotCardRenderer.dot(gc, 150, 182, 18, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#2b1730"));
        gc.beginPath();
        gc.moveTo(132, 180);
        gc.quadraticCurveTo(150, 154, 168, 180);
        gc.quadraticCurveTo(152, 168, 132, 180);
        gc.closePath();
        gc.fill();
        // Поднятая рука с жезлом
        TarotCardRenderer.line(gc, 128, 222, 108, 188, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 108, 188, 102, 166, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 102, 162, 102, 124, 5, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.leaf(gc, 102, 136, 15, -60, TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.9));
        TarotCardRenderer.leaf(gc, 102, 136, 15, 200, TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.9));
        TarotCardRenderer.dot(gc, 102, 122, 3.5, TarotCardRenderer.TEAL);
        // Указующая рука
        TarotCardRenderer.line(gc, 172, 224, 194, 292, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 194, 292, 186, 334, 6, TarotCardRenderer.SKIN);
        // Предметы на столе
        TarotCardRenderer.cupIcon(gc, 98, 333, 7.0);
        TarotCardRenderer.pentacleIcon(gc, 126, 346, 9.5, 0.8);
        TarotCardRenderer.swordIcon(gc, 154, 338, 46, 0, 0.55);
        TarotCardRenderer.wandIcon(gc, 184, 342, 42, 24, 0.55);
    }

    // ---------------------------------------------------------------- II Жрица
    static void majorPriestess(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 250, 130, "#8f9bff", 0.26);
        // Занавес между колоннами
        gc.setFill(
                new LinearGradient(
                        0,
                        136,
                        0,
                        360,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#25356e")),
                        new Stop(1, Color.web("#141b46"))
                )
        );
        gc.fillRect(92, 136, 116, 226);
        // Гранаты на занавесе
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 8; j++) {
                double x = 102.0 + i * 16.0 + (j % 2.0) * 8.0;
                double y = 152.0 + j * 26.0;
                if (x < 202) {
                    TarotCardRenderer.dot(
                            gc,
                            x,
                            y,
                            3.0,
                            TarotCardRenderer.alpha(
                                    (i + j) % 3 == 0 ? TarotCardRenderer.TEAL : TarotCardRenderer.CRIMSON,
                                    0.55
                            )
                    );
                    TarotCardRenderer.dot(gc, x - 0.8, y - 0.8, 1.0, TarotCardRenderer.gold(0.55));
                }
            }
        }
        // Колонны
        gc.setFill(Color.web("#1c1738"));
        gc.fillRect(52, 138, 40, 298);
        gc.setFill(Color.web("#bfb3de"));
        gc.fillRect(208, 138, 40, 298);
        gc.setFill(Color.web("#6b628a"));
        gc.fillRoundRect(46, 126, 52, 14, 5, 5);
        gc.fillRoundRect(46, 434, 52, 14, 5, 5);
        gc.fillRoundRect(202, 126, 52, 14, 5, 5);
        gc.fillRoundRect(202, 434, 52, 14, 5, 5);
        TarotCardRenderer.strokeRoundRect(gc, 52, 138, 40, 298, 0, 0, TarotCardRenderer.gold(0.45), 1.6);
        TarotCardRenderer.strokeRoundRect(gc, 208, 138, 40, 298, 0, 0, TarotCardRenderer.gold(0.45), 1.6);
        TarotCardRenderer.crescent(gc, 72, 162, 12, -90, TarotCardRenderer.gold(0.85));
        TarotCardRenderer.dot(gc, 228, 162, 9, TarotCardRenderer.gold(0.85));
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            TarotCardRenderer.line(
                    gc,
                    228 + Math.cos(a) * 11,
                    162 + Math.sin(a) * 11,
                    228 + Math.cos(a) * 15,
                    162 + Math.sin(a) * 15,
                    1.6,
                    TarotCardRenderer.gold(0.7)
            );
        }
        TarotCardRenderer.text(gc, "B", 72, 300, 24, FontWeight.BOLD, TarotCardRenderer.gold(0.62), 0);
        TarotCardRenderer.text(gc, "J", 228, 300, 24, FontWeight.BOLD, TarotCardRenderer.rgba(35, 25, 60, 0.75), 0);
        // Сидящая жрица
        gc.setFill(
                new LinearGradient(
                        0,
                        230,
                        0,
                        440,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#6aa9ff")),
                        new Stop(1, Color.web("#2a3f9a"))
                )
        );
        gc.beginPath();
        gc.moveTo(132, 232);
        gc.bezierCurveTo(104, 270, 88, 360, 96, 432);
        gc.lineTo(204, 432);
        gc.bezierCurveTo(212, 360, 196, 270, 168, 232);
        gc.closePath();
        gc.fill();
        // Светлая накидка на плечах
        gc.setFill(TarotCardRenderer.rgba(240, 240, 255, 0.88));
        gc.beginPath();
        gc.moveTo(150, 196);
        gc.bezierCurveTo(122, 206, 108, 240, 100, 280);
        gc.lineTo(126, 296);
        gc.bezierCurveTo(132, 262, 140, 240, 150, 232);
        gc.bezierCurveTo(160, 240, 168, 262, 174, 296);
        gc.lineTo(200, 280);
        gc.bezierCurveTo(192, 240, 178, 206, 150, 196);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.dot(gc, 150, 204, 17, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#1c2c5c"));
        gc.beginPath();
        gc.moveTo(133, 202);
        gc.quadraticCurveTo(150, 180, 167, 202);
        gc.lineTo(170, 232);
        gc.quadraticCurveTo(150, 246, 130, 232);
        gc.closePath();
        gc.fill();
        // Корона из рогов/полумесяцев
        TarotCardRenderer.crescent(gc, 150, 184, 20, -90, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 150, 160, 4.5, TarotCardRenderer.TEAL);
        // Свиток на коленях
        gc.setFill(TarotCardRenderer.IVORY);
        gc.fillRoundRect(114, 336, 72, 18, 5, 5);
        gc.setStroke(TarotCardRenderer.gold(0.8));
        gc.setLineWidth(3);
        gc.strokeLine(114, 345, 104, 340);
        gc.strokeLine(186, 345, 196, 340);
        TarotCardRenderer.line(gc, 126, 341, 178, 341, 1.4, TarotCardRenderer.rgba(60, 45, 100, 0.7));
        TarotCardRenderer.line(gc, 126, 347, 170, 347, 1.4, TarotCardRenderer.rgba(60, 45, 100, 0.7));
        // Полумесяц у ног
        TarotCardRenderer.glow(gc, 150, 424, 42, TarotCardRenderer.HEX_TEAL, 0.32);
        TarotCardRenderer.crescent(gc, 150, 422, 22, -90, TarotCardRenderer.gold(0.95));
    }

    // ---------------------------------------------------------------- III Императрица
    static void majorEmpress(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 250, 140, "#ffb36b", 0.26);
        // Дальние холмы и река
        gc.setFill(TarotCardRenderer.rgba(110, 86, 170, 0.45));
        gc.fillOval(30, 336, 130, 70);
        gc.fillOval(150, 328, 130, 80);
        gc.setFill(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.40));
        gc.beginPath();
        gc.moveTo(196, 350);
        gc.bezierCurveTo(176, 380, 224, 404, 182, 452);
        gc.lineTo(244, 452);
        gc.bezierCurveTo(268, 402, 228, 380, 232, 350);
        gc.closePath();
        gc.fill();
        // Пшеница по бокам
        for (int side = 0; side < 2; side++) {
            double baseX = side == 0 ? 66 : 234;
            double dir = side == 0 ? 1 : -1;
            gc.setStroke(TarotCardRenderer.gold(0.75));
            gc.setLineWidth(2.6);
            gc.beginPath();
            gc.moveTo(baseX, 430);
            gc.quadraticCurveTo(baseX + dir * 14, 340, baseX + dir * 2, 236);
            gc.stroke();
            for (int i = 0; i < 8; i++) {
                double y = 260.0 + i * 18.0;
                double x = baseX + dir * (8 - i * 0.7);
                gc.setFill(TarotCardRenderer.gold(0.85));
                gc.fillOval(x - 5, y - 8, 10, 15);
            }
        }
        // Трон-подушка
        gc.setFill(Color.web("#8f2b55"));
        gc.fillRoundRect(92, 384, 116, 36, 16, 16);
        gc.setStroke(TarotCardRenderer.gold(0.75));
        gc.setLineWidth(2.2);
        gc.strokeLine(98, 402, 202, 402);
        // Платье
        gc.setFill(
                new LinearGradient(
                        0,
                        224,
                        0,
                        394,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fff2e4")),
                        new Stop(0.55, Color.web("#f4c9d8")),
                        new Stop(1, Color.web("#c98bb0"))
                )
        );
        gc.beginPath();
        gc.moveTo(132, 226);
        gc.bezierCurveTo(100, 248, 74, 330, 82, 392);
        gc.lineTo(218, 392);
        gc.bezierCurveTo(226, 330, 200, 248, 168, 226);
        gc.closePath();
        gc.fill();
        // Золотые звёзды на платье
        for (int i = 0; i < 5; i++) {
            TarotCardRenderer.star(
                    gc,
                    104.0 + i * 23.0,
                    358.0 - (i % 2.0) * 22.0,
                    4,
                    6,
                    1.6,
                    0,
                    TarotCardRenderer.gold(0.65)
            );
        }
        // Голова и волосы
        TarotCardRenderer.dot(gc, 150, 192, 18, TarotCardRenderer.SKIN);
        gc.setFill(Color.web(TarotCardRenderer.HEX_E7B85C));
        gc.beginPath();
        gc.moveTo(132, 194);
        gc.quadraticCurveTo(130, 162, 150, 166);
        gc.quadraticCurveTo(170, 162, 168, 194);
        gc.quadraticCurveTo(162, 178, 150, 178);
        gc.quadraticCurveTo(138, 178, 132, 194);
        gc.closePath();
        gc.fill();
        // Венец из звёзд
        for (int i = 0; i < 7; i++) {
            double a = Math.toRadians(-150.0 + i * 20.0);
            TarotCardRenderer.star(
                    gc,
                    150 + Math.cos(a) * 29,
                    176 + Math.sin(a) * 24,
                    4,
                    5.5,
                    1.4,
                    0,
                    TarotCardRenderer.gold(0.95)
            );
        }
        // Скипетр
        TarotCardRenderer.line(gc, 198, 326, 198, 202, 4.2, TarotCardRenderer.gold(0.9));
        TarotCardRenderer.glow(gc, 198, 196, 20, TarotCardRenderer.HEX_FFD166, 0.4);
        TarotCardRenderer.dot(gc, 198, 196, 9, TarotCardRenderer.gold(0.98));
        TarotCardRenderer.ring(gc, 198, 196, 12, TarotCardRenderer.gold(0.6), 1.6);
        // Щит с сердцем и знаком Венеры
        gc.setFill(TarotCardRenderer.CRIMSON);
        gc.beginPath();
        gc.moveTo(104, 300);
        gc.bezierCurveTo(104, 274, 78, 268, 76, 292);
        gc.bezierCurveTo(74, 314, 96, 330, 104, 342);
        gc.bezierCurveTo(112, 330, 134, 314, 132, 292);
        gc.bezierCurveTo(130, 268, 104, 274, 104, 300);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.9));
        gc.setLineWidth(2.2);
        gc.stroke();
        TarotCardRenderer.ring(gc, 104, 298, 8, TarotCardRenderer.gold(0.95), 2.4);
        TarotCardRenderer.line(gc, 104, 306, 104, 322, 2.6, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.line(gc, 97, 315, 111, 315, 2.6, TarotCardRenderer.gold(0.95));
    }

    // ---------------------------------------------------------------- IV Император
    static void majorEmperor(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 250, 130, TarotCardRenderer.HEX_GOLD, 0.24);
        // Горы
        TarotCardRenderer.mountain(
                gc,
                new double[] {22, 72, 112, 146, 184, 222, 278},
                new double[] {330, 248, 300, 232, 288, 254, 330},
                TarotCardRenderer.rgba(104, 82, 160, 0.6)
        );
        TarotCardRenderer.mountain(
                gc,
                new double[] {48, 104, 150, 204, 264},
                new double[] {332, 278, 302, 268, 332},
                TarotCardRenderer.rgba(60, 44, 104, 0.75)
        );
        // Трон
        gc.setFill(
                new LinearGradient(
                        0,
                        150,
                        0,
                        424,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#5a5478")),
                        new Stop(1, Color.web("#272242"))
                )
        );
        gc.fillRoundRect(84, 150, 132, 274, 16, 16);
        TarotCardRenderer.strokeRoundRect(gc, 84, 150, 132, 274, 16, 16, TarotCardRenderer.gold(0.55), 2.0);
        gc.fillRoundRect(68, 286, 32, 86, 10, 10);
        gc.fillRoundRect(200, 286, 32, 86, 10, 10);
        TarotCardRenderer.strokeRoundRect(gc, 68, 286, 32, 86, 10, 10, TarotCardRenderer.gold(0.45), 1.6);
        TarotCardRenderer.strokeRoundRect(gc, 200, 286, 32, 86, 10, 10, TarotCardRenderer.gold(0.45), 1.6);
        // Бараньи головы на спинке трона
        for (double rx : new double[] {86, 214}) {
            TarotCardRenderer.dot(gc, rx, 176, 15, Color.web("#8a7a62"));
            TarotCardRenderer.ring(gc, rx, 176, 15, TarotCardRenderer.gold(0.8), 2.0);
            gc.setStroke(TarotCardRenderer.gold(0.9));
            gc.setLineWidth(3.0);
            gc.beginPath();
            gc.arc(rx - 7, 172, 14, 14, 70, 280);
            gc.stroke();
            gc.beginPath();
            gc.arc(rx - 7, 178, 14, 14, 290, 280);
            gc.stroke();
            TarotCardRenderer.dot(gc, rx - 3, 174, 2.2, Color.web(TarotCardRenderer.HEX_2A1A33));
        }
        // Король
        gc.setFill(
                new LinearGradient(
                        0,
                        222,
                        0,
                        414,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#a63550")),
                        new Stop(1, Color.web("#521a36"))
                )
        );
        gc.beginPath();
        gc.moveTo(124, 222);
        gc.lineTo(176, 222);
        gc.bezierCurveTo(190, 268, 196, 348, 194, 414);
        gc.lineTo(106, 414);
        gc.bezierCurveTo(104, 348, 110, 268, 124, 222);
        gc.closePath();
        gc.fill();
        // Золотая отделка и броня на плечах
        gc.setStroke(TarotCardRenderer.gold(0.75));
        gc.setLineWidth(2.4);
        gc.strokeLine(150, 232, 150, 414);
        gc.strokeLine(120, 358, 180, 358);
        gc.setFill(Color.web("#6c6b8c"));
        gc.fillOval(104, 220, 38, 28);
        gc.fillOval(158, 220, 38, 28);
        TarotCardRenderer.strokeRoundRect(gc, 104, 220, 38, 28, 14, 14, TarotCardRenderer.gold(0.65), 1.6);
        TarotCardRenderer.strokeRoundRect(gc, 158, 220, 38, 28, 14, 14, TarotCardRenderer.gold(0.65), 1.6);
        // Голова, борода, корона
        TarotCardRenderer.dot(gc, 150, 198, 18, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#e9dfcb"));
        gc.beginPath();
        gc.moveTo(133, 204);
        gc.bezierCurveTo(132, 244, 140, 268, 150, 276);
        gc.bezierCurveTo(160, 268, 168, 244, 167, 204);
        gc.bezierCurveTo(160, 216, 140, 216, 133, 204);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.5));
        gc.setLineWidth(1.2);
        gc.strokeLine(150, 222, 150, 270);
        TarotCardRenderer.crown(gc, 150, 186, 0.95, TarotCardRenderer.gold(0.98), TarotCardRenderer.CRIMSON, false);
        // Держава
        TarotCardRenderer.glow(gc, 116, 330, 24, TarotCardRenderer.HEX_FFD166, 0.35);
        TarotCardRenderer.dot(gc, 116, 330, 13, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.ring(gc, 116, 330, 13, TarotCardRenderer.gold(0.8), 2.0);
        TarotCardRenderer.line(gc, 116, 318, 116, 342, 2.2, Color.web("#7a5520"));
        TarotCardRenderer.line(gc, 108, 327, 124, 327, 2.2, Color.web("#7a5520"));
        // Скипетр-анкх
        TarotCardRenderer.line(gc, 190, 356, 190, 256, 4.5, TarotCardRenderer.gold(0.9));
        TarotCardRenderer.ring(gc, 190, 244, 10, TarotCardRenderer.gold(0.95), 3.4);
        TarotCardRenderer.line(gc, 178, 270, 202, 270, 3.4, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 190, 352, 6, TarotCardRenderer.gold(0.95));
    }

    // ---------------------------------------------------------------- V Иерофант
    static void majorHierophant(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 250, 130, "#d9a94f", 0.28);
        // Колонны
        gc.setFill(Color.web("#39335a"));
        gc.fillRect(54, 138, 30, 290);
        gc.fillRect(216, 138, 30, 290);
        TarotCardRenderer.strokeRoundRect(gc, 54, 138, 30, 290, 0, 0, TarotCardRenderer.gold(0.45), 1.6);
        TarotCardRenderer.strokeRoundRect(gc, 216, 138, 30, 290, 0, 0, TarotCardRenderer.gold(0.45), 1.6);
        gc.fillRoundRect(48, 128, 42, 12, 4, 4);
        gc.fillRoundRect(210, 128, 42, 12, 4, 4);
        // Мантия
        gc.setFill(
                new LinearGradient(
                        0,
                        212,
                        0,
                        434,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9c334c")),
                        new Stop(1, Color.web("#57182f"))
                )
        );
        gc.beginPath();
        gc.moveTo(126, 214);
        gc.lineTo(174, 214);
        gc.bezierCurveTo(194, 270, 204, 360, 204, 434);
        gc.lineTo(96, 434);
        gc.bezierCurveTo(96, 360, 106, 270, 126, 214);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.75));
        gc.setLineWidth(3);
        gc.strokeLine(150, 218, 150, 430);
        gc.strokeLine(136, 260, 136, 430);
        gc.strokeLine(164, 260, 164, 430);
        // Голова и борода
        TarotCardRenderer.dot(gc, 150, 190, 17, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#ebe0cc"));
        gc.beginPath();
        gc.moveTo(135, 198);
        gc.bezierCurveTo(136, 232, 144, 254, 150, 260);
        gc.bezierCurveTo(156, 254, 164, 232, 165, 198);
        gc.bezierCurveTo(158, 208, 142, 208, 135, 198);
        gc.closePath();
        gc.fill();
        // Тройная корона
        for (int i = 0; i < 3; i++) {
            double y = 178.0 - i * 13.0;
            double w = 20.0 - i * 2.0;
            gc.setFill(TarotCardRenderer.gold(0.98));
            gc.fillRoundRect(150 - w, y - 5, w * 2, 8, 4, 4);
            TarotCardRenderer.dot(gc, 150, y - 1, 2.4, TarotCardRenderer.TEAL);
            TarotCardRenderer.dot(gc, 150 - w + 3, y - 1, 2, TarotCardRenderer.CRIMSON);
            TarotCardRenderer.dot(gc, 150 + w - 3, y - 1, 2, TarotCardRenderer.CRIMSON);
        }
        TarotCardRenderer.dot(gc, 150, 134, 4, TarotCardRenderer.gold(0.98));
        TarotCardRenderer.line(gc, 150, 126, 150, 142, 2.6, TarotCardRenderer.gold(0.95));
        // Благословляющая рука
        TarotCardRenderer.line(gc, 124, 228, 108, 246, 8, Color.web("#7c2740"));
        TarotCardRenderer.line(gc, 108, 246, 102, 234, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 102, 236, 98, 218, 4.2, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 106, 236, 106, 220, 4.2, TarotCardRenderer.SKIN);
        // Посох с тройным крестом
        TarotCardRenderer.line(gc, 196, 154, 196, 434, 5, TarotCardRenderer.gold(0.92));
        TarotCardRenderer.line(gc, 184, 178, 208, 178, 3.6, TarotCardRenderer.gold(0.92));
        TarotCardRenderer.line(gc, 178, 210, 214, 210, 3.6, TarotCardRenderer.gold(0.92));
        TarotCardRenderer.line(gc, 172, 242, 220, 242, 3.6, TarotCardRenderer.gold(0.92));
        // Послушники
        for (int side = 0; side < 2; side++) {
            double x = side == 0 ? 98 : 202;
            gc.setFill(Color.web(side == 0 ? "#d9d2ef" : "#cfc6ea"));
            gc.beginPath();
            gc.moveTo(x - 14, 426);
            gc.quadraticCurveTo(x - 16, 386, x, 378);
            gc.quadraticCurveTo(x + 16, 386, x + 14, 426);
            gc.closePath();
            gc.fill();
            TarotCardRenderer.dot(gc, x, 370, 10, TarotCardRenderer.SKIN);
            gc.setFill(Color.web("#3a2a4f"));
            gc.fillOval(x - 11, 360, 22, 10);
            // Тонзура
            TarotCardRenderer.dot(gc, x, 361, 3.4, TarotCardRenderer.SKIN);
            // Срезанная макушка
            TarotCardRenderer.dot(gc, x, 357, 2.2, TarotCardRenderer.gold(0.75));
        }
        // Ключи
        TarotCardRenderer.line(gc, 122, 416, 178, 442, 3.4, TarotCardRenderer.gold(0.92));
        TarotCardRenderer.line(gc, 178, 416, 122, 442, 3.4, TarotCardRenderer.gold(0.92));
        TarotCardRenderer.ring(gc, 116, 412, 7, TarotCardRenderer.gold(0.92), 3);
        TarotCardRenderer.ring(gc, 184, 412, 7, TarotCardRenderer.gold(0.92), 3);
    }

    // ---------------------------------------------------------------- VI Влюблённые
    static void majorLovers(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 126, 86, "#ffb36b", 0.38);
        TarotCardRenderer.cloudPuff(gc, 66, 132, 30, TarotCardRenderer.rgba(220, 210, 245, 0.20));
        TarotCardRenderer.cloudPuff(gc, 234, 132, 30, TarotCardRenderer.rgba(220, 210, 245, 0.20));
        // Ангел-солнце с крыльями
        for (int i = 0; i < 14; i++) {
            double a = i * Math.PI * 2 / 14;
            TarotCardRenderer.line(
                    gc,
                    150 + Math.cos(a) * 38,
                    122 + Math.sin(a) * 38,
                    150 + Math.cos(a) * 52,
                    122 + Math.sin(a) * 52,
                    2.2,
                    TarotCardRenderer.gold(0.55)
            );
        }
        gc.setFill(TarotCardRenderer.rgba(255, 245, 225, 0.9));
        gc.beginPath();
        gc.moveTo(132, 122);
        gc.quadraticCurveTo(92, 76, 46, 96);
        gc.quadraticCurveTo(78, 104, 70, 126);
        gc.quadraticCurveTo(100, 118, 104, 142);
        gc.quadraticCurveTo(118, 134, 132, 142);
        gc.closePath();
        gc.fill();
        gc.beginPath();
        gc.moveTo(168, 122);
        gc.quadraticCurveTo(208, 76, 254, 96);
        gc.quadraticCurveTo(222, 104, 230, 126);
        gc.quadraticCurveTo(200, 118, 196, 142);
        gc.quadraticCurveTo(182, 134, 168, 142);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.dot(gc, 150, 122, 30, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 150, 122, 20, TarotCardRenderer.SKIN);
        gc.setFill(TarotCardRenderer.gold(0.9));
        gc.fillOval(132, 103, 36, 18);
        TarotCardRenderer.ring(gc, 150, 122, 32, TarotCardRenderer.gold(0.65), 1.8);
        TarotCardRenderer.dot(gc, 144, 121, 1.8, Color.web(TarotCardRenderer.HEX_3A2233));
        TarotCardRenderer.dot(gc, 156, 121, 1.8, Color.web(TarotCardRenderer.HEX_3A2233));
        TarotCardRenderer.line(gc, 146, 130, 154, 130, 1.6, Color.web("#8f4c58"));
        // Гора между людьми
        TarotCardRenderer.mountain(
                gc,
                new double[] {96, 150, 206},
                new double[] {340, 268, 340},
                TarotCardRenderer.rgba(92, 72, 150, 0.75)
        );
        TarotCardRenderer.mountain(
                gc,
                new double[] {118, 150, 182},
                new double[] {310, 272, 310},
                TarotCardRenderer.rgba(150, 128, 220, 0.45)
        );
        // Земля
        gc.setFill(
                new LinearGradient(
                        0,
                        368,
                        0,
                        460,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2c5c56")),
                        new Stop(1, Color.web("#152b30"))
                )
        );
        gc.fillRect(22, 374, 256, 90);
        TarotCardRenderer.wavyLine(
                gc,
                22,
                384,
                278,
                384,
                6,
                34,
                TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.35),
                2.2
        );
        // Дерево слева с плодами и змеем
        TarotCardRenderer.line(gc, 62, 380, 64, 268, 9, Color.web("#6b4630"));
        for (double[] c : new double[][] {{62, 250, 27}, {42, 272, 22}, {84, 274, 22}, {62, 284, 24}}) {
            TarotCardRenderer.dot(gc, c[0], c[1], c[2], TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.72));
        }
        TarotCardRenderer.wavyLine(gc, 68, 372, 58, 278, 7, 22, TarotCardRenderer.CRIMSON, 4.0);
        TarotCardRenderer.dot(gc, 58, 276, 5, TarotCardRenderer.CRIMSON);
        TarotCardRenderer.dot(gc, 44, 286, 4, TarotCardRenderer.CRIMSON);
        TarotCardRenderer.dot(gc, 82, 290, 4, TarotCardRenderer.CRIMSON);
        // Мужчина
        gc.setFill(Color.web("#e9ddc9"));
        gc.fillRoundRect(86, 276, 22, 62, 8, 8);
        TarotCardRenderer.line(gc, 92, 338, 88, 382, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 102, 338, 106, 382, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.dot(gc, 97, 262, 13, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#4a2c2a"));
        gc.fillOval(85, 248, 24, 13);
        TarotCardRenderer.line(gc, 106, 290, 88, 314, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 86, 290, 70, 302, 6, TarotCardRenderer.SKIN);
        // Женщина
        gc.setFill(
                new LinearGradient(
                        0,
                        276,
                        0,
                        386,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web(TarotCardRenderer.HEX_FFD9E2)),
                        new Stop(1, Color.web("#b46aa0"))
                )
        );
        gc.beginPath();
        gc.moveTo(198, 280);
        gc.lineTo(222, 280);
        gc.bezierCurveTo(234, 320, 238, 360, 234, 386);
        gc.lineTo(190, 386);
        gc.bezierCurveTo(188, 356, 190, 316, 198, 280);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.dot(gc, 210, 262, 13, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#d9a85c"));
        gc.beginPath();
        gc.moveTo(197, 262);
        gc.quadraticCurveTo(196, 240, 210, 244);
        gc.quadraticCurveTo(224, 240, 223, 262);
        gc.quadraticCurveTo(216, 250, 210, 250);
        gc.quadraticCurveTo(202, 250, 197, 262);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.line(gc, 196, 294, 214, 318, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 222, 294, 240, 302, 6, TarotCardRenderer.SKIN);
        // Дерево справа (огненное)
        TarotCardRenderer.line(gc, 244, 380, 240, 268, 9, Color.web("#5c3b2c"));
        for (double[] c : new double[][] {{240, 246, 25}, {222, 270, 19}, {258, 268, 19}}) {
            TarotCardRenderer.dot(gc, c[0], c[1], c[2], TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.65));
        }
        TarotCardRenderer.leaf(
                gc,
                240,
                252,
                20,
                -40,
                TarotCardRenderer.alpha(Color.web(TarotCardRenderer.HEX_FFD166), 0.75)
        );
        TarotCardRenderer.dot(gc, 230, 290, 4, TarotCardRenderer.EMBER);
        TarotCardRenderer.dot(gc, 252, 286, 4, TarotCardRenderer.EMBER);
        // Цветы
        for (int i = 0; i < 5; i++) {
            TarotCardRenderer.dot(
                    gc,
                    58.0 + i * 46.0,
                    416.0 + (i % 2.0) * 14.0,
                    4,
                    i % 2 == 0 ? TarotCardRenderer.CRIMSON : TarotCardRenderer.gold(0.85)
            );
        }
    }

    // ---------------------------------------------------------------- VII Колесница
    static void majorChariot(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 260, 130, TarotCardRenderer.HEX_STEEL, 0.22);
        // Городская стена вдали
        gc.setFill(TarotCardRenderer.rgba(92, 84, 140, 0.55));
        gc.fillRect(34, 286, 232, 58);
        for (int i = 0; i < 12; i++) {
            gc.fillRect(34.0 + i * 20.0, 276, 12, 14);
        }
        TarotCardRenderer.line(gc, 34, 286, 266, 286, 1.6, TarotCardRenderer.gold(0.35));
        // Звёздный полог
        gc.setFill(
                new LinearGradient(
                        0,
                        110,
                        0,
                        176,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#1d2f7a")),
                        new Stop(1, Color.web("#131a4d"))
                )
        );
        gc.beginPath();
        gc.moveTo(86, 176);
        gc.quadraticCurveTo(150, 86, 214, 176);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.9));
        gc.setLineWidth(2.8);
        gc.beginPath();
        gc.moveTo(86, 176);
        gc.quadraticCurveTo(150, 86, 214, 176);
        gc.stroke();
        for (int i = 0; i < 8; i++) {
            double x = 108.0 + i * 12.0 + (i % 2.0) * 5.0;
            double y = 140.0 + (i % 3.0) * 12.0;
            TarotCardRenderer.star(gc, x, y, 4, 4.5, 1.2, 0, TarotCardRenderer.gold(0.85));
        }
        TarotCardRenderer.line(gc, 88, 176, 88, 280, 4, TarotCardRenderer.gold(0.8));
        TarotCardRenderer.line(gc, 212, 176, 212, 280, 4, TarotCardRenderer.gold(0.8));
        // Возничий
        gc.setFill(
                new LinearGradient(
                        0,
                        212,
                        0,
                        286,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#6a76a8")),
                        new Stop(1, Color.web("#2c315e"))
                )
        );
        gc.beginPath();
        gc.moveTo(122, 216);
        gc.lineTo(178, 216);
        gc.lineTo(190, 284);
        gc.lineTo(110, 284);
        gc.closePath();
        gc.fill();
        gc.fillOval(106, 212, 38, 26);
        gc.fillOval(156, 212, 38, 26);
        gc.setStroke(TarotCardRenderer.gold(0.75));
        gc.setLineWidth(2.0);
        gc.strokeLine(150, 218, 150, 284);
        TarotCardRenderer.strokeRoundRect(gc, 106, 212, 38, 26, 13, 13, TarotCardRenderer.gold(0.6), 1.6);
        TarotCardRenderer.strokeRoundRect(gc, 156, 212, 38, 26, 13, 13, TarotCardRenderer.gold(0.6), 1.6);
        TarotCardRenderer.dot(gc, 150, 196, 17, TarotCardRenderer.SKIN);
        gc.setFill(TarotCardRenderer.gold(0.95));
        gc.beginPath();
        gc.moveTo(128, 192);
        gc.quadraticCurveTo(150, 162, 172, 192);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.star(gc, 150, 184, 4, 6, 1.5, 0, TarotCardRenderer.TEAL);
        // Передок колесницы
        gc.setFill(Color.web("#34205f"));
        gc.fillRoundRect(92, 276, 116, 86, 14, 14);
        TarotCardRenderer.strokeRoundRect(gc, 92, 276, 116, 86, 14, 14, TarotCardRenderer.gold(0.85), 2.6);
        // Крылатый диск
        TarotCardRenderer.glow(gc, 150, 314, 42, TarotCardRenderer.HEX_TEAL, 0.35);
        TarotCardRenderer.leaf(gc, 150, 314, 42, 180, TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.8));
        TarotCardRenderer.leaf(gc, 150, 314, 42, 0, TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.8));
        TarotCardRenderer.dot(gc, 150, 314, 17, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 150, 314, 11, Color.web("#3b2a6e"));
        TarotCardRenderer.star(gc, 150, 314, 4, 8, 2.0, 0, TarotCardRenderer.gold(0.95));
        // Сфинксы
        drawSphinx(gc, 92, 404, false, Color.web("#241a44"), TarotCardRenderer.gold(0.75));
        drawSphinx(gc, 208, 404, true, Color.web("#e9e0cd"), Color.web("#3b2a6e"));
        TarotCardRenderer.line(gc, 48, 436, 252, 436, 2.2, TarotCardRenderer.gold(0.55));
        TarotCardRenderer.line(gc, 66, 446, 234, 446, 1.4, TarotCardRenderer.gold(0.3));
    }

    static void drawSphinx(GraphicsContext gc, double cx, double cy, boolean light, Color body, Color detail) {
        gc.setFill(body);
        gc.fillOval(cx - 36, cy - 16, 62, 34);
        gc.fillOval(cx - 8, cy - 38, 40, 38);
        gc.fillOval(cx - 22, cy - 38, 34, 28);
        // Лапы
        gc.fillRoundRect(cx - 34, cy + 6, 16, 26, 8, 8);
        gc.fillRoundRect(cx + 4, cy + 6, 16, 26, 8, 8);
        // Голова
        TarotCardRenderer.dot(gc, cx, cy - 22, 16, body);
        // Немес (полосатый платок)
        gc.setStroke(detail);
        gc.setLineWidth(2.2);
        for (int i = -1; i <= 1; i++) {
            gc.strokeLine(cx - 17, cy - 30 + i * 6, cx - 26, cy - 8 + i * 6);
            gc.strokeLine(cx + 17, cy - 30 + i * 6, cx + 26, cy - 8 + i * 6);
        }
        gc.strokeArc(cx - 17, cy - 42, 34, 32, 0, 180, ArcType.OPEN);
        TarotCardRenderer.dot(gc, cx - 6, cy - 23, 2.0, light ? Color.web("#5a3a8a") : TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, cx + 6, cy - 23, 2.0, light ? Color.web("#5a3a8a") : TarotCardRenderer.gold(0.95));
        // Ошейник
        gc.setStroke(TarotCardRenderer.gold(0.85));
        gc.setLineWidth(2.6);
        gc.strokeArc(cx - 16, cy - 10, 32, 14, 200, 140, ArcType.OPEN);
    }

    // ---------------------------------------------------------------- VIII Сила
    static void majorStrength(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 260, 140, "#ffc857", 0.30);
        // Гирлянда с розами
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.55));
        gc.setLineWidth(4);
        gc.beginPath();
        gc.moveTo(40, 128);
        gc.quadraticCurveTo(150, 170, 260, 128);
        gc.stroke();
        for (int i = 0; i < 7; i++) {
            double u = i / 6.0;
            double x = 40 + 220 * u;
            double y = 128 + 4 * 21 * u * (1 - u);
            TarotCardRenderer.leaf(gc, x - 9, y, 14, 190, TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.8));
            TarotCardRenderer.dot(
                    gc,
                    x,
                    y + 2,
                    5,
                    i % 2 == 0 ? TarotCardRenderer.CRIMSON : Color.web(TarotCardRenderer.HEX_FFD9E2)
            );
        }
        // Женщина в светлом платье
        gc.setFill(
                new LinearGradient(
                        0,
                        238,
                        0,
                        424,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fff4e8")),
                        new Stop(1, Color.web("#e7b8c8"))
                )
        );
        gc.beginPath();
        gc.moveTo(108, 234);
        gc.lineTo(138, 234);
        gc.bezierCurveTo(146, 300, 158, 372, 152, 424);
        gc.lineTo(76, 424);
        gc.bezierCurveTo(80, 356, 88, 286, 108, 234);
        gc.closePath();
        gc.fill();
        // Цветочный узор на платье
        for (int i = 0; i < 4; i++) {
            TarotCardRenderer.dot(
                    gc,
                    100.0 + i * 9.0,
                    386.0 - i * 30.0,
                    4.2,
                    i % 2 == 0 ? TarotCardRenderer.CRIMSON : TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.8)
            );
            TarotCardRenderer.leaf(
                    gc,
                    100.0 + i * 9.0,
                    386.0 - i * 30.0,
                    11,
                    30.0 + i * 40.0,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.65)
            );
        }
        TarotCardRenderer.dot(gc, 118, 206, 17, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#b9793f"));
        gc.beginPath();
        gc.moveTo(101, 208);
        gc.quadraticCurveTo(100, 180, 118, 184);
        gc.quadraticCurveTo(136, 180, 135, 208);
        gc.quadraticCurveTo(128, 194, 118, 194);
        gc.quadraticCurveTo(108, 194, 101, 208);
        gc.closePath();
        gc.fill();
        // Бесконечность над головой
        TarotCardRenderer.glow(gc, 118, 156, 32, "#ffc857", 0.4);
        gc.setStroke(TarotCardRenderer.gold(0.95));
        gc.setLineWidth(3.4);
        gc.strokeOval(88, 145, 32, 19);
        gc.strokeOval(118, 145, 32, 19);
        // Руки к пасти льва
        TarotCardRenderer.line(gc, 130, 252, 166, 296, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 130, 262, 172, 310, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.dot(gc, 172, 298, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.dot(gc, 176, 312, 6, TarotCardRenderer.SKIN);
        // Лев
        TarotCardRenderer.glow(gc, 190, 330, 76, "#ffb347", 0.35);
        gc.setFill(Color.web("#a96a2c"));
        gc.fillOval(146, 356, 98, 54);
        // Лапы
        gc.setFill(Color.web("#c88a3e"));
        gc.fillRoundRect(154, 392, 18, 36, 9, 9);
        gc.fillRoundRect(210, 392, 18, 36, 9, 9);
        // Хвост
        gc.setStroke(Color.web("#c88a3e"));
        gc.setLineWidth(6);
        gc.beginPath();
        gc.moveTo(240, 372);
        gc.quadraticCurveTo(266, 360, 260, 330);
        gc.stroke();
        TarotCardRenderer.dot(gc, 260, 326, 8, Color.web("#8a5420"));
        // Грива
        TarotCardRenderer.star(gc, 190, 328, 18, 56, 40, 8, Color.web("#d99a3e"));
        TarotCardRenderer.star(gc, 190, 328, 18, 48, 36, 0, Color.web("#b8772c"));
        TarotCardRenderer.dot(gc, 190, 328, 36, Color.web("#e2ae57"));
        // Морда
        TarotCardRenderer.dot(gc, 190, 328, 23, Color.web(TarotCardRenderer.HEX_F0C878));
        TarotCardRenderer.dot(gc, 174, 320, 9, Color.web(TarotCardRenderer.HEX_F0C878));
        TarotCardRenderer.dot(gc, 206, 320, 9, Color.web(TarotCardRenderer.HEX_F0C878));
        TarotCardRenderer.dot(gc, 181, 322, 3, Color.web(TarotCardRenderer.HEX_3A2233));
        TarotCardRenderer.dot(gc, 199, 322, 3, Color.web(TarotCardRenderer.HEX_3A2233));
        gc.setFill(Color.web(TarotCardRenderer.HEX_5A3324));
        gc.fillPolygon(new double[] {185, 195, 190}, new double[] {330, 330, 338}, 3);
        gc.setStroke(Color.web(TarotCardRenderer.HEX_5A3324));
        gc.setLineWidth(2.2);
        gc.beginPath();
        gc.moveTo(190, 338);
        gc.quadraticCurveTo(182, 346, 176, 340);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(190, 338);
        gc.quadraticCurveTo(198, 346, 204, 340);
        gc.stroke();
        // Розы внизу
        for (int i = 0; i < 3; i++) {
            double x = 62.0 + i * 88.0;
            TarotCardRenderer.leaf(
                    gc,
                    x,
                    430,
                    20,
                    i % 2 == 0 ? -40 : 220,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.8)
            );
            TarotCardRenderer.dot(gc, x, 424, 8, TarotCardRenderer.CRIMSON);
            TarotCardRenderer.dot(gc, x - 2, 422, 3, Color.web(TarotCardRenderer.HEX_FFD9E2));
        }
        TarotCardRenderer.line(gc, 40, 438, 260, 438, 1.6, TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.45));
    }

    // ---------------------------------------------------------------- IX Отшельник
    static void majorHermit(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 96, 300, 76, "#b9fff5", 0.30);
        // Звёзды на тёмном небе
        for (double[] s : new double[][] {
                {70, 116, 5},
                {220, 132, 4},
                {246, 210, 5},
                {52, 200, 4},
                {190, 102, 4},
        }) {
            TarotCardRenderer.star(gc, s[0], s[1], 4, s[2], s[2] * 0.28, 0, TarotCardRenderer.gold(0.6));
        }
        // Снежная вершина
        TarotCardRenderer.mountain(
                gc,
                new double[] {22, 96, 156, 206, 278},
                new double[] {452, 372, 404, 352, 452},
                TarotCardRenderer.rgba(178, 186, 220, 0.55)
        );
        TarotCardRenderer.mountain(
                gc,
                new double[] {78, 140, 190},
                new double[] {444, 392, 444},
                TarotCardRenderer.rgba(236, 238, 250, 0.55)
        );
        // Плащ старца
        gc.setFill(
                new LinearGradient(
                        0,
                        196,
                        0,
                        440,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#4a4f8c")),
                        new Stop(0.5, Color.web("#2c2d5e")),
                        new Stop(1, Color.web("#171736"))
                )
        );
        gc.beginPath();
        gc.moveTo(150, 186);
        gc.bezierCurveTo(112, 196, 100, 250, 88, 316);
        gc.bezierCurveTo(80, 366, 78, 404, 76, 438);
        gc.lineTo(222, 438);
        gc.bezierCurveTo(220, 400, 214, 356, 206, 310);
        gc.bezierCurveTo(196, 250, 186, 198, 150, 186);
        gc.closePath();
        gc.fill();
        // Складки плаща
        gc.setStroke(TarotCardRenderer.rgba(160, 170, 240, 0.22));
        gc.setLineWidth(2.4);
        gc.beginPath();
        gc.moveTo(132, 270);
        gc.quadraticCurveTo(118, 350, 112, 434);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(176, 262);
        gc.quadraticCurveTo(190, 350, 196, 434);
        gc.stroke();
        // Пояс
        TarotCardRenderer.line(gc, 106, 348, 198, 356, 3.2, TarotCardRenderer.gold(0.65));
        // Капюшон и лицо
        gc.setFill(Color.web("#3c427c"));
        gc.fillOval(118, 172, 64, 62);
        TarotCardRenderer.dot(gc, 150, 204, 14, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#2a2a4d"));
        gc.fillOval(134, 186, 32, 21);
        // Борода
        gc.setFill(Color.web("#ebe4d6"));
        gc.beginPath();
        gc.moveTo(136, 208);
        gc.bezierCurveTo(134, 250, 142, 286, 150, 302);
        gc.bezierCurveTo(158, 286, 166, 250, 164, 208);
        gc.bezierCurveTo(158, 220, 142, 220, 136, 208);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.45));
        gc.setLineWidth(1.2);
        gc.strokeLine(150, 226, 150, 294);
        // Рука с фонарём
        TarotCardRenderer.line(gc, 110, 246, 82, 286, 9, Color.web("#4a4f8c"));
        TarotCardRenderer.dot(gc, 80, 288, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 80, 292, 92, 306, 2.4, TarotCardRenderer.gold(0.9));
        TarotCardRenderer.glow(gc, 96, 324, 48, "#b9fff5", 0.45);
        gc.setStroke(TarotCardRenderer.gold(0.95));
        gc.setLineWidth(3);
        gc.strokeRoundRect(80, 306, 32, 40, 8, 8);
        TarotCardRenderer.line(gc, 80, 316, 112, 316, 2.2, TarotCardRenderer.gold(0.9));
        TarotCardRenderer.line(gc, 80, 336, 112, 336, 2.2, TarotCardRenderer.gold(0.9));
        TarotCardRenderer.star(gc, 96, 326, 6, 12, 5, 0, Color.web("#fff7d6"));
        TarotCardRenderer.dot(gc, 96, 326, 4, TarotCardRenderer.TEAL);
        // Посох
        TarotCardRenderer.line(gc, 204, 188, 214, 438, 5, Color.web("#8a5f34"));
        TarotCardRenderer.line(gc, 200, 228, 210, 232, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 210, 232, 208, 438, 4.2, TarotCardRenderer.alpha(TarotCardRenderer.gold(0.6), 0.7));
        // Снежинки
        for (int i = 0; i < 7; i++) {
            TarotCardRenderer.dot(
                    gc,
                    48.0 + (i * 37.0 % 210.0),
                    116.0 + (i * 53.0 % 200.0),
                    2.0,
                    TarotCardRenderer.rgba(230, 245, 255, 0.4)
            );
        }
    }

    // ---------------------------------------------------------------- X Колесо Фортуны
    static void majorWheel(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 268, 116, TarotCardRenderer.HEX_GOLD, 0.32);
        TarotCardRenderer.cloudPuff(gc, 66, 112, 28, TarotCardRenderer.rgba(180, 170, 240, 0.20));
        TarotCardRenderer.cloudPuff(gc, 234, 112, 28, TarotCardRenderer.rgba(180, 170, 240, 0.20));
        TarotCardRenderer.cloudPuff(gc, 62, 420, 26, TarotCardRenderer.rgba(180, 170, 240, 0.16));
        TarotCardRenderer.cloudPuff(gc, 238, 420, 26, TarotCardRenderer.rgba(180, 170, 240, 0.16));
        double cx = 150;
        double cy = 268;
        double radius = 82;
        // Ободья
        TarotCardRenderer.ring(gc, cx, cy, radius, TarotCardRenderer.gold(0.95), 4.5);
        TarotCardRenderer.ring(gc, cx, cy, radius - 12, TarotCardRenderer.gold(0.55), 2.0);
        TarotCardRenderer.ring(gc, cx, cy, 28, TarotCardRenderer.gold(0.85), 2.6);
        TarotCardRenderer.ring(gc, cx, cy, 20, TarotCardRenderer.gold(0.4), 1.2);
        // Спицы
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + Math.PI / 8;
            TarotCardRenderer.line(
                    gc,
                    cx + Math.cos(a) * 28,
                    cy + Math.sin(a) * 28,
                    cx + Math.cos(a) * (radius - 12),
                    cy + Math.sin(a) * (radius - 12),
                    2.4,
                    TarotCardRenderer.gold(0.75)
            );
        }
        TarotCardRenderer.dot(gc, cx, cy, 11, Color.web("#1a1240"));
        TarotCardRenderer.ring(gc, cx, cy, 11, TarotCardRenderer.gold(0.95), 2.4);
        TarotCardRenderer.dot(gc, cx, cy, 4.5, TarotCardRenderer.TEAL);
        // Символы на ободе
        TarotCardRenderer.text(gc, "T", cx, cy - radius + 19, 17, FontWeight.BOLD, TarotCardRenderer.gold(0.95), 0);
        TarotCardRenderer.text(gc, "A", cx + radius - 19, cy, 17, FontWeight.BOLD, TarotCardRenderer.gold(0.95), 0);
        TarotCardRenderer.text(gc, "R", cx, cy + radius - 19, 17, FontWeight.BOLD, TarotCardRenderer.gold(0.95), 0);
        TarotCardRenderer.text(gc, "O", cx - radius + 19, cy, 17, FontWeight.BOLD, TarotCardRenderer.gold(0.95), 0);
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + i * Math.PI / 2;
            double x = cx + Math.cos(a) * (radius - 19);
            double y = cy + Math.sin(a) * (radius - 19);
            if (i % 2 == 0) {
                TarotCardRenderer.crescent(gc, x, y, 7, 30, TarotCardRenderer.TEAL);
            } else {
                TarotCardRenderer.star(gc, x, y, 4, 6, 1.6, 0, TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.9));
            }
        }
        // Сфинкс сверху с мечом
        gc.setFill(Color.web("#3e7f8f"));
        gc.fillOval(132, 166, 36, 22);
        TarotCardRenderer.dot(gc, 150, 156, 12, Color.web("#e9d9a8"));
        gc.setFill(Color.web("#2f6680"));
        gc.fillPolygon(new double[] {136, 150, 164}, new double[] {156, 138, 156}, 3);
        TarotCardRenderer.line(gc, 150, 136, 150, 96, 3.6, TarotCardRenderer.STEEL);
        TarotCardRenderer.line(gc, 140, 132, 160, 132, 3.0, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 150, 94, 3.2, TarotCardRenderer.gold(0.95));
        // Змея слева
        TarotCardRenderer.wavyLine(gc, 58, 178, 52, 388, 11, 32, Color.web("#b58cff"), 6.0);
        TarotCardRenderer.dot(gc, 58, 178, 7, Color.web("#b58cff"));
        TarotCardRenderer.dot(gc, 56, 176, 2, Color.web(TarotCardRenderer.HEX_2A1A33));
        // Анубис справа
        gc.setStroke(Color.web("#3d3558"));
        gc.setLineWidth(11);
        gc.beginPath();
        gc.moveTo(242, 392);
        gc.quadraticCurveTo(252, 300, 238, 226);
        gc.stroke();
        TarotCardRenderer.dot(gc, 238, 214, 12, Color.web(TarotCardRenderer.HEX_59507A));
        gc.setFill(Color.web(TarotCardRenderer.HEX_59507A));
        gc.fillPolygon(new double[] {226, 232, 238}, new double[] {208, 178, 208}, 3);
        gc.fillPolygon(new double[] {238, 244, 250}, new double[] {208, 178, 208}, 3);
        TarotCardRenderer.dot(gc, 238, 214, 2.2, TarotCardRenderer.gold(0.9));
        TarotCardRenderer.line(gc, 232, 296, 254, 318, 5, TarotCardRenderer.gold(0.75));
        TarotCardRenderer.line(gc, 244, 380, 262, 388, 5, Color.web(TarotCardRenderer.HEX_59507A));
    }

    // ---------------------------------------------------------------- XI Правосудие
    static void majorJustice(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 250, 130, "#b79cff", 0.26);
        // Занавес
        gc.setFill(
                new LinearGradient(
                        0,
                        132,
                        0,
                        380,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#4c2b86")),
                        new Stop(1, Color.web("#261548"))
                )
        );
        gc.beginPath();
        gc.moveTo(86, 132);
        gc.lineTo(214, 132);
        gc.lineTo(208, 360);
        gc.quadraticCurveTo(150, 386, 92, 360);
        gc.closePath();
        gc.fill();
        for (int i = 0; i < 5; i++) {
            TarotCardRenderer.line(
                    gc,
                    102.0 + i * 24.0,
                    136,
                    106.0 + i * 22.0,
                    356.0 + (i == 2.0 ? 16.0 : 0.0),
                    2.0,
                    TarotCardRenderer.rgba(20, 10, 50, 0.35)
            );
        }
        gc.setStroke(TarotCardRenderer.gold(0.55));
        gc.setLineWidth(2.2);
        gc.beginPath();
        gc.moveTo(86, 132);
        gc.lineTo(92, 360);
        gc.quadraticCurveTo(150, 386, 208, 360);
        gc.lineTo(214, 132);
        gc.stroke();
        // Колонны
        gc.setFill(Color.web("#3a3358"));
        gc.fillRect(50, 144, 30, 286);
        gc.fillRect(220, 144, 30, 286);
        TarotCardRenderer.strokeRoundRect(gc, 50, 144, 30, 286, 0, 0, TarotCardRenderer.gold(0.45), 1.6);
        TarotCardRenderer.strokeRoundRect(gc, 220, 144, 30, 286, 0, 0, TarotCardRenderer.gold(0.45), 1.6);
        gc.fillRoundRect(44, 134, 42, 12, 4, 4);
        gc.fillRoundRect(214, 134, 42, 12, 4, 4);
        // Фигура
        gc.setFill(
                new LinearGradient(
                        0,
                        212,
                        0,
                        432,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9c334f")),
                        new Stop(1, Color.web("#4b1b3a"))
                )
        );
        gc.beginPath();
        gc.moveTo(126, 214);
        gc.lineTo(174, 214);
        gc.bezierCurveTo(192, 282, 200, 370, 202, 430);
        gc.lineTo(98, 430);
        gc.bezierCurveTo(100, 370, 108, 282, 126, 214);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.75));
        gc.setLineWidth(2.6);
        gc.strokeLine(150, 216, 150, 430);
        gc.strokeLine(136, 262, 136, 430);
        gc.strokeLine(164, 262, 164, 430);
        // Голова и корона
        TarotCardRenderer.dot(gc, 150, 194, 17, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#3a2238"));
        gc.fillOval(131, 176, 38, 20);
        TarotCardRenderer.crown(gc, 150, 183, 0.85, TarotCardRenderer.gold(0.98), TarotCardRenderer.TEAL, true);
        // Меч в правой руке
        gc.setFill(
                new LinearGradient(
                        192,
                        0,
                        204,
                        0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#8aa8c8")),
                        new Stop(0.5, Color.web("#f7fcff")),
                        new Stop(1, Color.web("#7088ac"))
                )
        );
        gc.fillPolygon(new double[] {193, 203, 203, 193}, new double[] {160, 172, 262, 262}, 4);
        gc.fillPolygon(new double[] {193, 198, 203}, new double[] {160, 146, 160}, 3);
        TarotCardRenderer.line(gc, 181, 262, 215, 262, 6, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.line(gc, 198, 262, 198, 284, 5, Color.web("#6d431f"));
        TarotCardRenderer.dot(gc, 198, 290, 6, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.line(gc, 184, 294, 200, 276, 7, TarotCardRenderer.SKIN);
        // Весы в левой руке
        TarotCardRenderer.line(gc, 104, 236, 104, 306, 3.6, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 104, 232, 6, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.line(gc, 66, 252, 142, 252, 3.4, TarotCardRenderer.gold(0.95));
        for (double px : new double[] {66, 142}) {
            TarotCardRenderer.line(gc, px, 252, px - 14, 300, 1.6, TarotCardRenderer.gold(0.8));
            TarotCardRenderer.line(gc, px, 252, px + 14, 300, 1.6, TarotCardRenderer.gold(0.8));
            gc.setStroke(TarotCardRenderer.gold(0.9));
            gc.setLineWidth(2.4);
            gc.strokeArc(px - 24, 278, 48, 44, 180, 180, ArcType.OPEN);
            TarotCardRenderer.line(gc, px - 24, 300, px + 24, 300, 2.0, TarotCardRenderer.gold(0.75));
        }
        TarotCardRenderer.line(gc, 122, 262, 108, 256, 6, TarotCardRenderer.SKIN);
        // Основание
        TarotCardRenderer.line(gc, 52, 434, 248, 434, 2.2, TarotCardRenderer.gold(0.6));
    }

    // ---------------------------------------------------------------- XII Повешенный
    static void majorHangedMan(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 320, 110, "#7fe3d4", 0.24);
        // Дерево
        TarotCardRenderer.line(gc, 150, 112, 150, 446, 16, Color.web(TarotCardRenderer.HEX_6B4A2F));
        TarotCardRenderer.line(gc, 150, 112, 150, 446, 4, TarotCardRenderer.rgba(190, 140, 86, 0.45));
        TarotCardRenderer.line(gc, 72, 124, 228, 124, 14, Color.web(TarotCardRenderer.HEX_6B4A2F));
        TarotCardRenderer.line(gc, 72, 124, 228, 124, 3.2, TarotCardRenderer.rgba(190, 140, 86, 0.4));
        gc.setFill(Color.web("#2f5a44"));
        gc.fillOval(136, 432, 28, 12);
        // Листва на балке
        for (int i = 0; i < 5; i++) {
            TarotCardRenderer.leaf(
                    gc,
                    74.0 + i * 6.0,
                    116,
                    20,
                    -130.0 - i * 16.0,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.75)
            );
            TarotCardRenderer.leaf(
                    gc,
                    226.0 - i * 6.0,
                    116,
                    20,
                    130.0 + i * 16.0,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.75)
            );
        }
        for (int i = 0; i < 4; i++) {
            TarotCardRenderer.leaf(
                    gc,
                    150,
                    190.0 + i * 34.0,
                    18,
                    150.0 + (i % 2.0) * 40.0,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.55)
            );
        }
        // Веревка и поднятая нога
        TarotCardRenderer.line(gc, 178, 132, 178, 164, 4, Color.web("#d9b37a"));
        TarotCardRenderer.line(gc, 178, 164, 166, 232, 10, Color.web("#5a8fbe"));
        TarotCardRenderer.line(gc, 172, 166, 168, 180, 7, TarotCardRenderer.SKIN);
        // Согнутая вторая нога
        TarotCardRenderer.line(gc, 166, 232, 122, 246, 9, Color.web("#5a8fbe"));
        TarotCardRenderer.line(gc, 122, 246, 166, 276, 9, Color.web("#4f7fae"));
        TarotCardRenderer.dot(gc, 170, 280, 7, TarotCardRenderer.SKIN);
        // Торс в тунике
        gc.setFill(
                new LinearGradient(
                        0,
                        232,
                        0,
                        316,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#4f95c4")),
                        new Stop(1, Color.web("#2b4f88"))
                )
        );
        gc.beginPath();
        gc.moveTo(152, 230);
        gc.lineTo(188, 236);
        gc.bezierCurveTo(190, 270, 194, 296, 190, 318);
        gc.lineTo(136, 312);
        gc.bezierCurveTo(140, 286, 140, 258, 152, 230);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.line(gc, 144, 244, 186, 250, 3.2, TarotCardRenderer.gold(0.7));
        // Сложенные за спиной руки
        TarotCardRenderer.line(gc, 138, 308, 108, 330, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 108, 330, 142, 350, 7, TarotCardRenderer.SKIN);
        // Голова и ореол
        TarotCardRenderer.glow(gc, 150, 348, 52, TarotCardRenderer.HEX_FFE6A6, 0.36);
        TarotCardRenderer.ring(gc, 150, 348, 34, TarotCardRenderer.gold(0.85), 2.6);
        TarotCardRenderer.dot(gc, 150, 348, 21, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#c98d4e"));
        gc.beginPath();
        gc.moveTo(129, 348);
        gc.quadraticCurveTo(126, 324, 150, 326);
        gc.quadraticCurveTo(174, 324, 171, 348);
        gc.quadraticCurveTo(162, 336, 150, 336);
        gc.quadraticCurveTo(138, 336, 129, 348);
        gc.closePath();
        gc.fill();
        gc.setStroke(Color.web("#5c3345"));
        gc.setLineWidth(1.8);
        gc.strokeArc(136, 344, 11, 8, 20, 140, ArcType.OPEN);
        gc.strokeArc(153, 344, 11, 8, 20, 140, ArcType.OPEN);
        TarotCardRenderer.line(gc, 144, 361, 156, 361, 1.8, Color.web("#8f4c58"));
        // Кошель на балке
        TarotCardRenderer.line(gc, 208, 130, 208, 148, 2.0, TarotCardRenderer.gold(0.7));
        gc.setFill(Color.web("#4d3a86"));
        gc.fillRoundRect(198, 148, 20, 24, 8, 8);
        TarotCardRenderer.dot(gc, 208, 158, 3.4, TarotCardRenderer.TEAL);
    }

    // ---------------------------------------------------------------- XIII Смерть
    static void majorDeath(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 214, 310, 60, "#ffe0a3", 0.34);
        // Солнце на горизонте и две башни
        TarotCardRenderer.dot(gc, 214, 312, 26, Color.web(TarotCardRenderer.HEX_FFE6A6));
        gc.setFill(Color.web("#2c2148"));
        gc.fillRect(190, 250, 14, 62);
        gc.fillRect(232, 250, 14, 62);
        TarotCardRenderer.fillTriangle(gc, 186, 250, 197, 232, 208, 250);
        TarotCardRenderer.fillTriangle(gc, 228, 250, 239, 232, 250, 250);
        TarotCardRenderer.dot(gc, 197, 266, 2.6, TarotCardRenderer.gold(0.9));
        TarotCardRenderer.dot(gc, 239, 266, 2.6, TarotCardRenderer.gold(0.9));
        // Земля и река
        gc.setFill(Color.web("#1b1438"));
        gc.fillRect(22, 366, 256, 96);
        gc.setFill(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.20));
        gc.beginPath();
        gc.moveTo(30, 404);
        gc.bezierCurveTo(88, 384, 130, 424, 184, 400);
        gc.bezierCurveTo(214, 388, 244, 400, 270, 392);
        gc.lineTo(270, 422);
        gc.bezierCurveTo(220, 430, 170, 416, 120, 436);
        gc.bezierCurveTo(84, 448, 50, 432, 30, 438);
        gc.closePath();
        gc.fill();
        // Конь
        gc.setFill(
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
        gc.beginPath();
        gc.moveTo(70, 356);
        gc.bezierCurveTo(84, 322, 150, 318, 190, 346);
        gc.bezierCurveTo(212, 360, 216, 380, 196, 394);
        gc.bezierCurveTo(154, 408, 92, 402, 68, 384);
        gc.bezierCurveTo(60, 374, 62, 364, 70, 356);
        gc.closePath();
        gc.fill();
        // Шея и голова коня
        gc.setFill(Color.web("#e7ebf7"));
        gc.beginPath();
        gc.moveTo(176, 344);
        gc.lineTo(202, 292);
        gc.quadraticCurveTo(222, 284, 226, 306);
        gc.lineTo(210, 346);
        gc.closePath();
        gc.fill();
        gc.fillOval(200, 278, 36, 24);
        TarotCardRenderer.fillTriangle(gc, 222, 282, 234, 268, 236, 290);
        // Глаз, уздечка, грива
        TarotCardRenderer.dot(gc, 224, 290, 2.6, Color.web(TarotCardRenderer.HEX_2A1A33));
        TarotCardRenderer.line(gc, 202, 292, 220, 314, 2.4, TarotCardRenderer.gold(0.9));
        TarotCardRenderer.line(gc, 220, 300, 238, 294, 2.4, TarotCardRenderer.gold(0.9));
        gc.setStroke(Color.web("#c9cfe4"));
        gc.setLineWidth(4);
        for (int i = 0; i < 4; i++) {
            gc.strokeLine(184.0 + i * 5.0, 334.0 - i * 8.0, 206.0 + i * 4.0, 340.0 - i * 4.0);
        }
        // Ноги
        TarotCardRenderer.line(gc, 92, 392, 84, 436, 8, Color.web("#cdd4e8"));
        TarotCardRenderer.line(gc, 118, 398, 116, 438, 8, Color.web(TarotCardRenderer.HEX_C3CADE));
        TarotCardRenderer.line(gc, 176, 398, 182, 436, 8, Color.web(TarotCardRenderer.HEX_C3CADE));
        TarotCardRenderer.line(gc, 194, 388, 216, 424, 8, Color.web("#b9c2dd"));
        // Хвост
        gc.setStroke(Color.web(TarotCardRenderer.HEX_C3CADE));
        gc.setLineWidth(7);
        gc.beginPath();
        gc.moveTo(72, 366);
        gc.quadraticCurveTo(44, 368, 40, 402);
        gc.stroke();
        // Всадник-Смерть
        gc.setFill(Color.web("#211a36"));
        gc.beginPath();
        gc.moveTo(124, 250);
        gc.lineTo(168, 250);
        gc.bezierCurveTo(180, 286, 182, 320, 170, 350);
        gc.lineTo(122, 350);
        gc.bezierCurveTo(112, 312, 114, 280, 124, 250);
        gc.closePath();
        gc.fill();
        gc.setFill(Color.web("#3a3156"));
        gc.fillOval(108, 250, 34, 25);
        gc.fillOval(152, 250, 34, 25);
        TarotCardRenderer.strokeRoundRect(gc, 108, 250, 34, 25, 12, 12, TarotCardRenderer.gold(0.65), 1.6);
        TarotCardRenderer.strokeRoundRect(gc, 152, 250, 34, 25, 12, 12, TarotCardRenderer.gold(0.65), 1.6);
        // Череп
        TarotCardRenderer.dot(gc, 150, 226, 20, TarotCardRenderer.IVORY);
        gc.setFill(Color.web(TarotCardRenderer.HEX_2A1A33));
        gc.fillOval(137, 220, 10, 12);
        gc.fillOval(153, 220, 10, 12);
        gc.fillPolygon(new double[] {146, 154, 150}, new double[] {234, 234, 240}, 3);
        for (int i = -2; i <= 2; i++) {
            TarotCardRenderer.line(gc, 150.0 + i * 4.0, 242.0, 150.0 + i * 4.0, 248.0, 1.4, Color.web("#6b5e58"));
        }
        // Знамя с белой розой
        TarotCardRenderer.line(gc, 178, 140, 178, 346, 5, Color.web(TarotCardRenderer.HEX_2A1A33));
        gc.setFill(Color.web("#1c1433"));
        gc.beginPath();
        gc.moveTo(178, 140);
        gc.bezierCurveTo(210, 126, 234, 160, 262, 146);
        gc.lineTo(258, 212);
        gc.bezierCurveTo(234, 226, 206, 198, 178, 216);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.strokeRoundRect(gc, 178, 140, 82, 78, 0, 0, TarotCardRenderer.gold(0.25), 1.0);
        TarotCardRenderer.glow(gc, 218, 180, 34, "#ffffff", 0.25);
        TarotCardRenderer.dot(gc, 218, 180, 17, TarotCardRenderer.IVORY);
        gc.setStroke(TarotCardRenderer.CRIMSON);
        gc.setLineWidth(1.8);
        gc.strokeArc(209, 171, 18, 18, 30, 290, ArcType.OPEN);
        gc.strokeArc(213, 175, 10, 10, 190, 250, ArcType.OPEN);
        TarotCardRenderer.leaf(gc, 218, 196, 15, 60, TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.8));
        TarotCardRenderer.leaf(gc, 218, 196, 15, 120, TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.8));
        // Упавшая корона
        gc.save();
        gc.translate(92, 428);
        gc.rotate(-24);
        TarotCardRenderer.crown(gc, 0, 0, 0.8, TarotCardRenderer.gold(0.95), TarotCardRenderer.CRIMSON, false);
        gc.restore();
    }

    // ---------------------------------------------------------------- XIV Умеренность
    static void majorTemperance(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 208, 132, 58, TarotCardRenderer.HEX_FFE6A6, 0.4);
        TarotCardRenderer.dot(gc, 208, 134, 18, Color.web(TarotCardRenderer.HEX_FFE6A6));
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5;
            TarotCardRenderer.line(
                    gc,
                    208 + Math.cos(a) * 22,
                    134 + Math.sin(a) * 22,
                    208 + Math.cos(a) * 32,
                    134 + Math.sin(a) * 32,
                    2,
                    TarotCardRenderer.gold(0.5)
            );
        }
        TarotCardRenderer.mountain(
                gc,
                new double[] {100, 148, 186},
                new double[] {330, 262, 330},
                TarotCardRenderer.rgba(110, 96, 180, 0.55)
        );
        // Поляна и водоём
        gc.setFill(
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
        gc.fillRect(22, 380, 256, 84);
        gc.setFill(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.36));
        gc.fillOval(156, 380, 130, 76);
        TarotCardRenderer.wavyLine(
                gc,
                172,
                410,
                276,
                410,
                5,
                26,
                TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.6),
                2.0
        );
        TarotCardRenderer.wavyLine(
                gc,
                160,
                428,
                264,
                428,
                5,
                26,
                TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.4),
                2.0
        );
        // Тропинка к солнцу
        TarotCardRenderer.wavyLine(gc, 180, 384, 210, 320, 4, 20, TarotCardRenderer.gold(0.35), 3.0);
        // Ирисы слева
        for (int i = 0; i < 3; i++) {
            double x = 48.0 + i * 15.0;
            double y = 354.0 - i * 10.0;
            TarotCardRenderer.line(
                    gc,
                    x,
                    438,
                    x + i * 4,
                    y,
                    2.6,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.8)
            );
            TarotCardRenderer.leaf(
                    gc,
                    x + 2,
                    420,
                    22,
                    200.0 + i * 30.0,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.75)
            );
            for (int p = 0; p < 3; p++) {
                double a = -130.0 + p * 40.0;
                gc.save();
                gc.translate(x + i * 4, y);
                gc.rotate(a + 90);
                gc.setFill(TarotCardRenderer.alpha(TarotCardRenderer.VIOLET, 0.85));
                gc.fillOval(-6, -20, 12, 22);
                gc.restore();
            }
            TarotCardRenderer.dot(gc, x + i * 4, y - 2, 3.2, TarotCardRenderer.gold(0.9));
        }
        // Крылья ангела
        gc.setFill(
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
        gc.beginPath();
        gc.moveTo(132, 232);
        gc.bezierCurveTo(100, 170, 52, 138, 28, 158);
        gc.bezierCurveTo(56, 166, 58, 190, 42, 204);
        gc.bezierCurveTo(74, 206, 76, 234, 60, 250);
        gc.bezierCurveTo(90, 246, 100, 270, 92, 286);
        gc.bezierCurveTo(114, 274, 124, 258, 132, 248);
        gc.closePath();
        gc.fill();
        gc.beginPath();
        gc.moveTo(168, 232);
        gc.bezierCurveTo(200, 170, 248, 138, 272, 158);
        gc.bezierCurveTo(244, 166, 242, 190, 258, 204);
        gc.bezierCurveTo(226, 206, 224, 234, 240, 250);
        gc.bezierCurveTo(210, 246, 200, 270, 208, 286);
        gc.bezierCurveTo(186, 274, 176, 258, 168, 248);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.rgba(140, 150, 220, 0.45));
        gc.setLineWidth(1.6);
        for (int i = 0; i < 3; i++) {
            gc.strokeArc(50.0 - i * 6.0, 178.0 + i * 24.0, 70, 50, 190.0 + i * 8.0, 80, ArcType.OPEN);
            gc.strokeArc(196.0 + i * 6.0, 178.0 + i * 24.0, 70, 50, 270.0 - i * 8.0, 80, ArcType.OPEN);
        }
        // Платье
        gc.setFill(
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
        gc.beginPath();
        gc.moveTo(128, 234);
        gc.lineTo(172, 234);
        gc.bezierCurveTo(190, 300, 204, 378, 208, 438);
        gc.lineTo(92, 438);
        gc.bezierCurveTo(98, 374, 110, 300, 128, 234);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.7));
        gc.setLineWidth(2.2);
        gc.strokeLine(150, 238, 150, 436);
        gc.strokeLine(128, 306, 172, 306);
        // Треугольник в квадрате на груди
        gc.setStroke(TarotCardRenderer.TEAL);
        gc.setLineWidth(2.4);
        gc.strokeRect(134, 258, 32, 32);
        gc.strokePolygon(new double[] {150, 164, 136}, new double[] {262, 286, 286}, 3);
        // Голова и волосы
        TarotCardRenderer.dot(gc, 150, 202, 18, TarotCardRenderer.SKIN);
        gc.setFill(Color.web(TarotCardRenderer.HEX_E7B85C));
        gc.beginPath();
        gc.moveTo(131, 204);
        gc.quadraticCurveTo(128, 174, 150, 178);
        gc.quadraticCurveTo(172, 174, 169, 204);
        gc.quadraticCurveTo(160, 190, 150, 190);
        gc.quadraticCurveTo(140, 190, 131, 204);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.ring(gc, 150, 200, 24, TarotCardRenderer.gold(0.75), 2.0);
        // Руки с чашами
        TarotCardRenderer.line(gc, 130, 252, 112, 300, 8, Color.web("#f1edff"));
        TarotCardRenderer.line(gc, 112, 300, 108, 314, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 170, 252, 190, 286, 8, Color.web("#f1edff"));
        TarotCardRenderer.line(gc, 190, 286, 194, 298, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.cupIcon(gc, 102, 326, 7.5);
        TarotCardRenderer.cupIcon(gc, 200, 296, 7.5);
        // Поток воды между чашами
        TarotCardRenderer.glow(gc, 152, 304, 54, TarotCardRenderer.HEX_TEAL, 0.25);
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.9));
        gc.setLineWidth(4.2);
        gc.beginPath();
        gc.moveTo(198, 300);
        gc.bezierCurveTo(188, 330, 140, 292, 112, 322);
        gc.stroke();
        for (int i = 0; i < 5; i++) {
            TarotCardRenderer.dot(
                    gc,
                    188.0 - i * 18.0,
                    310.0 + (i % 2.0) * 10.0 + i * 2.0,
                    2.4,
                    TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.85)
            );
        }
        // Ноги: одна в воде, другая на земле
        TarotCardRenderer.line(gc, 140, 432, 180, 440, 8, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 128, 432, 100, 440, 8, TarotCardRenderer.SKIN);
    }

    // ---------------------------------------------------------------- XV Дьявол
    static void majorDevil(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 250, 140, "#e0607a", 0.30);
        // Крылья
        gc.setFill(TarotCardRenderer.rgba(42, 20, 58, 0.92));
        gc.beginPath();
        gc.moveTo(136, 238);
        gc.bezierCurveTo(104, 196, 58, 150, 28, 168);
        gc.bezierCurveTo(46, 188, 30, 208, 48, 226);
        gc.bezierCurveTo(34, 244, 52, 266, 72, 272);
        gc.bezierCurveTo(70, 292, 96, 306, 118, 292);
        gc.closePath();
        gc.fill();
        gc.beginPath();
        gc.moveTo(164, 238);
        gc.bezierCurveTo(196, 196, 242, 150, 272, 168);
        gc.bezierCurveTo(254, 188, 270, 208, 252, 226);
        gc.bezierCurveTo(266, 244, 248, 266, 228, 272);
        gc.bezierCurveTo(230, 292, 204, 306, 182, 292);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.VIOLET, 0.4));
        gc.setLineWidth(1.6);
        gc.strokeArc(48, 190, 62, 70, 190, 70, ArcType.OPEN);
        gc.strokeArc(190, 190, 62, 70, 280, 70, ArcType.OPEN);
        // Тело
        gc.setFill(
                new LinearGradient(
                        0,
                        232,
                        0,
                        346,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#3a1b4e")),
                        new Stop(1, Color.web("#170b28"))
                )
        );
        gc.beginPath();
        gc.moveTo(118, 238);
        gc.lineTo(182, 238);
        gc.bezierCurveTo(196, 280, 190, 318, 176, 344);
        gc.lineTo(124, 344);
        gc.bezierCurveTo(110, 318, 104, 280, 118, 238);
        gc.closePath();
        gc.fill();
        // Руки
        TarotCardRenderer.line(gc, 122, 252, 98, 300, 10, Color.web("#2c163e"));
        TarotCardRenderer.line(gc, 98, 300, 88, 334, 8, Color.web("#5a3448"));
        TarotCardRenderer.line(gc, 178, 252, 204, 288, 10, Color.web("#2c163e"));
        TarotCardRenderer.line(gc, 204, 288, 212, 268, 8, Color.web("#5a3448"));
        // Факел в левой руке
        TarotCardRenderer.line(gc, 88, 332, 74, 366, 5, Color.web(TarotCardRenderer.HEX_6B4A2F));
        TarotCardRenderer.glow(gc, 72, 372, 34, TarotCardRenderer.HEX_EMBER, 0.5);
        TarotCardRenderer.flameShape(
                gc,
                72,
                384,
                22,
                38,
                TarotCardRenderer.EMBER,
                Color.web(TarotCardRenderer.HEX_FFE08A)
        );
        // Голова козла
        TarotCardRenderer.dot(gc, 150, 186, 28, Color.web("#4a2a4a"));
        gc.setFill(Color.web("#5e3658"));
        gc.fillOval(130, 196, 40, 26);
        // Рога
        gc.setStroke(TarotCardRenderer.gold(0.95));
        gc.setLineWidth(5);
        gc.beginPath();
        gc.moveTo(134, 166);
        gc.bezierCurveTo(118, 136, 124, 108, 148, 104);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(166, 166);
        gc.bezierCurveTo(182, 136, 176, 108, 152, 104);
        gc.stroke();
        // Уши
        gc.setFill(Color.web("#4a2a4a"));
        gc.fillPolygon(new double[] {124, 102, 126}, new double[] {184, 172, 198}, 3);
        gc.fillPolygon(new double[] {176, 198, 174}, new double[] {184, 172, 198}, 3);
        // Перевёрнутая пентаграмма на лбу
        TarotCardRenderer.ring(gc, 150, 180, 13, TarotCardRenderer.gold(0.9), 1.8);
        TarotCardRenderer.star(gc, 150, 180, 5, 12, 5, 180, TarotCardRenderer.gold(0.95));
        // Глаза и морда
        TarotCardRenderer.dot(gc, 139, 190, 3.8, Color.web("#ff7a59"));
        TarotCardRenderer.dot(gc, 161, 190, 3.8, Color.web("#ff7a59"));
        TarotCardRenderer.dot(gc, 145, 208, 2.2, Color.web(TarotCardRenderer.HEX_2A1424));
        TarotCardRenderer.dot(gc, 155, 208, 2.2, Color.web(TarotCardRenderer.HEX_2A1424));
        TarotCardRenderer.line(gc, 144, 216, 156, 216, 1.8, Color.web(TarotCardRenderer.HEX_2A1424));
        // Постамент
        gc.setFill(Color.web("#241436"));
        gc.fillRoundRect(114, 344, 72, 60, 10, 10);
        TarotCardRenderer.strokeRoundRect(gc, 114, 344, 72, 60, 10, 10, TarotCardRenderer.gold(0.65), 2.2);
        TarotCardRenderer.ring(gc, 150, 372, 12, TarotCardRenderer.gold(0.85), 2.6);
        TarotCardRenderer.dot(gc, 150, 372, 5, TarotCardRenderer.TEAL);
        // Цепи и две фигурки
        TarotCardRenderer.wavyLine(gc, 104, 396, 138, 374, 4, 12, TarotCardRenderer.gold(0.75), 2.6);
        TarotCardRenderer.wavyLine(gc, 196, 396, 162, 374, 4, 12, TarotCardRenderer.gold(0.75), 2.6);
        drawChainedFigure(gc, 96, 404, false, false);
        drawChainedFigure(gc, 204, 404, true, true);
        // Искры
        for (int i = 0; i < 8; i++) {
            TarotCardRenderer.dot(
                    gc,
                    48.0 + (i * 43.0 % 204.0),
                    330.0 + (i * 29.0 % 100.0),
                    2.2,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.45)
            );
        }
    }

    static void drawChainedFigure(GraphicsContext gc, double cx, double cy, boolean female, boolean tail) {
        gc.setFill(Color.web(female ? "#d8c8e8" : "#c8b8a8"));
        gc.beginPath();
        gc.moveTo(cx - 13, cy + 30);
        gc.quadraticCurveTo(cx - 14, cy - 6, cx, cy - 10);
        gc.quadraticCurveTo(cx + 14, cy - 6, cx + 13, cy + 30);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.dot(gc, cx, cy - 18, 10, TarotCardRenderer.SKIN);
        gc.setFill(Color.web(TarotCardRenderer.HEX_3A2233));
        gc.fillOval(cx - 11, cy - 32, 22, 12);
        if (!female) {
            gc.setStroke(TarotCardRenderer.gold(0.85));
            gc.setLineWidth(2.6);
            gc.beginPath();
            gc.moveTo(cx - 8, cy - 28);
            gc.quadraticCurveTo(cx - 18, cy - 40, cx - 12, cy - 44);
            gc.stroke();
            gc.beginPath();
            gc.moveTo(cx + 8, cy - 28);
            gc.quadraticCurveTo(cx + 18, cy - 40, cx + 12, cy - 44);
            gc.stroke();
        }
        if (tail) {
            TarotCardRenderer.wavyLine(gc, cx + 10, cy + 22, cx + 26, cy + 12, 4, 10, TarotCardRenderer.CRIMSON, 3.0);
            TarotCardRenderer.dot(gc, cx + 27, cy + 10, 3.2, TarotCardRenderer.CRIMSON);
        }
        // Ошейник
        TarotCardRenderer.line(gc, cx - 8, cy - 8, cx + 8, cy - 8, 2.6, TarotCardRenderer.gold(0.9));
    }

    // ---------------------------------------------------------------- XVI Башня
    static void majorTower(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 220, 120, TarotCardRenderer.HEX_EMBER, 0.34);
        // Грозовые тучи
        TarotCardRenderer.cloudPuff(gc, 72, 108, 40, TarotCardRenderer.rgba(86, 70, 140, 0.55));
        TarotCardRenderer.cloudPuff(gc, 226, 108, 40, TarotCardRenderer.rgba(86, 70, 140, 0.55));
        TarotCardRenderer.cloudPuff(gc, 150, 96, 34, TarotCardRenderer.rgba(70, 56, 120, 0.55));
        // Дождь
        for (int i = 0; i < 18; i++) {
            double x = 34.0 + (i * 47.0 % 230.0);
            double y = 118.0 + (i * 29.0 % 210.0);
            TarotCardRenderer.line(gc, x, y, x - 5, y + 16, 1.4, TarotCardRenderer.alpha(TarotCardRenderer.STEEL, 0.28));
        }
        // Молния
        TarotCardRenderer.glow(gc, 96, 128, 50, TarotCardRenderer.HEX_FFF3C4, 0.5);
        gc.setStroke(Color.web(TarotCardRenderer.HEX_FFF3C4));
        gc.setLineWidth(5.5);
        gc.beginPath();
        gc.moveTo(44, 86);
        gc.lineTo(86, 126);
        gc.lineTo(68, 134);
        gc.lineTo(122, 186);
        gc.stroke();
        TarotCardRenderer.line(gc, 86, 126, 102, 108, 3.0, Color.web(TarotCardRenderer.HEX_FFE08A));
        // Башня
        gc.setFill(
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
        gc.fillRect(118, 174, 64, 250);
        TarotCardRenderer.strokeRoundRect(gc, 118, 174, 64, 250, 0, 0, TarotCardRenderer.gold(0.5), 2.0);
        // Зубцы
        for (int i = 0; i < 4; i++) {
            gc.fillRect(112.0 + i * 18.0, 158, 12, 18);
        }
        // Камни
        gc.setStroke(TarotCardRenderer.rgba(20, 14, 44, 0.35));
        gc.setLineWidth(1.4);
        for (int i = 0; i < 7; i++) {
            double y = 208.0 + i * 28.0;
            gc.strokeLine(120, y, 180, y);
            gc.strokeLine(138.0 + (i % 2) * 22.0, y, 138.0 + (i % 2) * 22.0, y + 28.0);
        }
        // Окна с пламенем
        for (double[] w : new double[][] {{140, 268}, {140, 336}}) {
            TarotCardRenderer.glow(gc, w[0], w[1], 28, "#ffb057", 0.6);
            gc.setFill(Color.web("#ffcf6b"));
            gc.fillRoundRect(w[0] - 9, w[1] - 16, 18, 32, 9, 9);
            TarotCardRenderer.flameShape(gc, w[0], w[1] - 8, 18, 34, TarotCardRenderer.EMBER, Color.web("#fff0b0"));
        }
        // Дверь
        gc.setFill(Color.web("#1a1234"));
        gc.fillRoundRect(138, 378, 24, 46, 12, 12);
        // Пламя на крыше и справа
        TarotCardRenderer.flameShape(
                gc,
                150,
                186,
                46,
                76,
                TarotCardRenderer.EMBER,
                Color.web(TarotCardRenderer.HEX_FFE08A)
        );
        TarotCardRenderer.flameShape(
                gc,
                122,
                200,
                26,
                46,
                Color.web("#ff7a4d"),
                Color.web(TarotCardRenderer.HEX_FFE08A)
        );
        TarotCardRenderer.flameShape(
                gc,
                184,
                192,
                32,
                58,
                Color.web("#ff7a4d"),
                Color.web(TarotCardRenderer.HEX_FFE08A)
        );
        TarotCardRenderer.flameShape(
                gc,
                192,
                300,
                28,
                52,
                TarotCardRenderer.EMBER,
                Color.web(TarotCardRenderer.HEX_FFE08A)
        );
        TarotCardRenderer.flameShape(
                gc,
                108,
                270,
                20,
                38,
                TarotCardRenderer.EMBER,
                Color.web(TarotCardRenderer.HEX_FFE08A)
        );
        for (int i = 0; i < 10; i++) {
            TarotCardRenderer.dot(
                    gc,
                    106.0 + (i * 43.0 % 100.0),
                    140.0 + (i * 37.0 % 120.0),
                    2.2,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.75)
            );
        }
        // Слетевшая корона
        gc.save();
        gc.translate(214, 124);
        gc.rotate(28);
        TarotCardRenderer.crown(gc, 0, 0, 0.9, TarotCardRenderer.gold(0.98), TarotCardRenderer.CRIMSON, false);
        gc.restore();
        // Падающие фигуры
        fallingFigure(gc, 86, 230, 150, Color.web("#c94b63"));
        fallingFigure(gc, 218, 262, -40, Color.web("#b9c8f2"));
        fallingFigure(gc, 106, 210, 120, Color.web("#e9dcc5"));
        // Скала
        TarotCardRenderer.mountain(
                gc,
                new double[] {30, 96, 150, 204, 270},
                new double[] {458, 412, 426, 404, 458},
                Color.web("#211a3d")
        );
        TarotCardRenderer.line(gc, 30, 458, 96, 412, 2.0, TarotCardRenderer.gold(0.35));
    }

    static void fallingFigure(GraphicsContext gc, double cx, double cy, double rot, Color robe) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(rot);
        gc.setFill(robe);
        gc.beginPath();
        gc.moveTo(-11, -18);
        gc.lineTo(11, -18);
        gc.lineTo(16, 22);
        gc.lineTo(-16, 22);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.dot(gc, 0, -30, 11, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, -10, -14, -30, -34, 5, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 10, -14, 30, 0, 5, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, -8, 22, -18, 46, 6, robe);
        TarotCardRenderer.line(gc, 8, 22, 16, 44, 6, robe);
        gc.restore();
    }

    // ---------------------------------------------------------------- XVII Звезда
    static void majorStar(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 134, 70, TarotCardRenderer.HEX_FFE6A6, 0.42);
        TarotCardRenderer.star(gc, 150, 134, 8, 38, 15, 0, Color.web(TarotCardRenderer.HEX_FFF3C4));
        TarotCardRenderer.star(gc, 150, 134, 4, 46, 6, 0, TarotCardRenderer.gold(0.75));
        double[][] small = {
                {78, 108, 13},
                {106, 160, 9},
                {196, 156, 10},
                {224, 106, 13},
                {88, 206, 8},
                {214, 206, 8},
                {150, 196, 7},
        };
        for (double[] s : small) {
            TarotCardRenderer.glow(gc, s[0], s[1], s[2] * 2.2, TarotCardRenderer.HEX_FFE6A6, 0.28);
            TarotCardRenderer.star(
                    gc,
                    s[0],
                    s[1],
                    8,
                    s[2],
                    s[2] * 0.38,
                    0,
                    s[2] > 11 ? TarotCardRenderer.gold(0.95) : TarotCardRenderer.TEAL
            );
        }
        // Пруд справа
        gc.setFill(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.30));
        gc.fillOval(162, 372, 116, 78);
        TarotCardRenderer.wavyLine(
                gc,
                176,
                404,
                272,
                404,
                5,
                24,
                TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.65),
                2.2
        );
        TarotCardRenderer.wavyLine(
                gc,
                186,
                424,
                266,
                424,
                4,
                24,
                TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.45),
                2.0
        );
        TarotCardRenderer.ring(gc, 222, 404, 16, TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.5), 1.6);
        // Земля слева
        gc.setFill(
                new LinearGradient(
                        0,
                        380,
                        0,
                        456,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2f6a57")),
                        new Stop(1, Color.web("#163138"))
                )
        );
        gc.beginPath();
        gc.moveTo(22, 456);
        gc.lineTo(22, 398);
        gc.bezierCurveTo(72, 372, 122, 392, 174, 414);
        gc.bezierCurveTo(160, 432, 148, 446, 140, 456);
        gc.closePath();
        gc.fill();
        // Дерево справа с ибисом
        TarotCardRenderer.line(gc, 236, 396, 232, 316, 8, Color.web("#4f3b33"));
        for (double[] c : new double[][] {{232, 300, 24}, {212, 318, 18}, {250, 320, 18}}) {
            TarotCardRenderer.dot(gc, c[0], c[1], c[2], TarotCardRenderer.rgba(36, 92, 74, 0.85));
        }
        // Ибис
        gc.setFill(TarotCardRenderer.IVORY);
        gc.fillOval(216, 284, 26, 14);
        TarotCardRenderer.dot(gc, 240, 282, 7, TarotCardRenderer.IVORY);
        TarotCardRenderer.line(gc, 245, 281, 262, 292, 3.0, Color.web("#e6a85c"));
        TarotCardRenderer.line(gc, 226, 298, 226, 310, 1.8, Color.web("#d9a34c"));
        TarotCardRenderer.line(gc, 232, 298, 232, 310, 1.8, Color.web("#d9a34c"));
        TarotCardRenderer.leaf(gc, 222, 288, 15, 190, TarotCardRenderer.rgba(240, 240, 255, 0.7));
        // Коленопреклонённая женщина
        // Ноги
        TarotCardRenderer.line(gc, 146, 350, 92, 388, 12, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 92, 388, 128, 414, 11, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 150, 350, 180, 384, 12, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 180, 384, 192, 414, 11, TarotCardRenderer.SKIN);
        // Торс
        gc.setFill(
                new LinearGradient(
                        0,
                        286,
                        0,
                        356,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#f6d6b8")),
                        new Stop(1, Color.web("#d9a77f"))
                )
        );
        gc.beginPath();
        gc.moveTo(132, 290);
        gc.lineTo(158, 288);
        gc.bezierCurveTo(172, 314, 172, 340, 160, 360);
        gc.lineTo(132, 354);
        gc.bezierCurveTo(124, 330, 124, 308, 132, 290);
        gc.closePath();
        gc.fill();
        // Голова и волосы
        TarotCardRenderer.dot(gc, 140, 270, 14, TarotCardRenderer.SKIN);
        gc.setFill(Color.web(TarotCardRenderer.HEX_E7B85C));
        gc.beginPath();
        gc.moveTo(126, 268);
        gc.quadraticCurveTo(128, 248, 144, 252);
        gc.quadraticCurveTo(162, 252, 160, 276);
        gc.quadraticCurveTo(150, 264, 142, 282);
        gc.closePath();
        gc.fill();
        // Руки с кувшинами
        TarotCardRenderer.line(gc, 136, 300, 96, 314, 8, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 96, 314, 86, 326, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 156, 300, 188, 312, 8, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 188, 312, 200, 322, 7, TarotCardRenderer.SKIN);
        drawJug(gc, 78, 324, -32);
        drawJug(gc, 208, 322, 34);
        // Потоки воды
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.9));
        gc.setLineWidth(3.6);
        gc.beginPath();
        gc.moveTo(72, 336);
        gc.bezierCurveTo(60, 366, 74, 392, 66, 418);
        gc.stroke();
        gc.beginPath();
        gc.moveTo(218, 336);
        gc.bezierCurveTo(232, 360, 224, 384, 234, 408);
        gc.stroke();
        for (int i = 0; i < 4; i++) {
            TarotCardRenderer.dot(
                    gc,
                    70.0 + i * 14.0,
                    410.0 + (i % 2.0) * 10.0,
                    2.4,
                    TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.85)
            );
            TarotCardRenderer.dot(
                    gc,
                    228.0 + (i % 2.0) * 12.0,
                    388.0 + i * 12.0,
                    2.2,
                    TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.8)
            );
        }
        // Травинки
        for (int i = 0; i < 5; i++) {
            TarotCardRenderer.leaf(
                    gc,
                    48.0 + i * 12.0,
                    444,
                    16,
                    -110,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.65)
            );
        }
    }

    static void drawJug(GraphicsContext gc, double cx, double cy, double tilt) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(tilt);
        gc.setFill(TarotCardRenderer.gold(0.92));
        gc.beginPath();
        gc.moveTo(-9, -16);
        gc.lineTo(9, -16);
        gc.lineTo(12, 4);
        gc.quadraticCurveTo(10, 16, 0, 16);
        gc.quadraticCurveTo(-10, 16, -12, 4);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.85));
        gc.setLineWidth(3);
        gc.strokeArc(8, -8, 14, 20, -90, 180, ArcType.OPEN);
        TarotCardRenderer.line(gc, -7, -18, 7, -18, 3.2, TarotCardRenderer.gold(0.95));
        gc.restore();
    }

    // ---------------------------------------------------------------- XVIII Луна
    static void majorMoon(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 140, 92, "#c9b8ff", 0.36);
        // Луна с профилем
        TarotCardRenderer.crescent(gc, 150, 140, 56, -90, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 156, 142, 37, Color.web("#fff3d6"));
        TarotCardRenderer.dot(gc, 156, 142, 37, TarotCardRenderer.rgba(230, 195, 106, 0.25));
        // Профиль лица
        gc.setStroke(Color.web("#a9854a"));
        gc.setLineWidth(2.0);
        gc.strokeArc(138, 132, 18, 10, 200, 100, ArcType.OPEN);
        gc.beginPath();
        gc.moveTo(186, 134);
        gc.quadraticCurveTo(193, 146, 184, 152);
        gc.quadraticCurveTo(190, 158, 182, 162);
        gc.stroke();
        gc.strokeArc(160, 160, 14, 8, 20, 120, ArcType.OPEN);
        // Капли-йоды
        for (int i = 0; i < 12; i++) {
            double x = 68.0 + (i * 59.0 % 165.0);
            double y = 192.0 + (i * 41.0 % 74.0);
            gc.setFill(TarotCardRenderer.gold(0.8));
            gc.fillOval(x - 2.2, y - 3.2, 4.4, 8.8);
            TarotCardRenderer.line(gc, x, y - 10, x, y - 4, 1.4, TarotCardRenderer.gold(0.55));
        }
        // Две башни
        for (double tx : new double[] {58, 242}) {
            gc.setFill(Color.web("#2a2148"));
            gc.fillRect(tx - 14, 238, 28, 132);
            gc.fillPolygon(new double[] {tx - 18, tx, tx + 18}, new double[] {238, 214, 238}, 3);
            TarotCardRenderer.strokeRoundRect(gc, tx - 14, 238, 28, 132, 0, 0, TarotCardRenderer.gold(0.4), 1.6);
            TarotCardRenderer.dot(gc, tx, 274, 5, TarotCardRenderer.gold(0.85));
            TarotCardRenderer.line(gc, tx, 286, tx, 296, 2.0, TarotCardRenderer.gold(0.6));
        }
        // Холмы и тропа
        TarotCardRenderer.mountain(
                gc,
                new double[] {30, 86, 132, 184, 236, 270},
                new double[] {400, 356, 388, 360, 392, 400},
                TarotCardRenderer.rgba(52, 44, 96, 0.85)
        );
        gc.setFill(
                new LinearGradient(
                        0,
                        392,
                        0,
                        458,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#232045")),
                        new Stop(1, Color.web("#12102c"))
                )
        );
        gc.fillRect(22, 396, 256, 68);
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.gold(0.55), 0.6));
        gc.setLineWidth(8);
        gc.beginPath();
        gc.moveTo(150, 458);
        gc.bezierCurveTo(124, 436, 178, 422, 150, 400);
        gc.stroke();
        // Собака и волк
        howlingCanid(gc, 92, 388, 1.0, false, Color.web(TarotCardRenderer.HEX_F0E6D2));
        howlingCanid(gc, 208, 388, 1.0, true, Color.web("#9a90b8"));
        // Озеро и рак
        gc.setFill(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.34));
        gc.fillOval(84, 408, 132, 46);
        TarotCardRenderer.wavyLine(
                gc,
                96,
                432,
                204,
                432,
                5,
                24,
                TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.55),
                2.0
        );
        drawCrayfish(gc, 150, 432);
        // Звёзды
        for (double[] s : new double[][] {{46, 108, 4}, {238, 84, 5}, {72, 178, 4}, {244, 190, 4}}) {
            TarotCardRenderer.star(gc, s[0], s[1], 4, s[2], s[2] * 0.28, 0, TarotCardRenderer.gold(0.55));
        }
    }

    static void howlingCanid(GraphicsContext gc, double cx, double baseY, double s, boolean right, Color body) {
        gc.save();
        gc.translate(cx, baseY);
        gc.scale(right ? -s : s, s);
        gc.setFill(body);
        gc.fillOval(-34, -34, 62, 30);
        gc.fillOval(10, -58, 28, 44);
        gc.fillOval(22, -72, 24, 18);
        gc.fillPolygon(new double[] {28, 34, 42}, new double[] {-70, -86, -68}, 3);
        gc.fillPolygon(new double[] {38, 46, 50}, new double[] {-68, -82, -62}, 3);
        // Лапы
        gc.fillRoundRect(-32, -14, 12, 30, 6, 6);
        gc.fillRoundRect(-14, -14, 12, 30, 6, 6);
        gc.fillRoundRect(10, -14, 12, 30, 6, 6);
        gc.fillRoundRect(22, -14, 12, 30, 6, 6);
        // Хвост
        gc.setStroke(body);
        gc.setLineWidth(7 * s);
        gc.beginPath();
        gc.moveTo(-32, -26);
        gc.quadraticCurveTo(-54, -34, -50, -14);
        gc.stroke();
        TarotCardRenderer.dot(gc, 40, -70, 2.4, Color.web(TarotCardRenderer.HEX_2A1A33));
        gc.restore();
    }

    static void drawCrayfish(GraphicsContext gc, double cx, double cy) {
        TarotCardRenderer.glow(gc, cx, cy, 24, TarotCardRenderer.HEX_EMBER, 0.3);
        gc.setFill(TarotCardRenderer.EMBER);
        gc.fillOval(cx - 10, cy - 7, 20, 14);
        gc.fillOval(cx - 6, cy + 4, 12, 10);
        TarotCardRenderer.line(gc, cx - 8, cy - 4, cx - 22, cy - 12, 3, TarotCardRenderer.EMBER);
        TarotCardRenderer.line(gc, cx + 8, cy - 4, cx + 22, cy - 12, 3, TarotCardRenderer.EMBER);
        TarotCardRenderer.dot(gc, cx - 24, cy - 14, 5, TarotCardRenderer.EMBER);
        TarotCardRenderer.dot(gc, cx + 24, cy - 14, 5, TarotCardRenderer.EMBER);
        TarotCardRenderer.dot(gc, cx - 4, cy - 4, 1.8, Color.web(TarotCardRenderer.HEX_2A1A33));
        TarotCardRenderer.dot(gc, cx + 4, cy - 4, 1.8, Color.web(TarotCardRenderer.HEX_2A1A33));
    }

    // ---------------------------------------------------------------- XIX Солнце
    static void majorSun(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 146, 110, TarotCardRenderer.HEX_FFD166, 0.46);
        // Лучи
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            double r1 = 58;
            double r2 = (i % 2 == 0) ? 84 : 74;
            TarotCardRenderer.line(
                    gc,
                    150 + Math.cos(a) * r1,
                    146 + Math.sin(a) * r1,
                    150 + Math.cos(a) * r2,
                    146 + Math.sin(a) * r2,
                    3.2,
                    TarotCardRenderer.alpha(i % 2 == 0 ? TarotCardRenderer.EMBER : TarotCardRenderer.gold(1), 0.75)
            );
        }
        TarotCardRenderer.dot(gc, 150, 146, 48, TarotCardRenderer.gold(0.98));
        TarotCardRenderer.dot(gc, 150, 146, 41, Color.web("#fff0b8"));
        // Лицо солнца
        gc.setStroke(Color.web("#8f5a24"));
        gc.setLineWidth(2.6);
        gc.strokeArc(129, 134, 16, 12, 200, 100, ArcType.OPEN);
        gc.strokeArc(155, 134, 16, 12, 200, 100, ArcType.OPEN);
        gc.beginPath();
        gc.moveTo(138, 158);
        gc.quadraticCurveTo(150, 170, 162, 158);
        gc.stroke();
        TarotCardRenderer.dot(gc, 124, 154, 5, TarotCardRenderer.rgba(255, 140, 110, 0.35));
        TarotCardRenderer.dot(gc, 176, 154, 5, TarotCardRenderer.rgba(255, 140, 110, 0.35));
        // Подсолнухи
        for (int i = 0; i < 6; i++) {
            double fx = 48.0 + i * 41.0;
            double fy = 322.0 + (i % 2.0) * 12.0;
            TarotCardRenderer.line(gc, fx, 406, fx, fy, 4, TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.85));
            TarotCardRenderer.leaf(
                    gc,
                    fx,
                    fy + 30,
                    22,
                    i % 2 == 0 ? -150 : 30,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.8)
            );
            TarotCardRenderer.leaf(
                    gc,
                    fx,
                    fy + 46,
                    20,
                    i % 2 == 0 ? 30 : 150,
                    TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.7)
            );
            TarotCardRenderer.star(gc, fx, fy, 12, 18, 9, i * 11.0, TarotCardRenderer.EMBER);
            TarotCardRenderer.star(gc, fx, fy, 12, 15, 8, i * 11.0 + 8.0, TarotCardRenderer.gold(0.95));
            TarotCardRenderer.dot(gc, fx, fy, 8.5, Color.web("#5a3620"));
            TarotCardRenderer.dot(gc, fx - 2, fy - 2, 2.2, TarotCardRenderer.gold(0.7));
        }
        // Стена
        gc.setFill(
                new LinearGradient(
                        0,
                        366,
                        0,
                        406,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#5e568a")),
                        new Stop(1, Color.web("#3a3362"))
                )
        );
        gc.fillRect(22, 372, 256, 34);
        gc.setStroke(TarotCardRenderer.rgba(20, 14, 44, 0.35));
        gc.setLineWidth(1.4);
        for (int i = 0; i < 3; i++) {
            gc.strokeLine(22, 382.0 + i * 10.0, 278, 382.0 + i * 10.0);
        }
        for (int i = 0; i < 9; i++) {
            gc.strokeLine(48.0 + i * 28.0, 372, 48.0 + i * 28.0, 406);
        }
        // Земля
        gc.setFill(
                new LinearGradient(
                        0,
                        406,
                        0,
                        458,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#3f7a52")),
                        new Stop(1, Color.web("#1a3b36"))
                )
        );
        gc.fillRect(22, 406, 256, 58);
        // Белый конь
        gc.setFill(
                new LinearGradient(
                        0,
                        328,
                        0,
                        392,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fffdf6")),
                        new Stop(1, Color.web("#d3d6ea"))
                )
        );
        gc.fillOval(92, 330, 114, 52);
        gc.beginPath();
        gc.moveTo(184, 344);
        gc.lineTo(206, 302);
        gc.quadraticCurveTo(228, 296, 230, 316);
        gc.lineTo(212, 352);
        gc.closePath();
        gc.fill();
        gc.fillOval(206, 288, 38, 24);
        TarotCardRenderer.fillTriangle(gc, 228, 292, 240, 278, 242, 300);
        TarotCardRenderer.dot(gc, 230, 299, 2.6, Color.web(TarotCardRenderer.HEX_2A1A33));
        TarotCardRenderer.line(gc, 102, 378, 96, 436, 9, Color.web("#e9eaf5"));
        TarotCardRenderer.line(gc, 128, 380, 124, 438, 9, Color.web("#dfe2f0"));
        TarotCardRenderer.line(gc, 172, 380, 178, 436, 9, Color.web("#dfe2f0"));
        TarotCardRenderer.line(gc, 194, 366, 212, 416, 9, Color.web("#d3d6ea"));
        // Грива и сбруя
        for (int i = 0; i < 5; i++) {
            TarotCardRenderer.line(
                    gc,
                    186.0 + i * 4.0,
                    334.0 - i * 6.0,
                    206.0 + i * 3.0,
                    344.0 - i * 4.0,
                    4,
                    TarotCardRenderer.gold(0.85)
            );
        }
        TarotCardRenderer.line(gc, 208, 304, 226, 324, 2.4, TarotCardRenderer.CRIMSON);
        TarotCardRenderer.line(gc, 222, 312, 240, 306, 2.4, TarotCardRenderer.CRIMSON);
        // Ребёнок
        gc.setFill(Color.web("#f2cfa8"));
        gc.fillRoundRect(136, 292, 24, 48, 10, 10);
        TarotCardRenderer.dot(gc, 148, 274, 15, TarotCardRenderer.SKIN);
        gc.setFill(Color.web(TarotCardRenderer.HEX_E7B85C));
        gc.fillOval(134, 258, 28, 14);
        TarotCardRenderer.line(gc, 140, 300, 110, 288, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 158, 300, 186, 286, 6, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 140, 336, 132, 370, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 158, 336, 170, 368, 7, TarotCardRenderer.SKIN);
        // Красное знамя
        TarotCardRenderer.line(gc, 196, 262, 200, 350, 4.2, Color.web(TarotCardRenderer.HEX_3A2233));
        TarotCardRenderer.glow(gc, 226, 282, 42, "#ff8a6b", 0.25);
        gc.setFill(TarotCardRenderer.CRIMSON);
        gc.beginPath();
        gc.moveTo(198, 264);
        gc.bezierCurveTo(222, 252, 246, 274, 272, 260);
        gc.lineTo(268, 304);
        gc.bezierCurveTo(242, 316, 222, 296, 199, 306);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.gold(0.65));
        gc.setLineWidth(1.8);
        gc.stroke();
        TarotCardRenderer.star(gc, 234, 284, 4, 9, 2.2, 0, TarotCardRenderer.gold(0.9));
    }

    // ---------------------------------------------------------------- XX Суд
    static void majorJudgement(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 140, 100, "#ffe0a3", 0.36);
        TarotCardRenderer.cloudPuff(gc, 62, 156, 32, TarotCardRenderer.rgba(210, 200, 245, 0.30));
        TarotCardRenderer.cloudPuff(gc, 238, 156, 32, TarotCardRenderer.rgba(210, 200, 245, 0.30));
        TarotCardRenderer.cloudPuff(gc, 150, 220, 34, TarotCardRenderer.rgba(210, 200, 245, 0.22));
        // Крылья ангела
        gc.setFill(
                new LinearGradient(
                        0,
                        100,
                        0,
                        190,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fbf7ff")),
                        new Stop(1, Color.web("#b7c4f2"))
                )
        );
        gc.beginPath();
        gc.moveTo(136, 150);
        gc.bezierCurveTo(106, 100, 60, 78, 34, 98);
        gc.bezierCurveTo(58, 108, 56, 130, 42, 146);
        gc.bezierCurveTo(70, 146, 82, 168, 78, 184);
        gc.bezierCurveTo(100, 174, 120, 180, 136, 166);
        gc.closePath();
        gc.fill();
        gc.beginPath();
        gc.moveTo(164, 150);
        gc.bezierCurveTo(194, 100, 240, 78, 266, 98);
        gc.bezierCurveTo(242, 108, 244, 130, 258, 146);
        gc.bezierCurveTo(230, 146, 218, 168, 222, 184);
        gc.bezierCurveTo(200, 174, 180, 180, 164, 166);
        gc.closePath();
        gc.fill();
        // Одеяние и голова
        gc.setFill(
                new LinearGradient(
                        0,
                        154,
                        0,
                        250,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#dff5f2")),
                        new Stop(1, Color.web("#7fa8c9"))
                )
        );
        gc.beginPath();
        gc.moveTo(132, 158);
        gc.lineTo(168, 158);
        gc.bezierCurveTo(182, 188, 190, 220, 192, 250);
        gc.lineTo(108, 250);
        gc.bezierCurveTo(110, 220, 118, 188, 132, 158);
        gc.closePath();
        gc.fill();
        TarotCardRenderer.dot(gc, 150, 138, 17, TarotCardRenderer.SKIN);
        gc.setFill(Color.web(TarotCardRenderer.HEX_E7B85C));
        gc.fillOval(132, 120, 36, 16);
        TarotCardRenderer.ring(gc, 150, 136, 25, TarotCardRenderer.gold(0.85), 2.4);
        // Труба
        TarotCardRenderer.glow(gc, 214, 208, 44, TarotCardRenderer.HEX_FFD166, 0.35);
        TarotCardRenderer.line(gc, 166, 148, 212, 194, 6, TarotCardRenderer.gold(0.95));
        gc.setFill(TarotCardRenderer.gold(0.95));
        gc.beginPath();
        gc.moveTo(206, 188);
        gc.lineTo(230, 212);
        gc.lineTo(218, 226);
        gc.lineTo(196, 202);
        gc.closePath();
        gc.fill();
        // Полотнище с крестом
        gc.setFill(TarotCardRenderer.IVORY);
        gc.beginPath();
        gc.moveTo(204, 202);
        gc.lineTo(248, 206);
        gc.lineTo(244, 278);
        gc.lineTo(200, 266);
        gc.closePath();
        gc.fill();
        gc.setStroke(TarotCardRenderer.CRIMSON);
        gc.setLineWidth(7);
        gc.strokeLine(224, 216, 224, 260);
        gc.strokeLine(210, 238, 238, 242);
        gc.setStroke(TarotCardRenderer.gold(0.5));
        gc.setLineWidth(1.6);
        gc.strokePolygon(new double[] {204, 248, 244, 200}, new double[] {202, 206, 278, 266}, 4);
        // Горы и море
        TarotCardRenderer.mountain(
                gc,
                new double[] {22, 66, 104, 142, 22},
                new double[] {330, 262, 300, 270, 330},
                TarotCardRenderer.rgba(105, 90, 170, 0.75)
        );
        TarotCardRenderer.mountain(
                gc,
                new double[] {60, 118, 156, 196, 60},
                new double[] {332, 280, 306, 286, 332},
                TarotCardRenderer.rgba(72, 58, 128, 0.8)
        );
        gc.setFill(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.22));
        gc.fillRect(22, 322, 256, 36);
        for (int i = 0; i < 4; i++) {
            TarotCardRenderer.wavyLine(
                    gc,
                    134,
                    330.0 + i * 8.0,
                    276,
                    330.0 + i * 8.0,
                    4,
                    22,
                    TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.45 - i * 0.07),
                    2.0
            );
        }
        gc.setFill(
                new LinearGradient(
                        0,
                        350,
                        0,
                        458,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#28224e")),
                        new Stop(1, Color.web("#12102c"))
                )
        );
        gc.fillRect(22, 352, 256, 112);
        // Восставшие из гробов
        for (int i = 0; i < 3; i++) {
            double cx = 80.0 + i * 70.0;
            TarotCardRenderer.glow(gc, cx, 412, 46, "#8ff7ec", 0.3);
            // Гроб
            gc.setFill(Color.web("#3a335a"));
            gc.fillRoundRect(cx - 36, 420, 72, 28, 8, 8);
            TarotCardRenderer.strokeRoundRect(gc, cx - 36, 420, 72, 28, 8, 8, TarotCardRenderer.gold(0.55), 1.8);
            gc.setFill(Color.web("#15112c"));
            gc.fillRoundRect(cx - 30, 424, 60, 16, 5, 5);
            // Фигура
            gc.setFill(Color.web(i == 1 ? TarotCardRenderer.HEX_F0E6D2 : "#cdbfe2"));
            gc.beginPath();
            gc.moveTo(cx - 12, 426);
            gc.quadraticCurveTo(cx - 13, 392, cx, 384);
            gc.quadraticCurveTo(cx + 13, 392, cx + 12, 426);
            gc.closePath();
            gc.fill();
            TarotCardRenderer.dot(gc, cx, 374, 11, TarotCardRenderer.SKIN);
            TarotCardRenderer.line(gc, cx - 9, 394, cx - 26, 374, 5, TarotCardRenderer.SKIN);
            TarotCardRenderer.line(gc, cx + 9, 394, cx + 26, 370, 5, TarotCardRenderer.SKIN);
            TarotCardRenderer.line(
                    gc,
                    cx - 3,
                    384,
                    cx - 12,
                    372,
                    4,
                    i == 2 ? TarotCardRenderer.CRIMSON : TarotCardRenderer.EMERALD
            );
        }
    }

    // ---------------------------------------------------------------- XXI Мир
    static void majorWorld(GraphicsContext gc) {
        TarotCardRenderer.glow(gc, 150, 262, 140, "#6fd39a", 0.32);
        // Четыре угловых медальона
        drawWorldCorner(gc, 58, 112, 0);
        drawWorldCorner(gc, 242, 112, 1);
        drawWorldCorner(gc, 58, 420, 2);
        drawWorldCorner(gc, 242, 420, 3);
        // Лавровый венок
        double cx = 150;
        double cy = 262;
        double rx = 88;
        double ry = 126;
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI * 2 / 40 - Math.PI / 2;
            double x = cx + Math.cos(a) * rx;
            double y = cy + Math.sin(a) * ry;
            double rot = Math.toDegrees(a) + 90 + (i % 2 == 0 ? 32 : -32);
            TarotCardRenderer.leaf(
                    gc,
                    x,
                    y,
                    30,
                    rot,
                    i % 2 == 0
                    ? TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.88)
                    : TarotCardRenderer.alpha(Color.web("#3f9e78"), 0.82)
            );
        }
        gc.setStroke(TarotCardRenderer.gold(0.6));
        gc.setLineWidth(2.0);
        gc.strokeOval(cx - rx, cy - ry, rx * 2, ry * 2);
        // Ленты
        gc.setFill(TarotCardRenderer.CRIMSON);
        gc.fillPolygon(new double[] {132, 150, 168, 160, 150, 140}, new double[] {140, 146, 140, 118, 132, 118}, 6);
        gc.fillPolygon(new double[] {132, 150, 168, 160, 150, 140}, new double[] {384, 378, 384, 408, 394, 408}, 6);
        TarotCardRenderer.dot(gc, 150, 138, 5, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 150, 386, 5, TarotCardRenderer.gold(0.95));
        // Танцующая фигура
        // Шарф
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.9));
        gc.setLineWidth(7);
        gc.beginPath();
        gc.moveTo(118, 292);
        gc.bezierCurveTo(88, 268, 92, 316, 122, 322);
        gc.stroke();
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.VIOLET, 0.9));
        gc.setLineWidth(6);
        gc.beginPath();
        gc.moveTo(182, 292);
        gc.bezierCurveTo(212, 268, 208, 320, 178, 330);
        gc.stroke();
        gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.75));
        gc.setLineWidth(4.5);
        gc.beginPath();
        gc.moveTo(132, 300);
        gc.bezierCurveTo(110, 344, 174, 352, 158, 376);
        gc.stroke();
        // Ноги
        TarotCardRenderer.line(gc, 148, 290, 154, 360, 9, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 154, 360, 160, 374, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 152, 290, 122, 334, 9, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 122, 334, 104, 320, 7, TarotCardRenderer.SKIN);
        // Торс
        gc.setFill(
                new LinearGradient(
                        0,
                        220,
                        0,
                        296,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fbe3c8")),
                        new Stop(1, Color.web("#d9a77f"))
                )
        );
        gc.beginPath();
        gc.moveTo(140, 220);
        gc.lineTo(160, 220);
        gc.bezierCurveTo(164, 248, 164, 274, 160, 294);
        gc.lineTo(140, 294);
        gc.bezierCurveTo(136, 274, 136, 248, 140, 220);
        gc.closePath();
        gc.fill();
        // Драпировка на бёдрах
        gc.setStroke(TarotCardRenderer.VIOLET);
        gc.setLineWidth(8);
        gc.beginPath();
        gc.moveTo(136, 286);
        gc.quadraticCurveTo(152, 304, 166, 288);
        gc.stroke();
        // Руки с жезлами
        TarotCardRenderer.line(gc, 142, 232, 108, 228, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 158, 232, 192, 222, 7, TarotCardRenderer.SKIN);
        TarotCardRenderer.line(gc, 100, 204, 100, 252, 4, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.line(gc, 196, 196, 196, 246, 4, TarotCardRenderer.gold(0.95));
        TarotCardRenderer.dot(gc, 100, 204, 4.5, TarotCardRenderer.TEAL);
        TarotCardRenderer.dot(gc, 196, 196, 4.5, TarotCardRenderer.TEAL);
        // Голова и волосы
        TarotCardRenderer.dot(gc, 150, 202, 15, TarotCardRenderer.SKIN);
        gc.setFill(Color.web("#3a2238"));
        gc.beginPath();
        gc.moveTo(133, 204);
        gc.quadraticCurveTo(130, 180, 150, 184);
        gc.quadraticCurveTo(170, 180, 167, 204);
        gc.quadraticCurveTo(160, 192, 150, 192);
        gc.quadraticCurveTo(140, 192, 133, 204);
        gc.closePath();
        gc.fill();
    }

    static void drawWorldCorner(GraphicsContext gc, double cx, double cy, int kind) {
        TarotCardRenderer.cloudPuff(gc, cx, cy + 4, 28, TarotCardRenderer.rgba(190, 180, 240, 0.22));
        gc.setFill(
                new RadialGradient(
                        0,
                        0,
                        cx,
                        cy,
                        25,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, TarotCardRenderer.rgba(58, 42, 110, 0.92)),
                        new Stop(1, TarotCardRenderer.rgba(24, 16, 58, 0.92))
                )
        );
        gc.fillOval(cx - 25, cy - 25, 50, 50);
        TarotCardRenderer.ring(gc, cx, cy, 25, TarotCardRenderer.gold(0.8), 2.2);
        TarotCardRenderer.ring(gc, cx, cy, 20, TarotCardRenderer.gold(0.3), 1.0);
        switch (kind) {
            case 0 -> {
                // Ангел/человек
                TarotCardRenderer.dot(gc, cx, cy - 9, 6, TarotCardRenderer.SKIN);
                gc.setFill(TarotCardRenderer.IVORY);
                gc.fillRoundRect(cx - 6, cy - 3, 12, 15, 5, 5);
                TarotCardRenderer.leaf(
                        gc,
                        cx - 4,
                        cy + 1,
                        15,
                        200,
                        TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.85)
                );
                TarotCardRenderer.leaf(
                        gc,
                        cx + 4,
                        cy + 1,
                        15,
                        -20,
                        TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.85)
                );
            }
            case 1 -> {
                // Орёл
                gc.setFill(TarotCardRenderer.IVORY);
                gc.fillOval(cx - 5, cy - 5, 10, 16);
                TarotCardRenderer.dot(gc, cx, cy - 9, 4.5, TarotCardRenderer.IVORY);
                TarotCardRenderer.leaf(
                        gc,
                        cx - 3,
                        cy - 2,
                        20,
                        200,
                        TarotCardRenderer.alpha(TarotCardRenderer.gold(0.9), 0.9)
                );
                TarotCardRenderer.leaf(
                        gc,
                        cx + 3,
                        cy - 2,
                        20,
                        -20,
                        TarotCardRenderer.alpha(TarotCardRenderer.gold(0.9), 0.9)
                );
                TarotCardRenderer.line(gc, cx + 4, cy - 9, cx + 10, cy - 6, 2, TarotCardRenderer.gold(0.9));
            }
            case 2 -> {
                // Бык
                TarotCardRenderer.dot(gc, cx, cy + 4, 9, Color.web("#c9a06c"));
                gc.setStroke(TarotCardRenderer.gold(0.9));
                gc.setLineWidth(3);
                gc.beginPath();
                gc.moveTo(cx - 9, cy - 2);
                gc.quadraticCurveTo(cx - 18, cy - 8, cx - 13, cy - 16);
                gc.stroke();
                gc.beginPath();
                gc.moveTo(cx + 9, cy - 2);
                gc.quadraticCurveTo(cx + 18, cy - 8, cx + 13, cy - 16);
                gc.stroke();
                TarotCardRenderer.dot(gc, cx - 3, cy + 2, 1.8, Color.web(TarotCardRenderer.HEX_2A1A33));
                TarotCardRenderer.dot(gc, cx + 3, cy + 2, 1.8, Color.web(TarotCardRenderer.HEX_2A1A33));
            }
            default -> {
                // Лев
                TarotCardRenderer.star(gc, cx, cy, 14, 16, 11, 0, Color.web("#d99a3e"));
                TarotCardRenderer.dot(gc, cx, cy, 10, Color.web(TarotCardRenderer.HEX_F0C878));
                TarotCardRenderer.dot(gc, cx - 3, cy - 2, 1.8, Color.web(TarotCardRenderer.HEX_3A2233));
                TarotCardRenderer.dot(gc, cx + 3, cy - 2, 1.8, Color.web(TarotCardRenderer.HEX_3A2233));
                TarotCardRenderer.line(gc, cx - 2, cy + 4, cx + 2, cy + 4, 1.6, Color.web(TarotCardRenderer.HEX_5A3324));
            }
        }
    }
}
