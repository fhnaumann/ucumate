package io.github.fhnaumann;

import io.github.fhnaumann.funcs.UCUMService;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.util.UCUMRegistry;
import io.github.fhnaumann.util.VersionSpecificUCUMRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Many print symbols contain markup in the essence file, i.e. <code>a&lt;sub&gt;j&lt;/sub&gt;</code>.
 *
 * @author Felix Naumann
 */
public class PrintSymbolTest {

    @ParameterizedTest
    @CsvSource({
            "m[H2O], m\u00A0H2O",
            "a_j, aj",
            "[c], c",
            "[eps_0], ε0",
            "[g], gn",
            "cal_[15], cal15°C",
            "[in_i'Hg], in\u00A0Hg",
            "[foz_us], oz fl",
            "[FEU], ''",
            "[HP],"
    })
    public void markup_is_removed_from_print_symbol(String code, String expected) {
        UCUMDefinition.Concept concept = UCUMRegistry.getInstance().getVersionSpecificUCUMRegistry(UcumVersion.V2_3).getConcept(code).orElseThrow();
        assertThat(concept.printSymbol()).isEqualTo(expected);
    }

    @Test
    public void expressive_syntax_contains_complete_print_symbol() {
        assertThat(new UCUMService(UcumVersion.V2_3).print("m[H2O]", Printer.PrintType.EXPRESSIVE_UCUM_SYNTAX)).isEqualTo("m\u00A0H2O (meter of water column)");
    }

    /**
     * The essence file is read without the registry, so the expected values don't depend on the code that is tested.
     */
    @ParameterizedTest
    @EnumSource(UcumVersion.class)
    public void print_symbols_match_the_text_in_the_essence_file(UcumVersion version) throws Exception {
        VersionSpecificUCUMRegistry registry = UCUMRegistry.getInstance().getVersionSpecificUCUMRegistry(version);
        Document essence = readEssence(version);

        assertThat(printSymbolsOf(registry.getPrefixes())).isNotEmpty().isEqualTo(readPrintSymbols(essence, "prefix"));
        assertThat(printSymbolsOf(registry.getBaseUnits())).isNotEmpty().isEqualTo(readPrintSymbols(essence, "base-unit"));
        assertThat(printSymbolsOf(registry.getDefinedUnits())).isNotEmpty().isEqualTo(readPrintSymbols(essence, "unit"));
    }

    private static Map<String, String> printSymbolsOf(Collection<? extends UCUMDefinition.Concept> concepts) {
        Map<String, String> printSymbols = new HashMap<>();
        concepts.forEach(concept -> printSymbols.put(concept.code(), concept.printSymbol()));
        return printSymbols;
    }

    private static Map<String, String> readPrintSymbols(Document essence, String tagName) {
        Map<String, String> printSymbols = new HashMap<>();
        NodeList concepts = essence.getElementsByTagName(tagName);
        for(int i = 0; i < concepts.getLength(); i++) {
            Element concept = (Element) concepts.item(i);
            Element printSymbol = (Element) concept.getElementsByTagName("printSymbol").item(0);
            // whitespace with a line break is only indentation
            printSymbols.put(concept.getAttribute("Code"), printSymbol == null ? null : printSymbol.getTextContent().replaceAll("\\s*\\n\\s*", ""));
        }
        return printSymbols;
    }

    private static Document readEssence(UcumVersion version) throws Exception {
        String essenceFile = "/ucum-essence-%s.xml".formatted(version.getVersion().replace(".", "_"));
        try (InputStream input = PrintSymbolTest.class.getResourceAsStream(essenceFile)) {
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(input);
        }
    }
}
