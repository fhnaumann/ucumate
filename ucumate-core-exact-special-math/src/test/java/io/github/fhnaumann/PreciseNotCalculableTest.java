package io.github.fhnaumann;

import io.github.fhnaumann.configuration.Limits;
import io.github.fhnaumann.funcs.CanonicalizerService;
import io.github.fhnaumann.funcs.ConverterService;
import io.github.fhnaumann.funcs.RelationCheckerService;
import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.funcs.ValidatorService;
import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.model.special.SpecialUnits;
import io.github.fhnaumann.util.PreciseDecimal;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

/**
 * Values that are undefined or too large must be a failure and not a wrong result or an exception (issues #94 and #110).
 */
public class PreciseNotCalculableTest {

    private static UCUMService service;

    @BeforeAll
    public static void setUp() {
        SpecialUnits.setProvider(new PreciseSpecialUnitsFunctionProvider());
        service = new UCUMService();
    }

    @ParameterizedTest(name = "{0} {1} -> {2}")
    @CsvSource(quoteCharacter = '`', textBlock = """
            0, mol/l, [pH]
            -1, mol/l, [pH]
            0, 1, [hp'_C]
            0, 1, dB
            -1, m/s2, [m/s2/Hz^(1/2)]
            1, m/0, m
            """)
    public void conversion_without_a_result_is_a_failure(String factor, String from, String to) {
        assertThat(service.convert(factor, from, to))
                .isInstanceOfSatisfying(ConverterService.FailedCanonicalization.class, failure -> assertThat(failure.failedCanonicalization())
                        .isInstanceOf(CanonicalizerService.NotCalculable.class));
    }

    @ParameterizedTest(name = "{0} {1} -> {2}")
    @CsvSource(quoteCharacter = '`', textBlock = """
            1, kB, 1
            1, MB, 1
            1, GB, 1
            1000000000, [hp'_X], 1
            1, Ym299, [m/s2/Hz^(1/2)]
            """)
    public void huge_calculated_values_exceed_the_limit(String factor, String from, String to) {
        ConverterService.ConversionResult result = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> service.convert(factor, from, to));
        assertThat(result).isInstanceOf(ValidatorService.LimitExceeded.class);
    }

    @Test
    public void limit_can_be_changed_per_instance() {
        UCUMService higherLimit = new UCUMService(UcumVersion.getLatest(), new Limits(true, 1000, 300, 2000));
        assertThat(higherLimit.canonicalize("kB")).isInstanceOf(CanonicalizerService.Success.class);
        assertThat(higherLimit.convert("1000", "[hp'_C]", "1")).isInstanceOf(ConverterService.Success.class);
        assertThat(service.checkRelation(service.parseOrError("kB"), service.parseOrError("B"))).isInstanceOf(ValidatorService.LimitExceeded.class);
        // the decimal places of a calculated value are not counted
        UCUMService lowerLimit = new UCUMService(UcumVersion.getLatest(), new Limits(true, 1000, 300, 10));
        assertThat(lowerLimit.convert("3", "mol/l", "[pH]")).isInstanceOf(ConverterService.Success.class);
    }

    @Test
    public void commensurability_does_not_depend_on_the_magnitude() {
        assertThat(service.checkCommensurable("GB", "B")).isInstanceOf(RelationCheckerService.IsCommensurable.class);
    }

    /**
     * Any special unit must have a result or a failure, but never throw an exception (issue #110). The other units don't use the
     * exact math, they are tested in ucumate-core.
     */
    @ParameterizedTest
    @ValueSource(strings = {"0", "0e3", "1", "-1", "1e-50", "-1e400", "1e999"})
    public void special_units_never_throw(String factor) {
        List<String> units = new ArrayList<>();
        service.getUCUMRegistry().getUCUMUnits().stream()
                .filter(UCUMDefinition.SpecialUnit.class::isInstance)
                .forEach(unit -> List.of("", "0.", "y", "k", "Y").forEach(prefix -> units.add(prefix + unit.code())));
        assertThat(units).isNotEmpty();
        SoftAssertions softly = new SoftAssertions();
        for(String unit : units) {
            softly.assertThatCode(() -> {
                UCUMExpression.Term term = service.parseOrError(unit);
                UCUMExpression.Term canonicalTerm = dimensionOf(unit);
                service.canonicalize(factor, term);
                service.convert(factor, unit, "1");
                service.convert(new PreciseDecimal(factor), term, canonicalTerm);
                service.convert(new PreciseDecimal(factor), canonicalTerm, term);
                service.checkRelation(term, service.parseOrError("1"));
                service.checkCommensurable(unit, "1");
            }).as(unit).doesNotThrowAnyException();
        }
        softly.assertAll();
    }

    private static UCUMExpression.Term dimensionOf(String unit) {
        String withoutZero = unit.replaceFirst("^0\\.", "");
        return switch (service.canonicalize("1", withoutZero)) {
            case CanonicalizerService.Success success -> success.canonicalTerm();
            case CanonicalizerService.FailedCanonicalization failed -> service.parseOrError("1");
        };
    }
}
