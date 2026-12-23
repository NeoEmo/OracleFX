package org.fxstudy.oraclefx.logic.model.spread;

import org.fxstudy.oraclefx.logic.model.prediction.Reading;

/**
 * Собирает итоговое предсказание по завершённому ходу расклада.
 */
@FunctionalInterface
public interface ReadingComposer {
    Reading compose(SpreadSession session);
}
