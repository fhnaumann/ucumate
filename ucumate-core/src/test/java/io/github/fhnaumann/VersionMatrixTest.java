package io.github.fhnaumann;

import io.github.fhnaumann.builders.CacheConfig;
import io.github.fhnaumann.configuration.CacheConfiguration;
import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.Converter;
import io.github.fhnaumann.funcs.RelationChecker;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import io.github.fhnaumann.util.UCUMRegistry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The results may only depend on the UCUM version of the services, but not on the configured version, the cache or other
 * threads. This doesn't check if the results are correct, so it needs no expected values for each version. New versions are
 * included automatically.
 *
 * @author Felix Naumann
 */
public class VersionMatrixTest {

    private static final int THREADS = 6;
    private static final int RUNS_PER_VERSION = 8;

    private static Configuration previousConfiguration;
    private static TestSuite testSuite;
    private static final Map<UcumVersion, Map<String, Object>> expectedResults = new EnumMap<>(UcumVersion.class);

    @BeforeAll
    public static void init() throws IOException {
        previousConfiguration = ConfigurationRegistry.get();
        testSuite = TestCaseLoader.load();
        for(UcumVersion version : UcumVersion.values()) {
            configure(version, false);
            expectedResults.put(version, calculateResults(version));
        }
    }

    @AfterAll
    public static void cleanup() {
        ConfigurationRegistry.initialize(previousConfiguration);
        PersistenceRegistry.initCache();
    }

    private static Stream<Arguments> combinations() {
        return Arrays.stream(UcumVersion.values())
                .flatMap(version -> Arrays.stream(UcumVersion.values())
                        .flatMap(configured -> Stream.of(false, true).map(enableCache -> Arguments.of(version, configured, enableCache))));
    }

    @ParameterizedTest(name = "{0} with {1} configured, cache enabled: {2}")
    @MethodSource("combinations")
    public void results_only_depend_on_the_version_of_the_services(UcumVersion version, UcumVersion configured, boolean enableCache) {
        configure(configured, enableCache);

        assertThat(findDifferences(version)).isEmpty();
        if(enableCache) {
            // the first run filled the cache, now the results are read from it
            assertThat(findDifferences(version)).isEmpty();
        }
    }

    @Test
    public void versions_can_be_used_by_several_threads_at_the_same_time() throws Exception {
        configure(UcumVersion.getLatest(), true);

        List<Future<List<String>>> runs = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            for(int i = 0; i < RUNS_PER_VERSION; i++) {
                for(UcumVersion version : UcumVersion.values()) {
                    runs.add(executor.submit(() -> findDifferences(version)));
                }
            }
        }
        for(Future<List<String>> run : runs) {
            assertThat(run.get()).isEmpty();
        }
    }

    private static void configure(UcumVersion version, boolean enableCache) {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion(version.getVersion()).build());
        CacheConfig.FinishStep cacheConfig = enableCache ? CacheConfig.builder().enable() : CacheConfig.builder().disable();
        PersistenceRegistry.initCache(CacheConfiguration.fromProps(cacheConfig.build()));
    }

    private static List<String> findDifferences(UcumVersion version) {
        Map<String, Object> results = calculateResults(version);
        return expectedResults.get(version).entrySet().stream()
                .filter(expected -> !expected.getValue().equals(results.get(expected.getKey())))
                .map(expected -> "%s: expected %s but got %s".formatted(expected.getKey(), expected.getValue(), results.get(expected.getKey())))
                .toList();
    }

    private static Map<String, Object> calculateResults(UcumVersion version) {
        Printer printer = new Printer();
        Validator validator = new Validator(version);
        Canonicalizer canonicalizer = new Canonicalizer(version, printer, validator);
        Converter converter = new Converter(version, printer, validator);
        RelationChecker relationChecker = new RelationChecker(version, printer, validator);

        Map<String, Object> results = new LinkedHashMap<>();
        // the test cases hardly contain any units that differ between the versions
        UCUMRegistry.getInstance().getUCUMUnits(version).forEach(unit -> results.put("unit " + unit.code(), canonicalizer.canonicalize(unit.code())));
        testSuite.validate.forEach(testCase -> results.put(testCase.toString(), List.of(
                validator.validateToBool(testCase.inputExpression()),
                canonicalizer.canonicalize(testCase.inputExpression()))));
        testSuite.commensurable.forEach(testCase -> results.put(testCase.toString(), relationChecker.checkCommensurable(testCase.expr1(), testCase.expr2())));
        testSuite.convert.forEach(testCase -> results.put(testCase.toString(),
                converter.convert(testCase.conversionFactor(), testCase.from(), testCase.to(), testCase.substanceMolarMassCoeff())));
        return results;
    }
}
