package org.fxstudy.oraclefx.utils;

import java.nio.file.Path;
import java.util.List;

/**
 * Разобранные параметры запуска генератора mockup-карт.
 */
record CardMockupOptions(
        Path inputDirectory,
        Path outputDirectory,
        boolean overwrite,
        boolean textless,
        boolean renderOverview,
        List<Integer> cardIds
) {}
