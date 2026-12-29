package org.fxstudy.oraclefx.logic.service.content.internal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoCardMeaning;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoLabels;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdict;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoVerdictTemplate;
import org.fxstudy.oraclefx.logic.service.content.YesNoContent;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeed;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeedLoader;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.storage.ApplicationDataDirectory;

/**
 * Реализация репозитория контента «Да или Нет» на встроенной файловой H2.
 * База создаётся/обновляется из версионированного сида, при повреждении или
 * смене версии контента безопасно пересоздаётся; при невозможности записать
 * файл приложение продолжает работать на валидированном сиде в памяти.
 */
public final class H2YesNoContentRepository implements YesNoContentRepository {
    public static final String DATABASE_FILE_NAME = "content.mv.db";
    public static final String FILE_OVERRIDE_PROPERTY = YesNoContentRepository.FILE_OVERRIDE_PROPERTY;
    public static final int SCHEMA_VERSION = 1;
    private static final String H2_FILE_PREFIX = "jdbc:h2:file:";
    private static final String H2_OPTIONS = ";DB_CLOSE_ON_EXIT=FALSE";
    private static final String H2_USER = "sa";
    private static final String H2_PASSWORD = "";
    private static final String SCHEMA_META_KEY = "schema_version";
    private static final String CONTENT_META_KEY = "content_version";
    private static final String YES_LABEL_KEY = "yes";
    private static final String NO_LABEL_KEY = "no";
    private static final String OUTCOME_LINE_LABEL_KEY = "outcome_line";
    private static final String RECOMMENDATION_LABEL_KEY = "recommendation";
    private static final String META_TABLE = "content_meta";
    private static final String META_KEY_COLUMN = "meta_key";
    private static final String META_VALUE_COLUMN = "meta_value";
    private static final String LABEL_TABLE = "content_label";
    private static final String LABEL_LANGUAGE_COLUMN = "language";
    private static final String LABEL_KEY_COLUMN = "label_key";
    private static final String LABEL_VALUE_COLUMN = "label_value";
    private static final String VERDICT_TABLE = "verdict_template";
    private static final String VERDICT_COLUMN = "verdict";
    private static final String VERDICT_LABEL_COLUMN = "label";
    private static final String TEMPLATE_COLUMN = "template";
    private static final String GLOSSARY_TABLE = "card_glossary";
    private static final String CARD_ID_COLUMN = "card_id";
    private static final String POLARITY_COLUMN = "polarity";
    private static final String YES_1_COLUMN = "yes_1";
    private static final String YES_2_COLUMN = "yes_2";
    private static final String YES_3_COLUMN = "yes_3";
    private static final String NO_1_COLUMN = "no_1";
    private static final String NO_2_COLUMN = "no_2";
    private static final String NO_3_COLUMN = "no_3";
    private static final String REC_1_COLUMN = "rec_1";
    private static final String REC_2_COLUMN = "rec_2";
    private static final String REC_3_COLUMN = "rec_3";
    private static final String TEXT_COLUMN_TYPE = "VARCHAR(4000) NOT NULL";
    private final Path databaseFile;
    private final YesNoSeed seed;
    private final EnumMap<InterfaceLanguage, YesNoContent> cachedContent = new EnumMap<>(InterfaceLanguage.class);
    private boolean initialized;

    public H2YesNoContentRepository(Path databaseFile) {
        this.databaseFile = Objects.requireNonNull(databaseFile, "databaseFile").toAbsolutePath().normalize();
        this.seed = YesNoSeedLoader.loadStandard();
    }

    public static Path defaultDatabaseFile() {
        return ApplicationDataDirectory.resolveFile(FILE_OVERRIDE_PROPERTY, DATABASE_FILE_NAME);
    }

    @Override
    public synchronized YesNoContent content(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        initialize();
        YesNoContent content = cachedContent.get(language);
        if (content == null) {
            throw new IllegalStateException("Нет контента «Да или Нет» для языка " + language);
        }
        return content;
    }

    @Override
    public synchronized void initialize() {
        if (initialized) {
            return;
        }
        try {
            ensureDirectories();
            EnumMap<InterfaceLanguage, YesNoContent> loaded = tryLoadCurrent();
            if (loaded == null) {
                recreateFromSeed();
                loaded = tryLoadCurrent();
                if (loaded == null) {
                    throw new IllegalStateException("Не удалось прочитать пересозданную H2-базу контента");
                }
            }
            cachedContent.clear();
            cachedContent.putAll(loaded);
        } catch (SQLException | IOException exception) {
            AppLog.errorRedacted(
                    AppLog.COMPONENT_CONTENT,
                    "Не удалось инициализировать H2-базу контента «Да или Нет», используется сид",
                    exception
            );
            cachedContent.clear();
            for (InterfaceLanguage language : InterfaceLanguage.values()) {
                cachedContent.put(language, seed.content(language));
            }
        }
        initialized = true;
    }

    public Path databaseFile() {
        return databaseFile;
    }

    private EnumMap<InterfaceLanguage, YesNoContent> tryLoadCurrent() {
        try (Connection connection = openConnection()) {
            Map<String, String> meta = readMeta(connection);
            String storedSchemaVersion = meta.get(SCHEMA_META_KEY);
            String storedContentVersion = meta.get(CONTENT_META_KEY);
            if (!String.valueOf(SCHEMA_VERSION).equals(storedSchemaVersion)
                    || !String.valueOf(seed.contentVersion()).equals(storedContentVersion)) {
                return null;
            }
            EnumMap<InterfaceLanguage, YesNoContent> loaded = new EnumMap<>(InterfaceLanguage.class);
            for (InterfaceLanguage language : InterfaceLanguage.values()) {
                loaded.put(language, readContent(connection, language, seed.contentVersion()));
            }
            return loaded;
        } catch (SQLException exception) {
            return null;
        } catch (RuntimeException exception) {
            AppLog.errorRedacted(
                    AppLog.COMPONENT_CONTENT,
                    "Неожиданная ошибка при чтении H2-базы контента «Да или Нет»",
                    exception
            );
            throw exception;
        }
    }

    private void recreateFromSeed() throws SQLException, IOException {
        deleteDatabaseFiles();
        ensureDirectories();
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                createSchema(connection);
                insertSeed(connection, seed);
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException ignored) {
                    // Откат после ошибки создания схемы не должен скрывать исходную причину.
                }
                throw exception;
            }
        }
    }

    // База — локальный кэш открытого контента, собираемый из ресурсов приложения;
    // парольная защита не требуется, пустой пароль H2 здесь осознанный допуск.
    @SuppressWarnings("java:S2115")
    private Connection openConnection() throws SQLException {
        String url = H2_FILE_PREFIX + databaseBasePath().replace('\\', '/') + H2_OPTIONS;
        return DriverManager.getConnection(url, H2_USER, H2_PASSWORD);
    }

    private String databaseBasePath() {
        String path = databaseFile.toString();
        String suffix = ".mv.db";
        return path.endsWith(suffix) ? path.substring(0, path.length() - suffix.length()) : path;
    }

    private void ensureDirectories() throws IOException {
        Path parent = databaseFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private void deleteDatabaseFiles() throws IOException {
        Path parent = databaseFile.getParent();
        if (parent == null) {
            return;
        }
        String fileName = databaseFile.getFileName().toString();
        String stem =
                fileName.endsWith(".mv.db") ? fileName.substring(0, fileName.length() - ".mv.db".length()) : fileName;
        List<String> candidates = new ArrayList<>(List.of(
                stem + ".mv.db",
                stem + ".trace.db",
                stem + ".lock.db",
                stem + ".mv.db.lock.db",
                stem + ".temp.db",
                stem + ".mv.db.temp"
        ));
        for (String candidate : candidates) {
            deletePath(parent.resolve(candidate));
        }
        deletePath(databaseFile);
    }

    private static void deletePath(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }
        if (Files.isDirectory(path)) {
            try (var paths = Files.walk(path)) {
                for (Path nested : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(nested);
                }
            }
            return;
        }
        Files.deleteIfExists(path);
    }

    private static void createSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(
                    """
                    CREATE TABLE content_meta (
                        meta_key VARCHAR(64) PRIMARY KEY,
                        meta_value VARCHAR(256) NOT NULL
                    )"""
            );
            statement.execute(
                    """
                    CREATE TABLE content_label (
                        language VARCHAR(8) NOT NULL,
                        label_key VARCHAR(32) NOT NULL,
                        label_value VARCHAR(512) NOT NULL,
                        PRIMARY KEY (language, label_key)
                    )"""
            );
            statement.execute(
                    """
                    CREATE TABLE verdict_template (
                        language VARCHAR(8) NOT NULL,
                        verdict VARCHAR(32) NOT NULL,
                        label VARCHAR(256) NOT NULL,
                        template VARCHAR(4000) NOT NULL,
                        PRIMARY KEY (language, verdict)
                    )"""
            );
            statement.execute("""
                    CREATE TABLE card_glossary (
                        language VARCHAR(8) NOT NULL,
                        card_id INT NOT NULL,
                        polarity INT NOT NULL,
                        yes_1 %s, yes_2 %s, yes_3 %s,
                        no_1 %s, no_2 %s, no_3 %s,
                        rec_1 %s, rec_2 %s, rec_3 %s,
                        PRIMARY KEY (language, card_id)
                    )"""
                .formatted(
                        TEXT_COLUMN_TYPE,
                        TEXT_COLUMN_TYPE,
                        TEXT_COLUMN_TYPE,
                        TEXT_COLUMN_TYPE,
                        TEXT_COLUMN_TYPE,
                        TEXT_COLUMN_TYPE,
                        TEXT_COLUMN_TYPE,
                        TEXT_COLUMN_TYPE,
                        TEXT_COLUMN_TYPE
                )
            );
        }
    }

    private static void insertSeed(Connection connection, YesNoSeed seed) throws SQLException {
        try (PreparedStatement metaStatement =
                connection.prepareStatement("INSERT INTO content_meta (meta_key, meta_value) VALUES (?, ?)");
                PreparedStatement labelStatement =
                connection.prepareStatement(
                        "INSERT INTO content_label (language, label_key, label_value) VALUES (?, ?, ?)"
        );
                PreparedStatement verdictStatement = connection.prepareStatement(
                        "INSERT INTO verdict_template (language, verdict, label, template) VALUES (?, ?, ?, ?)"
        );
                PreparedStatement glossaryStatement = connection.prepareStatement(
                        """
                        INSERT INTO card_glossary (
                            language, card_id, polarity,
                            yes_1, yes_2, yes_3,
                            no_1, no_2, no_3,
                            rec_1, rec_2, rec_3
                        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"""
        )
        ) {
            insertMeta(metaStatement, SCHEMA_META_KEY, SCHEMA_VERSION);
            insertMeta(metaStatement, CONTENT_META_KEY, seed.contentVersion());
            for (YesNoContent content : seed.languages().values()) {
                String languageCode = content.language().code();
                YesNoLabels labels = content.labels();
                insertLabel(labelStatement, languageCode, YES_LABEL_KEY, labels.yesLabel());
                insertLabel(labelStatement, languageCode, NO_LABEL_KEY, labels.noLabel());
                insertLabel(labelStatement, languageCode, OUTCOME_LINE_LABEL_KEY, labels.outcomeLineTemplate());
                insertLabel(labelStatement, languageCode, RECOMMENDATION_LABEL_KEY, labels.recommendation());
                for (YesNoVerdictTemplate template : content.verdictTemplates().values()) {
                    verdictStatement.setString(1, languageCode);
                    verdictStatement.setString(2, template.verdict().name());
                    verdictStatement.setString(3, template.label());
                    verdictStatement.setString(4, template.template());
                    verdictStatement.addBatch();
                }
                for (int cardId = 0; cardId < YesNoContent.CARD_COUNT; cardId++) {
                    YesNoCardMeaning meaning = content.meaning(cardId);
                    glossaryStatement.setString(1, languageCode);
                    glossaryStatement.setInt(2, cardId);
                    glossaryStatement.setInt(3, meaning.polarity());
                    setVariants(glossaryStatement, 4, meaning.yesVariants());
                    setVariants(glossaryStatement, 7, meaning.noVariants());
                    setVariants(glossaryStatement, 10, meaning.recommendationVariants());
                    glossaryStatement.addBatch();
                }
            }
            metaStatement.executeBatch();
            labelStatement.executeBatch();
            verdictStatement.executeBatch();
            glossaryStatement.executeBatch();
        }
    }

    private static void insertMeta(PreparedStatement statement, String key, int value) throws SQLException {
        statement.setString(1, key);
        statement.setString(2, String.valueOf(value));
        statement.addBatch();
    }

    private static void insertLabel(PreparedStatement statement, String languageCode, String key, String value)
            throws SQLException {
        statement.setString(1, languageCode);
        statement.setString(2, key);
        statement.setString(3, value);
        statement.addBatch();
    }

    private static void setVariants(PreparedStatement statement, int startIndex, List<String> variants)
            throws SQLException {
        for (int index = 0; index < variants.size(); index++) {
            statement.setString(startIndex + index, variants.get(index));
        }
    }

    private static Map<String, String> readMeta(Connection connection) throws SQLException {
        Map<String, String> meta = new HashMap<>();
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("SELECT meta_key, meta_value FROM content_meta")
        ) {
            while (resultSet.next()) {
                meta.put(resultSet.getString(1), resultSet.getString(2));
            }
        }
        return meta;
    }

    private static YesNoContent readContent(Connection connection, InterfaceLanguage language, int contentVersion)
            throws SQLException {
        String languageCode = language.code();
        Map<String, String> labels = readLabels(connection, languageCode);
        EnumMap<YesNoVerdict, YesNoVerdictTemplate> templates = readTemplates(connection, languageCode);
        Map<Integer, YesNoCardMeaning> cards = readCards(connection, languageCode);
        YesNoLabels contentLabels = new YesNoLabels(
                requiredLabel(labels, YES_LABEL_KEY),
                requiredLabel(labels, NO_LABEL_KEY),
                requiredLabel(labels, OUTCOME_LINE_LABEL_KEY),
                requiredLabel(labels, RECOMMENDATION_LABEL_KEY)
        );
        return new YesNoContent(language, contentVersion, contentLabels, templates, cards);
    }

    private static Map<String, String> readLabels(Connection connection, String languageCode) throws SQLException {
        Map<String, String> labels = new HashMap<>();
        try (PreparedStatement statement =
                connection.prepareStatement("SELECT label_key, label_value FROM content_label WHERE language = ?")) {
            statement.setString(1, languageCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    labels.put(resultSet.getString(1), resultSet.getString(2));
                }
            }
        }
        return labels;
    }

    private static EnumMap<YesNoVerdict, YesNoVerdictTemplate> readTemplates(Connection connection, String languageCode)
            throws SQLException {
        EnumMap<YesNoVerdict, YesNoVerdictTemplate> templates = new EnumMap<>(YesNoVerdict.class);
        try (PreparedStatement statement =
                connection.prepareStatement("SELECT verdict, label, template FROM verdict_template WHERE language = ?")) {
            statement.setString(1, languageCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    YesNoVerdict verdict = YesNoVerdict.valueOf(resultSet.getString(1));
                    templates.put(
                            verdict,
                            new YesNoVerdictTemplate(verdict, resultSet.getString(2), resultSet.getString(3))
                    );
                }
            }
        }
        return templates;
    }

    private static Map<Integer, YesNoCardMeaning> readCards(Connection connection, String languageCode)
            throws SQLException {
        Map<Integer, YesNoCardMeaning> cards = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(
                """
                SELECT card_id, polarity,
                       yes_1, yes_2, yes_3,
                       no_1, no_2, no_3,
                       rec_1, rec_2, rec_3
                FROM card_glossary
                WHERE language = ?"""
        )) {
            statement.setString(1, languageCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int cardId = resultSet.getInt(1);
                    cards.put(
                            cardId,
                            new YesNoCardMeaning(
                                    cardId,
                                    resultSet.getInt(2),
                                    List.of(resultSet.getString(3), resultSet.getString(4), resultSet.getString(5)),
                                    List.of(resultSet.getString(6), resultSet.getString(7), resultSet.getString(8)),
                                    List.of(resultSet.getString(9), resultSet.getString(10), resultSet.getString(11))
                            )
                    );
                }
            }
        }
        return cards;
    }

    private static String requiredLabel(Map<String, String> labels, String key) {
        String value = labels.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("В H2-базе отсутствует подпись «Да или Нет»: " + key);
        }
        return value;
    }
}
