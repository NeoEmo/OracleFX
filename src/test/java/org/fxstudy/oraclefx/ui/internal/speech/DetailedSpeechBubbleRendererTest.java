package org.fxstudy.oraclefx.ui.internal.speech;

import java.util.List;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.ui.internal.AppPalette;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DetailedSpeechBubbleRendererTest {
    private static final double WIDTH = 320.0;
    private static final double BODY_HEIGHT = 110.0;

    @Test
    void sparksRespectParticlesToggleAndStayInsideBody() {
        List<DetailedSpeechBubbleRenderer.Spark> enabled = DetailedSpeechBubbleRenderer.sparks(WIDTH, BODY_HEIGHT, true);
        List<DetailedSpeechBubbleRenderer.Spark> repeated =
                DetailedSpeechBubbleRenderer.sparks(WIDTH, BODY_HEIGHT, true);

        Assertions.assertEquals(DetailedSpeechBubbleRenderer.sparkCount(true), enabled.size());
        Assertions.assertFalse(enabled.isEmpty());
        Assertions.assertEquals(enabled, repeated, "искры детерминированы");
        Assertions.assertTrue(
                enabled.stream().anyMatch(DetailedSpeechBubbleRenderer.Spark::cross),
                "среди искр есть четырёхлучевые звёзды"
        );
        Assertions.assertTrue(enabled.stream().anyMatch(spark -> !spark.cross()), "среди искр есть точечные огоньки");
        for (DetailedSpeechBubbleRenderer.Spark spark : enabled) {
            Assertions.assertTrue(spark.x() >= 0.0 && spark.x() <= WIDTH, "искра по X в границах");
            Assertions.assertTrue(spark.y() >= 0.0 && spark.y() <= BODY_HEIGHT, "искра по Y в границах");
            Assertions.assertTrue(spark.radius() > 0.0, "радиус искры положительный");
        }

        Assertions.assertEquals(0, DetailedSpeechBubbleRenderer.sparkCount(false));
        Assertions.assertTrue(
                DetailedSpeechBubbleRenderer.sparks(WIDTH, BODY_HEIGHT, false).isEmpty(),
                "выключенные частицы убирают искры"
        );
        Assertions.assertTrue(
                DetailedSpeechBubbleRenderer.sparks(0.0, 0.0, true).isEmpty(),
                "без размеров Canvas искры не рисуются"
        );
    }

    @Test
    void goldPaletteColorUsesDetailedOracleGoldAndClampsAlpha() {
        Color half = DetailedSpeechBubbleRenderer.gold(0.5);
        Assertions.assertEquals(AppPalette.GOLD.getRed(), half.getRed());
        Assertions.assertEquals(AppPalette.GOLD.getGreen(), half.getGreen());
        Assertions.assertEquals(AppPalette.GOLD.getBlue(), half.getBlue());
        Assertions.assertEquals(0.5, half.getOpacity(), 1.0e-6);

        Assertions.assertEquals(0.0, DetailedSpeechBubbleRenderer.gold(-2.0).getOpacity(), 1.0e-6);
        Assertions.assertEquals(1.0, DetailedSpeechBubbleRenderer.gold(5.0).getOpacity(), 1.0e-6);
    }
}
