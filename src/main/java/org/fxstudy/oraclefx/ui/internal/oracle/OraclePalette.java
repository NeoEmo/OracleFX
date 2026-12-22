package org.fxstudy.oraclefx.ui.internal.oracle;

import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/**
 * Палитра и градиенты сцены Оракула.
 */
public final class OraclePalette {
    public static final Paint BACKGROUND = new LinearGradient(
            0,
            0,
            0,
            1,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#191033")),
            new Stop(0.55, Color.web("#0e0922")),
            new Stop(1, Color.web("#070411"))
    );
    public static final Paint VIGNETTE = new RadialGradient(
            0,
            0,
            0.5,
            0.5,
            0.86,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(4, 2, 12, 0.0)),
            new Stop(0.62, Color.rgb(4, 2, 12, 0.0)),
            new Stop(1, Color.rgb(4, 2, 12, 0.62))
    );
    public static final Paint HALO = new RadialGradient(
            0,
            0,
            380,
            330,
            360,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(151, 92, 255, 0.34)),
            new Stop(0.45, Color.rgb(92, 61, 190, 0.16)),
            new Stop(1, Color.rgb(30, 15, 70, 0.0))
    );
    public static final Paint CANOPY = new LinearGradient(
            0,
            -10,
            0,
            170,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#32115f")),
            new Stop(0.6, Color.web("#230b49")),
            new Stop(1, Color.web("#170733"))
    );
    public static final Paint CURTAIN = new LinearGradient(
            -260,
            0,
            160,
            0,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#0d0420")),
            new Stop(0.55, Color.web("#1b0838")),
            new Stop(0.8, Color.web("#3d1a72")),
            new Stop(0.93, Color.web("#2a0f55")),
            new Stop(1, Color.web("#15062f"))
    );
    public static final Paint ROBE = new LinearGradient(
            0,
            436,
            0,
            780,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#512291")),
            new Stop(0.5, Color.web("#371468")),
            new Stop(1, Color.web("#1c093e"))
    );
    public static final Paint ROBE_SLEEVE = new LinearGradient(
            0,
            495,
            0,
            625,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#4c1f86")),
            new Stop(1, Color.web("#2a0f52"))
    );
    public static final Paint NECK = new LinearGradient(
            0,
            382,
            0,
            465,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#d79b75")),
            new Stop(0.55, Color.web("#e9b68f")),
            new Stop(1, Color.web("#d0946d"))
    );
    public static final Paint HOOD = new LinearGradient(
            0,
            214,
            0,
            434,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#5d2c9e")),
            new Stop(0.55, Color.web("#3d1876")),
            new Stop(1, Color.web("#260c50"))
    );
    public static final Paint FACE = new RadialGradient(
            0,
            0,
            362,
            310,
            100,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#fbe3c8")),
            new Stop(0.55, Color.web("#f1c8a3")),
            new Stop(1, Color.web("#d79b75"))
    );
    public static final Paint SCARF_FRONT = new LinearGradient(
            286,
            394,
            474,
            510,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#5a2a99")),
            new Stop(0.5, Color.web("#401a7c")),
            new Stop(1, Color.web("#2b0e5c"))
    );
    public static final Paint CLOTH = new LinearGradient(
            0,
            700,
            0,
            850,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#4a2284")),
            new Stop(0.45, Color.web("#331460")),
            new Stop(1, Color.web("#190a36"))
    );
    public static final Paint TABLE_TOP = new LinearGradient(
            0,
            674,
            0,
            726,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#4e2a8a")),
            new Stop(0.5, Color.web("#2a1352")),
            new Stop(1, Color.web("#180a33"))
    );
    public static final Paint BALL_FILL = new RadialGradient(
            0,
            0,
            350,
            592,
            100,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#e8fffb")),
            new Stop(0.16, Color.web("#8df3e6")),
            new Stop(0.45, Color.web("#2e9fae")),
            new Stop(0.75, Color.web("#1b4a8a")),
            new Stop(1, Color.web("#101342"))
    );
    public static final Paint BALL_GLOW = new RadialGradient(
            0,
            0,
            380,
            620,
            150,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(130, 255, 240, 0.8)),
            new Stop(0.35, Color.rgb(75, 205, 220, 0.36)),
            new Stop(1, Color.rgb(40, 90, 200, 0.0))
    );
    public static final Paint CANDLE = new LinearGradient(
            0,
            0,
            1,
            0,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f7ead0")),
            new Stop(0.35, Color.web("#fff4dd")),
            new Stop(0.7, Color.web("#d2b07a")),
            new Stop(1, Color.web("#a8844f"))
    );
    public static final Paint GOLD_SAUCER = new LinearGradient(
            0,
            0,
            0,
            1,
            true,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f3d78b")),
            new Stop(0.55, Color.web("#c59a45")),
            new Stop(1, Color.web("#8a6428"))
    );
    public static final Paint FLAME = new RadialGradient(
            0,
            0,
            0,
            16,
            24,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#fffce0")),
            new Stop(0.3, Color.web("#ffe066")),
            new Stop(0.7, Color.web("#ff9a2e")),
            new Stop(1, Color.rgb(255, 90, 20, 0.85))
    );
    public static final Paint FLAME_GLOW = new RadialGradient(
            0,
            0,
            0,
            0,
            50,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.rgb(255, 190, 80, 0.55)),
            new Stop(0.45, Color.rgb(255, 130, 45, 0.2)),
            new Stop(1, Color.rgb(255, 100, 30, 0.0))
    );
    public static final Paint STAND_TOP = new LinearGradient(
            0,
            670,
            0,
            694,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f3d78b")),
            new Stop(0.5, Color.web("#c79a45")),
            new Stop(1, Color.web("#7e5a22"))
    );

    private OraclePalette() {
    }
}
