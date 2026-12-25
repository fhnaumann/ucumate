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

    protected abstract Connection connect() throws SQLException;
    protected abstract JDBCPersistenceProvider createProvider(Connection connection, String canonicalTableName, String validateTableName);

    @Test
    public void custom_tables_are_created_and_loaded() throws SQLException {
        dropTables("ucumate_canonical", "ucumate_validate");
        try {
            registerWithCustomTables();
            new Canonicalizer(new Printer(), new Validator()).canonicalize("17.[ft_i]");
            assertThat(tables()).contains(CANONICAL_TABLE, VALIDATE_TABLE).doesNotContain("ucumate_canonical", "ucumate_validate");

            restartWithCache(this::registerWithCustomTables);

            assertThat(PersistenceRegistry.getInstance().getAllValidated()).containsKey(ValKey.of("17.[ft_i]", UcumVersion.getLatest()));
            assertThat(PersistenceRegistry.getInstance().getAllCanonical()).containsKey(CanonKey.of(parse("17.[ft_i]"), UcumVersion.getLatest()));
        } finally {
            PersistenceRegistry.getInstance().close();
            dropTables(CANONICAL_TABLE, VALIDATE_TABLE);
        }
    }

    private void registerWithCustomTables() {
        try {
            PersistenceRegistry.getInstance().close();
            PersistenceRegistry.register("custom", createProvider(connect(), CANONICAL_TABLE, VALIDATE_TABLE));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void dropTables(String... tables) throws SQLException {
        try (Connection connection = connect(); Statement stmt = connection.createStatement()) {
            for(String table : tables) {
                stmt.execute("DROP TABLE IF EXISTS " + table);
            }
        }
    }

    private List<String> tables() throws SQLException {
        List<String> tables = new ArrayList<>();
        try (Connection connection = connect();
             ResultSet rs = connection.getMetaData().getTables(connection.getCatalog(), null, "%", new String[] {"TABLE"})) {
            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }
        }
        return tables;
    }
}
