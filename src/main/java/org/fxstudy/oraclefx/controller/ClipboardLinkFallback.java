package org.fxstudy.oraclefx.controller;

import java.util.function.Consumer;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

/**
 * Fallback открытия внешней ссылки: копирует точный URL в системный буфер обмена.
 */
final class ClipboardLinkFallback implements Consumer<String> {
    static final ClipboardLinkFallback INSTANCE = new ClipboardLinkFallback();

    private ClipboardLinkFallback() {
    }

    @Override
    public void accept(String location) {
        try {
            ClipboardContent content = new ClipboardContent();
            content.putString(location);
            Clipboard.getSystemClipboard().setContent(content);
        } catch (RuntimeException _) {
            // Fallback недоступен: ошибка открытия ссылки не должна ронять приложение.
        }
    }
}
