package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.List;
import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.fxstudy.oraclefx.ui.internal.AppPalette;
import org.fxstudy.oraclefx.ui.internal.art.CardFonts;

/**
 * Рисует парящие золотые круглые магические кнопки с символом назначенной
 * клавиши. Новые PNG-ассеты не используются: только Canvas и бандленный PT Serif.
 */
final class MagicButtonRenderer {
    private static final double GLOW_RADIUS_SCALE = 2.15;
    private static final double BORDER_WIDTH = 2.0;
    private static final double HIGHLIGHT_WIDTH = 1.0;
    private static final double SHORT_SYMBOL_FONT_SIZE = 15.0;
    private static final double LONG_SYMBOL_FONT_SIZE = 11.5;
    private static final int SHORT_SYMBOL_MAX_LENGTH = 2;
    private static final double MAX_TEXT_WIDTH = 29.0;
    private static final double TEXT_BASELINE_OFFSET = 1.0;
    private static final double PRESSED_OFFSET = 1.5;
    private static final double GRADIENT_MID_STOP = 0.55;
    private static final Color DARK_GOLD = Color.web("#8a5f1f");
    private static final Color DARK_PLUM_TEXT = Color.web("#2a124f");
    private static final Color TRANSPARENT_GOLD = AppPalette.withAlpha(AppPalette.GOLD, 0.0);
    private static final Color GLOW_GOLD = AppPalette.withAlpha(AppPalette.GOLD, 0.30);
    private static final Color SOFT_GLOW_GOLD = AppPalette.withAlpha(AppPalette.GOLD, 0.14);
    private static final Color INNER_HIGHLIGHT = AppPalette.withAlpha(AppPalette.PALE_CREAM, 0.55);

    private MagicButtonRenderer() {
    }

    static void paint(GraphicsContext graphics, double width, double height, List<MagicButtonVisual> buttons) {
        if (width <= 0.0 || height <= 0.0) {
            return;
        }
        graphics.clearRect(0.0, 0.0, width, height);
        for (MagicButtonVisual button : buttons) {
            paintButton(graphics, button);
        }
    }

    private static void paintButton(GraphicsContext graphics, MagicButtonVisual button) {
        double scale = button.scale();
        double radius = MagicButtonLayout.buttonRadius(scale);
        double centerX = button.center().getX();
        double centerY = button.center().getY() + (button.pressed() ? PRESSED_OFFSET * scale : 0.0);
        paintGlow(graphics, centerX, centerY, radius);
        paintBody(graphics, centerX, centerY, radius, scale, button.pressed());
        paintSymbol(graphics, button.symbol(), centerX, centerY, scale);
    }

    private static void paintGlow(GraphicsContext graphics, double centerX, double centerY, double radius) {
        double glowRadius = radius * GLOW_RADIUS_SCALE;
        RadialGradient glow = new RadialGradient(
                0.0,
                0.0,
                centerX,
                centerY,
                glowRadius,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0.0, GLOW_GOLD),
                new Stop(GRADIENT_MID_STOP, SOFT_GLOW_GOLD),
                new Stop(1.0, TRANSPARENT_GOLD)
        );
        graphics.setFill(glow);
        graphics.fillOval(centerX - glowRadius, centerY - glowRadius, glowRadius * 2.0, glowRadius * 2.0);
    }

    private static void paintBody(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            double scale,
            boolean pressed
    ) {
        Point2D lightOffset = new Point2D(-radius * 0.28, -radius * 0.32);
        Color topColor = pressed ? AppPalette.SOFT_GOLD : AppPalette.PALE_CREAM;
        Color bottomColor = pressed ? DARK_GOLD : AppPalette.GOLD;
        RadialGradient body = new RadialGradient(
                0.0,
                0.0,
                centerX + lightOffset.getX(),
                centerY + lightOffset.getY(),
                radius * 1.45,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0.0, topColor),
                new Stop(GRADIENT_MID_STOP, bottomColor),
                new Stop(1.0, DARK_GOLD)
        );
        graphics.setFill(body);
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);

        graphics.setStroke(AppPalette.SOFT_GOLD);
        graphics.setLineWidth(BORDER_WIDTH * scale);
        graphics.strokeOval(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);

        double innerRadius = radius - BORDER_WIDTH * scale * 1.35;
        graphics.setStroke(INNER_HIGHLIGHT);
        graphics.setLineWidth(HIGHLIGHT_WIDTH * scale);
        graphics.strokeOval(centerX - innerRadius, centerY - innerRadius, innerRadius * 2.0, innerRadius * 2.0);
    }

    private static void paintSymbol(
            GraphicsContext graphics,
            String symbol,
            double centerX,
            double centerY,
            double scale
    ) {
        double baseFontSize =
                symbol.length() <= SHORT_SYMBOL_MAX_LENGTH ? SHORT_SYMBOL_FONT_SIZE : LONG_SYMBOL_FONT_SIZE;
        Font font = Font.font(CardFonts.CARD_FONT_FAMILY, FontWeight.BOLD, baseFontSize * scale);
        graphics.setFont(font);
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setTextBaseline(VPos.CENTER);
        graphics.setFill(DARK_PLUM_TEXT);
        graphics.fillText(symbol, centerX, centerY + TEXT_BASELINE_OFFSET * scale, MAX_TEXT_WIDTH * scale);
    }
}
