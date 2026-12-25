package io.github.fhnaumann;

import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.providers.JDBCPersistenceProvider;
import io.github.fhnaumann.providers.MySQLPersistenceProvider;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;

/**
 * @author Felix Naumann
 */
@Testcontainers
public class MysqlPersistenceIntegrationTest extends JDBCPersistenceIntegrationTestBase {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8")
            .withDatabaseName("ucumate_persistence")
            .withUsername("test")
            .withPassword("test");

    @Override
    protected DataSource dataSource() {
        return ConnectionPoolFactory.getOrCreate(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
    }

    @Override
    protected JDBCPersistenceProvider createProvider(DataSource dataSource, String canonicalTableName, String validateTableName) {
        return new MySQLPersistenceProvider(dataSource, canonicalTableName, validateTableName);
    }

    @Test
    public void tables_with_case_insensitive_keys_are_replaced() {
        PersistenceRegistry.getInstance().close();
        clearDatabaseState();
        // the tables of ucumate 2.1.1
        execute(
                "CREATE TABLE ucumate_canonical (unit_key VARCHAR(255) PRIMARY KEY, magnitude TEXT NOT NULL, cfPrefix TEXT NOT NULL, term TEXT NOT NULL, special BOOLEAN NOT NULL, specialName TEXT, specialUnit TEXT, specialValue TEXT)",
                "CREATE TABLE ucumate_validate (unit_key VARCHAR(255) PRIMARY KEY, valid BOOLEAN NOT NULL)"
        );

        registerPersistenceProvider();

        validation_is_case_sensitive();
        canonicalization_is_case_sensitive();
    }
}
