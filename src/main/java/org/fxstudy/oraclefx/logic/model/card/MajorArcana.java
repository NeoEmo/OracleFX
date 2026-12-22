package org.fxstudy.oraclefx.logic.model.card;

/**
 * Старший аркан (0–XXI).
 */
public record MajorArcana(int number) implements Card {
    public MajorArcana {
        if (number < 0 || number > 21) {
            throw new IllegalArgumentException("Номер старшего аркана должен быть в диапазоне 0..21: " + number);
        }
    }

    @Override
    public int id() {
        return number;
    }
}
