package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.nio.file.Path;
import javafx.scene.image.WritableImage;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeRunner;

/**
 * Тонкая точка входа UI-smoke: сохраняет CLI-контракт (каталог кадров первым аргументом,
 * exit code и лог ошибок) и делегирует прогон сценариев в {@link UiSmokeRunner}.
 */
public final class UiSmoke {
    private UiSmoke() {
    }

    public static void main(String[] arguments) throws Exception {
        UiSmokeRunner.main(arguments);
    }

    /**
     * Мост к пакетному {@link PngWriter} для harness-пакета {@code utils.uismoke}.
     */
    public static void writeFrame(WritableImage image, Path path) throws IOException {
        PngWriter.write(path, image);
    }
}
