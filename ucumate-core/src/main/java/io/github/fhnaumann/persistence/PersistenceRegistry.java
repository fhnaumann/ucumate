package io.github.fhnaumann.persistence;

import io.github.fhnaumann.builders.SoloTermBuilder;
import io.github.fhnaumann.configuration.*;
import io.github.fhnaumann.funcs.Canonicalizer;
import io.github.fhnaumann.funcs.Validator;
import io.github.fhnaumann.funcs.ValidatorService;
import io.github.fhnaumann.funcs.printer.Printer;
import io.github.fhnaumann.model.UCUMExpression;
import io.github.fhnaumann.model.UcumVersion;
import io.github.fhnaumann.util.PropertiesUtil;
import io.github.fhnaumann.util.UCUMRegistry;
import io.github.fhnaumann.util.VersionSpecificUCUMRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * The cache and the additional providers, shared by all services. Values can be read and saved while a provider is
 * being registered or unregistered.
 *
 * @author Felix Naumann
 */
public class PersistenceRegistry implements PersistenceProvider {

    private static final Logger logger = LoggerFactory.getLogger(PersistenceRegistry.class);

    private static final PersistenceRegistry INSTANCE = new PersistenceRegistry();

    private PersistenceRegistry() {}

    private static final String CACHE_SETTINGS_PROPERTY_FILE_NAME = "ucumate_fallback.properties";

    private static final String SQLITE_PROVIDER_NAME = "sqlite";
    private static final String SQLITE_PROVIDER_CLASS_NAME = "io.github.fhnaumann.providers.SQLitePersistenceProvider";

    private static volatile InMemoryPersistenceProvider cache;
    private static final Map<String, PersistenceProvider> additionalProviders = new ConcurrentHashMap<>();

    static {
        initCache(); // initialize cache with default config or from property file on classpath
        searchSPI();
    }

    /**
     * Looks for a property file on the classpath and loads that.
     * If none found, then it loads the default settings.
     * See more <a href="https://fhnaumann.github.io/ucumate/cache/">in the online documentation</a>.
     */
    public static void initCache() {
        Configuration configuration = ConfigurationRegistry.get();
        initCache(CacheConfiguration.fromProps(configuration.asProps()));
    }

    /**
     * Initialize the cache with given properties.
     * See more <a href="https://fhnaumann.github.io/ucumate/cache/">in the online documentation</a>.
     */
    public static synchronized void initCache(CacheConfiguration cacheConfiguration) {
        try {
            boolean enableCache = cacheConfiguration.enable();
            int maxCanonSize = cacheConfiguration.maxCanonSize();
            int maxValSize = cacheConfiguration.maxValSize();
            boolean recordStats = cacheConfiguration.recordStats();
            List<String> preHeatCodes = enableCache ? readPreHeatCodes(cacheConfiguration) : List.of();
            if(cache != null) {
                logger.warn("Overriding existing cache.");
                cache.clearCache();
                cache.close();
            }
            if(!enableCache && cache != null) {
                    cache.setEnabled(false);
            }

            cache = new InMemoryPersistenceProvider(maxCanonSize, maxValSize, recordStats);
            cache.setEnabled(enableCache);
            if(!preHeatCodes.isEmpty()) {
                cache.preHeat(preHeatCodes);
            }
        } catch (IOException | ClassCastException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<String> readPreHeatCodes(CacheConfiguration cacheConfiguration) throws IOException {
        String customCodesFilename = cacheConfiguration.preheatCodeFilename();
        if(!cacheConfiguration.preheat()) {
            if(!customCodesFilename.isBlank()) {
                logger.warn("The codes in '{}' are ignored because preheating is disabled. Set 'ucumate.cache.preheat' to true to use them.", customCodesFilename);
            }
            return List.of();
        }
        Set<String> codes = new LinkedHashSet<>();
        if(!cacheConfiguration.preheatOverride()) {
            codes.addAll(PropertiesUtil.readCodeFile(PersistenceRegistry.class.getClassLoader().getResourceAsStream("pre_heat_codes.json")));
        }
        if(!customCodesFilename.isBlank()) {
            codes.addAll(PropertiesUtil.readCodeFile(customCodesFilename));
        }
        return List.copyOf(codes);
    }

    /**
     * Register a new PersistenceProvider. Call this if you want to add your own custom storage.
     * Some common existing PersistenceProviders are provided in the ucumate-persistence module.
     * <br>
     * If the SQLite provider is registered (i.e. with <code>ucumate.persistence.sqlite.enable=true</code>), then it is
     * replaced by the new provider and closed.
     * @param name The unique name of the persistence provider.
     * @param provider The provider instance.
     */
    public static synchronized void register(String name, PersistenceProvider provider) {
        if(!SQLITE_PROVIDER_NAME.equals(name)) {
            PersistenceProvider sqliteProvider = additionalProviders.remove(SQLITE_PROVIDER_NAME);
            if(sqliteProvider != null) {
                logger.debug("Removed SQLite persistence provider because {} is being registered", provider.getClass().getSimpleName());
                // the same instance may just be registered under a different name
                if(sqliteProvider != provider) {
                    sqliteProvider.close();
                }
            }
        }
        addProvider(name, provider);
    }

    private static void addProvider(String name, PersistenceProvider provider) {
        PersistenceProvider old = additionalProviders.get(name);
        if(old != null) {
            old.close();
        }
        logger.debug("Registering {}", provider.getClass().getSimpleName());
        additionalProviders.put(name, provider);

        copyRegistryIntoNewProvider(provider);

        // load registry into cache if enabled
        if(cache != null && cache.isEnabled()) {
            logger.debug("Populating cache with values from {}", provider.getClass().getSimpleName());
            provider.getAllValidated().forEach(cache::saveValidated);
            provider.getAllCanonical().forEach(cache::saveCanonical);
        }
    }

    private static void copyRegistryIntoNewProvider(PersistenceProvider provider) {
        Printer printer = new Printer();
        Arrays.stream(UcumVersion.values())
                        .forEach(ucumVersion -> {
                            VersionSpecificUCUMRegistry registry = UCUMRegistry.getInstance().getVersionSpecificUCUMRegistry(ucumVersion);
                            registry.getUCUMUnits().forEach(unit -> {
                                UCUMExpression.SingleUnitTerm singleUnitTerm;
                                try {
                                    singleUnitTerm = (UCUMExpression.SingleUnitTerm) SoloTermBuilder.builder().withoutPrefix(unit).noExpNoAnnot().asTerm().build();
                                } catch (ClassCastException e) {
                                    throw new IllegalStateException("Unexpected error during registry provider transfer: Expected the registry to only contain SingleUnitTerms.", e);
                                }
                                // always "simple success" because expressions in the registry are single terms (and always valid)
                                ValidatorService.ValidationResult valResult = new ValidatorService.SimpleSuccess(singleUnitTerm);
                                provider.saveValidated(ValKey.of(printer.print(singleUnitTerm, Printer.PrintType.UCUM_SYNTAX), ucumVersion), valResult);
                            });
                        });
    }

    public static synchronized void unregister(String name) {
        PersistenceProvider removed = additionalProviders.remove(name);
        if(removed != null) {
            removed.close();
            logger.debug("Unregistered {}: {} from the persistence registry.", name, removed.getClass().getSimpleName());
        }
    }

    public static boolean hasAny() {
        return !additionalProviders.isEmpty();
    }

    public static synchronized void searchSPI() {
        if(ConfigurationRegistry.get().isEnableSQLitePersistence()) {
            ServiceLoader.load(PersistenceProvider.class).stream().forEach(discovered -> {
                boolean isSQLite = SQLITE_PROVIDER_CLASS_NAME.equals(discovered.type().getName());
                String name = isSQLite ? SQLITE_PROVIDER_NAME : discovered.type().getSimpleName();
                // only overwrite if not already exists, and don't create a provider (with its connections) just to discard it
                if(additionalProviders.get(name) == null) {
                    // don't use register, discovered providers should not replace each other depending on their order
                    addProvider(name, discovered.get());
                }
            });
        }
    }

    public static synchronized void disableInMemoryCache(boolean deleteCacheEntries) {
        if(cache == null) {
            return;
        }
        if(deleteCacheEntries) {
            cache.clearCache();
        }
        cache.setEnabled(false);
    }

    public static PersistenceRegistry getInstance() {
        return INSTANCE;
    }

    @Override
    public void saveCanonical(CanonKey key, Canonicalizer.CanonicalStepResult value) {
        cache.saveCanonical(key, value);
        additionalProviders.forEach((s, entry) -> entry.saveCanonical(key, value));
    }

    @Override
    public Canonicalizer.CanonicalStepResult getCanonical(CanonKey key) {
        Canonicalizer.CanonicalStepResult canonicalStepResult = cache.getCanonical(key);
        if(canonicalStepResult != null) {
            return canonicalStepResult;
        }
        for(Map.Entry<String, PersistenceProvider>  provider : additionalProviders.entrySet()) {
            canonicalStepResult = provider.getValue().getCanonical(key);
            if(canonicalStepResult != null) {
                return canonicalStepResult;
            }
        }
        return null;
    }

    @Override
    public Map<CanonKey, Canonicalizer.CanonicalStepResult> getAllCanonical() {
        if(cache != null && cache.isEnabled()) {
            return cache.getAllCanonical();
        }
        return additionalProviders.values().stream()
                .findFirst()
                .map(PersistenceProvider::getAllCanonical)
                .orElse(Map.of());
    }

    @Override
    public void saveValidated(ValKey key, ValidatorService.ValidationResult value) {
        cache.saveValidated(key, value);
        additionalProviders.forEach((s, entry) -> entry.saveValidated(key, value));
    }

    @Override
    public ValidatorService.ValidationResult getValidated(ValKey key) {
        ValidatorService.ValidationResult validationResult = cache.getValidated(key);
        if(validationResult != null) {
            return validationResult;
        }
        for(Map.Entry<String, PersistenceProvider>  provider : additionalProviders.entrySet()) {
            validationResult = provider.getValue().getValidated(key);
            if(validationResult != null) {
                return validationResult;
            }
        }
        return null;
    }

    @Override
    public Map<ValKey, ValidatorService.ValidationResult> getAllValidated() {
        if(cache != null && cache.isEnabled()) {
            return cache.getAllValidated();
        }
        return additionalProviders.values().stream()
                .findFirst()
                .map(PersistenceProvider::getAllValidated)
                .orElse(Map.of());
    }

    @Override
    public Stream<Map.Entry<ValKey, ValidatorService.ValidationResult>> getAllValidatedLazy() {
        if(cache != null && cache.isEnabled()) {
            return cache.getAllValidatedLazy();
        }
        if(additionalProviders.isEmpty()) {
            return Stream.empty();
        }
        return additionalProviders.entrySet().stream()
                .findFirst()
                .map(entry -> entry.getValue().getAllValidatedLazy())
                .orElse(Stream.empty());
    }

    @Override
    public void close() {
        additionalProviders.forEach((s, persistenceProvider) -> persistenceProvider.close());
        additionalProviders.clear();
    }
}
