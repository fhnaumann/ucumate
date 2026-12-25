package io.github.fhnaumann.configuration;

import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.model.UcumVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Felix Naumann
 */
public class StorageKeyTest {

    @ParameterizedTest
    @EnumSource(UcumVersion.class)
    public void canon_key_is_restored_with_its_version(UcumVersion version) {
        CanonKey key = CanonKey.of(Validator.parseByPassChecks("ph", version), version);
        assertThat(CanonKey.fromStorageKey(key.toStorageKey())).isEqualTo(key);
    }

    @Test
    public void canon_key_is_parsed_with_its_version() {
        // Torr only exists in 2.2
        CanonKey key = CanonKey.of(Validator.parseByPassChecks("Torr", UcumVersion.V2_2), UcumVersion.V2_2);
        assertThat(CanonKey.fromStorageKey(key.toStorageKey())).isEqualTo(key);
    }

    @ParameterizedTest
    @ValueSource(strings = {"m", "", "::cfg=", "::ver=", "{::cfg=}", "::ver=::cfg=", "m::cfg=7::ver=2.3"})
    public void val_key_is_restored_with_its_expression(String expression) {
        ValKey key = ValKey.of(expression, UcumVersion.V2_2);
        assertThat(ValKey.fromStorageKey(key.toStorageKey())).isEqualTo(key);
    }

    @Test
    public void storage_key_contains_the_flags_of_the_key() {
        FeatureFlags previous = FeatureFlagsContext.get();
        try {
            FeatureFlagsContext.set(FeatureFlags.all());
            ValKey valKey = ValKey.of("m", UcumVersion.V2_2);
            CanonKey canonKey = CanonKey.of(Validator.parseByPassChecks("m", UcumVersion.V2_2), UcumVersion.V2_2);
            // the configuration may change between calculating and storing a value
            FeatureFlagsContext.set(FeatureFlags.none());

            assertThat(ValKey.fromStorageKey(valKey.toStorageKey()).flags()).isEqualTo(FeatureFlags.all());
            assertThat(CanonKey.fromStorageKey(canonKey.toStorageKey()).flags()).isEqualTo(FeatureFlags.all());
        } finally {
            FeatureFlagsContext.set(previous);
        }
    }
}
