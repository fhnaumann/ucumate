package io.github.fhnaumann.util;

import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Versions and definitions are loaded when they are used for the first time, possibly by several threads at once.
 *
 * @author Felix Naumann
 */
public class LazyRegistryTest {

    private static final int THREADS = 8;

    @ParameterizedTest
    @EnumSource(UcumVersion.class)
    public void all_threads_get_the_same_definitions(UcumVersion version) throws Exception {
        VersionSpecificUCUMRegistry shared = new VersionSpecificUCUMRegistry(version);
        Map<String, UCUMExpression.Term> expected = definitions(new VersionSpecificUCUMRegistry(version));

        assertThat(expected).isNotEmpty();
        assertThat(runInParallel(() -> definitions(shared))).hasSize(THREADS).allSatisfy(actual -> assertThat(actual).isEqualTo(expected));
    }

    @ParameterizedTest
    @EnumSource(UcumVersion.class)
    public void a_version_is_only_loaded_once(UcumVersion version) throws Exception {
        List<VersionSpecificUCUMRegistry> registries = runInParallel(() -> UCUMRegistry.getInstance().getVersionSpecificUCUMRegistry(version));

        assertThat(registries).hasSize(THREADS).allSatisfy(registry -> assertThat(registry).isSameAs(registries.getFirst()));
        assertThat(registries.getFirst().getUcumVersion()).isEqualTo(version);
    }

    @Test
    public void a_missing_version_is_rejected() {
        assertThatThrownBy(() -> UCUMRegistry.getInstance().getVersionSpecificUCUMRegistry(null))
                .hasMessage("Could not get UCUMRegistry for UCUM version null");
    }

    private static Map<String, UCUMExpression.Term> definitions(VersionSpecificUCUMRegistry registry) {
        return registry.getDefinedUnits().stream()
                .collect(Collectors.toMap(UCUMDefinition.Concept::code, unit -> registry.getDefinedUnitSourceDefinition(unit, false)));
    }

    private static <T> List<T> runInParallel(Callable<T> task) throws Exception {
        try(ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            List<Future<T>> futures = executor.invokeAll(IntStream.range(0, THREADS).mapToObj(i -> task).toList());
            return futures.stream().map(Future::resultNow).toList();
        }
    }
}
