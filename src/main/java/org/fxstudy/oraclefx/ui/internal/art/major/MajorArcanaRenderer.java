package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;

/**
 * Диспетчер отрисовки старших арканов по номеру карты.
 */
@Deprecated(forRemoval = true)
public final class MajorArcanaRenderer {
    private static final CardArt[] CARD_ILLUSTRATIONS = {
            new FoolArt(),
            new MagicianArt(),
            new PriestessArt(),
            new EmpressArt(),
            new EmperorArt(),
            new HierophantArt(),
            new LoversArt(),
            new ChariotArt(),
            new StrengthArt(),
            new HermitArt(),
            new WheelArt(),
            new JusticeArt(),
            new HangedManArt(),
            new DeathArt(),
            new TemperanceArt(),
            new DevilArt(),
            new TowerArt(),
            new StarArt(),
            new MoonArt(),
            new SunArt(),
            new JudgementArt(),
            new WorldArt(),
    };

    private MajorArcanaRenderer() {
    }

    public static void drawMajorArcana(GraphicsContext graphics, int arcanaNumber) {
        if (arcanaNumber >= 0 && arcanaNumber < CARD_ILLUSTRATIONS.length) {
            CARD_ILLUSTRATIONS[arcanaNumber].draw(graphics);
        }
    }
}
