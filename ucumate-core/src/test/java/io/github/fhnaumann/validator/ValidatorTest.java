package io.github.fhnaumann.validator;

import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.ValidatorService;
import io.github.fhnaumann.funcs.printer.UCUMSyntaxPrinter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class ValidatorTest {

    private static Validator validator;

    @BeforeAll
    public static void init() {
        validator = new Validator();
    }

    @ParameterizedTest
    @DisplayName("Validation works as expected")
    @MethodSource("provide_validator_input_strings")
    public void test(VTestCase vTestCase) {
        Validator.ValidationResult result = validator.validate(vTestCase.actual());
        assertThat(result)
                .isInstanceOf(Validator.Success.class)
                .extracting(Validator.Success.class::cast)
                .extracting(ValidatorService.Success::term)
                .extracting(term -> new UCUMSyntaxPrinter().print(term))
                .isEqualTo(vTestCase.expectedDisplay());
    }

    @Test
    public void test2() {
        Validator.ValidationResult result = validator.validate("g{正}");
        System.out.println(result);
    }

    @ParameterizedTest
    @DisplayName("Annotations may contain text that is a unit symbol outside of an annotation")
    @ValueSource(strings = {"50% dextrose", "10*6 cells", "[ppm]", "g%", "%[slope]"})
    public void unit_symbols_are_allowed_in_annotations(String annotation) {
        String input = "mg{%s}/L".formatted(annotation);
        assertThat(validator.validate(input))
                .isInstanceOf(Validator.Success.class)
                .extracting(Validator.Success.class::cast)
                .extracting(success -> new UCUMSyntaxPrinter().print(success.term()))
                .isEqualTo(input);
    }

    private static Stream<VTestCase> provide_validator_input_strings() {
        return Stream.of(
                test("m", "m"),
                test("m/s", "m/s"),
                test("m/(s.g)", "m/(s.g)")
        );
    }

    public record VTestCase(String actual, String expectedDisplay) {
        @Override
        public String toString() {
            return String.format("%s -> %s", actual, expectedDisplay);
        }
    }

    private static VTestCase test(String actual, String expectedDisplay) {
        return new VTestCase(actual, expectedDisplay);
    }
}
