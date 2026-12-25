package io.github.fhnaumann;

import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.Converter;
import io.github.fhnaumann.funcs.ConverterService;
import io.github.fhnaumann.funcs.RelationChecker;
import io.github.fhnaumann.funcs.RelationCheckerService;
import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.util.PreciseDecimal;
import io.github.fhnaumann.util.VersionSpecificUCUMRegistry;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/**
 * The services have to use the definitions of their own UCUM version, regardless of the configured one.
 *
 * @author Felix Naumann
 */
public class VersionIsolationTest {

    private Configuration previousConfiguration;

    @BeforeEach
    public void setup() {
        previousConfiguration = ConfigurationRegistry.get();
    }

    @AfterEach
    public void cleanup() {
        ConfigurationRegistry.initialize(previousConfiguration);
    }

    @ParameterizedTest(name = "{0} configured, {1}: {2} -> {3}")
    @CsvSource({
            // eq is defined as 1 mol, so it only changes through its nested definition
            "V2_3, V2_1, mol, 1, 602213670000000000000000",
            "V2_3, V2_1, eq, 1, 602213670000000000000000",
            "V2_3, V2_1, eV, J, 0.000000000000000000160217733",
            "V2_3, V2_1, ph, lx, 0.0001",
            "V2_3, V2_2, ph, lx, 0.0001",
            "V2_1, V2_2, eq, 1, 602214076000000000000000",
            "V2_1, V2_2, eV, J, 0.0000000000000000001602176634",
            "V2_1, V2_3, eq, 1, 602214076000000000000000",
            "V2_1, V2_3, eV, J, 0.0000000000000000001602176634",
            "V2_1, V2_3, ph, lx, 10000",
    })
    public void converter_uses_its_own_version(UcumVersion configured, UcumVersion version, String from, String to, String expected) {
        configure(configured);
        Converter converter = new Converter(version, new Printer(), new Validator(version));

        assertThat(converter.convert(from, to)).isEqualTo(new ConverterService.Success(new PreciseDecimal(expected)));
    }

    @ParameterizedTest(name = "{0} configured, {1}: 1 rad -> {2} %[slope]")
    @CsvSource({
            // the only special unit that changed, its function is not covered by the EssenceDefinitionsTest
            "V2_3, V2_2, 92.6216",
            "V2_2, V2_3, 155.7408",
    })
    public void special_functions_use_their_own_version(UcumVersion configured, UcumVersion version, double expected) {
        configure(configured);
        Converter converter = new Converter(version, new Printer(), new Validator(version));

        assertThat(converter.convert("rad", "%[slope]")).isInstanceOfSatisfying(ConverterService.Success.class,
                success -> assertThat(Double.parseDouble(success.conversionFactor().toString())).isCloseTo(expected, within(0.0001)));
    }

    @Test
    public void relation_checker_uses_its_own_version() {
        configure(UcumVersion.V2_3);
        assertThat(checkRelation(UcumVersion.V2_2, "10000.ph", "lx")).isInstanceOf(RelationCheckerService.IsEqual.class);
        assertThat(checkRelation(UcumVersion.V2_2, "ph", "10000.lx")).isInstanceOf(RelationCheckerService.IsCommensurable.class);

        configure(UcumVersion.V2_2);
        assertThat(checkRelation(UcumVersion.V2_3, "ph", "10000.lx")).isInstanceOf(RelationCheckerService.IsEqual.class);
        assertThat(checkRelation(UcumVersion.V2_3, "10000.ph", "lx")).isInstanceOf(RelationCheckerService.IsCommensurable.class);
    }

    @ParameterizedTest(name = "created in the order {0}, {1}, {2}")
    @CsvSource({
            "V2_1, V2_2, V2_3",
            "V2_1, V2_3, V2_2",
            "V2_2, V2_1, V2_3",
            "V2_2, V2_3, V2_1",
            "V2_3, V2_1, V2_2",
            "V2_3, V2_2, V2_1",
    })
    public void services_with_different_versions_do_not_influence_each_other(UcumVersion first, UcumVersion second, UcumVersion third) {
        Map<UcumVersion, UCUMService> services = new EnumMap<>(UcumVersion.class);
        for(UcumVersion version : List.of(first, second, third)) {
            services.put(version, new UCUMService(version));
        }

        assertConversions(services.get(UcumVersion.V2_1), "0.0001", "602213670000000000000000", "0.000000000000000000160217733");
        assertConversions(services.get(UcumVersion.V2_2), "0.0001", "602214076000000000000000", "0.0000000000000000001602176634");
        assertConversions(services.get(UcumVersion.V2_3), "10000", "602214076000000000000000", "0.0000000000000000001602176634");
    }

    private static void assertConversions(UCUMService service, String phInLux, String eqInUnity, String eVInJoule) {
        assertThat(service.convert("ph", "lx")).isEqualTo(new ConverterService.Success(new PreciseDecimal(phInLux)));
        assertThat(service.convert("eq", "1")).isEqualTo(new ConverterService.Success(new PreciseDecimal(eqInUnity)));
        assertThat(service.convert("eV", "J")).isEqualTo(new ConverterService.Success(new PreciseDecimal(eVInJoule)));
        assertThat(service.validateToBool("[Torr]")).isEqualTo(service.getUCUMVersion() == UcumVersion.V2_3);
        // the printer parses strings as well
        assertThat(service.getPrinterService().parseOrError("ph")).isEqualTo(service.parseOrError("ph"));
    }

    @ParameterizedTest
    @EnumSource(UcumVersion.class)
    public void every_definition_is_parsed_without_the_configured_flags(UcumVersion version) {
        ConfigurationRegistry.initialize(Configuration.builder().enablePrefixOnNonMetricUnits(false).allowAnnotAfterParens(false).enableMolMassConversion(false).build());
        VersionSpecificUCUMRegistry registry = new VersionSpecificUCUMRegistry(version);

        assertThat(registry.getDefinedUnits()).isNotEmpty()
                .allSatisfy(unit -> assertThat(registry.getDefinedUnitSourceDefinition(unit, false)).isNotNull());
    }

    @ParameterizedTest(name = "{2} parsed with {0}, used with {1}")
    @CsvSource({
            "V2_3, V2_2, ph",
            "V2_2, V2_3, ph",
            "V2_3, V2_2, kg/(m.ph2)",
            "V2_3, V2_1, mol",
            // doesn't exist in 2.2
            "V2_3, V2_2, [Torr]",
            // the arbitrary unit is not reached by the check for mol
            "V2_3, V2_2, mol.[UA]",
    })
    public void terms_with_definitions_of_another_version_are_rejected(UcumVersion parsedWith, UcumVersion usedWith, String input) {
        UCUMExpression.Term term = new Validator(parsedWith).validate(input) instanceof Validator.Success success ? success.term() : null;
        Validator validator = new Validator(usedWith);
        Canonicalizer canonicalizer = new Canonicalizer(usedWith, new Printer(), validator);
        Converter converter = new Converter(usedWith, new Printer(), validator);
        RelationChecker relationChecker = new RelationChecker(usedWith, new Printer(), validator);

        assertThat(term).isNotNull();
        assertRejected(() -> canonicalizer.canonicalize(term), usedWith);
        assertRejected(() -> converter.convert(term, term), usedWith);
        assertRejected(() -> relationChecker.checkRelation(term, term), usedWith);
        assertRejected(() -> relationChecker.checkCommensurable(term, term), usedWith);
    }

    @Test
    public void terms_with_the_same_definitions_can_be_used_with_every_version() {
        UCUMExpression.Term from = ((Validator.Success) new Validator(UcumVersion.V2_3).validate("mg/dL")).term();
        UCUMExpression.Term to = ((Validator.Success) new Validator(UcumVersion.V2_1).validate("g/L")).term();
        Converter converter = new Converter(UcumVersion.V2_2, new Printer(), new Validator(UcumVersion.V2_2));

        assertThat(converter.convert(from, to)).isEqualTo(new ConverterService.Success(new PreciseDecimal("0.01")));
    }

    @Test
    public void arbitrary_units_with_the_same_definition_are_equal() {
        // the description of [BAU] differs between 2.2 and 2.3
        UCUMExpression.Term term2_2 = ((Validator.Success) new Validator(UcumVersion.V2_2).validate("[BAU]")).term();
        UCUMExpression.Term term2_3 = ((Validator.Success) new Validator(UcumVersion.V2_3).validate("[BAU]")).term();
        RelationChecker relationChecker = new RelationChecker(UcumVersion.V2_3, new Printer(), new Validator(UcumVersion.V2_3));

        assertThat(term2_2).isNotEqualTo(term2_3);
        assertThat(relationChecker.checkRelation(term2_2, term2_3)).isInstanceOf(RelationCheckerService.IsEqual.class);
    }

    @Test
    public void unknown_definitions_are_rejected() {
        VersionSpecificUCUMRegistry registry2_2 = new VersionSpecificUCUMRegistry(UcumVersion.V2_2);
        UCUMDefinition.DefinedUnit ph2_3 = new VersionSpecificUCUMRegistry(UcumVersion.V2_3).getDefinedUnit("ph").orElseThrow();

        assertThatThrownBy(() -> registry2_2.getDefinedUnitSourceDefinition(ph2_3, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("'ph' is not defined like this in UCUM 2.2");
    }

    private static void configure(UcumVersion version) {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion(version.getVersion()).build());
    }

    private static RelationCheckerService.RelationResult checkRelation(UcumVersion version, String term1, String term2) {
        RelationChecker relationChecker = new RelationChecker(version, new Printer(), new Validator(version));
        return relationChecker.checkRelation(relationChecker.parseOrError(term1), relationChecker.parseOrError(term2));
    }

    private static void assertRejected(ThrowingCallable call, UcumVersion version) {
        assertThatThrownBy(call)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("is not defined like this in UCUM " + version.getVersion());
    }
}
