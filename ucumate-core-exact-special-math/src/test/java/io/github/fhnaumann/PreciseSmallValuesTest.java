package io.github.fhnaumann;

import io.github.fhnaumann.funcs.ConverterService;
import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.model.special.SpecialUnits;
import io.github.fhnaumann.util.PreciseDecimal;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.math.MathContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Small results must keep their significant digits instead of being rounded to 0 (issue #110).
 */
public class PreciseSmallValuesTest {

    private static final BigDecimal MAX_RELATIVE_ERROR = new BigDecimal("1e-30");

    private static UCUMService service;

    @BeforeAll
    public static void setUp() {
        SpecialUnits.setProvider(new PreciseSpecialUnitsFunctionProvider());
        service = new UCUMService();
    }

    @ParameterizedTest(name = "{0} {1} = {3} {2}")
    @CsvSource(quoteCharacter = '`', textBlock = """
            1, fm3, Gm3, 1e-72
            1, fm3, Mm3, 1e-63
            1, 10*-60, 1, 1e-60
            1, [m_e], Yg, 9.1093837139e-52
            1, [m_p], Yg, 1.67262192595e-48
            -1, fm3, Gm3, -1e-72
            12, [hp'_C], 1, 1e-24
            30, [hp'_C], 1, 1e-60
            14, [pH], mol/l, 1e-14
            200, [hp'_C], 1, 1e-400
            """)
    public void small_result_keeps_its_digits(String factor, String from, String to, BigDecimal expected) {
        assertThat(service.convert(factor, from, to))
                .isInstanceOfSatisfying(ConverterService.Success.class, success -> assertCloseTo(success.conversionFactor(), expected));
    }

    private static void assertCloseTo(PreciseDecimal actual, BigDecimal expected) {
        // relative and not absolute, because any small value (including 0) is absolutely close to another small value
        BigDecimal relativeError = actual.getValue().subtract(expected).abs().divide(expected.abs(), MathContext.DECIMAL128);
        assertThat(relativeError).as("%s should be %s", actual, expected).isLessThanOrEqualTo(MAX_RELATIVE_ERROR);
    }
}
