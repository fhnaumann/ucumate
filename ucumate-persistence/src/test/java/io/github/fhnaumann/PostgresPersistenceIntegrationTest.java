package io.github.fhnaumann;

import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.providers.JDBCPersistenceProvider;
import io.github.fhnaumann.providers.PostgresPersistenceProvider;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Felix Naumann
 */
@Testcontainers
public class PostgresPersistenceIntegrationTest extends JDBCPersistenceIntegrationTestBase {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("ucumate_persistence")
            .withUsername("test")
            .withPassword("test");

    @Override
    protected DataSource dataSource() {
        return ConnectionPoolFactory.getOrCreate(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
    }

    @Override
    protected JDBCPersistenceProvider createProvider(DataSource dataSource, String canonicalTableName, String validateTableName) {
        return new PostgresPersistenceProvider(dataSource, canonicalTableName, validateTableName);
    }

    @Test
    public void dropped_connections_are_replaced() throws InterruptedException {
        Validator validator = new Validator();
        assertThat(validator.validateToBool("17.[ft_i]")).isTrue();

        execute("SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = current_database() AND pid <> pg_backend_pid()");
        Thread.sleep(1000); // the pool only checks connections that weren't used for half a second

        assertThat(validator.validateToBool("17.[ft_i]")).isTrue();
        assertThat(validator.validateToBool("18.[ft_i]")).isTrue();
    }
}
