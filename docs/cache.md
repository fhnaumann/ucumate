---
order: 90
---
# Cache

By default, the `core` library has a built-in cache that is enabled. Any expression that is encountered during validation
or canonicalization is being cached. If the cache is full then older entries will be removed.

You can configure the cache through three ways:

### Property File

Create a `ucumate.properties` file in `src/main/resources`, i.e.

```properties
# Inside a file called ucumate.properties
ucumate.cache.enable=true
ucumate.cache.maxCanonSize=10000
ucumate.cache.maxValSize=10000
ucumate.cache.recordStats=false
ucumate.cache.preheat=false
ucumate.cache.preheat.override=false
```
### Properties in Java Code

Create a `Properties` object, convert it to a `CacheConfiguration` and call `initCache`. All values must be strings.
Values of any other type (i.e. `true` or `10000`) are ignored and the default value is used instead.

```java
Properties props = new Properties();
props.setProperty("ucumate.cache.enable", "true");
props.setProperty("ucumate.cache.maxCanonSize", "10000");
props.setProperty("ucumate.cache.maxValSize", "10000");
props.setProperty("ucumate.cache.recordStats", "false");
props.setProperty("ucumate.cache.preheat", "false");
props.setProperty("ucumate.cache.preheat.override", "false");

PersistenceRegistry.initCache(CacheConfiguration.fromProps(props));
```

### CacheConfiguration Record

You can also create the `CacheConfiguration` directly.

```java
CacheConfiguration cacheConfiguration = new CacheConfiguration(
        true, // enable
        10000, // maxCanonSize
        10000, // maxValSize
        false, // recordStats
        false, // preheat
        false, // preheatOverride
        "" // preheatCodeFilename, empty if you don't have custom codes
);

PersistenceRegistry.initCache(cacheConfiguration);
```

If you want save the cache between restarts you can add the `ucumate-persistence` [module](persistence.md) and enable its SQLite
provider or register a different one. When the app starts everything from the data storage will be loaded into the cache.

### Preheating

The cache is empty at the start. With `ucumate.cache.preheat=true`, about 840 common codes are validated and canonicalized when
the library is used for the first time. This makes the start slower (by more than 0.1 seconds), but the first calls with these
codes are faster. It can be useful for a server that runs for a long time.

You can use your own codes instead of (`ucumate.cache.preheat.override=true`) or in addition to the common codes. They are only
used if preheating is enabled.

!!!
Up to and including version 3.0.0, preheating is enabled by default.
!!!

Below are the properties to control the cache behaviour.

| Property Name                  | Default Value | Description                                                                                                                    |
|--------------------------------|---------------|--------------------------------------------------------------------------------------------------------------------------------|
| ucumate.cache.enable           | true          | Enables/Disables Cache                                                                                                         |
| ucumate.cache.maxCanonSize     | 10000         | Max size for Canonical Cache                                                                                                   |
| ucumate.cache.maxValSize       | 10000         | Max size for Validation Cache                                                                                                  |
| ucumate.cache.recordStats      | false         | Enables/Disables Caffeine Stats Tracking                                                                                       |
| ucumate.cache.preheat          | false         | Enables/Disables Preheating the Cache with Common Codes                                                                        |
| ucumate.cache.preheat.override | false         | Enables/Disables Overriding default Common Codes List with A Custom Codes List                                                 |
| ucumate.cache.preheat.codes    | \<empty\>     | Path to a file with Custom Codes to be used for Preheating. Either `.json` (an array of strings) or `.txt` (one code per line) |