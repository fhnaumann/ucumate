package io.github.fhnaumann;

import com.zaxxer.hikari.HikariDataSource;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.providers.SQLitePersistenceProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Registering another provider replaces the SQLite provider, no matter how that one was registered.
 *
 * @author Felix Naumann
 */
public class SQLiteReplacementSPITest {

    @TempDir
    private static Path autoRegisteredDir;

    @TempDir
    private Path otherDir;

    private Path autoRegisteredDb;
    private Path otherDb;
    private SQLitePersistenceProvider otherProvider;

    @BeforeAll
    public static void enableSQLite() {
        // Has to happen before the PersistenceRegistry is loaded
        System.setProperty("ucumate.persistence.sqlite.enable", "true");
        System.setProperty("ucumate.persistence.sqlite.dbpath", autoRegisteredDir.resolve("ucumate.db").toString());
    }

    @BeforeEach
    public void setup() throws SQLException {
        PersistenceRegistry.searchSPI();
        assertThat(PersistenceRegistry.hasAny()).isTrue();
        autoRegisteredDb = autoRegisteredDir.resolve("ucumate.db");
        otherDb = otherDir.resolve("other.db");
        // The type of the other provider doesn't matter, SQLite is used because it doesn't need a running database
        otherProvider = new SQLitePersistenceProvider(ConnectionPoolFactory.getOrCreate("jdbc:sqlite:" + otherDb, "", ""), null, null);
    }

    @AfterEach
    public void teardown() {
        PersistenceRegistry.getInstance().close();
        ConnectionPoolFactory.shutdownAll();
    }

    @Test
    public void test_auto_registered_sqlite_is_replaced() throws SQLException {
        PersistenceRegistry.register("other", otherProvider);

        new Validator().validate("17.[ft_i]");
        assertThat(countValidated(autoRegisteredDb, "17.[ft_i]")).isZero();
        assertThat(countValidated(otherDb, "17.[ft_i]")).isEqualTo(1);

        PersistenceRegistry.unregister("other");
        assertThat(PersistenceRegistry.hasAny()).isFalse();
    }

    @Test
    public void test_replaced_sqlite_is_closed() throws SQLException {
        SQLitePersistenceProvider sqliteProvider = PersistenceProviderFactory.createDefaultSQLiteProvider();
        PersistenceRegistry.register("sqlite", sqliteProvider);

        PersistenceRegistry.register("other", otherProvider);

        assertThat(isOpen(sqliteProvider)).isFalse();
        assertThat(isOpen(otherProvider)).isTrue();
    }

    @Test
    public void test_sqlite_provider_can_be_registered_under_another_name() throws SQLException {
        SQLitePersistenceProvider sqliteProvider = PersistenceProviderFactory.createDefaultSQLiteProvider();
        PersistenceRegistry.register("sqlite", sqliteProvider);

        PersistenceRegistry.register("other", sqliteProvider);

        assertThat(isOpen(sqliteProvider)).isTrue();
    }

    @Test
    public void test_data_source_is_not_closed_with_its_provider() throws SQLException {
        HikariDataSource dataSource = ConnectionPoolFactory.getOrCreate("jdbc:sqlite:" + otherDb, "", "");
        PersistenceRegistry.register("other", otherProvider);

        PersistenceRegistry.unregister("other");

        assertThat(dataSource.isClosed()).isFalse();
    }

    private static boolean isOpen(SQLitePersistenceProvider provider) {
        try {
            provider.getValidated(ValKey.of("m", UcumVersion.getLatest()));
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    private static Connection connect(Path db) throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + db);
    }

    private static int countValidated(Path db, String unit) throws SQLException {
        try (Connection connection = connect(db);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM ucumate_validate WHERE unit_key LIKE '" + unit + "::%'")) {
            result.next();
            return result.getInt(1);
        }
    }
}
