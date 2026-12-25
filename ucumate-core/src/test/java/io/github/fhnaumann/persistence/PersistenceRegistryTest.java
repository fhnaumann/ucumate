package io.github.fhnaumann.persistence;

import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.model.UcumVersion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Felix Naumann
 */
public class PersistenceRegistryTest {

    private static final String PROVIDER_NAME = "registry-test";

    private Configuration previousConfiguration;

    @BeforeEach
    public void setup() {
        previousConfiguration = ConfigurationRegistry.get();
    }

    @AfterEach
    public void cleanup() {
        PersistenceRegistry.unregister(PROVIDER_NAME);
        // the default services are shared, so they have to be reset as well
        new UCUMService(UcumVersion.getLatest());
        ConfigurationRegistry.initialize(previousConfiguration);
    }

    @ParameterizedTest
    @EnumSource(UcumVersion.class)
    public void registering_a_provider_keeps_the_ucum_version(UcumVersion version) {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion(version.getVersion()).build());
        UCUMService existingService = new UCUMService();

        PersistenceProvider provider = createProvider();
        PersistenceRegistry.register(PROVIDER_NAME, provider);

        assertThat(ConfigurationRegistry.get().getUCUMVersionAsEnum()).isEqualTo(version);
        assertThat(existingService.getUCUMVersion()).isEqualTo(version);
        assertThat(existingService.getValidatorService().getUCUMVersion()).isEqualTo(version);
        assertThat(new UCUMService().getUCUMVersion()).isEqualTo(version);
    }

    @ParameterizedTest
    @EnumSource(UcumVersion.class)
    public void registering_a_provider_stores_the_units_of_every_version(UcumVersion version) {
        PersistenceProvider provider = createProvider();
        PersistenceRegistry.register(PROVIDER_NAME, provider);

        assertThat(provider.getValidated(ValKey.of("[ft_i]", version))).isNotNull();
    }

    private static PersistenceProvider createProvider() {
        InMemoryPersistenceProvider provider = new InMemoryPersistenceProvider(10000, 10000, false);
        provider.setEnabled(true);
        return provider;
    }
}
