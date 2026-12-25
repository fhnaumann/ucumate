package io.github.fhnaumann;

import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.providers.JDBCPersistenceProvider;
import io.github.fhnaumann.providers.SQLitePersistenceProvider;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @author Felix Naumann
 */
public class SQLitePersistenceIntegrationTest extends JDBCPersistenceIntegrationTestBase {

    private Connection connection;

    @TempDir
    private static Path dbPath;

    @Override
    protected Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + dbPath.resolve("ucumate.db"));
    }

    @Override
    protected JDBCPersistenceProvider createProvider(Connection connection, String canonicalTableName, String validateTableName) {
        return new SQLitePersistenceProvider(connection, canonicalTableName, validateTableName);
    }

    @Override
    protected void registerPersistenceProvider() {
        ConfigurationRegistry.initialize(Configuration.builder().enableSQLitePersistence(true).sqliteDBPath(dbPath.resolve("ucumate.db").toString()).build());
        //System.setProperty("ucumate.persistence.sqlite.dbpath", dbPath.resolve("ucumate.db").toString());
        SQLitePersistenceProvider provider = PersistenceProviderFactory.createDefaultSQLiteProvider();
        connection = provider.connection;

        //PersistenceRegistry.getInstance().close(); // ensure old state is cleared
        PersistenceRegistry.register("sqlite", provider); // re-register per test
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void clearDatabaseState() {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM ucumate_canonical;");
            stmt.execute("DELETE FROM ucumate_validate;");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to clear SQLite tables", e);
        }
    }
}
