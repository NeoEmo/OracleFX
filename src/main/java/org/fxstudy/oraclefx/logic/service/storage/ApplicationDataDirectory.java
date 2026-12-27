package org.fxstudy.oraclefx.logic.service.storage;

import java.nio.file.Path;
import java.util.Locale;

/**
 * Единое разрешение пользовательской папки данных приложения для истории
 * гаданий, H2-контента и других локальных файлов. Поддерживает подмену
 * конкретного файла системным свойством, Windows, XDG/Linux, macOS и
 * безопасный fallback в домашнем каталоге.
 */
public final class ApplicationDataDirectory {
    private static final String WINDOWS_APP_DIRECTORY = "OracleFX";
    private static final String LINUX_APP_DIRECTORY = "oraclefx";
    private static final String FALLBACK_APP_DIRECTORY = ".oraclefx";

    private ApplicationDataDirectory() {
    }

    public static Path resolveFile(String propertyKey, String fileName) {
        String propertyOverride = propertyKey == null ? null : System.getProperty(propertyKey);
        return resolveFile(
                propertyOverride,
                fileName,
                System.getProperty("os.name", ""),
                System.getenv("APPDATA"),
                System.getenv("XDG_DATA_HOME"),
                System.getProperty("user.home")
        );
    }

    static Path resolveFile(
            String propertyOverride,
            String fileName,
            String osName,
            String appData,
            String xdgDataHome,
            String userHome
    ) {
        if (propertyOverride != null && !propertyOverride.isBlank()) {
            return Path.of(propertyOverride.trim());
        }
        return resolveDirectory(osName, appData, xdgDataHome, userHome).resolve(fileName);
    }

    static Path resolveDirectory(String osName, String appData, String xdgDataHome, String userHome) {
        String normalizedOs = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        boolean windows = normalizedOs.contains("win");
        if (windows && appData != null && !appData.isBlank()) {
            return Path.of(appData.trim(), WINDOWS_APP_DIRECTORY);
        }
        if (!windows && xdgDataHome != null && !xdgDataHome.isBlank()) {
            return Path.of(xdgDataHome.trim(), LINUX_APP_DIRECTORY);
        }
        if (userHome != null && !userHome.isBlank()) {
            Path home = Path.of(userHome.trim());
            if (!windows && !normalizedOs.contains("mac")) {
                return home.resolve(".local").resolve("share").resolve(LINUX_APP_DIRECTORY);
            }
            return home.resolve(FALLBACK_APP_DIRECTORY);
        }
        return Path.of(FALLBACK_APP_DIRECTORY);
    }
}
