package org.fxstudy.oraclefx.utils.uismoke;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.stage.Window;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;

/**
 * Recorder диалога экспорта для UI-smoke: записывает запросы и возвращает заранее заданный ответ.
 */
public final class ExportChooserRecorder implements TarotControllerDependencies.ExportFileChooser {
    private final List<Request> requests = new ArrayList<>();
    private Optional<Path> response = Optional.empty();

    public record Request(Window owner, String title, String suggestedFileName, String filterDescription) {
        public Request {
            Objects.requireNonNull(owner, "owner");
            Objects.requireNonNull(title, "title");
            Objects.requireNonNull(suggestedFileName, "suggestedFileName");
            Objects.requireNonNull(filterDescription, "filterDescription");
        }
    }

    @Override
    public Optional<Path> chooseSaveTarget(
            Window owner,
            String title,
            String suggestedFileName,
            String filterDescription
    ) {
        requests.add(new Request(owner, title, suggestedFileName, filterDescription));
        return response;
    }

    public void setCancel() {
        response = Optional.empty();
    }

    public void setTarget(Path target) {
        response = Optional.of(Objects.requireNonNull(target, "target"));
    }

    public Request lastRequest() {
        if (requests.isEmpty()) {
            throw new IllegalStateException("Диалог экспорта не вызывался");
        }
        return requests.getLast();
    }
}
