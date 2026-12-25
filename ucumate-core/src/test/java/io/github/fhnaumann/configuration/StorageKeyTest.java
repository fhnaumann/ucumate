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
        assertThat(CanonKey.fromStorageKey(key.toStorageKey(key.flags()))).isEqualTo(key);
    }

    @Test
    public void canon_key_is_parsed_with_its_version() {
        // Torr only exists in 2.2
        CanonKey key = CanonKey.of(Validator.parseByPassChecks("Torr", UcumVersion.V2_2), UcumVersion.V2_2);
        assertThat(CanonKey.fromStorageKey(key.toStorageKey(key.flags()))).isEqualTo(key);
    }

    @ParameterizedTest
    @ValueSource(strings = {"m", "", "::cfg=", "::ver=", "{::cfg=}", "::ver=::cfg=", "m::cfg=7::ver=2.3"})
    public void val_key_is_restored_with_its_expression(String expression) {
        ValKey key = ValKey.of(expression, UcumVersion.V2_2);
        assertThat(ValKey.fromStorageKey(key.toStorageKey(key.flags()))).isEqualTo(key);
    }
}
