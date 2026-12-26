package org.fxstudy.oraclefx.launcher;

/**
 * Выполняет действие на FX-потоке и дожидается результата, если вызов пришёл
 * из фонового потока подготовки запуска.
 */
@FunctionalInterface
interface FxThreadRunner {
    void run(Runnable action) throws Exception;
}
