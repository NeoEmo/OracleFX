package org.fxstudy.oraclefx.ui.internal.art;

import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.ui.internal.AppPalette;

/**
 * Палитра карт и операции смешивания цветов.
 */
public final class CardPalette {
    public static final Color GOLD = AppPalette.GOLD;
    public static final Color TEAL = AppPalette.TEAL;
    public static final Color EMBER = Color.web("#ff9a4d");
    public static final Color STEEL = Color.web("#bfe9f2");
    public static final Color BRIGHT_GOLD = Color.web("#ffd166");
    public static final Color SOFT_GOLD = AppPalette.SOFT_GOLD;
    public static final Color CREAM = Color.web("#f0e6d2");
    public static final Color DARK_PLUM = Color.web("#3a2233");
    public static final Color PALE_PINK = Color.web("#ffd9e2");
    public static final Color DEEP_PLUM = Color.web("#2a1a33");
    public static final Color WARM_GOLD = Color.web("#e7b85c");
    public static final Color HONEY_GOLD = Color.web("#f0c878");
    public static final Color DARK_BRONZE = Color.web("#5a3324");
    public static final Color MUTED_VIOLET = Color.web("#59507a");
    public static final Color DARK_BROWN = Color.web("#6b4a2f");
    public static final Color SILVER_LAVENDER = Color.web("#c3cade");
    public static final Color GLOW_YELLOW = Color.web("#ffe08a");
    public static final Color DARK_WINE = Color.web("#2a1424");
    public static final Color PALE_CREAM = AppPalette.PALE_CREAM;
    public static final Color AMBER = Color.web("#e0a537");
    public static final Color SEA_GREEN = Color.web("#3fb3ad");
    public static final Color BLUE_VIOLET = Color.web("#7f9bd6");
    public static final Color PERIWINKLE = Color.web("#a9c8ff");
    public static final Color PENTACLE_GOLD = Color.web("#f0c96a");
    public static final Color IVORY = Color.web("#f4ecd8");
    public static final Color SKIN = Color.web("#f0c8a0");
    public static final Color VIOLET = AppPalette.VIOLET;
    public static final Color CRIMSON = Color.web("#c94b63");
    public static final Color EMERALD = Color.web("#6fd39a");
    public static final Color[] MAJOR_ARCANA_ACCENTS = {
            BRIGHT_GOLD, // 0 Шут
            TEAL, // I Маг
            Color.web("#8f9bff"), // II Жрица
            Color.web("#ffb36b"), // III Императрица
            GOLD, // IV Император
            Color.web("#d9a94f"), // V Иерофант
            Color.web("#ff8fa3"), // VI Влюблённые
            STEEL, // VII Колесница
            Color.web("#ffc857"), // VIII Сила
            Color.web("#9fb7ff"), // IX Отшельник
            GOLD, // X Колесо Фортуны
            Color.web("#b79cff"), // XI Справедливость
            Color.web("#7fe3d4"), // XII Повешенный
            Color.web("#b9c7e8"), // XIII Смерть
            Color.web("#7fe3d4"), // XIV Умеренность
            Color.web("#e0607a"), // XV Дьявол
            EMBER, // XVI Башня
            TEAL, // XVII Звезда
            Color.web("#8f9bff"), // XVIII Луна
            BRIGHT_GOLD, // XIX Солнце
            Color.web("#ffe0a3"), // XX Суд
            EMERALD, // XXI Мир
    };

    private CardPalette() {
    }

    public static Color goldColor(double alpha) {
        return AppPalette.withAlpha(GOLD, alpha);
    }

    public static Color rgbaColor(int red, int green, int blue, double alpha) {
        return Color.rgb(red, green, blue, clampColorValue(alpha));
    }

    public static Color withAlpha(Color color, double alpha) {
        return AppPalette.withAlpha(color, alpha);
    }

    public static Color mixColors(Color firstColor, Color secondColor, double mixAmount) {
        double clampedAmount = clampColorValue(mixAmount);
        return new Color(
                firstColor.getRed() + (secondColor.getRed() - firstColor.getRed()) * clampedAmount,
                firstColor.getGreen() + (secondColor.getGreen() - firstColor.getGreen()) * clampedAmount,
                firstColor.getBlue() + (secondColor.getBlue() - firstColor.getBlue()) * clampedAmount,
                firstColor.getOpacity() + (secondColor.getOpacity() - firstColor.getOpacity()) * clampedAmount
        );
    }

    private static double clampColorValue(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
