package io.github.fhnaumann;

import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.model.UcumVersion;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Felix Naumann
 */
public class FeedbackValidatorSPITest {

    @Test
    public void test_spi_provider_is_auto_discovered_when_accessing_UCUMService() {
        UCUMService service = new UCUMService();
        assertThat(service.getValidatorService())
                .withFailMessage("Failed to auto discover FeedbackValidator from SPI META-INF services.")
                .isExactlyInstanceOf(FeedbackValidator.class);
    }

    @Test
    public void test_every_service_gets_a_validator_with_its_own_version() {
        List<UCUMService> services = Arrays.stream(UcumVersion.values()).map(UCUMService::new).toList();

        assertThat(services).allSatisfy(service -> {
            assertThat(service.getValidatorService()).isExactlyInstanceOf(FeedbackValidator.class);
            assertThat(service.getValidatorService().getUCUMVersion()).isEqualTo(service.getUCUMVersion());
            assertThat(service.validateToBool("[Torr]")).isEqualTo(service.getUCUMVersion() == UcumVersion.V2_3);
        });
    }
}
