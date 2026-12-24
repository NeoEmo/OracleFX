package org.fxstudy.oraclefx.logic.service.link;

/**
 * Абстракция открытия внешней ссылки. В приложении реализуется через JavaFX HostServices,
 * в UI-smoke — записывающей реализацией без запуска браузера.
 */
@FunctionalInterface
public interface LinkOpener {
    void open(String location) throws Exception;
}
