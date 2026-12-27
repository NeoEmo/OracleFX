package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.engine.scene.ScenePalette;

/**
 * Общая брендовая палитра приложения OracleFX: реэкспорт канонических цветов
 * и операций {@link ScenePalette} для UI-слоя.
 */
public final class AppPalette {
    public static final Color GOLD = ScenePalette.GOLD;
    public static final Color TEAL = ScenePalette.TEAL;
    public static final Color PALE_CREAM = ScenePalette.PALE_CREAM;
    public static final Color SOFT_GOLD = ScenePalette.SOFT_GOLD;
    public static final Color VIOLET = ScenePalette.VIOLET;
    public static final Color TEXT_GOLD = ScenePalette.TEXT_GOLD;

    private AppPalette() {
    }

    /**
     * Возвращает цвет с заданной прозрачностью, ограниченной диапазоном 0..1.
     */
    public static Color withAlpha(Color color, double alpha) {
        return ScenePalette.withAlpha(color, alpha);
    }
}
