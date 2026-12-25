package io.github.fhnaumann.providers;

import io.github.fhnaumann.configuration.CanonKey;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.PrinterService;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.ValidatorService;
import io.github.fhnaumann.funcs.printer.UCUMSyntaxPrinter;
import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.persistence.PersistenceProvider;
import io.github.fhnaumann.util.PreciseDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Borrows a connection from the {@link DataSource} for every operation, so it can be used by several threads and dropped
 * connections are replaced (if the {@link DataSource} is a connection pool).
 *
 * @author Felix Naumann
 */
public abstract class JDBCPersistenceProvider implements PersistenceProvider {

    private static final Logger logger = LoggerFactory.getLogger(JDBCPersistenceProvider.class);

    private static final PrinterService printer = new UCUMSyntaxPrinter();

    private final DataSource dataSource;
    protected final String canonicalTableName;
    protected final String validateTableName;

    /**
     * Creates the tables if they don't exist. Existing tables from another ucumate version are dropped and created again.
     *
     * @param dataSource Provides the connections. It is not closed by this provider.
     * @param canonicalTableName The name of the table for canonicalized units, or null to use the default name.
     * @param validateTableName The name of the table for validated units, or null to use the default name.
     */
    protected JDBCPersistenceProvider(DataSource dataSource, String canonicalTableName, String validateTableName) {
        this.dataSource = dataSource;
        this.canonicalTableName = canonicalTableName != null ? canonicalTableName : "ucumate_canonical";
        this.validateTableName = validateTableName != null ? validateTableName : "ucumate_validate";
        prepareTable(this.canonicalTableName, this::createCanonicalTable, getCanonicalUpsertQuery(), stmt -> {
            stmt.setString(1, StorageFormat.MARKER_KEY);
            stmt.setString(2, "");
            stmt.setString(3, "");
            stmt.setString(4, "");
            stmt.setBoolean(5, false);
            stmt.setNull(6, Types.VARCHAR);
            stmt.setNull(7, Types.VARCHAR);
            stmt.setNull(8, Types.VARCHAR);
        });
        prepareTable(this.validateTableName, this::createValidateTable, getValidateUpsertQuery(), stmt -> {
            stmt.setString(1, StorageFormat.MARKER_KEY);
            stmt.setBoolean(2, false);
        });
    }

    private void prepareTable(String tableName, Runnable createTable, String upsertQuery, StatementPreparer marker) {
        createTable.run();
        try {
            if(hasRow("SELECT unit_key FROM " + tableName + " WHERE unit_key = '" + StorageFormat.MARKER_KEY + "'")) {
                return;
            }
            if(hasRow("SELECT unit_key FROM " + tableName)) {
                logger.warn("Deleting all rows in {} because they were stored by another ucumate version. They are calculated again when they are needed.", tableName);
            }
            // the table itself may be outdated as well (i.e. the collation of the keys), so emptying it is not enough
            withConnection(connection -> {
                try (Statement stmt = connection.createStatement()) {
                    return stmt.execute("DROP TABLE IF EXISTS " + tableName);
                }
            });
            createTable.run();
            update(upsertQuery, marker);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to prepare table " + tableName, e);
        }
    }

    private boolean hasRow(String sql) throws SQLException {
        return withConnection(connection -> {
            try (Statement stmt = connection.createStatement()) {
                stmt.setMaxRows(1);
                try (ResultSet rs = stmt.executeQuery(sql)) {
                    return rs.next();
                }
            }
        });
    }

    private void update(String sql, StatementPreparer preparer) throws SQLException {
        withConnection(connection -> {
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                preparer.prepare(stmt);
                return stmt.executeUpdate();
            }
        });
    }

    private <T> T withConnection(ConnectionFunction<T> function) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            T result = function.apply(connection);
            if(!connection.getAutoCommit()) {
                connection.commit();
            }
            return result;
        }
    }

    @FunctionalInterface
    private interface ConnectionFunction<T> {
        T apply(Connection connection) throws SQLException;
    }

    @FunctionalInterface
    private interface StatementPreparer {
        void prepare(PreparedStatement stmt) throws SQLException;
    }

    public abstract void createCanonicalTable();
    public abstract void createValidateTable();
    public abstract String getCanonicalUpsertQuery();
    public abstract String getValidateUpsertQuery();

    /**
     * @param path The SQL file on the classpath.
     * @param tableName Replaces every <code>${table}</code> in the SQL file.
     */
    protected void executeSQLFile(String path, String tableName) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(path)) {
            if (input == null) throw new IllegalStateException("Missing SQL file: " + path);
            String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8).replace("${table}", tableName);
            withConnection(connection -> {
                try (Statement stmt = connection.createStatement()) {
                    return stmt.execute(sql);
                }
            });
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("Failed to execute SQL file: " + path, e);
        }
    }


    @Override
    public void saveCanonical(CanonKey key, Canonicalizer.CanonicalStepResult value) {
        String keyString = key.toStorageKey();
        String canonStep = printer.print(value.term());
        try {
            update(getCanonicalUpsertQuery(), stmt -> {
                stmt.setString(1, keyString);
                stmt.setString(2, value.magnitude().toString());
                stmt.setString(3, value.cfPrefix().toString());
                stmt.setString(4, canonStep);
                stmt.setBoolean(5, value.specialHandlingActive());
                if(value.specialHandlingActive()) {
                    stmt.setString(6, value.specialFunction().name());
                    stmt.setString(7, value.specialFunction().unit());
                    stmt.setString(8, value.specialFunction().value().toString());
                }
                else {
                    stmt.setNull(6, Types.VARCHAR);
                    stmt.setNull(7, Types.VARCHAR);
                    stmt.setNull(8, Types.VARCHAR);
                }
            });
            logger.debug("Saved key={}, canonStep={} to {}.", keyString, canonStep, canonicalTableName);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save canonical data", e);
        }
    }

    @Override
    public Canonicalizer.CanonicalStepResult getCanonical(CanonKey key) {
        String keyString = key.toStorageKey();
        try {
            return withConnection(connection -> {
                try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM " + canonicalTableName + " WHERE unit_key = ?")) {
                    stmt.setString(1, keyString);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if(!rs.next()) {
                            return null;
                        }
                        logger.debug("Read from {}: key={}", canonicalTableName, keyString);
                        return readCanonical(rs, key);
                    }
                }
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load canonical", e);
        }
    }

    private static Canonicalizer.CanonicalStepResult readCanonical(ResultSet rs, CanonKey key) throws SQLException {
        UCUMExpression.Term term = Validator.parseCanonical(rs.getString("term"), key.version());
        PreciseDecimal magnitude = new PreciseDecimal(rs.getString("magnitude"));
        PreciseDecimal cfPrefix = new PreciseDecimal(rs.getString("cfPrefix"));
        boolean special = rs.getBoolean("special");
        UCUMDefinition.UCUMFunction function = null;
        if(special) {
            function = new UCUMDefinition.UCUMFunction(
                    rs.getString("specialName"),
                    new PreciseDecimal(rs.getString("specialValue")),
                    rs.getString("specialUnit")
            );
        }
        return new Canonicalizer.CanonicalStepResult(term, magnitude, cfPrefix, special, function);
    }

    @Override
    public void saveValidated(ValKey key, ValidatorService.ValidationResult value) {
        try {
            update(getValidateUpsertQuery(), stmt -> {
                stmt.setString(1, key.toStorageKey());
                stmt.setBoolean(2, value instanceof ValidatorService.Success);
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save validated data", e);
        }
    }

    @Override
    public Validator.ValidationResult getValidated(ValKey key) {
        try {
            return withConnection(connection -> {
                try (PreparedStatement stmt = connection.prepareStatement("SELECT valid FROM " + validateTableName + " WHERE unit_key = ?")) {
                    stmt.setString(1, key.toStorageKey());
                    try (ResultSet rs = stmt.executeQuery()) {
                        return rs.next() ? readValidated(rs, key) : null;
                    }
                }
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load validated data", e);
        }
    }

    private static Validator.ValidationResult readValidated(ResultSet rs, ValKey key) throws SQLException {
        return rs.getBoolean("valid")
                ? new ValidatorService.ComplexSuccess(Validator.parseByPassChecks(key.expression(), key.version()))
                : new Validator.Failure();
    }

    @Override
    public Map<ValKey, Validator.ValidationResult> getAllValidated() {
        try {
            return loadAll(validateTableName, ValKey::fromStorageKey, JDBCPersistenceProvider::readValidated);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load validation entries", e);
        }
    }

    @Override
    public Map<CanonKey, Canonicalizer.CanonicalStepResult> getAllCanonical() {
        try {
            return loadAll(canonicalTableName, CanonKey::fromStorageKey, JDBCPersistenceProvider::readCanonical);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load canonical entries", e);
        }
    }

    private <K, V> Map<K, V> loadAll(String tableName, Function<String, K> keyParser, RowReader<K, V> rowReader) throws SQLException {
        return withConnection(connection -> {
            Map<K, V> resultMap = new HashMap<>();
            try (PreparedStatement stmt = connection.prepareStatement("SELECT * FROM " + tableName + " WHERE unit_key <> ?")) {
                stmt.setString(1, StorageFormat.MARKER_KEY);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String unitKey = rs.getString("unit_key");
                        try {
                            K key = keyParser.apply(unitKey);
                            resultMap.put(key, rowReader.read(rs, key));
                            logger.debug("Loaded {} from data source into cache.", unitKey);
                        } catch (RuntimeException e) {
                            logger.warn("Skipping row with key={} because it can't be read: {}", unitKey, e.toString());
                        }
                    }
                }
            }
            return resultMap;
        });
    }

    @FunctionalInterface
    private interface RowReader<K, V> {
        V read(ResultSet rs, K key) throws SQLException;
    }

    @Override
    public Stream<Map.Entry<ValKey, ValidatorService.ValidationResult>> getAllValidatedLazy() {
        throw new UnsupportedOperationException("Lazy loading from JDBC not yet supported.");
    }

    /**
     * Does nothing, because the {@link DataSource} may be used by other parts of the application. It has to be closed by whoever
     * created it.
     */
    @Override
    public void close() {
        // No-op
    }
}
