package io.github.fhnaumann.providers;

import com.zaxxer.hikari.HikariDataSource;
import io.github.fhnaumann.ConnectionPoolFactory;
import io.github.fhnaumann.configuration.ConfigurationRegistry;

import javax.sql.DataSource;

/**
 * @author Felix Naumann
 */
public class SQLitePersistenceProvider extends JDBCPersistenceProvider {

    /**
     * Only set if this provider created the pool itself.
     */
    private final HikariDataSource ownPool;

    /**
     * Uses the database file in the global configuration. The connections are closed with this provider.
     */
    public SQLitePersistenceProvider() {
        this(ConnectionPoolFactory.create("jdbc:sqlite:" + ConfigurationRegistry.get().getSqliteDBPath(), "", ""));
    }

    private SQLitePersistenceProvider(HikariDataSource ownPool) {
        super(ownPool, null, null);
        this.ownPool = ownPool;
    }

    public SQLitePersistenceProvider(DataSource dataSource, String canonicalTableName, String validateTableName) {
        super(dataSource, canonicalTableName, validateTableName);
        this.ownPool = null;
    }

    @Override
    public void close() {
        if(ownPool != null) {
            ownPool.close();
        }
    }

    @Override
    public void createCanonicalTable() {
        executeSQLFile("sqlite/canonical_table.sql", canonicalTableName);
    }

    @Override
    public void createValidateTable() {
        executeSQLFile("sqlite/validate_table.sql", validateTableName);
    }

    @Override
    public String getCanonicalUpsertQuery() {
        return "INSERT INTO " + canonicalTableName + " " +
                "(unit_key, magnitude, cfPrefix, term, special, specialName, specialUnit, specialValue) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (unit_key) DO UPDATE SET " +
                "magnitude = EXCLUDED.magnitude, " +
                "cfPrefix = EXCLUDED.cfPrefix, " +
                "term = EXCLUDED.term, " +
                "special = EXCLUDED.special, " +
                "specialName = EXCLUDED.specialName, " +
                "specialUnit = EXCLUDED.specialUnit, " +
                "specialValue = EXCLUDED.specialValue";
    }

    @Override
    public String getValidateUpsertQuery() {
        return "INSERT INTO " + validateTableName + " (unit_key, valid) " +
                "VALUES (?, ?) " +
                "ON CONFLICT (unit_key) DO UPDATE SET " +
                "valid = EXCLUDED.valid";
    }

}
