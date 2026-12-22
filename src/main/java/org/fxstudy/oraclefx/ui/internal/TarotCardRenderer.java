package org.fxstudy.oraclefx.ui.internal;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.geometry.VPos;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.fxstudy.oraclefx.logic.model.card.MinorArcana;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.logic.service.TarotCatalog;

/**
 * Векторная отрисовка карт Таро в стилистике проекта: тёмный индиго-фон, золотая
 * линия, бирюзовое и аметистовое свечение. 22 старших аркана — со своими сюжетами,
 * 56 младших — числовые раскладки мастей и придворные карты.
 * Карта рисуется один раз в логическом размере 300x520 и сохраняется в Image.
 */
public final class TarotCardRenderer {
    public static final double CARD_W = 300.0;
    public static final double CARD_H = 520.0;
    public static final double CARD_ASPECT = CARD_W / CARD_H;
    static final String FONT_DIR = "/org/fxstudy/oraclefx/fonts/";
    static final List<String> FONT_FILES = List.of(
            "PT_Serif-Web-Regular.ttf",
            "PT_Serif-Web-Bold.ttf",
            "PT_Serif-Web-Italic.ttf",
            "PT_Serif-Web-BoldItalic.ttf"
    );
    static final List<Font> LOADED_FONTS = new ArrayList<>();
    static final String FONT = loadFonts();
    static final String[] ROMAN = {
            "0",
            "I",
            "II",
            "III",
            "IV",
            "V",
            "VI",
            "VII",
            "VIII",
            "IX",
            "X",
            "XI",
            "XII",
            "XIII",
            "XIV",
            "XV",
            "XVI",
            "XVII",
            "XVIII",
            "XIX",
            "XX",
            "XXI",
    };
    static final String HEX_GOLD = "#e6c36a";
    static final String HEX_TEAL = "#59e0d2";
    static final String HEX_EMBER = "#ff9a4d";
    static final String HEX_STEEL = "#bfe9f2";
    static final String HEX_FFD166 = "#ffd166";
    static final String HEX_FFE6A6 = "#ffe6a6";
    static final String HEX_F0E6D2 = "#f0e6d2";
    static final String HEX_3A2233 = "#3a2233";
    static final String HEX_FFD9E2 = "#ffd9e2";
    static final String HEX_2A1A33 = "#2a1a33";
    static final String HEX_E7B85C = "#e7b85c";
    static final String HEX_F0C878 = "#f0c878";
    static final String HEX_5A3324 = "#5a3324";
    static final String HEX_59507A = "#59507a";
    static final String HEX_6B4A2F = "#6b4a2f";
    static final String HEX_C3CADE = "#c3cade";
    static final String HEX_FFE08A = "#ffe08a";
    static final String HEX_2A1424 = "#2a1424";
    static final String HEX_FFF3C4 = "#fff3c4";
    static final String HEX_E0A537 = "#e0a537";
    static final String HEX_3FB3AD = "#3fb3ad";
    static final String HEX_7F9BD6 = "#7f9bd6";
    static final String HEX_A9C8FF = "#a9c8ff";
    static final Color IVORY = Color.web("#f4ecd8");
    static final Color SKIN = Color.web("#f0c8a0");
    static final Color TEAL = Color.web(HEX_TEAL);
    static final Color VIOLET = Color.web("#9b7bff");
    static final Color EMBER = Color.web(HEX_EMBER);
    static final Color CRIMSON = Color.web("#c94b63");
    static final Color EMERALD = Color.web("#6fd39a");
    static final Color STEEL = Color.web(HEX_STEEL);
    static final Color[] MAJOR_ACCENT = {
            Color.web(HEX_FFD166), // 0 Fool
            Color.web(HEX_TEAL), // I Magician
            Color.web("#8f9bff"), // II High Priestess
            Color.web("#ffb36b"), // III Empress
            Color.web(HEX_GOLD), // IV Emperor
            Color.web("#d9a94f"), // V Hierophant
            Color.web("#ff8fa3"), // VI Lovers
            Color.web(HEX_STEEL), // VII Chariot
            Color.web("#ffc857"), // VIII Strength
            Color.web("#9fb7ff"), // IX Hermit
            Color.web(HEX_GOLD), // X Wheel
            Color.web("#b79cff"), // XI Justice
            Color.web("#7fe3d4"), // XII Hanged Man
            Color.web("#b9c7e8"), // XIII Death
            Color.web("#7fe3d4"), // XIV Temperance
            Color.web("#e0607a"), // XV Devil
            Color.web(HEX_EMBER), // XVI Tower
            Color.web(HEX_TEAL), // XVII Star
            Color.web("#8f9bff"), // XVIII Moon
            Color.web(HEX_FFD166), // XIX Sun
            Color.web("#ffe0a3"), // XX Judgement
            Color.web("#6fd39a"), // XXI World
    };

    private TarotCardRenderer() {
    }

    static String loadFonts() {
        for (String fileName : FONT_FILES) {
            try (InputStream stream = TarotCardRenderer.class.getResourceAsStream(FONT_DIR + fileName)) {
                if (stream != null) {
                    LOADED_FONTS.add(Font.loadFont(stream, 12.0));
                }
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось загрузить шрифт " + fileName, e);
            }
        }
        return "PT Serif";
    }

    // =====================================================================
    //  Публичный рендер
    // =====================================================================
    public static Image render(Card card, double pixelW, double pixelH) {
        int pw = Math.max(8, (int) Math.round(pixelW));
        int ph = Math.max(8, (int) Math.round(pixelH));
        Canvas canvas = new Canvas(pw, ph);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.scale(pw / CARD_W, ph / CARD_H);
        gc.setFillRule(FillRule.NON_ZERO);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        drawCard(gc, card);
        return snapshot(canvas);
    }

    public static Image renderBack(double pixelW, double pixelH) {
        int pw = Math.max(8, (int) Math.round(pixelW));
        int ph = Math.max(8, (int) Math.round(pixelH));
        Canvas canvas = new Canvas(pw, ph);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.scale(pw / CARD_W, ph / CARD_H);
        gc.setFillRule(FillRule.NON_ZERO);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        drawBack(gc);
        return snapshot(canvas);
    }

    static Image snapshot(Canvas canvas) {
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return canvas.snapshot(params, null);
    }

    static void drawCard(GraphicsContext gc, Card card) {
        Color accent = accentFor(card);
        drawBase(gc, accent);
        gc.save();
        // Внутренняя область иллюстрации
        gc.beginPath();
        gc.rect(22, 76, 256, 388);
        gc.closePath();
        gc.clip();
        if (isMajor(card)) {
            MajorArcanaArt.drawMajor(gc, number(card));
        } else if (number(card) <= 10) {
            if (number(card) == 1) {
                MinorArcanaArt.drawAce(gc, suit(card), accent);
            } else {
                MinorArcanaArt.drawPips(gc, suit(card), number(card), accent);
            }
        } else {
            MinorArcanaArt.drawCourt(gc, card, accent);
        }
        gc.restore();
        drawFrameOverlay(gc, card);
    }

    public static Color accentColor(Card card) {
        return accentFor(card);
    }

    static Color accentFor(Card card) {
        if (isMajor(card)) {
            return MAJOR_ACCENT[Math.max(0, Math.min(21, number(card)))];
        }
        return switch (suit(card)) {
            case PENTACLES -> Color.web("#f0c96a");
            case WANDS -> Color.web(HEX_EMBER);
            case CUPS -> Color.web(HEX_TEAL);
            case SWORDS -> Color.web(HEX_A9C8FF);
        };
    }

    // =====================================================================
    //  База, рамка и обложка
    // =====================================================================
    static void drawBase(GraphicsContext gc, Color accent) {
        Paint base = new LinearGradient(
                0,
                0,
                0,
                CARD_H,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#241750")),
                new Stop(0.45, Color.web("#160e36")),
                new Stop(1, Color.web("#0a061a"))
        );
        gc.setFill(base);
        gc.fillRoundRect(0, 0, CARD_W, CARD_H, 22, 22);

        gc.save();
        gc.beginPath();
        roundRectPath(gc, 1, 1, CARD_W - 2, CARD_H - 2, 21);
        gc.closePath();
        gc.clip();
        gc.setFill(
                new RadialGradient(
                        0,
                        0,
                        150,
                        250,
                        230,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, alpha(accent, 0.30)),
                        new Stop(0.55, alpha(accent, 0.10)),
                        new Stop(1, alpha(accent, 0.0))
                )
        );
        gc.fillRect(0, 0, CARD_W, CARD_H);
        // Лёгкая звёздная пыль
        for (int i = 0; i < 26; i++) {
            double x = 16 + (i * 97 % 268);
            double y = 18 + (i * 53 % 484);
            dot(gc, x, y, 0.7 + (i % 3) * 0.35, alpha(accent, 0.16 + 0.04 * (i % 4)));
        }
        gc.restore();
    }

    static void drawFrameOverlay(GraphicsContext gc, Card card) {
        // Тонкая вуаль под верхней и нижней подписью
        gc.setFill(
                new LinearGradient(
                        0,
                        0,
                        0,
                        80,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(9, 5, 22, 0.92)),
                        new Stop(1, Color.rgb(9, 5, 22, 0.0))
                )
        );
        gc.fillRect(12, 12, 276, 68);
        gc.setFill(
                new LinearGradient(
                        0,
                        450,
                        0,
                        508,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(9, 5, 22, 0.0)),
                        new Stop(1, Color.rgb(9, 5, 22, 0.94))
                )
        );
        gc.fillRect(12, 450, 276, 60);
        // Двойная золотая рамка
        strokeRoundRect(gc, 7, 7, CARD_W - 14, CARD_H - 14, 18, 18, gold(0.9), 2.0);
        strokeRoundRect(gc, 14, 14, CARD_W - 28, CARD_H - 28, 12, 12, gold(0.36), 1.0);
        // Уголки
        star(gc, 159, 28, 4, 5.2, 1.3, 0, gold(0.8));
        star(gc, CARD_W - 159, 28, 4, 5.2, 1.3, 0, gold(0.8));
        // Нижняя пара — по бокам от названия, чтобы не накладываться на подпись
        star(gc, 30, 491, 4, 4.5, 1.15, 0, gold(0.8));
        star(gc, CARD_W - 30, 491, 4, 4.5, 1.15, 0, gold(0.8));
        // Боковые ромбики
        diamond(gc, 15, 180, 4, 8, gold(0.55));
        diamond(gc, 15, 340, 4, 8, gold(0.55));
        diamond(gc, CARD_W - 15, 180, 4, 8, gold(0.55));
        diamond(gc, CARD_W - 15, 340, 4, 8, gold(0.55));
        // Верхний разделитель
        line(gc, 44, 68, 118, 68, 1.0, gold(0.45));
        line(gc, 182, 68, 256, 68, 1.0, gold(0.45));
        star(gc, 150, 68, 4, 5.0, 1.2, 0, gold(0.85));
        // Нижний разделитель
        line(gc, 44, 470, 118, 470, 1.0, gold(0.45));
        line(gc, 182, 470, 256, 470, 1.0, gold(0.45));
        star(gc, 150, 470, 4, 5.0, 1.2, 0, gold(0.85));
        // Верхний ранг
        String top = topLabel(card);
        double topSize = court(card) ? 13.0 : 21.0;
        text(gc, top, 150, 47, topSize, FontWeight.BOLD, gold(0.97), 0.10);
        if (!isMajor(card)) {
            // Маленькие значки масти по бокам от ранга
            drawMiniSuit(gc, suit(card), 84, 47, 0.55);
            drawMiniSuit(gc, suit(card), 216, 47, 0.55);
        }
        // Название карты
        String caption = caption(card);
        double size = 15.0;
        while (size > 9.0 && caption.length() * size * 0.70 > 228) {
            size -= 0.5;
        }
        text(gc, caption, 150, 491, size, FontWeight.BOLD, gold(0.97), 0.06);
    }

    static boolean isMajor(Card card) {
        return card instanceof MajorArcana;
    }

    static int number(Card card) {
        return switch (card) {
            case MajorArcana major -> major.number();
            case MinorArcana minor -> minor.rank().ordinal() + 1;
        };
    }

    static Suit suit(Card card) {
        return ((MinorArcana) card).suit();
    }

    static boolean court(Card card) {
        return card instanceof MinorArcana minor && minor.rank().isCourt();
    }

    static int courtRank(Card card) {
        return ((MinorArcana) card).rank().courtIndex();
    }

    static String caption(Card card) {
        String name = TarotCatalog.standard().cardName(card.id());
        if (card instanceof MajorArcana) {
            return name.replaceFirst("^[0-9IVXLC]+\\.\\s*", "").toUpperCase(Locale.ROOT);
        }
        return name.toUpperCase(Locale.ROOT);
    }

    static String topLabel(Card card) {
        if (isMajor(card)) {
            return ROMAN[number(card)];
        }
        if (number(card) <= 10) {
            return number(card) == 1 ? "ТУЗ" : ROMAN[number(card)];
        }
        String name = TarotCatalog.standard().cardName(card.id());
        return name.substring(0, name.indexOf(' ')).toUpperCase(Locale.ROOT);
    }

    static void drawMiniSuit(GraphicsContext gc, Suit suit, double x, double y, double s) {
        switch (suit) {
            case PENTACLES -> pentacleIcon(gc, x, y, 11 * s, s);
            case WANDS -> wandIcon(gc, x, y, 28 * s, -28, s);
            case CUPS -> cupIcon(gc, x, y, 0.8 * s);
            case SWORDS -> swordIcon(gc, x, y, 28 * s, 0, s * 0.9);
        }
    }

    static void drawBack(GraphicsContext gc) {
        gc.setFill(
                new LinearGradient(
                        0,
                        0,
                        0,
                        CARD_H,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2c1a63")),
                        new Stop(0.5, Color.web("#170d3a")),
                        new Stop(1, Color.web("#0b0620"))
                )
        );
        gc.fillRoundRect(0, 0, CARD_W, CARD_H, 22, 22);

        gc.save();
        gc.beginPath();
        roundRectPath(gc, 1, 1, CARD_W - 2, CARD_H - 2, 21);
        gc.closePath();
        gc.clip();
        gc.setFill(
                new RadialGradient(
                        0,
                        0,
                        150,
                        260,
                        190,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, rgba(89, 224, 210, 0.22)),
                        new Stop(0.45, rgba(155, 123, 255, 0.20)),
                        new Stop(1, rgba(10, 6, 26, 0.0))
                )
        );
        gc.fillRect(0, 0, CARD_W, CARD_H);
        // Узор из звёзд и ромбов
        for (int i = 0; i < 40; i++) {
            double x = 18 + (i * 131 % 264);
            double y = 16 + (i * 71 % 488);
            if (i % 4 == 0) {
                diamond(gc, x, y, 4, 7, gold(0.28));
            } else {
                star(gc, x, y, 4, 4.5 + (i % 3), 1.0, 0, gold(0.20 + 0.05 * (i % 3)));
            }
        }
        gc.restore();

        strokeRoundRect(gc, 7, 7, CARD_W - 14, CARD_H - 14, 18, 18, gold(0.9), 2.2);
        strokeRoundRect(gc, 15, 15, CARD_W - 30, CARD_H - 30, 12, 12, gold(0.38), 1.0);
        strokeRoundRect(gc, 24, 24, CARD_W - 48, CARD_H - 48, 8, 8, gold(0.18), 1.0);

        double cx = 150, cy = 260;
        // Мандала: концентрические круги, лучи и полумесяцы
        ring(gc, cx, cy, 112, gold(0.55), 1.6);
        ring(gc, cx, cy, 104, gold(0.25), 1.0);
        ring(gc, cx, cy, 78, gold(0.70), 2.0);
        ring(gc, cx, cy, 70, gold(0.28), 1.0);
        ring(gc, cx, cy, 40, gold(0.45), 1.2);

        for (int i = 0; i < 16; i++) {
            double a = Math.toRadians(i * 22.5);
            double r1 = (i % 2 == 0) ? 82 : 84;
            double r2 = (i % 2 == 0) ? 102 : 98;
            line(
                    gc,
                    cx + Math.cos(a) * r1,
                    cy + Math.sin(a) * r1,
                    cx + Math.cos(a) * r2,
                    cy + Math.sin(a) * r2,
                    (i % 2 == 0) ? 2.0 : 1.2,
                    gold((i % 2 == 0) ? 0.65 : 0.35)
            );
        }
        // Центральная восьмиконечная звезда
        star(gc, cx, cy, 8, 62, 22, 22.5, gold(0.30));
        star(gc, cx, cy, 8, 52, 18, 0, gold(0.75));
        star(gc, cx, cy, 4, 44, 7, 22.5, rgba(89, 224, 210, 0.35));
        ring(gc, cx, cy, 18, gold(0.85), 1.6);
        dot(gc, cx, cy, 6.5, gold(0.95));
        dot(gc, cx, cy, 3.2, Color.web(HEX_TEAL));
        // Полумесяцы сверху и снизу
        crescent(gc, cx, cy - 148, 26, -90, gold(0.85));
        crescent(gc, cx, cy + 148, 26, 90, gold(0.85));
        star(gc, cx, 62, 4, 10, 2.4, 0, gold(0.8));
        star(gc, cx, 458, 4, 10, 2.4, 0, gold(0.8));
        // Углы
        star(gc, 44, 58, 4, 9, 2.2, 0, gold(0.55));
        star(gc, 256, 58, 4, 9, 2.2, 0, gold(0.55));
        star(gc, 44, 462, 4, 9, 2.2, 0, gold(0.55));
        star(gc, 256, 462, 4, 9, 2.2, 0, gold(0.55));
        diamond(gc, 150, 38, 5, 10, gold(0.7));
        diamond(gc, 150, 482, 5, 10, gold(0.7));
    }

    // =====================================================================
    //  Старшие арканы
    // =====================================================================
    // =====================================================================
    //  Символы мастей и мелкие фигуры
    // =====================================================================
    static void pentacleIcon(GraphicsContext gc, double cx, double cy, double r, double detail) {
        glow(gc, cx, cy, r * 1.9, HEX_FFD166, 0.32);
        gc.setFill(
                new RadialGradient(
                        0,
                        0,
                        cx - r * 0.3,
                        cy - r * 0.3,
                        r * 1.4,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web(HEX_FFF3C4)),
                        new Stop(0.55, Color.web(HEX_GOLD)),
                        new Stop(1, Color.web("#9d7333"))
                )
        );
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
        gc.setStroke(gold(0.95));
        gc.setLineWidth(Math.max(1.2, r * 0.075));
        gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
        if (detail > 0.8) {
            gc.setStroke(Color.rgb(120, 84, 28, 0.8));
            gc.setLineWidth(Math.max(1.0, r * 0.055));
            gc.strokeOval(cx - r * 0.8, cy - r * 0.8, r * 1.6, r * 1.6);
            star(gc, cx, cy, 5, r * 0.68, r * 0.28, -90, Color.rgb(92, 62, 18, 0.9));
            for (int i = 0; i < 5; i++) {
                double a = Math.toRadians(i * 72 - 90);
                dot(gc, cx + Math.cos(a) * r * 0.76, cy + Math.sin(a) * r * 0.76, r * 0.065, rgba(89, 224, 210, 0.85));
            }
        } else {
            gc.setStroke(Color.rgb(120, 84, 28, 0.7));
            gc.setLineWidth(Math.max(1.0, r * 0.08));
            star(gc, cx, cy, 5, r * 0.68, r * 0.28, -90, Color.rgb(92, 62, 18, 0.9));
        }
        gc.setFill(rgba(255, 255, 255, 0.55));
        gc.fillOval(cx - r * 0.55, cy - r * 0.6, r * 0.42, r * 0.28);
    }

    static void cupIcon(GraphicsContext gc, double cx, double cy, double s) {
        // s — примерная полуширина чаши; общая высота ~4.2*s
        glow(gc, cx, cy, s * 2.7, HEX_TEAL, 0.26);
        double top = cy - s * 1.45;
        double rimHalf = s;
        double bowlBottom = cy + s * 0.55;
        // Чаша
        gc.setFill(
                new LinearGradient(
                        cx - rimHalf,
                        0,
                        cx + rimHalf,
                        0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9d7333")),
                        new Stop(0.35, Color.web(HEX_FFE6A6)),
                        new Stop(0.65, Color.web(HEX_GOLD)),
                        new Stop(1, Color.web("#8c6428"))
                )
        );
        gc.beginPath();
        gc.moveTo(cx - rimHalf, top);
        gc.bezierCurveTo(cx - rimHalf * 0.9, cy + s * 0.15, cx - rimHalf * 0.42, bowlBottom, cx, bowlBottom
                + s * 0.08);
        gc.bezierCurveTo(cx + rimHalf * 0.42, bowlBottom, cx + rimHalf * 0.9, cy + s * 0.15, cx + rimHalf, top);
        gc.closePath();
        gc.fill();
        // Вода/блик у кромки
        gc.setFill(rgba(89, 224, 210, 0.75));
        gc.fillOval(cx - rimHalf * 0.92, top - s * 0.13, rimHalf * 1.84, s * 0.30);
        gc.setStroke(gold(0.92));
        gc.setLineWidth(Math.max(1.1, s * 0.09));
        gc.strokeOval(cx - rimHalf, top - s * 0.16, rimHalf * 2, s * 0.36);
        // Ножка и подставка
        gc.setStroke(gold(0.9));
        gc.setLineWidth(Math.max(1.6, s * 0.15));
        gc.strokeLine(cx, bowlBottom, cx, bowlBottom + s * 0.55);
        gc.setFill(gold(0.9));
        gc.fillOval(cx - s * 0.65, bowlBottom + s * 0.45, s * 1.3, s * 0.3);
        gc.fillOval(cx - s * 0.25, bowlBottom - s * 0.05, s * 0.5, s * 0.45);
        // Тонкая золотая деталь на чаше
        gc.setStroke(rgba(120, 84, 28, 0.55));
        gc.setLineWidth(Math.max(1.0, s * 0.06));
        gc.strokeArc(cx - rimHalf * 0.62, cy - s * 0.78, rimHalf * 1.24, s * 1.0, 200, 140, ArcType.OPEN);
    }

    static void wandIcon(GraphicsContext gc, double cx, double cy, double len, double angleDeg, double s) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(angleDeg);
        glow(gc, 0, 0, len * 0.62, HEX_EMBER, 0.24);
        double half = len / 2;
        // Древко
        Paint wood = new LinearGradient(
                -s * 4,
                0,
                s * 4,
                0,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#8a5a2b")),
                new Stop(0.4, Color.web("#e2b06a")),
                new Stop(0.65, Color.web("#b47a3c")),
                new Stop(1, Color.web("#6d431f"))
        );
        gc.setStroke(wood);
        gc.setLineWidth(Math.max(3.0, s * 4.6));
        gc.strokeLine(0, -half, 0, half);
        gc.setStroke(rgba(110, 66, 28, 0.55));
        gc.setLineWidth(Math.max(1.0, s * 0.7));
        for (int i = -2; i <= 2; i++) {
            double y = i * half * 0.34;
            gc.strokeLine(-s * 1.6, y - s, s * 1.4, y + s);
        }
        // Листья-ростки
        leaf(gc, -s * 1.5, -half * 0.45, s * 4.2, -150, alpha(EMERALD, 0.9));
        leaf(gc, s * 1.5, -half * 0.15, s * 4.0, 25, alpha(EMERALD, 0.85));
        leaf(gc, -s * 1.4, half * 0.28, s * 3.6, 160, alpha(EMERALD, 0.8));
        leaf(gc, s * 1.4, half * 0.52, s * 3.4, 20, alpha(EMERALD, 0.75));
        // Золотые навершия
        dot(gc, 0, -half, Math.max(2.2, s * 2.1), gold(0.95));
        dot(gc, 0, half, Math.max(2.0, s * 1.8), gold(0.85));
        star(gc, 0, -half - s * 2.2, 4, s * 2.6, s * 0.7, 0, alpha(EMBER, 0.95));
        gc.restore();
    }

    static void swordIcon(GraphicsContext gc, double cx, double cy, double len, double angleDeg, double s) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(angleDeg);
        glow(gc, 0, 0, len * 0.55, HEX_STEEL, 0.24);
        double half = len / 2;
        double bw = Math.max(2.2, s * 3.0);
        // Клинок
        gc.setFill(
                new LinearGradient(
                        -bw,
                        0,
                        bw,
                        0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#7f9fc4")),
                        new Stop(0.45, Color.web("#f4fbff")),
                        new Stop(0.58, Color.web("#cfeaf5")),
                        new Stop(1, Color.web("#6e8bb0"))
                )
        );
        gc.beginPath();
        gc.moveTo(0, -half);
        gc.lineTo(bw, -half + bw * 2.0);
        gc.lineTo(bw * 0.8, half * 0.45);
        gc.lineTo(-bw * 0.8, half * 0.45);
        gc.lineTo(-bw, -half + bw * 2.0);
        gc.closePath();
        gc.fill();
        // Гарда
        line(gc, -bw * 2.6, half * 0.45, bw * 2.6, half * 0.45, Math.max(2.4, s * 2.6), gold(0.95));
        // Рукоять
        gc.setStroke(Color.web("#6d431f"));
        gc.setLineWidth(Math.max(2.4, s * 3.4));
        gc.strokeLine(0, half * 0.45, 0, half * 0.86);
        dot(gc, 0, half * 0.91, Math.max(2.6, s * 3.2), gold(0.98));
        dot(gc, 0, half * 0.91, Math.max(1.0, s * 1.2), TEAL);
        gc.restore();
    }

    static void roundRectPath(GraphicsContext gc, double x, double y, double w, double h, double arc) {
        gc.moveTo(x + arc, y);
        gc.lineTo(x + w - arc, y);
        gc.quadraticCurveTo(x + w, y, x + w, y + arc);
        gc.lineTo(x + w, y + h - arc);
        gc.quadraticCurveTo(x + w, y + h, x + w - arc, y + h);
        gc.lineTo(x + arc, y + h);
        gc.quadraticCurveTo(x, y + h, x, y + h - arc);
        gc.lineTo(x, y + arc);
        gc.quadraticCurveTo(x, y, x + arc, y);
    }

    static void strokeRoundRect(
            GraphicsContext gc,
            double x,
            double y,
            double w,
            double h,
            double aw,
            double ah,
            Color color,
            double lw
    ) {
        gc.setStroke(color);
        gc.setLineWidth(lw);
        gc.strokeRoundRect(x, y, w, h, aw, ah);
    }

    static void ring(GraphicsContext gc, double cx, double cy, double r, Color color, double lw) {
        gc.setStroke(color);
        gc.setLineWidth(lw);
        gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
    }

    static void dot(GraphicsContext gc, double cx, double cy, double r, Color color) {
        gc.setFill(color);
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    static void line(GraphicsContext gc, double x1, double y1, double x2, double y2, double width, Color color) {
        gc.setStroke(color);
        gc.setLineWidth(width);
        gc.strokeLine(x1, y1, x2, y2);
    }

    static void diamond(GraphicsContext gc, double cx, double cy, double w, double h, Color color) {
        gc.setFill(color);
        double[] xs = {cx, cx + w, cx, cx - w};
        double[] ys = {cy - h, cy, cy + h, cy};
        gc.fillPolygon(xs, ys, 4);
    }

    static void star(
            GraphicsContext gc,
            double cx,
            double cy,
            int points,
            double rOuter,
            double rInner,
            double rotDeg,
            Color color
    ) {
        int n = points * 2;
        double[] xs = new double[n];
        double[] ys = new double[n];
        for (int i = 0; i < n; i++) {
            double r = (i % 2 == 0) ? rOuter : rInner;
            double a = Math.toRadians(rotDeg - 90 + i * 180.0 / points);
            xs[i] = cx + Math.cos(a) * r;
            ys[i] = cy + Math.sin(a) * r;
        }
        gc.setFill(color);
        gc.fillPolygon(xs, ys, n);
    }

    static void crescent(GraphicsContext gc, double cx, double cy, double r, double rotDeg, Color color) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(rotDeg);
        gc.setFillRule(FillRule.EVEN_ODD);
        gc.beginPath();
        gc.arc(0, 0, r, r, 0, 360);
        gc.closePath();
        gc.arc(r * 0.42, -r * 0.12, r * 0.86, r * 0.86, 0, 360);
        gc.closePath();
        gc.setFill(color);
        gc.fill();
        gc.setFillRule(FillRule.NON_ZERO);
        gc.restore();
    }

    static void glow(GraphicsContext gc, double cx, double cy, double r, String hex, double a) {
        Color c = Color.web(hex);
        gc.setFill(
                new RadialGradient(
                        0,
                        0,
                        cx,
                        cy,
                        r,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, alpha(c, a)),
                        new Stop(0.5, alpha(c, a * 0.35)),
                        new Stop(1, alpha(c, 0.0))
                )
        );
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    static void wavyLine(
            GraphicsContext gc,
            double x1,
            double y1,
            double x2,
            double y2,
            double amplitude,
            double wavelength,
            Color color,
            double lw
    ) {
        gc.setStroke(color);
        gc.setLineWidth(lw);
        gc.beginPath();
        int steps = Math.max(8, (int) Math.abs(x2 - x1));
        for (int i = 0; i <= steps; i++) {
            double u = i / (double) steps;
            double x = x1 + (x2 - x1) * u;
            double y = y1 + (y2 - y1) * u + Math.sin(u * Math.abs(x2 - x1) / wavelength * Math.PI * 2) * amplitude;
            if (i == 0) {
                gc.moveTo(x, y);
            } else {
                gc.lineTo(x, y);
            }
        }
        gc.stroke();
    }

    static void cloudPuff(GraphicsContext gc, double cx, double cy, double r, Color color) {
        gc.setFill(color);
        gc.fillOval(cx - r, cy - r * 0.55, r * 2, r * 1.1);
        gc.fillOval(cx - r * 0.85, cy - r * 0.85, r * 1.2, r * 1.2);
        gc.fillOval(cx - r * 0.15, cy - r * 1.0, r * 1.3, r * 1.3);
        gc.fillOval(cx + r * 0.35, cy - r * 0.65, r * 0.9, r * 0.95);
    }

    static void leaf(GraphicsContext gc, double cx, double cy, double len, double rotDeg, Color color) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(rotDeg);
        gc.setFill(color);
        gc.beginPath();
        gc.moveTo(0, 0);
        gc.bezierCurveTo(len * 0.25, -len * 0.34, len * 0.72, -len * 0.30, len, 0);
        gc.bezierCurveTo(len * 0.72, len * 0.30, len * 0.25, len * 0.34, 0, 0);
        gc.closePath();
        gc.fill();
        gc.restore();
    }

    static void branch(GraphicsContext gc, double x1, double y1, double x2, double y2, Color color, int leafCount) {
        line(gc, x1, y1, x2, y2, 4, alpha(color, 0.8));
        for (int i = 1; i < leafCount; i++) {
            double u = i / (double) leafCount;
            double x = x1 + (x2 - x1) * u;
            double y = y1 + (y2 - y1) * u;
            double side = (i % 2 == 0) ? 1 : -1;
            leaf(gc, x, y, 16, (x2 > x1 ? -28 : 208) + side * 38, color);
        }
    }

    static void lotus(GraphicsContext gc, double cx, double cy, double s, Color petal, Color center) {
        for (int i = 0; i < 7; i++) {
            double a = -150 + i * 20;
            gc.save();
            gc.translate(cx, cy);
            gc.rotate(a + 90);
            gc.setFill(alpha(petal, 0.85));
            gc.fillOval(-7 * s, -34 * s, 14 * s, 38 * s);
            gc.restore();
        }
        dot(gc, cx, cy - 8 * s, 8 * s, gold(0.95));
        dot(gc, cx, cy - 8 * s, 4 * s, center);
    }

    static void dove(GraphicsContext gc, double cx, double cy, double s, Color color) {
        gc.save();
        gc.translate(cx, cy);
        gc.scale(s, s);
        gc.setFill(color);
        gc.fillOval(-22, -12, 44, 22);
        dot(gc, 18, -14, 9, color);
        // Крыло
        gc.beginPath();
        gc.moveTo(-8, -6);
        gc.quadraticCurveTo(-20, -36, -40, -34);
        gc.quadraticCurveTo(-22, -22, -16, -2);
        gc.closePath();
        gc.fill();
        // Хвост
        gc.beginPath();
        gc.moveTo(-18, -2);
        gc.lineTo(-42, 10);
        gc.lineTo(-34, -6);
        gc.closePath();
        gc.fill();
        dot(gc, 23, -16, 1.8, gold(0.95));
        gc.restore();
    }

    static void crown(GraphicsContext gc, double cx, double cy, double s, Color color, Color jewel, boolean rounded) {
        double[] xs = {
                cx - 30 * s,
                cx - 35 * s,
                cx - 20 * s,
                cx - 14 * s,
                cx - 5 * s,
                cx,
                cx + 5 * s,
                cx + 14 * s,
                cx + 20 * s,
                cx + 35 * s,
                cx + 30 * s,
        };
        double[] ys = {
                cy - 4 * s,
                cy - 17 * s,
                cy - 9 * s,
                cy - 31 * s,
                cy - 10 * s,
                cy - 38 * s,
                cy - 10 * s,
                cy - 31 * s,
                cy - 9 * s,
                cy - 17 * s,
                cy - 4 * s,
        };
        gc.setFill(color);
        gc.fillPolygon(xs, ys, xs.length);
        gc.fillRoundRect(cx - 31 * s, cy - 8 * s, 62 * s, 12 * s, 5 * s, 5 * s);
        if (jewel != null) {
            dot(gc, cx, cy - 2 * s, 3.4 * s, jewel);
            dot(gc, cx - 33 * s, cy - 19 * s, 2.8 * s, jewel);
            dot(gc, cx + 33 * s, cy - 19 * s, 2.8 * s, jewel);
        } else {
            dot(gc, cx, cy - 2 * s, 3.0 * s, Color.web("#b23a56"));
            dot(gc, cx - 33 * s, cy - 19 * s, 2.5 * s, gold(0.95));
            dot(gc, cx + 33 * s, cy - 19 * s, 2.5 * s, gold(0.95));
        }
        dot(gc, cx, cy - 38 * s, 2.8 * s, gold(0.98));
        dot(gc, cx - 14 * s, cy - 32 * s, 2.2 * s, gold(0.98));
        dot(gc, cx + 14 * s, cy - 32 * s, 2.2 * s, gold(0.98));
    }

    static void fillTriangle(GraphicsContext gc, double x1, double y1, double x2, double y2, double x3, double y3) {
        gc.fillPolygon(new double[] {x1, x2, x3}, new double[] {y1, y2, y3}, 3);
    }

    static void mountain(GraphicsContext gc, double[] xs, double[] ys, Color color) {
        gc.setFill(color);
        gc.fillPolygon(xs, ys, xs.length);
    }

    static void flameShape(GraphicsContext gc, double cx, double cy, double w, double h, Color outer, Color inner) {
        gc.setFill(outer);
        gc.beginPath();
        gc.moveTo(cx, cy - h);
        gc.bezierCurveTo(cx + w * 0.75, cy - h * 0.45, cx + w * 0.55, cy, cx, cy);
        gc.bezierCurveTo(cx - w * 0.55, cy, cx - w * 0.75, cy - h * 0.45, cx, cy - h);
        gc.closePath();
        gc.fill();
        gc.setFill(inner);
        gc.beginPath();
        gc.moveTo(cx, cy - h * 0.62);
        gc.bezierCurveTo(cx + w * 0.35, cy - h * 0.28, cx + w * 0.28, cy - h * 0.04, cx, cy - h * 0.04);
        gc.bezierCurveTo(cx - w * 0.28, cy - h * 0.04, cx - w * 0.35, cy - h * 0.28, cx, cy - h * 0.62);
        gc.closePath();
        gc.fill();
    }

    static Color gold(double a) {
        return Color.rgb(230, 195, 106, clamp(a));
    }

    static Color rgba(int r, int g, int b, double a) {
        return Color.rgb(r, g, b, clamp(a));
    }

    static Color alpha(Color c, double a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), clamp(a));
    }

    static Color mix(Color a, Color b, double t) {
        t = clamp(t);
        return new Color(
                a.getRed() + (b.getRed() - a.getRed()) * t,
                a.getGreen() + (b.getGreen() - a.getGreen()) * t,
                a.getBlue() + (b.getBlue() - a.getBlue()) * t,
                a.getOpacity() + (b.getOpacity() - a.getOpacity()) * t
        );
    }

    static String accentHex(Color c) {
        return String.format(
                "#%02x%02x%02x",
                (int) Math.round(clamp(c.getRed()) * 255),
                (int) Math.round(clamp(c.getGreen()) * 255),
                (int) Math.round(clamp(c.getBlue()) * 255)
        );
    }

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static void text(
            GraphicsContext gc,
            String s,
            double x,
            double y,
            double size,
            FontWeight weight,
            Color color,
            double letterSpacingEm
    ) {
        Font font = Font.font(FONT, weight, size);
        gc.setFont(font);
        gc.setTextBaseline(VPos.CENTER);
        gc.setFill(color);
        double tracking = Math.max(0.0, letterSpacingEm) * size;
        if (tracking <= 0.01 || s.length() < 2) {
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText(s, x, y);
            return;
        }
        // Ручная разрядка: Canvas не поддерживает letter-spacing, поэтому рисуем по символу.
        double[] advances = new double[s.length()];
        double total = tracking * (s.length() - 1);
        for (int i = 0; i < s.length(); i++) {
            Text probe = new Text(String.valueOf(s.charAt(i)));
            probe.setFont(font);
            advances[i] = probe.getLayoutBounds().getWidth();
            total += advances[i];
        }
        gc.setTextAlign(TextAlignment.LEFT);
        double pen = x - total / 2.0;
        for (int i = 0; i < s.length(); i++) {
            gc.fillText(String.valueOf(s.charAt(i)), pen, y);
            pen += advances[i] + tracking;
        }
    }
}
