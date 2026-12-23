package org.fxstudy.oraclefx.logic.service.link;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Открывает внешнюю ссылку через основной opener и при сбое передаёт точный URL в fallback.
 */
public final class ResilientLinkOpener {
    private final LinkOpener primaryOpener;
    private final Consumer<String> fallback;

    public ResilientLinkOpener(LinkOpener primaryOpener, Consumer<String> fallback) {
        this.primaryOpener = Objects.requireNonNull(primaryOpener, "primaryOpener");
        this.fallback = Objects.requireNonNull(fallback, "fallback");
    }

    public void open(ExternalLink link) {
        Objects.requireNonNull(link, "link");
        try {
            primaryOpener.open(link.url());
        } catch (Exception _) {
            fallback.accept(link.url());
        }
    }
}
