package io.github.fhnaumann;

import io.github.fhnaumann.configuration.CacheConfiguration;
import io.github.fhnaumann.configuration.CanonKey;
import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.*;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.util.PreciseDecimal;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import static io.github.fhnaumann.TestUtil.parse;
import static io.github.fhnaumann.TestUtil.print;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Felix Naumann
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class DBPersistenceIntegrationTestBase {

    private static final CacheConfiguration ENABLED_CACHE = new CacheConfiguration(true, 10000, 10000, false, false, false, "");

    /**
     * Units that are defined differently, or don't exist, in at least one of the UCUM versions, and some that never changed.
     */
    private static final List<String> UNITS = List.of("ph", "eq", "eV", "osm", "kat", "U", "mol", "u", "Torr", "[Torr]", "[NTU]", "%[slope]",
            "Cel", "[degF]", "mg/dL", "Mg/dL", "m[IU]/mL", "[ft_i]", "J/s", "invalid");

    protected abstract void registerPersistenceProvider();

    /**
     * Drops the tables, called while no provider is registered.
     */
    protected abstract void clearDatabaseState();

    /**
     * Sets the magnitude of every canonicalized unit to 42 and marks every validated unit as invalid.
     */
    protected abstract void corruptStoredRows();

    /**
     * Makes the tables look like they were written by ucumate 2.1.1.
     */
    protected abstract void removeStorageFormat();

    private static PrinterService printerService;
    private static ValidatorService validatorService;
    private static CanonicalizerService canonicalizerService;

    @BeforeAll
    public static void init() {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion(UcumVersion.getLatest().getVersion()).build());
        printerService = new Printer();
        validatorService = new Validator();
        canonicalizerService = new Canonicalizer(printerService, validatorService);
    }

    @BeforeEach
    public void setup() throws SQLException {
        ConfigurationRegistry.initialize(Configuration.builder().enableSQLitePersistence(false).withUCUMVersion(UcumVersion.getLatest().getVersion()).build());
        PersistenceRegistry.getInstance().close();
        ConnectionPoolFactory.shutdownAll();
        PersistenceRegistry.disableInMemoryCache(true);
        clearDatabaseState();
        registerPersistenceProvider();
    }

    @AfterEach
    public void cleanup() {
        PersistenceRegistry.getInstance().close();
        ConnectionPoolFactory.shutdownAll();
        PersistenceRegistry.disableInMemoryCache(true);
    }

    /**
     * Simulates a restart with the in-memory cache enabled: All rows of the database are loaded into an empty cache.
     */
    protected void restartWithCache() {
        restartWithCache(this::registerPersistenceProvider);
    }

    protected static void restartWithCache(Runnable registration) {
        PersistenceRegistry.getInstance().close();
        ConnectionPoolFactory.shutdownAll();
        PersistenceRegistry.initCache(ENABLED_CACHE);
        registration.run();
    }

    private static PreciseDecimal convert(UcumVersion version, String factor, String from, String to) {
        ConverterService converter = new Converter(version, new Printer(), new Validator(version));
        ConverterService.ConversionResult result = converter.convert(factor, from, to);
        assertThat(result).isInstanceOf(ConverterService.Success.class);
        return ((ConverterService.Success) result).conversionFactor();
    }

    private static CanonKey canonKey(String unit, UcumVersion version) {
        return CanonKey.of(Validator.parseByPassChecks(unit, version), version);
    }

    @Test
    public void can_persist_canonicalization() {
        UCUMExpression.Term parsedTerm = ((Validator.Success) validatorService.validate("g")).term();
        ((CanonicalizerService.Success) canonicalizerService.canonicalize(parsedTerm)).canonicalTerm();
        Canonicalizer.CanonicalStepResult canonicalStepResult = PersistenceRegistry.getInstance().getCanonical(CanonKey.of(parsedTerm, UcumVersion.getLatest()));
        assertThat(canonicalStepResult).isNotNull();
        assertThat(printerService.print(canonicalStepResult.term())).isEqualTo("g");
        assertThat(new PreciseDecimal("1")).isEqualTo(canonicalStepResult.magnitude());
        assertThat(new PreciseDecimal("1")).isEqualTo(canonicalStepResult.cfPrefix());
        assertFalse(canonicalStepResult.specialHandlingActive());
    }

    @Test
    public void can_persist_canonicalization_multiple_steps() {
        canonicalizerService.canonicalize("S");
        Canonicalizer.CanonicalStepResult canonicalStepResult = PersistenceRegistry.getInstance().getCanonical(CanonKey.of(parse("S"), UcumVersion.getLatest()));
        assertThat(canonicalStepResult).isNotNull();
        assertThat(printerService.print(canonicalStepResult.term())).isEqualTo("C+2.g-1.m-2.s");
        assertThat(new PreciseDecimal("0.001")).isEqualTo(canonicalStepResult.magnitude());
        assertThat(new PreciseDecimal("1")).isEqualTo(canonicalStepResult.cfPrefix());
        assertFalse(canonicalStepResult.specialHandlingActive());
    }

    @Test
    public void can_persist_canonicalization_arbitrary_unit() {
        // arbitrary units have no canonical form, but their scaled form is still cached (and has to be parsable when read back)
        assertThat(canonicalizerService.canonicalize("m[IU]/mL")).isInstanceOf(CanonicalizerService.TermHasArbitraryUnit.class);
        Canonicalizer.CanonicalStepResult canonicalStepResult = PersistenceRegistry.getInstance().getCanonical(CanonKey.of(parse("m[IU]/mL"), UcumVersion.getLatest()));
        assertThat(canonicalStepResult).isNotNull();
        assertThat(printerService.print(canonicalStepResult.term())).isEqualTo("[iU].m-3");
        assertThat(new PreciseDecimal("1000")).isEqualTo(canonicalStepResult.magnitude());
        assertFalse(canonicalStepResult.specialHandlingActive());
    }

    @Test
    public void can_persist_canonicalization_special_unit() {
        canonicalizerService.canonicalize("Cel");
        Canonicalizer.CanonicalStepResult canonicalStepResult = PersistenceRegistry.getInstance().getCanonical(CanonKey.of(parse("Cel"), UcumVersion.getLatest()));
        assertEquals("K", print(canonicalStepResult.term()));
        assertTrue(canonicalStepResult.specialHandlingActive());
        assertNotNull(canonicalStepResult.specialFunction());
        assertEquals("Cel", canonicalStepResult.specialFunction().name());
        assertEquals("K", canonicalStepResult.specialFunction().unit());
        assertEquals("1", canonicalStepResult.specialFunction().value().toString());
    }

    @ParameterizedTest
    @MethodSource("provideValidationPersistence")
    public void can_persist_validation(String input, boolean valid) {
        validatorService.validate(input);
        Validator.ValidationResult fromCache = PersistenceRegistry.getInstance().getValidated(ValKey.of(input, UcumVersion.getLatest()));
        boolean actualValid = switch (fromCache) {
            case Validator.Failure failure -> false;
            case Validator.Success success -> true;
            case null -> fail("Storage return null");
        };
        assertEquals(valid, actualValid);
    }

    private static Stream<Arguments> provideValidationPersistence() {
        return Stream.of(
                Arguments.of("m", true),
                Arguments.of("cm", true),
                Arguments.of("[ft_i]", true),
                Arguments.of("invalid", false)
        );
    }

    @Test
    public void stored_rows_are_loaded_with_their_own_version() {
        assertThat(convert(UcumVersion.V2_2, "1", "ph", "lx")).isEqualTo(new PreciseDecimal("0.0001"));
        assertThat(convert(UcumVersion.V2_2, "1", "Torr", "Pa")).isEqualTo(new PreciseDecimal("133.322"));

        restartWithCache();

        assertThat(PersistenceRegistry.getInstance().getAllCanonical())
                .containsKeys(canonKey("ph", UcumVersion.V2_2), canonKey("Torr", UcumVersion.V2_2))
                .doesNotContainKey(canonKey("ph", UcumVersion.V2_3));
        assertThat(convert(UcumVersion.V2_3, "1", "ph", "lx")).isEqualTo(new PreciseDecimal("10000"));
        assertThat(convert(UcumVersion.V2_2, "1", "ph", "lx")).isEqualTo(new PreciseDecimal("0.0001"));
        assertThat(convert(UcumVersion.V2_2, "1", "Torr", "Pa")).isEqualTo(new PreciseDecimal("133.322"));
    }

    @Test
    public void services_with_different_versions_share_a_database() throws Exception {
        PersistenceRegistry.getInstance().close();
        Map<UcumVersion, List<String>> expected = new EnumMap<>(UcumVersion.class);
        for(UcumVersion version : UcumVersion.values()) {
            expected.put(version, calculateResults(new UCUMService(version)));
        }
        assertThat(expected.values()).doesNotHaveDuplicates();

        registerPersistenceProvider();
        assertResultsOfConcurrentServices(expected); // calculated and saved
        assertResultsOfConcurrentServices(expected); // read from the database
        restartWithCache();
        assertResultsOfConcurrentServices(expected); // read from the cache that was filled from the database
    }

    private static void assertResultsOfConcurrentServices(Map<UcumVersion, List<String>> expected) throws Exception {
        List<UcumVersion> versions = Stream.generate(() -> UcumVersion.values()).limit(3).flatMap(Arrays::stream).toList();
        try (ExecutorService executor = Executors.newFixedThreadPool(versions.size())) {
            List<Future<List<String>>> results = executor.invokeAll(versions.stream()
                    .map(version -> (Callable<List<String>>) () -> calculateResults(new UCUMService(version)))
                    .toList());
            for(int i = 0; i < versions.size(); i++) {
                assertThat(results.get(i).get()).as("UCUM %s", versions.get(i)).isEqualTo(expected.get(versions.get(i)));
            }
        }
    }

    private static List<String> calculateResults(UCUMService service) {
        return UNITS.stream()
                .map(unit -> unit + ": " + service.validateToBool(unit) + ", " + service.canonicalize(unit))
                .toList();
    }

    @Test
    public void rows_from_another_ucumate_version_are_deleted() {
        assertThat(convert(UcumVersion.V2_3, "1", "ph", "lx")).isEqualTo(new PreciseDecimal("10000"));
        corruptStoredRows();

        // rows with the current format are trusted
        restartWithCache();
        assertThat(PersistenceRegistry.getInstance().getCanonical(canonKey("ph", UcumVersion.V2_3)).magnitude()).isEqualTo(new PreciseDecimal("42"));

        removeStorageFormat();
        restartWithCache();
        PersistenceRegistry.disableInMemoryCache(true);
        assertThat(PersistenceRegistry.getInstance().getCanonical(canonKey("ph", UcumVersion.V2_3))).isNull();
        assertThat(PersistenceRegistry.getInstance().getValidated(ValKey.of("ph", UcumVersion.V2_3))).isInstanceOf(ValidatorService.Success.class);
        assertThat(convert(UcumVersion.V2_3, "1", "ph", "lx")).isEqualTo(new PreciseDecimal("10000"));

        // the new rows are kept
        restartWithCache();
        assertThat(PersistenceRegistry.getInstance().getAllCanonical()).containsKey(canonKey("ph", UcumVersion.V2_3));
    }

    @ParameterizedTest
    @MethodSource("provideStorageKeyMarkers")
    public void input_containing_storage_key_markers_is_loaded(String input, boolean valid) {
        validatorService.validate(input);

        restartWithCache();

        assertThat(PersistenceRegistry.getInstance().getAllValidated()).containsKey(ValKey.of(input, UcumVersion.getLatest()));
        assertThat(validatorService.validateToBool(input)).isEqualTo(valid);
    }

    private static Stream<Arguments> provideStorageKeyMarkers() {
        return Stream.of(
                Arguments.of("::cfg=", false),
                Arguments.of("::ver=", false),
                Arguments.of("m::cfg=7::ver=2.3", false),
                Arguments.of("{::cfg=}", true),
                Arguments.of("m{::ver=2.1}", true)
        );
    }

    @Test
    public void unreadable_rows_are_skipped_when_loading() {
        validatorService.validate("cm");
        canonicalizerService.canonicalize("cm");
        // Torr doesn't exist in 2.3, so neither of these rows can be parsed again
        UCUMExpression.Term torr = Validator.parseByPassChecks("Torr", UcumVersion.V2_2);
        Canonicalizer.CanonicalStepResult anyResult = PersistenceRegistry.getInstance().getCanonical(canonKey("cm", UcumVersion.V2_3));
        PersistenceRegistry.getInstance().saveValidated(ValKey.of("Torr", UcumVersion.V2_3), new ValidatorService.ComplexSuccess(torr));
        PersistenceRegistry.getInstance().saveCanonical(CanonKey.of(torr, UcumVersion.V2_3), anyResult);

        assertDoesNotThrow(() -> restartWithCache());

        assertThat(PersistenceRegistry.getInstance().getAllValidated())
                .containsKey(ValKey.of("cm", UcumVersion.V2_3))
                .doesNotContainKey(ValKey.of("Torr", UcumVersion.V2_3));
        assertThat(PersistenceRegistry.getInstance().getAllCanonical())
                .containsKey(canonKey("cm", UcumVersion.V2_3))
                .doesNotContainKey(CanonKey.of(torr, UcumVersion.V2_3));
    }

    @Test
    public void canonicalization_is_case_sensitive() {
        assertThat(convert(UcumVersion.V2_3, "1", "mg/l", "Mg/l")).isEqualTo(new PreciseDecimal("0.000000001"));
        assertThat(convert(UcumVersion.V2_3, "1", "Mg/l", "g/l")).isEqualTo(new PreciseDecimal("1000000"));
        assertThat(convert(UcumVersion.V2_3, "5", "mg/l", "g/l")).isEqualTo(new PreciseDecimal("0.005"));
    }

    @Test
    public void validation_is_case_sensitive() {
        assertFalse(validatorService.validateToBool("HPA"));
        assertTrue(validatorService.validateToBool("hPa"));
        assertTrue(validatorService.validateToBool("min"));
        assertFalse(validatorService.validateToBool("MIN"));
    }
}
