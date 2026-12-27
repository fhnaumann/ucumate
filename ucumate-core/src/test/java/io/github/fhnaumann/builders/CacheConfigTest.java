package io.github.fhnaumann.builders;

import io.github.fhnaumann.configuration.CacheConfiguration;
import io.github.fhnaumann.configuration.Configuration;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The settings of the builder have to survive the conversion to a {@link CacheConfiguration}.
 *
 * @author Felix Naumann
 */
public class CacheConfigTest {

    @Test
    public void test_disable() {
        assertThat(CacheConfiguration.fromProps(CacheConfig.builder().disable().build()).enable()).isFalse();
    }

    @Test
    public void test_all_settings_with_overridden_preheat_codes() {
        CacheConfiguration actual = CacheConfiguration.fromProps(CacheConfig.builder()
                .enable()
                .size(5, 7)
                .recordStats(true)
                .preHeat(true)
                .overrideDefaultPreHeatCodes("codes.json")
                .build());
        assertThat(actual).isEqualTo(new CacheConfiguration(true, 7, 5, true, true, true, "codes.json"));
    }

    @Test
    public void test_all_settings_with_added_preheat_codes() {
        CacheConfiguration actual = CacheConfiguration.fromProps(CacheConfig.builder()
                .enable()
                .size(5)
                .recordStats(true)
                .preHeat(true)
                .addToDefaultPreHeatCodes("codes.json")
                .build());
        assertThat(actual).isEqualTo(new CacheConfiguration(true, 5, 5, true, true, false, "codes.json"));
    }

    @Test
    public void test_preheat_disabled() {
        CacheConfiguration actual = CacheConfiguration.fromProps(CacheConfig.builder().enable().size(5).preHeat(false).build());
        assertThat(actual.preheat()).isFalse();
    }

    @Test
    public void test_preheat_is_disabled_by_default() {
        assertThat(CacheConfiguration.fromProps(new Properties()).preheat()).isFalse();
        assertThat(CacheConfiguration.fromProps(Configuration.builder().build().asProps()).preheat()).isFalse();
    }
}
