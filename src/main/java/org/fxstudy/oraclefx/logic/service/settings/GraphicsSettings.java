package org.fxstudy.oraclefx.logic.service.settings;

/**
 * Неизменяемые настройки графики: декоративные частицы, видимость магических
 * кнопок и их размер в процентах от базового.
 */
public record GraphicsSettings(boolean particlesEnabled, boolean magicButtonsVisible, int magicButtonsSizePercent) {
    public static final boolean DEFAULT_PARTICLES_ENABLED = true;
    public static final boolean DEFAULT_MAGIC_BUTTONS_VISIBLE = true;
    public static final int MIN_MAGIC_BUTTONS_SIZE_PERCENT = 60;
    public static final int MAX_MAGIC_BUTTONS_SIZE_PERCENT = 140;
    public static final int DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT = 100;

    public GraphicsSettings {
        if (magicButtonsSizePercent < MIN_MAGIC_BUTTONS_SIZE_PERCENT
                || magicButtonsSizePercent > MAX_MAGIC_BUTTONS_SIZE_PERCENT) {
            throw new IllegalArgumentException(
                    "magicButtonsSizePercent must be between "
                    + MIN_MAGIC_BUTTONS_SIZE_PERCENT
                    + " and "
                    + MAX_MAGIC_BUTTONS_SIZE_PERCENT
            );
        }
    }

    public GraphicsSettings(boolean particlesEnabled) {
        this(particlesEnabled, DEFAULT_MAGIC_BUTTONS_VISIBLE, DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT);
    }

    public static GraphicsSettings defaults() {
        return new GraphicsSettings(
                DEFAULT_PARTICLES_ENABLED,
                DEFAULT_MAGIC_BUTTONS_VISIBLE,
                DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT
        );
    }

    /**
     * Возвращает копию с другим состоянием декоративных частиц.
     */
    public GraphicsSettings withParticlesEnabled(boolean updatedParticlesEnabled) {
        return new GraphicsSettings(updatedParticlesEnabled, magicButtonsVisible, magicButtonsSizePercent);
    }

    /**
     * Возвращает копию с другим состоянием видимости магических кнопок.
     */
    public GraphicsSettings withMagicButtonsVisible(boolean updatedMagicButtonsVisible) {
        return new GraphicsSettings(particlesEnabled, updatedMagicButtonsVisible, magicButtonsSizePercent);
    }

    /**
     * Возвращает копию с другим размером магических кнопок в процентах.
     */
    public GraphicsSettings withMagicButtonsSizePercent(int updatedMagicButtonsSizePercent) {
        return new GraphicsSettings(particlesEnabled, magicButtonsVisible, updatedMagicButtonsSizePercent);
    }

    /**
     * Масштаб магических кнопок относительно базового размера.
     */
    public double magicButtonsScale() {
        return magicButtonsSizePercent / (double) DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT;
    }
}
