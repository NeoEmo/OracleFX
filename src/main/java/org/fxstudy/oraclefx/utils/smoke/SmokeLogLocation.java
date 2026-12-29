package org.fxstudy.oraclefx.utils.smoke;

/**
 * Где размещается изолированный лог smoke-прогона относительно каталога
 * результатов: внутри удаляемого каталога данных или рядом с ним, чтобы лог
 * оставался на диске после очистки.
 */
public enum SmokeLogLocation {
    DATA_DIRECTORY,
    OUTPUT_DIRECTORY,
}
