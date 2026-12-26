package org.fxstudy.oraclefx.logic.service.settings;

/**
 * Режим главного окна приложения: максимизировано (по умолчанию), оконные
 * пресеты фиксированного размера или полноэкранный режим.
 */
public enum WindowMode {
    MAXIMIZED("maximized", 0, 0, false),
    WINDOW_1280x720("window-1280x720", 1280, 720, false),
    WINDOW_1600x900("window-1600x900", 1600, 900, false),
    WINDOW_1920x1080("window-1920x1080", 1920, 1080, false),
    FULLSCREEN("fullscreen", 0, 0, true),;
    public static final WindowMode DEFAULT = MAXIMIZED;
    private final String code;
    private final int width;
    private final int height;
    private final boolean fullscreen;

    WindowMode(String code, int width, int height, boolean fullscreen) {
        this.code = code;
        this.width = width;
        this.height = height;
        this.fullscreen = fullscreen;
    }

    public static WindowMode defaultMode() {
        return DEFAULT;
    }

    /**
     * Разбирает сохранённое значение по стабильному коду без учёта регистра и
     * пробелов вокруг. Отсутствующие и повреждённые значения откатываются к
     * {@link #MAXIMIZED}.
     */
    public static WindowMode parse(String storedValue) {
        if (storedValue == null) {
            return DEFAULT;
        }
        String normalizedValue = storedValue.trim();
        if (normalizedValue.isEmpty()) {
            return DEFAULT;
        }
        for (WindowMode mode : values()) {
            if (mode.code.equalsIgnoreCase(normalizedValue) || mode.name().equalsIgnoreCase(normalizedValue)) {
                return mode;
            }
        }
        return DEFAULT;
    }

    /**
     * Стабильный код для сохранения в настройках.
     */
    public String code() {
        return code;
    }

    public String storageValue() {
        return code;
    }

    /**
     * Ширина оконного пресета в пикселях; 0 для режимов без фиксированного размера.
     */
    public int width() {
        return width;
    }

    /**
     * Высота оконного пресета в пикселях; 0 для режимов без фиксированного размера.
     */
    public int height() {
        return height;
    }

    public boolean isFullscreen() {
        return fullscreen;
    }

    public boolean hasPresetSize() {
        return !fullscreen && width > 0 && height > 0;
    }
}
