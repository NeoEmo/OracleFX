package org.fxstudy.oraclefx.logic.service.content.internal;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import org.fxstudy.oraclefx.logic.service.content.YesNoContent;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeed;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeedLoader;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.storage.ApplicationDataDirectory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class H2YesNoContentRepositoryTest {
    private static final YesNoSeed SEED = YesNoSeedLoader.loadStandard();
    @TempDir
    Path tempDir;

    @Test
    void createsFileDatabaseFromSeedAndServesBothLanguages() throws Exception {
        Path databaseFile = tempDir.resolve("content.mv.db");
        YesNoContentRepository repository = YesNoContentRepository.embedded(databaseFile);

        Assertions.assertFalse(Files.exists(databaseFile));
        YesNoContent russian = repository.content(InterfaceLanguage.RU);
        YesNoContent english = repository.content(InterfaceLanguage.EN);

        Assertions.assertTrue(Files.isRegularFile(databaseFile));
        Assertions.assertTrue(Files.size(databaseFile) > 0);
        Assertions.assertEquals(SEED.content(InterfaceLanguage.RU), russian);
        Assertions.assertEquals(SEED.content(InterfaceLanguage.EN), english);
        Assertions.assertSame(russian, repository.content(InterfaceLanguage.RU));
        Assertions.assertThrows(NullPointerException.class, () -> repository.content(null));
    }

    @Test
    void readsExistingValidDatabaseInsteadOfSeed() throws Exception {
        Path databaseFile = tempDir.resolve("content.mv.db");
        YesNoContentRepository.embedded(databaseFile).content(InterfaceLanguage.RU);
        String customText = "Тестовая карта «0. ШУТ»: изменённый вариант для чтения из H2.";
        try (Connection connection = openDatabase(databaseFile);
                Statement statement = connection.createStatement()
        ) {
            statement.executeUpdate("""
                    UPDATE card_glossary
                    SET yes_1 = '%s'
                    WHERE language = 'ru' AND card_id = 0"""
                .formatted(customText)
            );
        }

        YesNoContent reloaded = YesNoContentRepository.embedded(databaseFile).content(InterfaceLanguage.RU);

        Assertions.assertEquals(customText, reloaded.meaning(0).yesVariants().getFirst());
        Assertions.assertNotEquals(SEED.content(InterfaceLanguage.RU), reloaded);
    }

    @Test
    void recreatesMissingCorruptAndEmptyDatabasesFromSeed() throws Exception {
        Path missingFile = tempDir.resolve("missing").resolve("content.mv.db");
        Assertions.assertEquals(
                SEED.content(InterfaceLanguage.RU),
                YesNoContentRepository.embedded(missingFile).content(InterfaceLanguage.RU)
        );
        Assertions.assertTrue(Files.isRegularFile(missingFile));

        Path corruptFile = tempDir.resolve("corrupt").resolve("content.mv.db");
        Files.createDirectories(corruptFile.getParent());
        Files.writeString(corruptFile, "this is not a valid H2 database", StandardCharsets.UTF_8);
        Assertions.assertEquals(
                SEED.content(InterfaceLanguage.EN),
                YesNoContentRepository.embedded(corruptFile).content(InterfaceLanguage.EN)
        );
        Assertions.assertTrue(Files.size(corruptFile) > 100);
        Assertions.assertTrue(YesNoContentRepository
            .embedded(corruptFile)
            .content(InterfaceLanguage.RU)
            .labels()
            .yesLabel()
            .contains("Да")
        );

        Path emptyFile = tempDir.resolve("empty").resolve("content.mv.db");
        Files.createDirectories(emptyFile.getParent());
        Files.writeString(emptyFile, "", StandardCharsets.UTF_8);
        Assertions.assertEquals(
                SEED.content(InterfaceLanguage.RU),
                YesNoContentRepository.embedded(emptyFile).content(InterfaceLanguage.RU)
        );

        Path validThenBroken = tempDir.resolve("broken").resolve("content.mv.db");
        YesNoContentRepository.embedded(validThenBroken).content(InterfaceLanguage.RU);
        byte[] bytes = Files.readAllBytes(validThenBroken);
        for (int index = 0; index < Math.min(64, bytes.length); index++) {
            bytes[index] = (byte) (bytes[index] ^ 0x5A);
        }
        Files.write(validThenBroken, bytes);
        Assertions.assertEquals(
                SEED.content(InterfaceLanguage.RU),
                YesNoContentRepository.embedded(validThenBroken).content(InterfaceLanguage.RU)
        );
    }

    @Test
    void recreatesDatabaseWhenContentOrSchemaVersionChanges() throws Exception {
        Path databaseFile = tempDir.resolve("versioned").resolve("content.mv.db");
        YesNoContentRepository.embedded(databaseFile).content(InterfaceLanguage.RU);
        String staleText = "Устаревший текст карты «0. ШУТ» из старой версии.";
        try (Connection connection = openDatabase(databaseFile);
                Statement statement = connection.createStatement()
        ) {
            statement.executeUpdate("""
                    UPDATE card_glossary
                    SET yes_1 = '%s'
                    WHERE language = 'ru' AND card_id = 0"""
                .formatted(staleText)
            );
            statement.executeUpdate("UPDATE content_meta SET meta_value = '0' WHERE meta_key = 'content_version'");
        }

        YesNoContent afterContentVersionChange =
                YesNoContentRepository.embedded(databaseFile).content(InterfaceLanguage.RU);

        Assertions.assertEquals(SEED.content(InterfaceLanguage.RU), afterContentVersionChange);
        Assertions.assertNotEquals(staleText, afterContentVersionChange.meaning(0).yesVariants().getFirst());
        Assertions.assertEquals(String.valueOf(SEED.contentVersion()), readMeta(databaseFile, "content_version"));

        try (Connection connection = openDatabase(databaseFile);
                Statement statement = connection.createStatement()
        ) {
            statement.executeUpdate(
                    "UPDATE card_glossary SET yes_1 = 'старый текст' WHERE language = 'ru' AND card_id = 0"
            );
            statement.executeUpdate("UPDATE content_meta SET meta_value = '0' WHERE meta_key = 'schema_version'");
        }
        YesNoContent afterSchemaVersionChange =
                YesNoContentRepository.embedded(databaseFile).content(InterfaceLanguage.RU);
        Assertions.assertEquals(SEED.content(InterfaceLanguage.RU), afterSchemaVersionChange);
        Assertions.assertEquals("1", readMeta(databaseFile, "schema_version"));
    }

    @Test
    void unexpectedRuntimeFailurePropagatesWithoutRecreatingDatabase() throws Exception {
        Path databaseFile = tempDir.resolve("unexpected-runtime").resolve("content.mv.db");
        YesNoContentRepository.embedded(databaseFile).content(InterfaceLanguage.RU);
        String sentinel = "UNEXPECTED_VERDICT_VALUE";
        try (Connection connection = openDatabase(databaseFile);
                Statement statement = connection.createStatement()
        ) {
            statement.executeUpdate(("UPDATE verdict_template SET verdict = '%s' WHERE language = 'ru' AND verdict = "
                    + "'YES'")
                .formatted(sentinel)
            );
        }

        YesNoContentRepository repository = YesNoContentRepository.embedded(databaseFile);
        IllegalArgumentException error =
                Assertions.assertThrows(IllegalArgumentException.class, () -> repository.content(InterfaceLanguage.RU));

        Assertions.assertTrue(error.getMessage().contains(sentinel));
        try (Connection connection = openDatabase(databaseFile);
                Statement statement = connection.createStatement();
                ResultSet resultSet =
                statement.executeQuery("SELECT COUNT(*) FROM verdict_template WHERE verdict = '" + sentinel + "'")
        ) {
            Assertions.assertTrue(resultSet.next());
            Assertions.assertEquals(1, resultSet.getInt(1), "неожиданная ошибка не должна пересоздавать базу из сида");
        }
    }

    @Test
    void fallsBackToSeedWhenDatabaseCannotBeCreated() throws Exception {
        Path blocker = tempDir.resolve("not-a-directory");
        Files.writeString(blocker, "file", StandardCharsets.UTF_8);
        Path impossibleDatabase = blocker.resolve("content.mv.db");

        YesNoContentRepository repository = YesNoContentRepository.embedded(impossibleDatabase);

        Assertions.assertEquals(SEED.content(InterfaceLanguage.RU), repository.content(InterfaceLanguage.RU));
        Assertions.assertEquals(SEED.content(InterfaceLanguage.EN), repository.content(InterfaceLanguage.EN));
        Assertions.assertTrue(Files.isRegularFile(blocker));
    }

    @Test
    void defaultDatabaseFileUsesOverrideOrSharedApplicationDataDirectory() {
        String previousContentFile = System.getProperty(H2YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
        try {
            Path customContent = tempDir.resolve("custom").resolve("content.mv.db");
            System.setProperty(H2YesNoContentRepository.FILE_OVERRIDE_PROPERTY, customContent.toString());
            Assertions.assertEquals(customContent, H2YesNoContentRepository.defaultDatabaseFile());

            System.clearProperty(H2YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
            Assertions.assertEquals(
                    ApplicationDataDirectory.resolveFile(
                            H2YesNoContentRepository.FILE_OVERRIDE_PROPERTY,
                            H2YesNoContentRepository.DATABASE_FILE_NAME
                    ),
                    H2YesNoContentRepository.defaultDatabaseFile()
            );
            Assertions.assertEquals(
                    YesNoContentRepository.defaultDatabaseFile(),
                    H2YesNoContentRepository.defaultDatabaseFile()
            );
        } finally {
            restoreProperty(H2YesNoContentRepository.FILE_OVERRIDE_PROPERTY, previousContentFile);
        }
    }

    private Connection openDatabase(Path databaseFile) throws Exception {
        String path = databaseFile.toAbsolutePath().toString().replace('\\', '/');
        String base = path.endsWith(".mv.db") ? path.substring(0, path.length() - ".mv.db".length()) : path;
        return DriverManager.getConnection("jdbc:h2:file:" + base + ";DB_CLOSE_ON_EXIT=FALSE", "sa", "");
    }

    private String readMeta(Path databaseFile, String key) throws Exception {
        try (Connection connection = openDatabase(databaseFile);
                Statement statement = connection.createStatement();
                ResultSet resultSet =
                statement.executeQuery("SELECT meta_value FROM content_meta WHERE meta_key = '" + key + "'")
        ) {
            Assertions.assertTrue(resultSet.next());
            return resultSet.getString(1);
        }
    }

    private static void restoreProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }
}
