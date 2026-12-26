package org.fxstudy.oraclefx.utils.uismoke;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Recorder буфера обмена для UI-smoke: сохраняет скопированный текст и умеет имитировать сбой.
 */
public final class ClipboardWriterRecorder implements Consumer<String> {
    private final List<String> texts = new ArrayList<>();
    private boolean shouldFail;

    @Override
    public void accept(String text) {
        if (shouldFail) {
            throw new IllegalStateException("Записывающий буфер обмена недоступен");
        }
        texts.add(Objects.requireNonNull(text, "text"));
    }

    public void setShouldFail(boolean shouldFail) {
        this.shouldFail = shouldFail;
    }

    public List<String> texts() {
        return List.copyOf(texts);
    }
}
