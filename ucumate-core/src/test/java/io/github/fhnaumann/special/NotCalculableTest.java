package io.github.fhnaumann.special;

import io.github.fhnaumann.funcs.CanonicalizerService;
import io.github.fhnaumann.funcs.ConverterService;
import io.github.fhnaumann.funcs.RelationCheckerService;
import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.util.PreciseDecimal;
import io.github.fhnaumann.util.VersionSpecificUCUMRegistry;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Values that are undefined or out of range must be a failure and not a wrong result or an exception (issues #94 and #110).
 */
public class NotCalculableTest {

    private static UCUMService service;

    @BeforeAll
    public static void setUp() {
        service = new UCUMService();
    }

    @ParameterizedTest(name = "{0} {1} -> {2}")
    @CsvSource(quoteCharacter = '`', textBlock = """
            0, mol/l, [pH], not defined
            -1, mol/l, [pH], not defined
            0, 1, [hp'_C], not defined
            0, 1, dB, not defined
            0, Pa, dB[SPL], not defined
            -1, m/s2, [m/s2/Hz^(1/2)], not defined
            310, B, 1, range of a double
            -400, [pH], mol/l, range of a double
            1e-400, mol/l, [pH], range of a double
            1, GB, 1, range of a double
            1, m/0, m, Division by zero
            1, m, 0.m, Division by zero
            """)
    public void conversion_without_a_result_is_a_failure(String factor, String from, String to, String reason) {
        assertThat(service.convert(factor, from, to))
                .isInstanceOfSatisfying(ConverterService.FailedCanonicalization.class, failure -> assertThat(failure.failedCanonicalization())
                        .isInstanceOfSatisfying(CanonicalizerService.NotCalculable.class, notCalculable -> assertThat(notCalculable.reason()).contains(reason)));
    }

    @Test
    public void too_small_for_a_double_is_rounded_to_zero() {
        assertThat(service.convert("200", "[hp'_C]", "1"))
                .isInstanceOfSatisfying(ConverterService.Success.class, success -> assertThat(success.conversionFactor().getValue()).isZero());
    }

    @ParameterizedTest
    @ValueSource(strings = {"m/0", "/0", "1/0", "kg/(0.m)", "kB", "GB"})
    public void canonicalization_without_a_result_is_a_failure(String unit) {
        assertThat(service.canonicalize(unit)).isInstanceOf(CanonicalizerService.NotCalculable.class);
        assertThat(service.checkRelation(service.parseOrError(unit), service.parseOrError(unit))).isInstanceOf(RelationCheckerService.Failure.class);
    }

    @Test
    public void commensurability_does_not_depend_on_the_magnitude() {
        assertThat(service.checkCommensurable("kB", "B")).isInstanceOf(RelationCheckerService.IsCommensurable.class);
        assertThat(service.checkCommensurable("GB", "m")).isInstanceOf(RelationCheckerService.NotCommensurable.class);
        assertThat(service.checkCommensurable("m/0", "m")).isInstanceOf(RelationCheckerService.NotCommensurable.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0e3", "0E+5", "0e-3", "0.0", "000"})
    public void zero_can_be_written_in_any_notation(String zero) {
        assertThat(service.convert(zero, "m", "cm"))
                .isInstanceOfSatisfying(ConverterService.Success.class, success -> assertThat(success.conversionFactor().getValue()).isZero());
    }

    /**
     * Any valid unit must have a result or a failure, but never throw an exception (issue #110).
     */
    @ParameterizedTest
    @ValueSource(strings = {"0", "0e3", "1", "-1", "1e-400", "-1e400", "1e999"})
    public void valid_units_never_throw(String factor) {
        VersionSpecificUCUMRegistry registry = service.getUCUMRegistry();
        List<String> units = new ArrayList<>();
        registry.getUCUMUnits().forEach(unit -> {
            units.add(unit.code());
            units.add("0." + unit.code());
            if(unit instanceof UCUMDefinition.SpecialUnit) {
                registry.getPrefixes().forEach(prefix -> units.add(prefix.code() + unit.code()));
            }
            else {
                units.add(unit.code() + "/0");
            }
        });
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
        String withoutZero = unit.replaceFirst("^0\\.", "").replaceFirst("/0$", "");
        return switch (service.canonicalize("1", withoutZero)) {
            case CanonicalizerService.Success success -> success.canonicalTerm();
            case CanonicalizerService.FailedCanonicalization failed -> service.parseOrError("1");
        };
    }
}
