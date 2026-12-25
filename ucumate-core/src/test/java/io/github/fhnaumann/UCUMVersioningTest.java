package io.github.fhnaumann;

import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.Converter;
import io.github.fhnaumann.funcs.RelationChecker;
import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.model.UcumVersion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Felix Naumann
 */
public class UCUMVersioningTest {

    private Configuration previousConfiguration;

    @BeforeEach
    public void setup() {
        previousConfiguration = ConfigurationRegistry.get();
    }

    @AfterEach
    public void cleanup() {
        ConfigurationRegistry.initialize(previousConfiguration);
    }

    @Test
    public void test_creating_a_service_does_not_change_the_configured_version() {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion("2.2").build());
        assertThat(new UCUMService(UcumVersion.V2_1).getUCUMVersion()).isEqualTo(UcumVersion.V2_1);
        assertThat(ConfigurationRegistry.get().getUCUMVersionAsEnum()).isEqualTo(UcumVersion.V2_2);
        assertThat(new UCUMService().getUCUMVersion()).isEqualTo(UcumVersion.V2_2);
    }

    @Test
    public void test_changing_the_configuration_does_not_change_existing_services() {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion("2.2").build());
        UCUMService service = new UCUMService();
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion("2.3").build());

        assertThat(service.getUCUMVersion()).isEqualTo(UcumVersion.V2_2);
        assertThat(service.validateToBool("Torr")).isTrue();
        assertThat(service.validateToBool("[Torr]")).isFalse();
    }

    @Test
    public void test_custom_services_need_the_same_version() {
        Printer printer = new Printer();
        Validator validator = new Validator(UcumVersion.V2_2);
        Canonicalizer canonicalizer = new Canonicalizer(printer, validator);
        Converter converter = new Converter(printer, validator);
        RelationChecker relationChecker = new RelationChecker(UcumVersion.V2_2, printer, validator);

        assertThat(new UCUMService(UcumVersion.V2_2, canonicalizer, converter, validator, relationChecker, printer).getConverterService()).isSameAs(converter);
        assertThatThrownBy(() -> new UCUMService(UcumVersion.V2_3, canonicalizer, converter, validator, relationChecker, printer))
                .hasMessageContaining("different version");
    }

    @Test
    public void test_default_UCUM_version_is_2_3() {
        ConfigurationRegistry.initialize(null);
        assertThat(new UCUMService().getUCUMVersion()).isEqualTo(UcumVersion.V2_3);
    }

    @Test
    public void test_UCUM_version_2_2_is_loaded() {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion("2.2").build());

        UCUMService service = new UCUMService();
        assertThat(service.getUCUMVersion()).isEqualTo(UcumVersion.V2_2);
        assertThat(service.getUCUMRegistry().getUCUMUnit("[NTU]")).isNotEmpty();
        assertThat(service.getUCUMRegistry().getUCUMUnit("[FNU]")).isNotEmpty();
    }

    @Test
    public void test_UCUM_version_2_1_is_loaded() {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion("2.1").build());

        UCUMService service = new UCUMService();
        assertThat(service.getUCUMVersion()).isEqualTo(UcumVersion.V2_1);
        assertThat(service.getUCUMRegistry().getUCUMUnit("[NTU]")).isEmpty();
        assertThat(service.getUCUMRegistry().getUCUMUnit("[FNU]")).isEmpty();
    }

    @Test
    public void test_unknown_UCUM_version_throws() {
        assertThatThrownBy(() -> ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion("1.9").build()));
    }
}
