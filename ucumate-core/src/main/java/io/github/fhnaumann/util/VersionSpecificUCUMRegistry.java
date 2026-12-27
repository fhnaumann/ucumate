package io.github.fhnaumann.util;

import com.fasterxml.jackson.dataformat.xml.JacksonXmlModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.github.fhnaumann.builders.SoloTermBuilder;
import io.github.fhnaumann.configuration.ConfigurationRegistry;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Contains the definitions of a single UCUM version. The definition of a unit is parsed with this version when it is needed
 * for the first time. The registry can be used from several threads.
 *
 * @author Felix Naumann
 */
public class VersionSpecificUCUMRegistry implements IUCUMRegistry {

    private static final Logger log = LoggerFactory.getLogger(VersionSpecificUCUMRegistry.class);

    private final UcumVersion version;
    private final UCUMDefinition.UCUMEssence ucumEssence;
    private final Map<String, UCUMDefinition.UCUMPrefix> prefixes;
    private final Map<String, UCUMDefinition.BaseUnit> baseUnits;
    private final Map<String, UCUMDefinition.DefinedUnit> definedUnits;

    private final Map<String, UCUMExpression.Term> definedUnitSourceDefinitions = new ConcurrentHashMap<>();

    public VersionSpecificUCUMRegistry(UcumVersion version) {
        this.version = version;
        final String ucumEssenceFileString = "ucum-essence-%s.xml".formatted(version.getVersion().replace(".", "_"));
        this.ucumEssence = loadUCUMEssence(VersionSpecificUCUMRegistry.class.getClassLoader().getResourceAsStream(ucumEssenceFileString));
        this.prefixes = identityFromList(ucumEssence.prefixes());
        this.baseUnits = identityFromList(ucumEssence.baseUnits());
        this.definedUnits = identityFromList(ucumEssence.definedUnits());
    }

    @Override
    public List<UCUMDefinition.Concept> getAll() {
        List<UCUMDefinition.Concept> all = new ArrayList<>();
        all.addAll(prefixes.values());
        all.addAll(baseUnits.values());
        all.addAll(definedUnits.values());
        return all;
    }

    @Override
    public Optional<UCUMDefinition.Concept> getConcept(String concept) {
        UCUMDefinition.BaseUnit baseUnit = (UCUMDefinition.BaseUnit) getConceptFrom(concept, baseUnits);
        if(baseUnit != null) {
            return Optional.of(baseUnit);
        }
        UCUMDefinition.DefinedUnit definedUnit = (UCUMDefinition.DefinedUnit) getConceptFrom(concept, definedUnits);
        if(definedUnit != null) {
            return Optional.of(definedUnit);
        }
        // Prefer unit matches over prefix matches
        UCUMDefinition.Concept prefix = getConceptFrom(concept, prefixes);
        if(prefix != null) {
            return Optional.of(prefix);
        }
        return Optional.empty();
    }

    private UCUMDefinition.Concept getConceptFrom(String concept, Map<String, ? extends UCUMDefinition.Concept> source) {
        return source.get(concept);
    }

    @Override
    public Collection<UCUMDefinition.UCUMPrefix> getPrefixes() {
        return prefixes.values();
    }

    @Override
    public Collection<UCUMDefinition.BaseUnit> getBaseUnits() {
        return baseUnits.values();
    }

    @Override
    public Collection<UCUMDefinition.DefinedUnit> getDefinedUnits() {
        return definedUnits.values();
    }

    @Override
    public Optional<UCUMDefinition.UCUMPrefix> getPrefix(String prefix) {
        return Optional.ofNullable(prefixes.get(prefix));
    }

    @Override
    public Optional<UCUMDefinition.BaseUnit> getBaseUnit(String baseUnit) {
        return Optional.ofNullable(baseUnits.get(baseUnit));
    }

    @Override
    public Optional<UCUMDefinition.DefinedUnit> getDefinedUnit(String definedUnit) {
        return Optional.ofNullable(definedUnits.get(definedUnit));
    }

    /**
     * @throws IllegalArgumentException If the unit is not defined like this in this UCUM version.
     */
    @Override
    public UCUMExpression.Term getDefinedUnitSourceDefinition(UCUMDefinition.DefinedUnit definedUnit, boolean enableMolarMassConversion) {
        UCUMDefinition.DefinedUnit ownUnit = definedUnits.get(definedUnit.code());
        if(ownUnit == null || !hasSameDefinition(ownUnit, definedUnit)) {
            throw new IllegalArgumentException("'%s' is not defined like this in UCUM %s. Was the term parsed by a service with another UCUM version? Pass the unit as a string instead.".formatted(definedUnit.code(), version.getVersion()));
        }
        UCUMExpression.Term term = definedUnitSourceDefinitions.get(ownUnit.code());
        if(term == null) {
            // several threads may parse the same definition, but the result is always the same
            term = translateUnitInsideDefinedUnitToTerm(ownUnit);
            definedUnitSourceDefinitions.put(ownUnit.code(), term);
        }
        if(definedUnit.code().equals("mol") && (enableMolarMassConversion && ConfigurationRegistry.get().isEnableMolMassConversion())) {
            log.debug("Changed the definition of mol (dimless) to have to point to g (mass). The required substance's molar mass has to be provided from the outer scope.");
            /*
            If the mol unit requested and mol<->mass conversion is enabled, then convert mol to gram instead.
            The substance's molar mass has to be provided from outside.
            mol = X * g, where X is provided by the user
             */
            return SoloTermBuilder.builder().withoutPrefix(getBaseUnit("g").orElseThrow()).noExpNoAnnot().asTerm().build();
        }
        return term;
    }

    /**
     * Only compares what the results depend on. The names, symbols and case-insensitive codes of many units (i.e. <code>L</code>)
     * differ between the UCUM versions even though the definition is the same.
     */
    private static boolean hasSameDefinition(UCUMDefinition.DefinedUnit unit1, UCUMDefinition.DefinedUnit unit2) {
        if(unit1 == unit2) {
            return true;
        }
        return unit1.getClass() == unit2.getClass()
                && Objects.equals(unit1.value().unit(), unit2.value().unit())
                && Objects.equals(unit1.value().conversionFactor(), unit2.value().conversionFactor())
                && Objects.equals(unit1.value().function(), unit2.value().function());
    }

    @Override
    public Optional<UCUMDefinition.UCUMUnit> getUCUMUnit(String unit) {
        Optional<UCUMDefinition.BaseUnit> optionalBaseUnit = getBaseUnit(unit);
        if(optionalBaseUnit.isPresent()) {
            return Optional.of(optionalBaseUnit.get());
        }
        Optional<UCUMDefinition.DefinedUnit> optionalDefinedUnit = getDefinedUnit(unit);
        if(optionalDefinedUnit.isPresent()) {
            return Optional.of(optionalDefinedUnit.get());
        }
        return Optional.empty();
    }

    @Override
    public Collection<UCUMDefinition.UCUMUnit> getUCUMUnits() {
        return Stream.concat(getBaseUnits().stream(), getDefinedUnits().stream()).toList();
    }

    @Override
    public UcumVersion getUcumVersion() {
        return version;
    }

    private UCUMExpression.Term translateUnitInsideDefinedUnitToTerm(UCUMDefinition.DefinedUnit definedUnit) {
        return switch(definedUnit) {
            case UCUMDefinition.DerivedUnit derivedUnit -> handleCommon(definedUnit);
            case UCUMDefinition.DimlessUnit dimlessUnit -> handleCommon(definedUnit);
            case UCUMDefinition.ArbitraryUnit arbitraryUnit -> handleCommon(definedUnit);
            case UCUMDefinition.SpecialUnit specialUnit -> {
                /*
                The definition of special units are UCUM expressions themselves. However, some information are redundant
                because factors are already accounted for in each special unit case. Therefore, we are really only
                interested in the units (but not any factors) in the definition. That's what the extractor is used for.
                Here are some examples:
                Degree is defined as "K" -> Keep as is
                Fahrenheit is defined as "K/9" -> Only keep "K" because the "/9" is already accounted for manually in the conversion

                 */
                UCUMExpression.Term term = parseDefinition(definedUnit.value().function().unit());
                //UCUMExpression.Term extracted = new UnitExtractor().extractUnits(term);
                //System.out.println(pp.print(term) + " is extracted to " + pp.print(extracted));
                yield term;
                // canonicalization necessary because the UCUM definition uses a term here, which is already covered in the specialfunction.
                // Here we are only interested in the dimension of the special unit
                /*Canonicalizer.CanonicalizationResult result = new Canonicalizer().canonicalize(term, new Canonicalizer.SpecialUnitConversionContext(PreciseDecimal.ONE, Canonicalizer.SpecialUnitApplicationDirection.NO_SPECIAL_INVOLVED));
                yield switch(result) {
                    case Canonicalizer.Success(
                            PreciseDecimal _, Expression.Term term1,
                            Canonicalizer.SpecialUnitApplicationDirection _
                                               ) -> term1;
                    case Canonicalizer.FailedCanonicalization failedCanonicalization -> throw new RuntimeException("CATASTROPHIC, IMPROVE ERROR HANDLING");
                };

                 */
                //yield term;
            }
        };
    }

    private UCUMExpression.Term handleCommon(UCUMDefinition.DefinedUnit definedUnit) {
        return parseDefinition(definedUnit.value().unit());
    }

    private UCUMExpression.Term parseDefinition(String definition) {
        // only prefixes and units are looked up while parsing, and they are already loaded at this point
        return Validator.parseByPassChecks(definition, this);
    }

    /**
     * Parses all definitions, so that this doesn't happen when they are used for the first time.
     */
    @Override
    public void warmup() {
        prefixes.forEach((s, ucumPrefix) -> getPrefix(s));
        baseUnits.forEach((s, baseUnit) -> getBaseUnit(s));
        definedUnits.forEach((s, definedUnit) -> getDefinedUnit(s));
        definedUnits.forEach((s, definedUnit) -> getDefinedUnitSourceDefinition(definedUnit, ConfigurationRegistry.get().isEnableMolMassConversion()));
    }

    private static <T extends UCUMDefinition.Concept> Map<String, T> identityFromList(List<T> list) {
        return list.stream().collect(Collectors.toMap(UCUMDefinition.Concept::code, Function.identity()));
    }

    private UCUMDefinition.UCUMEssence loadUCUMEssence(InputStream ucumEssenceXML) {
        try {
            // Setting the flag in the module is necessary
            // https://github.com/FasterXML/jackson-dataformat-xml/issues/219#issuecomment-286003056
            JacksonXmlModule module = new JacksonXmlModule();
            module.setDefaultUseWrapper(false);
            XmlMapper mapper = new XmlMapper(module);
            mapper.deactivateDefaultTyping();
            mapper.addMixIn(UCUMExpression.class, UCUMDefinition.UCUMExpressionMixIn.class);
            // mapper.disable(MapperFeature.USE_GETTERS_AS_SETTERS);
            // mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
            UCUMDefinition.UCUMEssence ucumEssence = mapper.readValue(ucumEssenceXML, UCUMDefinition.UCUMEssence.class);
            return ucumEssence;
        } catch(IOException e) {
            return LogUtil.logAndThrow(log, e, "Failed to load ucum-essence file for version {}", version);
        }
    }
}
