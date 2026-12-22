package org.fxstudy.oraclefx.logic.model.prediction;

/**
 * Тексты Оракула: приветствие, вступление, призывы к выбору карт,
 * подписи позиций и фраза об автоматическом перемешивании.
 */
public record OracleText(
        String welcome,
        String intro,
        String drawPrompt,
        String pastPrompt,
        String presentPrompt,
        String futurePrompt,
        String pastLabel,
        String presentLabel,
        String futureLabel,
        String reshufflePhrase
) {
    public String promptForPosition(SpreadPosition position) {
        return switch (position) {
            case PAST -> pastPrompt;
            case PRESENT -> presentPrompt;
            case FUTURE -> futurePrompt;
        };
    }

    public String labelForPosition(SpreadPosition position) {
        return switch (position) {
            case PAST -> pastLabel;
            case PRESENT -> presentLabel;
            case FUTURE -> futureLabel;
        };
    }
}
