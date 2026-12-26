package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.List;

/**
 * Источник целей магических кнопок для текущего контекста сцены.
 * Вызывается на каждом кадре, чтобы координаты учитывали ресайз и смену состояния.
 */
@FunctionalInterface
public interface MagicTargetProvider {
    List<MagicTarget> targets();
}
