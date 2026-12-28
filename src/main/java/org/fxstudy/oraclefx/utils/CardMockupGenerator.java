package org.fxstudy.oraclefx.utils;

import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.engine.pipe.AssetPipelineCli;

/**
 * Устаревшая точка входа генератора mockup-карт; делегирует в единый пайплайн
 * {@code org.fxstudy.oraclefx.engine.pipe.AssetPipelineCli}, сохраняя прежний
 * позиционный аргумент корня как {@code --root=}.
 */
public final class CardMockupGenerator {
    private CardMockupGenerator() {
    }

    public static void main(String[] arguments) {
        List<String> cliArguments = new ArrayList<>();
        cliArguments.add("mockups");
        for (String argument : arguments) {
            if (argument.startsWith("--")) {
                cliArguments.add(argument);
            } else {
                cliArguments.add("--root=" + argument);
            }
        }
        AssetPipelineCli.main(cliArguments.toArray(String[]::new));
    }
}
