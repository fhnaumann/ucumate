package io.github.fhnaumann;

import io.github.fhnaumann.configuration.CanonKey;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.providers.JDBCPersistenceProvider;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static io.github.fhnaumann.TestUtil.parse;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Felix Naumann
 */
public abstract class JDBCPersistenceIntegrationTestBase extends DBPersistenceIntegrationTestBase {

    private static final String CANONICAL_TABLE = "custom_canonical";
    private static final String VALIDATE_TABLE = "custom_validate";

    protected abstract DataSource dataSource();
    protected abstract JDBCPersistenceProvider createProvider(DataSource dataSource, String canonicalTableName, String validateTableName);

    @Override
    protected void registerPersistenceProvider() {
        PersistenceRegistry.register("jdbc", createProvider(dataSource(), null, null));
    }

    @Override
    protected void clearDatabaseState() {
        execute("DROP TABLE IF EXISTS ucumate_canonical", "DROP TABLE IF EXISTS ucumate_validate");
    }

    @Override
    protected void corruptStoredRows() {
        execute("UPDATE ucumate_canonical SET magnitude = '42'", "UPDATE ucumate_validate SET valid = FALSE");
    }

    @Override
    protected void removeStorageFormat() {
        execute("DELETE FROM ucumate_canonical WHERE unit_key LIKE '::format=%'", "DELETE FROM ucumate_validate WHERE unit_key LIKE '::format=%'");
    }

    protected void execute(String... statements) {
        try (Connection connection = dataSource().getConnection(); Statement stmt = connection.createStatement()) {
            for(String statement : statements) {
                stmt.execute(statement);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    public void custom_tables_are_created_and_loaded() throws SQLException {
        clearDatabaseState();
        try {
            registerWithCustomTables();
            new Canonicalizer(new Printer(), new Validator()).canonicalize("17.[ft_i]");
            assertThat(tables()).contains(CANONICAL_TABLE, VALIDATE_TABLE).doesNotContain("ucumate_canonical", "ucumate_validate");

            restartWithCache(this::registerWithCustomTables);

            assertThat(PersistenceRegistry.getInstance().getAllValidated()).containsKey(ValKey.of("17.[ft_i]", UcumVersion.getLatest()));
            assertThat(PersistenceRegistry.getInstance().getAllCanonical()).containsKey(CanonKey.of(parse("17.[ft_i]"), UcumVersion.getLatest()));
        } finally {
            PersistenceRegistry.getInstance().close();
            execute("DROP TABLE IF EXISTS " + CANONICAL_TABLE, "DROP TABLE IF EXISTS " + VALIDATE_TABLE);
        }
    }

    private void registerWithCustomTables() {
        PersistenceRegistry.getInstance().close();
        PersistenceRegistry.register("custom", createProvider(dataSource(), CANONICAL_TABLE, VALIDATE_TABLE));
    }

    private List<String> tables() throws SQLException {
        List<String> tables = new ArrayList<>();
        try (Connection connection = dataSource().getConnection();
             ResultSet rs = connection.getMetaData().getTables(connection.getCatalog(), null, "%", new String[] {"TABLE"})) {
            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }
        }
        return tables;
    }
}
