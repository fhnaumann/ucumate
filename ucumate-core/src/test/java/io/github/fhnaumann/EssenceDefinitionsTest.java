package io.github.fhnaumann;

import io.github.fhnaumann.configuration.Configuration;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.CanonicalizerService;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.util.PreciseDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Compares every unit with its definition in the essence file of the same UCUM version, i.e. <code>ph</code> has to be
 * the same as <code>10000 lx</code> in 2.3. New versions are included automatically.
 * <br>
 * The essence file is read without the registry, so the expected values don't depend on the code that is tested.
 *
 * @author Felix Naumann
 */
public class EssenceDefinitionsTest {

    private record Definition(String code, String value, String unit) {}

    private Configuration previousConfiguration;

    @BeforeEach
    public void setup() {
        previousConfiguration = ConfigurationRegistry.get();
    }

    @AfterEach
    public void cleanup() {
        ConfigurationRegistry.initialize(previousConfiguration);
    }

    private static Stream<Arguments> versions() {
        return Arrays.stream(UcumVersion.values())
                .flatMap(version -> Arrays.stream(UcumVersion.values()).map(configured -> Arguments.of(version, configured)));
    }

    @ParameterizedTest(name = "{0} with {1} configured")
    @MethodSource("versions")
    public void units_match_their_definition(UcumVersion version, UcumVersion configured) throws Exception {
        ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion(configured.getVersion()).build());
        Canonicalizer canonicalizer = new Canonicalizer(version, new Printer(), new Validator(version));
        List<Definition> definitions = readDefinitions(version);

        assertThat(definitions).hasSizeGreaterThan(200)
                .allSatisfy(definition -> {
                    CanonicalizerService.CanonicalizationResult expected = canonicalizer.canonicalize(new PreciseDecimal(definition.value()), definition.unit());
                    assertThat(expected).isInstanceOfAny(CanonicalizerService.Success.class, CanonicalizerService.TermHasArbitraryUnit.class);
                    assertThat(canonicalizer.canonicalize(definition.code())).isEqualTo(expected);
                });
    }

    private static List<Definition> readDefinitions(UcumVersion version) throws Exception {
        String essenceFile = "/ucum-essence-%s.xml".formatted(version.getVersion().replace(".", "_"));
        List<Definition> definitions = new ArrayList<>();
        try (InputStream input = EssenceDefinitionsTest.class.getResourceAsStream(essenceFile)) {
            NodeList units = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(input).getElementsByTagName("unit");
            for(int i = 0; i < units.getLength(); i++) {
                Element unit = (Element) units.item(i);
                Element value = (Element) unit.getElementsByTagName("value").item(0);
                boolean isSpecial = "yes".equals(unit.getAttribute("isSpecial"));
                boolean isArbitraryWithoutDefinition = "yes".equals(unit.getAttribute("isArbitrary")) && "1".equals(value.getAttribute("Unit"));
                // special units are defined by a function, which is not part of the file
                if(!isSpecial && !isArbitraryWithoutDefinition) {
                    definitions.add(new Definition(unit.getAttribute("Code"), value.getAttribute("value"), value.getAttribute("Unit")));
                }
            }
        }
        return definitions;
    }
}
