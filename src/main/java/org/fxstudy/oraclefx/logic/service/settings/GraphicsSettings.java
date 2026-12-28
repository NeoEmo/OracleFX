package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;

/**
 * Неизменяемые настройки графики: декоративные частицы, видимость магических
 * кнопок и их размер в процентах от базового, анимации карт, анимация Оракула,
 * левитация магических кнопок, плавная постраничная прокрутка, вариант
 * отрисовки Оракула, режим окна, интерактивные объекты и фоновые события.
 */
public record GraphicsSettings(
        boolean particlesEnabled,
        boolean magicButtonsVisible,
        int magicButtonsSizePercent,
        boolean cardAnimationsEnabled,
        boolean smoothScrollEnabled,
        boolean oracleAnimationsEnabled,
        boolean magicButtonFloatEnabled,
        OracleVariant oracleVariant,
        WindowMode windowMode,
        boolean interactiveObjectsEnabled,
        boolean backgroundEventsEnabled
) {
    public static final boolean DEFAULT_PARTICLES_ENABLED = true;
    public static final boolean DEFAULT_MAGIC_BUTTONS_VISIBLE = true;
    public static final int MIN_MAGIC_BUTTONS_SIZE_PERCENT = 60;
    public static final int MAX_MAGIC_BUTTONS_SIZE_PERCENT = 140;
    public static final int DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT = 100;
    public static final boolean DEFAULT_CARD_ANIMATIONS_ENABLED = true;
    public static final boolean DEFAULT_SMOOTH_SCROLL_ENABLED = true;
    public static final boolean DEFAULT_ORACLE_ANIMATIONS_ENABLED = true;
    public static final boolean DEFAULT_MAGIC_BUTTON_FLOAT_ENABLED = true;
    public static final OracleVariant DEFAULT_ORACLE_VARIANT = OracleVariant.FAST;
    public static final WindowMode DEFAULT_WINDOW_MODE = WindowMode.MAXIMIZED;
    public static final boolean DEFAULT_INTERACTIVE_OBJECTS_ENABLED = true;
    public static final boolean DEFAULT_BACKGROUND_EVENTS_ENABLED = true;

    public GraphicsSettings {
        Objects.requireNonNull(oracleVariant, "oracleVariant");
        Objects.requireNonNull(windowMode, "windowMode");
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

    public GraphicsSettings(
            boolean particlesEnabled,
            boolean magicButtonsVisible,
            int magicButtonsSizePercent,
            boolean cardAnimationsEnabled,
            boolean smoothScrollEnabled,
            boolean oracleAnimationsEnabled,
            boolean magicButtonFloatEnabled,
            OracleVariant oracleVariant,
            WindowMode windowMode
    ) {
        this(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                DEFAULT_INTERACTIVE_OBJECTS_ENABLED,
                DEFAULT_BACKGROUND_EVENTS_ENABLED
        );
    }

    public GraphicsSettings(
            boolean particlesEnabled,
            boolean magicButtonsVisible,
            int magicButtonsSizePercent,
            boolean cardAnimationsEnabled,
            boolean smoothScrollEnabled,
            boolean oracleAnimationsEnabled,
            boolean magicButtonFloatEnabled,
            OracleVariant oracleVariant
    ) {
        this(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                DEFAULT_WINDOW_MODE
        );
    }

    public GraphicsSettings(
            boolean particlesEnabled,
            boolean magicButtonsVisible,
            int magicButtonsSizePercent,
            boolean cardAnimationsEnabled,
            boolean smoothScrollEnabled,
            boolean oracleAnimationsEnabled,
            boolean magicButtonFloatEnabled
    ) {
        this(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                DEFAULT_ORACLE_VARIANT
        );
    }

    public GraphicsSettings(
            boolean particlesEnabled,
            boolean magicButtonsVisible,
            int magicButtonsSizePercent,
            boolean cardAnimationsEnabled,
            boolean smoothScrollEnabled
    ) {
        this(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                DEFAULT_ORACLE_ANIMATIONS_ENABLED,
                DEFAULT_MAGIC_BUTTON_FLOAT_ENABLED
        );
    }

    public GraphicsSettings(boolean particlesEnabled, boolean magicButtonsVisible, int magicButtonsSizePercent) {
        this(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                DEFAULT_CARD_ANIMATIONS_ENABLED,
                DEFAULT_SMOOTH_SCROLL_ENABLED
        );
    }

    public GraphicsSettings(boolean particlesEnabled) {
        this(particlesEnabled, DEFAULT_MAGIC_BUTTONS_VISIBLE, DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT);
    }

    public static GraphicsSettings defaults() {
        return new GraphicsSettings(
                DEFAULT_PARTICLES_ENABLED,
                DEFAULT_MAGIC_BUTTONS_VISIBLE,
                DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT,
                DEFAULT_CARD_ANIMATIONS_ENABLED,
                DEFAULT_SMOOTH_SCROLL_ENABLED,
                DEFAULT_ORACLE_ANIMATIONS_ENABLED,
                DEFAULT_MAGIC_BUTTON_FLOAT_ENABLED,
                DEFAULT_ORACLE_VARIANT,
                DEFAULT_WINDOW_MODE,
                DEFAULT_INTERACTIVE_OBJECTS_ENABLED,
                DEFAULT_BACKGROUND_EVENTS_ENABLED
        );
    }

    /**
     * Возвращает копию с другим состоянием декоративных частиц.
     */
    public GraphicsSettings withParticlesEnabled(boolean updatedParticlesEnabled) {
        return new GraphicsSettings(
                updatedParticlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим состоянием видимости магических кнопок.
     */
    public GraphicsSettings withMagicButtonsVisible(boolean updatedMagicButtonsVisible) {
        return new GraphicsSettings(
                particlesEnabled,
                updatedMagicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим размером магических кнопок в процентах.
     */
    public GraphicsSettings withMagicButtonsSizePercent(int updatedMagicButtonsSizePercent) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                updatedMagicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим состоянием анимаций карт.
     */
    public GraphicsSettings withCardAnimationsEnabled(boolean updatedCardAnimationsEnabled) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                updatedCardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим состоянием плавной постраничной прокрутки.
     */
    public GraphicsSettings withSmoothScrollEnabled(boolean updatedSmoothScrollEnabled) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                updatedSmoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим состоянием анимации Оракула.
     */
    public GraphicsSettings withOracleAnimationsEnabled(boolean updatedOracleAnimationsEnabled) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                updatedOracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим состоянием левитации магических кнопок.
     */
    public GraphicsSettings withMagicButtonFloatEnabled(boolean updatedMagicButtonFloatEnabled) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                updatedMagicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим вариантом отрисовки Оракула.
     */
    public GraphicsSettings withOracleVariant(OracleVariant updatedOracleVariant) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                updatedOracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим режимом окна.
     */
    public GraphicsSettings withWindowMode(WindowMode updatedWindowMode) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                updatedWindowMode,
                interactiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим состоянием интерактивных объектов сцены.
     */
    public GraphicsSettings withInteractiveObjectsEnabled(boolean updatedInteractiveObjectsEnabled) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                updatedInteractiveObjectsEnabled,
                backgroundEventsEnabled
        );
    }

    /**
     * Возвращает копию с другим состоянием фоновых событий сцены.
     */
    public GraphicsSettings withBackgroundEventsEnabled(boolean updatedBackgroundEventsEnabled) {
        return new GraphicsSettings(
                particlesEnabled,
                magicButtonsVisible,
                magicButtonsSizePercent,
                cardAnimationsEnabled,
                smoothScrollEnabled,
                oracleAnimationsEnabled,
                magicButtonFloatEnabled,
                oracleVariant,
                windowMode,
                interactiveObjectsEnabled,
                updatedBackgroundEventsEnabled
        );
    }

    /**
     * Масштаб магических кнопок относительно базового размера.
     */
    public double magicButtonsScale() {
        return magicButtonsSizePercent / (double) DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT;
    }
}
