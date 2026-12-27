package io.github.fhnaumann.cache;

import io.github.fhnaumann.configuration.CacheConfiguration;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.persistence.PersistenceRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Which codes are in the cache before the first unit is validated.
 *
 * @author Felix Naumann
 */
public class PreHeatTest {

    private static final String COMMON_CODE = "mg/dL";
    private static final String CUSTOM_CODE = "kg.m7";

    @TempDir
    private Path directory;
    private Path customCodes;

    @BeforeEach
    public void createCustomCodes() throws IOException {
        customCodes = Files.write(directory.resolve("codes.txt"), List.of(CUSTOM_CODE));
    }

    @AfterEach
    public void restoreCache() {
        PersistenceRegistry.initCache();
    }

    @Test
    public void no_codes_if_disabled() {
        initCache(true, false, false, customCodes);
        assertThat(cachedExpressions()).isEmpty();
    }

    @Test
    public void no_codes_if_the_cache_is_disabled() {
        initCache(false, true, false, customCodes);
        assertThat(cachedExpressions()).isEmpty();
    }

    @Test
    public void common_and_custom_codes_are_combined() {
        initCache(true, true, false, customCodes);
        assertThat(cachedExpressions()).contains(COMMON_CODE, CUSTOM_CODE);
    }

    @Test
    public void custom_codes_can_replace_the_common_codes() {
        initCache(true, true, true, customCodes);
        assertThat(cachedExpressions()).containsExactly(CUSTOM_CODE);
    }

    @Test
    public void a_missing_file_does_not_affect_the_existing_cache() {
        initCache(true, true, true, customCodes);
        assertThatThrownBy(() -> initCache(true, true, true, directory.resolve("missing.txt"))).isInstanceOf(IllegalStateException.class);
        assertThat(cachedExpressions()).containsExactly(CUSTOM_CODE);
    }

    private static void initCache(boolean enable, boolean preheat, boolean override, Path codes) {
        PersistenceRegistry.initCache(new CacheConfiguration(enable, 10000, 10000, false, preheat, override, codes.toString()));
    }

    private static List<String> cachedExpressions() {
        return PersistenceRegistry.getInstance().getAllValidated().keySet().stream().map(ValKey::expression).toList();
    }
}
