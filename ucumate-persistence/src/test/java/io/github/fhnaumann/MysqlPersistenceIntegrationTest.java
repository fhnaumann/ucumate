package io.github.fhnaumann;

import io.github.fhnaumann.configuration.CanonKey;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.ConverterService;
import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.providers.JDBCPersistenceProvider;
import io.github.fhnaumann.providers.MySQLPersistenceProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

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

    @ParameterizedTest
    @ValueSource(ints = {255, 256, 767, 768})
    public void keys_that_fit_into_the_column_are_stored(int keyLength) {
        String unit = unitWithKeyLength(keyLength);
        UCUMService service = new UCUMService(UcumVersion.V2_3);
        assertThat(service.validateToBool(unit)).isTrue();
        String canonicalized = service.canonicalize(unit).toString();

        restartWithCache();

        assertThat(PersistenceRegistry.getInstance().getAllValidated()).containsKey(ValKey.of(unit, UcumVersion.V2_3));
        assertThat(PersistenceRegistry.getInstance().getAllCanonical()).containsKey(canonKey(unit));
        assertThat(service.canonicalize(unit)).hasToString(canonicalized);
    }

    @ParameterizedTest
    @ValueSource(ints = {769, 1000})
    public void keys_that_do_not_fit_into_the_column_are_not_stored(int keyLength) {
        String unit = unitWithKeyLength(keyLength);
        String invalidUnit = "?" + unit.substring(1);
        UCUMService service = new UCUMService(UcumVersion.V2_3);
        // twice because a cached result is saved in the database again
        restartWithCache();
        for(int i = 0; i < 2; i++) {
            assertThat(service.validateToBool(unit)).isTrue();
            assertThat(service.validateToBool(invalidUnit)).isFalse();
            assertThat(service.convert("1", unit, "m")).isInstanceOf(ConverterService.Success.class);
        }

        restartWithCache();

        assertThat(PersistenceRegistry.getInstance().getAllValidated())
                .doesNotContainKeys(ValKey.of(unit, UcumVersion.V2_3), ValKey.of(invalidUnit, UcumVersion.V2_3));
        assertThat(PersistenceRegistry.getInstance().getAllCanonical()).doesNotContainKey(canonKey(unit));
    }

    private static String unitWithKeyLength(int keyLength) {
        int emptyLength = ValKey.of("cm{}", UcumVersion.V2_3).toStorageKey().length();
        String unit = "cm{" + "a".repeat(keyLength - emptyLength) + "}";
        assertThat(ValKey.of(unit, UcumVersion.V2_3).toStorageKey()).hasSize(keyLength);
        assertThat(canonKey(unit).toStorageKey()).hasSize(keyLength);
        return unit;
    }

    private static CanonKey canonKey(String unit) {
        return CanonKey.of(Validator.parseByPassChecks(unit, UcumVersion.V2_3), UcumVersion.V2_3);
    }
}
