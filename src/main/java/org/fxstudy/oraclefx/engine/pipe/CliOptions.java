package org.fxstudy.oraclefx.engine.pipe;

import java.nio.file.Path;
import java.util.List;

/**
 * Разобранные параметры единой CLI-точки входа генерации ассетов.
 */
record CliOptions(List<AssetKind> assets, Path outputDirectory, CardMockupOptions mockupOptions) {}
