package org.fxstudy.oraclefx.logic.service.i18n;

/**
 * Объект интерактивной сцены Оракула, на который пользователь может нажать
 * и получить короткую локализованную реплику.
 */
public enum OracleInteractionSubject {
    ORACLE("interaction.oracle"),
    CRYSTAL_BALL("interaction.crystalBall"),
    CANDLES_TABLE("interaction.candlesTable"),;
    public static final int VARIANT_COUNT = 3;
    private final String messageKeyPrefix;

    OracleInteractionSubject(String messageKeyPrefix) {
        this.messageKeyPrefix = messageKeyPrefix;
    }

    public String messageKeyPrefix() {
        return messageKeyPrefix;
    }

    /**
     * Проверяет индекс варианта мини-диалога и возвращает его, чтобы индекс
     * нельзя было передать в сообщения или модель вне контрактного диапазона.
     */
    public static int requireValidVariantIndex(int variantIndex) {
        if (variantIndex < 0 || variantIndex >= VARIANT_COUNT) {
            throw new IllegalArgumentException("Недопустимый индекс варианта реакции: " + variantIndex);
        }
        return variantIndex;
    }
}
