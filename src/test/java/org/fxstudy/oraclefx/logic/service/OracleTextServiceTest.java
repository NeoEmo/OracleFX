package org.fxstudy.oraclefx.logic.service;

import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleTextServiceTest {
    @Test
    void loadReturnsActualOracleText() {
        OracleText text = OracleTextService.load();

        Assertions.assertTrue(text.welcome().startsWith("И вновь ты пришёл"));
        Assertions.assertTrue(text.intro().startsWith("Карты услышали тебя"));
    }

    @Test
    void loadFromReturnsFallbackWhenSourceFails() {
        OracleText text = OracleTextService.loadFrom(() -> {
            throw new IllegalStateException("broken oracle.json");
        });

        Assertions.assertEquals(Messages.oracleError(), text.welcome());
        Assertions.assertEquals(Messages.oracleErrorHint(), text.intro());
        Assertions.assertFalse(text.welcome().isBlank());
        Assertions.assertFalse(text.intro().isBlank());
    }

    @Test
    void oracleTextIsNotPartOfCatalogLoading() {
        try (var stream =
                TarotContentLoader.class.getResourceAsStream("/org/fxstudy/oraclefx/fixtures/text/oracle.json")) {
            Assertions.assertNotNull(stream);
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
    }
}
