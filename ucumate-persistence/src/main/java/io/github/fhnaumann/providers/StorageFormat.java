package io.github.fhnaumann.providers;

/**
 * The format of the stored rows. A row with the {@link #MARKER_KEY} is saved in every table (or collection). If it is missing,
 * then the rows were written by another ucumate version and can't be trusted. They are only a cache, so they are deleted and
 * calculated again when they are needed.
 * <br>
 * This only detects a change of the ucumate version on registration. Different ucumate versions can't use the same tables at the
 * same time.
 *
 * @author Felix Naumann
 */
final class StorageFormat {

    /**
     * Has to be increased if existing rows are wrong or can't be read anymore, i.e. after fixing a wrong calculation or
     * changing the tables.
     * <br>
     * Up to ucumate 2.1.1 the rows had no format.
     */
    private static final int VERSION = 2;

    /**
     * All other keys end with their feature flags and UCUM version, so this can't be the key of a unit.
     */
    static final String MARKER_KEY = "::format=" + VERSION;

    private StorageFormat() {
    }
}
