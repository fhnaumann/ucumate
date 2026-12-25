package io.github.fhnaumann;

import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.providers.JDBCPersistenceProvider;
import io.github.fhnaumann.providers.SQLitePersistenceProvider;
import org.junit.jupiter.api.io.TempDir;

import javax.sql.DataSource;
import java.nio.file.Path;

/**
 * @author Felix Naumann
 */
public class SQLitePersistenceIntegrationTest extends JDBCPersistenceIntegrationTestBase {

    @TempDir
    private static Path dbPath;

    @Override
    protected DataSource dataSource() {
        return ConnectionPoolFactory.getOrCreate("jdbc:sqlite:" + dbPath.resolve("ucumate.db"), "", "");
    }

    @Override
    protected JDBCPersistenceProvider createProvider(DataSource dataSource, String canonicalTableName, String validateTableName) {
        return new SQLitePersistenceProvider(dataSource, canonicalTableName, validateTableName);
    }

    @Override
    protected void registerPersistenceProvider() {
        ConfigurationRegistry.initialize(Configuration.builder().enableSQLitePersistence(true).sqliteDBPath(dbPath.resolve("ucumate.db").toString()).build());
        PersistenceRegistry.register("sqlite", PersistenceProviderFactory.createDefaultSQLiteProvider());
    }
}
