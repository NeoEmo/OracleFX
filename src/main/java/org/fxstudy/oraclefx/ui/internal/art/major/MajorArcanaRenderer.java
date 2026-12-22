package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;

/**
 * Диспетчер отрисовки старших арканов по номеру карты.
 */
public final class MajorArcanaRenderer {
    private static final CardArt[] CARDS = {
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

    public static void drawMajor(GraphicsContext graphics, int number) {
        if (number >= 0 && number < CARDS.length) {
            CARDS[number].draw(graphics);
        }
    }
}
