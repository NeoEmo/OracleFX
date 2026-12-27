package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.random.RandomGenerator;
import org.fxstudy.oraclefx.logic.service.i18n.OracleInteractionSubject;

/**
 * Чистая логика интерактивных реакций: выбор варианта и общий кулдаун
 * повторных кликов. Время и случайность внедряются, поэтому тесты не ждут
 * реальные секунды.
 */
public final class OracleInteractionLogic {
    public static final long DEFAULT_REACTION_COOLDOWN_MILLIS = 1_500L;
    private final LongSupplier clockMillis;
    private final RandomGenerator random;
    private final long reactionCooldownMillis;
    private boolean hasReacted;
    private long lastReactionMillis;

    public OracleInteractionLogic(LongSupplier clockMillis, RandomGenerator random) {
        this(clockMillis, random, DEFAULT_REACTION_COOLDOWN_MILLIS);
    }

    public OracleInteractionLogic(LongSupplier clockMillis, RandomGenerator random, long reactionCooldownMillis) {
        this.clockMillis = Objects.requireNonNull(clockMillis, "clockMillis");
        this.random = Objects.requireNonNull(random, "random");
        if (reactionCooldownMillis <= 0L) {
            throw new IllegalArgumentException("Кулдаун реакции должен быть положительным: " + reactionCooldownMillis);
        }
        this.reactionCooldownMillis = reactionCooldownMillis;
    }

    /**
     * Пытается запустить реакцию на объект с учётом тумблера, блокировок сцены
     * и кулдауна. Отклонённый клик не расходует кулдаун.
     */
    public Optional<OracleReaction> tryReaction(
            OracleInteractionSubject subject,
            boolean interactiveObjectsEnabled,
            boolean blocked,
            int variantCount
    ) {
        Objects.requireNonNull(subject, "subject");
        if (variantCount <= 0) {
            throw new IllegalArgumentException(
                    "Количество вариантов реакции должно быть положительным: " + variantCount
            );
        }
        if (!interactiveObjectsEnabled || blocked || isReactionOnCooldown()) {
            return Optional.empty();
        }
        long nowMillis = clockMillis.getAsLong();
        hasReacted = true;
        lastReactionMillis = nowMillis;
        return Optional.of(new OracleReaction(subject, random.nextInt(variantCount)));
    }

    public boolean isReactionOnCooldown() {
        if (!hasReacted) {
            return false;
        }
        return clockMillis.getAsLong() - lastReactionMillis < reactionCooldownMillis;
    }

    public long reactionCooldownMillis() {
        return reactionCooldownMillis;
    }

    /**
     * Разрешён ли кометный клик по свободному пространству.
     */
    public boolean tryComet(boolean backgroundEventsEnabled, boolean blocked) {
        return backgroundEventsEnabled && !blocked;
    }
}
