package io.github.fhnaumann;

import io.github.fhnaumann.providers.SQLitePersistenceProvider;

/**
 * @author Felix Naumann
 */
public class PersistenceProviderFactory {

    private PersistenceProviderFactory() {
    }

    /**
     * @return A provider for the database file in the global configuration.
     */
    public static SQLitePersistenceProvider createDefaultSQLiteProvider() {
        return new SQLitePersistenceProvider();
    }
}
