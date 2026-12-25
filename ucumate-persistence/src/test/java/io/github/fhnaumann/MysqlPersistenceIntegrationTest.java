package io.github.fhnaumann;

import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.providers.JDBCPersistenceProvider;
import io.github.fhnaumann.providers.MySQLPersistenceProvider;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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

    Connection connection;

    @Override
    protected Connection connect() throws SQLException {
        return DriverManager.getConnection(
                mysql.getJdbcUrl(),
                mysql.getUsername(),
                mysql.getPassword()
        );
    }

    @Override
    protected JDBCPersistenceProvider createProvider(Connection connection, String canonicalTableName, String validateTableName) {
        return new MySQLPersistenceProvider(connection, canonicalTableName, validateTableName);
    }

    @Override
    protected void registerPersistenceProvider() {
        try {
            connection = connect();
            PersistenceRegistry.register("mysql", new MySQLPersistenceProvider(connection, null, null));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void clearDatabaseState() {
        try {
            connection = connect();
            try (var stmt = connection.createStatement()) {
                stmt.execute("TRUNCATE TABLE ucumate_canonical");
                stmt.execute("TRUNCATE TABLE ucumate_validate");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
