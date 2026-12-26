package io.github.fhnaumann.providers;

import io.github.fhnaumann.configuration.CanonKey;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.ValidatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;

/**
 * @author Felix Naumann
 */
public class MySQLPersistenceProvider extends JDBCPersistenceProvider {

    private static final Logger logger = LoggerFactory.getLogger(MySQLPersistenceProvider.class);

    /**
     * The length of the <code>unit_key</code> columns. An InnoDB index is limited to 3072 bytes and a character needs up to 4 bytes.
     */
    private static final int MAX_KEY_LENGTH = 768;

    public MySQLPersistenceProvider(DataSource dataSource, String canonicalTableName, String validateTableName) {
        super(dataSource, canonicalTableName, validateTableName);
    }

    /**
     * Results with a key that is too long for the table are not saved, so they are calculated again when they are needed.
     */
    @Override
    public void saveCanonical(CanonKey key, Canonicalizer.CanonicalStepResult value) {
        if(fitsIntoTable(key.toStorageKey())) {
            super.saveCanonical(key, value);
        }
    }

    /**
     * Results with a key that is too long for the table are not saved, so they are calculated again when they are needed.
     */
    @Override
    public void saveValidated(ValKey key, ValidatorService.ValidationResult value) {
        if(fitsIntoTable(key.toStorageKey())) {
            super.saveValidated(key, value);
        }
    }

    private static boolean fitsIntoTable(String storageKey) {
        if(storageKey.length() > MAX_KEY_LENGTH) {
            logger.debug("Not saving a key with {} characters because at most {} are supported.", storageKey.length(), MAX_KEY_LENGTH);
            return false;
        }
        return true;
    }

    @Override
    public void createCanonicalTable() {
        executeSQLFile("mysql/canonical_table.sql", canonicalTableName);
    }

    @Override
    public void createValidateTable() {
        executeSQLFile("mysql/validate_table.sql", validateTableName);
    }

    @Override
    public String getCanonicalUpsertQuery() {
        return "INSERT INTO " + canonicalTableName + " " +
                "(unit_key, magnitude, cfPrefix, term, special, specialName, specialUnit, specialValue) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "magnitude = VALUES(magnitude), " +
                "cfPrefix = VALUES(cfPrefix), " +
                "term = VALUES(term), " +
                "special = VALUES(special), " +
                "specialName = VALUES(specialName), " +
                "specialUnit = VALUES(specialUnit), " +
                "specialValue = VALUES(specialValue)";
    }

    @Override
    public String getValidateUpsertQuery() {
        return "INSERT INTO " + validateTableName + " (unit_key, valid) " +
                "VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "valid = VALUES(valid)";
    }
}
