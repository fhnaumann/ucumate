package io.github.fhnaumann.util;

import io.github.fhnaumann.model.UCUMDefinition;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class UCUMRegistry {

    // private static final UCUMRegistry instance = loadFromUCUMEssence(UCUMRegistry.class.getClassLoader().getResourceAsStream(UCUM_ESSENCE_FILE_STRING));
    private static final Logger log = LoggerFactory.getLogger(UCUMRegistry.class);

    private static final UCUMRegistry instance = new UCUMRegistry();

    // most applications only use one version, so a version is loaded when it is needed for the first time
    private static final Map<UcumVersion, VersionSpecificUCUMRegistry> registries = new ConcurrentHashMap<>();

    /*
    private final UCUMDefinition.UCUMEssence ucumEssence;
    private final Map<String, UCUMDefinition.UCUMPrefix> prefixes;
    private final Map<String, UCUMDefinition.BaseUnit> baseUnits;
    private final Map<String, UCUMDefinition.DefinedUnit> definedUnits;

    private final Map<UCUMDefinition.DefinedUnit, UCUMExpression.Term> definedUnitSourceDefinitions;

     */

    private UCUMRegistry() {

    }

    public VersionSpecificUCUMRegistry getVersionSpecificUCUMRegistry(UcumVersion version) {
        return getOrThrow(version);
    }

    public List<UCUMDefinition.Concept> getAll(UcumVersion version) {
        return getOrThrow(version).getAll();
    }

    public Collection<UCUMDefinition.UCUMUnit> getUCUMUnits(UcumVersion version) {
        return getOrThrow(version).getUCUMUnits();
    }

    private VersionSpecificUCUMRegistry getOrThrow(UcumVersion version) {
        if(version == null) {
            return LogUtil.logAndThrow(log, "Could not get UCUMRegistry for UCUM version {}", version);
        }
        VersionSpecificUCUMRegistry registry = registries.get(version); // never blocks, unlike computeIfAbsent
        return registry != null ? registry : registries.computeIfAbsent(version, VersionSpecificUCUMRegistry::new);
    }

    public Collection<UCUMDefinition.UCUMPrefix> getPrefixes(UcumVersion version) {
        return getOrThrow(version).getPrefixes();
    }

    public Collection<UCUMDefinition.UCUMPrefix> getPrefixes(String version) {
        return getPrefixes(UcumVersion.fromVersionString(version));
    }

    public Collection<UCUMDefinition.BaseUnit> getBaseUnits(UcumVersion version) {
        return getOrThrow(version).getBaseUnits();
    }

    public Collection<UCUMDefinition.DefinedUnit> getDefinedUnits(UcumVersion version) {
        return getOrThrow(version).getDefinedUnits();
    }

    public Optional<UCUMDefinition.UCUMUnit> getUCUMUnit(String unit, UcumVersion version) {
        return getOrThrow(version).getUCUMUnit(unit);
    }

    public Optional<UCUMDefinition.UCUMPrefix> getPrefix(String prefix, UcumVersion version) {
        return getOrThrow(version).getPrefix(prefix);
    }

    public Optional<UCUMDefinition.BaseUnit> getBaseUnit(String baseUnit, UcumVersion version) {
        return getOrThrow(version).getBaseUnit(baseUnit);
    }

    public Optional<UCUMDefinition.DefinedUnit> getDefinedUnit(String definedUnit, UcumVersion version) {
        return getOrThrow(version).getDefinedUnit(definedUnit);
    }

    public UCUMExpression.Term getDefinedUnitSourceDefinition(UCUMDefinition.DefinedUnit definedUnit, boolean enableMolarMassConversion, UcumVersion version) {
        return getOrThrow(version).getDefinedUnitSourceDefinition(definedUnit, enableMolarMassConversion);
    }

    public Optional<UCUMDefinition.Concept> getConcept(String concept, UcumVersion version) {
        return getOrThrow(version).getConcept(concept);
    }

    /**
     * Loads all UCUM versions and parses all of their definitions.
     */
    public void warmup() {
        Arrays.stream(UcumVersion.values()).map(this::getOrThrow).forEach(VersionSpecificUCUMRegistry::warmup);
    }

    public static UCUMRegistry getInstance() {
        return instance;
    }

}
