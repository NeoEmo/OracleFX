package org.fxstudy.oraclefx.utils;

import org.fxstudy.oraclefx.engine.pipe.AssetPipelineCli;

/**
 * Устаревшая точка входа генератора курсоров; делегирует в единый пайплайн
 * {@code org.fxstudy.oraclefx.engine.pipe.AssetPipelineCli}.
 */
public final class CursorAssetGenerator {
    private CursorAssetGenerator() {
    }

    public static void main(String[] arguments) {
        String[] cliArguments = new String[arguments.length + 1];
        cliArguments[0] = "cursors";
        System.arraycopy(arguments, 0, cliArguments, 1, arguments.length);
        AssetPipelineCli.main(cliArguments);
    }
}
