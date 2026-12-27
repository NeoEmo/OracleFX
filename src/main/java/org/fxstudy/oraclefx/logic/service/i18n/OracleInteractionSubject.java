package org.fxstudy.oraclefx.logic.service.i18n;

/**
 * Объект интерактивной сцены Оракула, на который пользователь может нажать
 * и получить короткую локализованную реплику.
 */
public enum OracleInteractionSubject {
    ORACLE("interaction.oracle"),
    CRYSTAL_BALL("interaction.crystalBall"),
    CANDLES_TABLE("interaction.candlesTable"),;
    private final String messageKeyPrefix;

    OracleInteractionSubject(String messageKeyPrefix) {
        this.messageKeyPrefix = messageKeyPrefix;
    }

    public String messageKeyPrefix() {
        return messageKeyPrefix;
    }
}
