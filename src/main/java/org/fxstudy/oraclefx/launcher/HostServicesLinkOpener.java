package org.fxstudy.oraclefx.launcher;

import java.util.Objects;
import javafx.application.HostServices;
import org.fxstudy.oraclefx.logic.service.link.LinkOpener;

/**
 * Открывает внешние ссылки средствами JavaFX {@link HostServices#showDocument(String)}.
 */
public final class HostServicesLinkOpener implements LinkOpener {
    private final HostServices hostServices;

    public HostServicesLinkOpener(HostServices hostServices) {
        this.hostServices = Objects.requireNonNull(hostServices, "hostServices");
    }

    @Override
    public void open(String location) {
        hostServices.showDocument(location);
    }
}
