package io.github.fhnaumann.persistence;

import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.configuration.ValKey;
import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.funcs.ValidatorService;
import io.github.fhnaumann.model.UcumVersion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * @author Felix Naumann
 */
public class PersistenceRegistryTest {

    private static final String PROVIDER_NAME = "registry-test";
    private static final String OTHER_PROVIDER_NAME = "registry-test-other";

    private Configuration previousConfiguration;

    @BeforeEach
    public void setup() {
        previousConfiguration = ConfigurationRegistry.get();
    }

    @AfterEach
    public void cleanup() {
        PersistenceRegistry.unregister(PROVIDER_NAME);
        PersistenceRegistry.unregister(OTHER_PROVIDER_NAME);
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

    @Test
    public void providers_can_be_registered_while_a_value_is_saved() {
        List<String> saved = new ArrayList<>();
        InMemoryPersistenceProvider registersAnother = new InMemoryPersistenceProvider(10000, 10000, false) {
            @Override
            public void saveValidated(ValKey key, ValidatorService.ValidationResult value) {
                if(key.expression().equals("not_a_unit")) {
                    saved.add(key.expression());
                    // same as another thread registering a provider at this moment, but reproducible
                    PersistenceRegistry.register(OTHER_PROVIDER_NAME, createProvider());
                }
            }
        };
        PersistenceRegistry.register(PROVIDER_NAME, registersAnother);

        assertThatCode(() -> PersistenceRegistry.getInstance().saveValidated(ValKey.of("not_a_unit", UcumVersion.getLatest()), new ValidatorService.Failure())).doesNotThrowAnyException();
        assertThat(saved).containsExactly("not_a_unit");
    }

    private static PersistenceProvider createProvider() {
        InMemoryPersistenceProvider provider = new InMemoryPersistenceProvider(10000, 10000, false);
        provider.setEnabled(true);
        return provider;
    }
}
