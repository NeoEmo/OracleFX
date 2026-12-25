package org.fxstudy.oraclefx.logic.service.settings;

/**
 * Неизменяемые настройки графики: управление декоративными частицами
 * (мерцание звёзд, фоновые искры Оракула и блёстки переворота карт).
 */
public record GraphicsSettings(boolean particlesEnabled) {
    public static final boolean DEFAULT_PARTICLES_ENABLED = true;

    public static GraphicsSettings defaults() {
        return new GraphicsSettings(DEFAULT_PARTICLES_ENABLED);
    }

    /**
     * Возвращает копию с другим состоянием декоративных частиц.
     */
    public GraphicsSettings withParticlesEnabled(boolean updatedParticlesEnabled) {
        return new GraphicsSettings(updatedParticlesEnabled);
    }
}
