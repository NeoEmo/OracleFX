package org.fxstudy.oraclefx.utils.fullsmoke;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FullSmokeLogValidatorTest {
    private static final String TIMESTAMP = "2026-12-29T12:00:00.000+00:00";

    @Test
    void validCompleteLogPasses(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        Files.writeString(logFile, validLog(), StandardCharsets.UTF_8);

        Assertions.assertDoesNotThrow(() -> FullSmokeLogValidator.validate(
                logFile,
                List.of(new FullSmokeForbiddenFragment("имя пользователя", "ТайныйПользователь7731"))
        ));
    }

    @Test
    void missingLogFileFailsClearly(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("missing.log");

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                missing,
                List.of()
        ));

        Assertions.assertTrue(error.getMessage().contains("не найден"), error.getMessage());
        Assertions.assertTrue(error.getMessage().contains(missing.toString()), error.getMessage());
    }

    @Test
    void emptyLogFileFailsClearly(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        Files.writeString(logFile, "   \n", StandardCharsets.UTF_8);

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                logFile,
                List.of()
        ));

        Assertions.assertTrue(error.getMessage().contains("пуст"), error.getMessage());
    }

    @Test
    void missingStartLineFails(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        String log = validLog()
            .replace(
                    timestamped("INFO ", "[app] Starting OracleFX version=0.15.0, language=ru, os=Windows 11, java=25") + "\n",
                    ""
            );
        Files.writeString(logFile, log, StandardCharsets.UTF_8);

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                logFile,
                List.of()
        ));

        Assertions.assertTrue(error.getMessage().contains("старт приложения"), error.getMessage());
    }

    @Test
    void missingSettingsOrFinishEventIsReported(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        String log = validLog().replace(timestamped("INFO ", "[app] Application finished") + "\n", "");
        Files.writeString(logFile, log, StandardCharsets.UTF_8);

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                logFile,
                List.of()
        ));

        Assertions.assertTrue(error.getMessage().contains("Application finished"), error.getMessage());
    }

    @Test
    void missingSettingsEventIsReported(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        String log =
                validLog()
            .replace(timestamped("INFO ", "[settings] sound.musicTheme=FORTUNE_TELLERS_CHAMBER") + "\n", "");
        Files.writeString(logFile, log, StandardCharsets.UTF_8);

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                logFile,
                List.of()
        ));

        Assertions.assertTrue(error.getMessage().contains("sound"), error.getMessage());
        Assertions.assertTrue(error.getMessage().contains("musicTheme"), error.getMessage());
    }

    @Test
    void malformedSettingsValueIsReported(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        String log = validLog()
            .replace("graphics.oracleVariant=DETAILED", "graphics.oracleVariant=UNKNOWN")
            .replace("graphics.oracleVariant=FAST", "graphics.oracleVariant=UNKNOWN");
        Files.writeString(logFile, log, StandardCharsets.UTF_8);

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                logFile,
                List.of()
        ));

        Assertions.assertTrue(error.getMessage().contains("oracleVariant"), error.getMessage());
    }

    @Test
    void warnAndErrorRecordsWithStacktraceFail(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        String log = validLog()
                + timestamped("WARN ", "[reading] Не удалось завершить гадание")
                + "java.lang.IllegalStateException: boom\n"
                + "\tat Example.method(Example.java:1)\n"
                + timestamped("ERROR", "[history] Не удалось сохранить историю")
                + "java.io.IOException: disk\n";
        Files.writeString(logFile, log, StandardCharsets.UTF_8);

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                logFile,
                List.of()
        ));

        Assertions.assertTrue(error.getMessage().contains("WARN"), error.getMessage());
        Assertions.assertTrue(error.getMessage().contains("ERROR"), error.getMessage());
        Assertions.assertTrue(error.getMessage().contains("Не удалось завершить гадание"), error.getMessage());
    }

    @Test
    void unexpectedStacktraceWithoutWarnHeaderFails(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        Files.writeString(logFile, validLog() + "\tat Example.method(Example.java:1)\n", StandardCharsets.UTF_8);

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                logFile,
                List.of()
        ));

        Assertions.assertTrue(error.getMessage().contains("неожиданные строки"), error.getMessage());
        Assertions.assertTrue(error.getMessage().contains("Example.method"), error.getMessage());
    }

    @Test
    void forbiddenPersonalAndContentDataFails(@TempDir Path tempDir) throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        String log = validLog()
                + timestamped("INFO ", "[settings] debug=ТайныйПользователь7731")
                + timestamped("INFO ", "[settings] debug=" + "СекретныйВопрос-7731: исполнится ли желание?")
                + timestamped("INFO ", "[settings] debug=Предсказание должно молчать")
                + timestamped("INFO ", "[settings] debug=Императрица")
                + timestamped("INFO ", "[settings] debug=OracleFX — 2026-12-29");
        Files.writeString(logFile, log, StandardCharsets.UTF_8);
        List<FullSmokeForbiddenFragment> forbidden = List.of(
                new FullSmokeForbiddenFragment("имя пользователя", "ТайныйПользователь7731"),
                new FullSmokeForbiddenFragment("текст вопроса", "СекретныйВопрос-7731: исполнится ли желание?"),
                new FullSmokeForbiddenFragment("фрагмент предсказания", "Предсказание должно молчать"),
                new FullSmokeForbiddenFragment("название карты", "Императрица"),
                new FullSmokeForbiddenFragment("содержимое буфера обмена", "OracleFX — 2026-12-29")
        );

        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> FullSmokeLogValidator.validate(
                logFile,
                forbidden
        ));

        Assertions.assertTrue(error.getMessage().contains("запрещённые данные"), error.getMessage());
        for (String label :
                List.of(
                        "имя пользователя",
                        "текст вопроса",
                        "фрагмент предсказания",
                        "название карты",
                        "содержимое буфера обмена"
        )) {
            Assertions.assertTrue(
                    error.getMessage().contains(label),
                    "В ошибке нет метки «" + label + "»: " + error.getMessage()
            );
        }
        Assertions.assertFalse(
                error.getMessage().contains("ТайныйПользователь7731"),
                "Сообщение об ошибке не должно повторять приватное значение"
        );
    }

    private static String validLog() {
        List<String> lines = new ArrayList<>();
        lines.add(timestamped("INFO ", "[app] Starting OracleFX version=0.15.0, language=ru, os=Windows 11, java=25"));
        lines.add(timestamped("INFO ", "[settings] sound.musicTheme=FORTUNE_TELLERS_CHAMBER"));
        lines.add(timestamped("INFO ", "[settings] sound.musicVolumePercent=55"));
        lines.add(timestamped("INFO ", "[settings] sound.sfxVolumePercent=45"));
        lines.add(timestamped("INFO ", "[settings] sound.muted=true"));
        lines.add(timestamped("INFO ", "[settings] sound.muted=false"));
        lines.add(timestamped("INFO ", "[settings] sound.oracleSpeechEnabled=false"));
        lines.add(timestamped("INFO ", "[settings] sound.oracleSpeechEnabled=true"));
        lines.add(timestamped("INFO ", "[settings] graphics.particlesEnabled=false"));
        lines.add(timestamped("INFO ", "[settings] graphics.cardAnimationsEnabled=false"));
        lines.add(timestamped("INFO ", "[settings] graphics.oracleAnimationsEnabled=false"));
        lines.add(timestamped("INFO ", "[settings] graphics.magicButtonFloatEnabled=false"));
        lines.add(timestamped("INFO ", "[settings] graphics.smoothScrollEnabled=false"));
        lines.add(timestamped("INFO ", "[settings] graphics.interactiveObjectsEnabled=false"));
        lines.add(timestamped("INFO ", "[settings] graphics.backgroundEventsEnabled=false"));
        lines.add(timestamped("INFO ", "[settings] graphics.oracleVariant=DETAILED"));
        lines.add(timestamped("INFO ", "[settings] graphics.oracleVariant=FAST"));
        lines.add(timestamped("INFO ", "[settings] graphics.windowMode=WINDOW_1280x720"));
        lines.add(timestamped("INFO ", "[settings] graphics.magicButtonsVisible=false"));
        lines.add(timestamped("INFO ", "[settings] graphics.magicButtonsVisible=true"));
        lines.add(timestamped("INFO ", "[settings] graphics.magicButtonsSizePercent=125"));
        lines.add(timestamped("INFO ", "[settings] key.bindings=MAGIC_SLOT_1=Q"));
        lines.add(timestamped("INFO ", "[settings] language=en"));
        lines.add(timestamped("INFO ", "[settings] language=ru"));
        lines.add(timestamped("INFO ", "[settings] application.typingFrameMillis=20"));
        lines.add(timestamped("INFO ", "[settings] application.typingFrameMillis=10"));
        lines.add(timestamped("INFO ", "[settings] application.readingButtonBinding[3]=yes_no/MAJOR_ARCANA"));
        lines.add(timestamped("INFO ", "[settings] application.userName changed"));
        lines.add(timestamped("INFO ", "[settings] application.activeDeck=MAJOR_ARCANA"));
        lines.add(timestamped("INFO ", "[settings] application.activeDeck=FULL"));
        lines.add(timestamped("INFO ", "[app] Application finished"));
        return String.join("\n", lines) + "\n";
    }

    private static String timestamped(String level, String message) {
        return TIMESTAMP + " " + level + " " + message;
    }
}
