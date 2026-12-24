package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.fxstudy.oraclefx.logic.service.link.LinkOpener;

/**
 * Записывает вызовы открытия ссылок в UI-smoke без запуска браузера и почтового клиента.
 */
public final class LinkOpenerRecorder implements LinkOpener, Consumer<String> {
    private final List<String> openedLocations = new ArrayList<>();
    private final List<String> fallbackLocations = new ArrayList<>();
    private boolean shouldFail;

    @Override
    public void open(String location) throws IOException {
        openedLocations.add(location);
        if (shouldFail) {
            throw new IOException("Simulated link opening failure: " + location);
        }
    }

    @Override
    public void accept(String location) {
        fallbackLocations.add(location);
    }

    public void setShouldFail(boolean shouldFail) {
        this.shouldFail = shouldFail;
    }

    public List<String> openedLocations() {
        return List.copyOf(openedLocations);
    }

    public List<String> fallbackLocations() {
        return List.copyOf(fallbackLocations);
    }
}
