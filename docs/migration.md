---
order: 95
---
# Migrating from 2.x to 3.0

In 2.x, all services shared the same state. Creating a `UCUMService` for one UCUM version also changed the version of the
existing ones, so they could return wrong results. In 3.0, every `UCUMService` has a fixed UCUM version, doesn't influence other
services and can be used by several threads.

If you only use `new UCUMService()` and never change the version, then your code most likely compiles without changes. Please still
read the next section.

## Changes that don't cause compile errors

### Creating a service doesn't change the configured version

In 2.x, `new UCUMService("2.2")` also made `2.2` the default for everything that was created afterwards. Now the default only
depends on the configuration (`2.3` if nothing is configured).

```java
UCUMService service2_2 = new UCUMService("2.2");
UCUMService defaultService = new UCUMService(); // 2.x: uses 2.2, 3.0: uses the configured version
```

If you relied on this, [configure the version](ucum_versions.md) or pass it to every service. Changing the configuration has no
effect on services that already exist.

### Stored values are deleted

Values stored by 2.x may be wrong if you used several UCUM versions. When a [persistence provider](persistence.md) from ucumate
is registered for the first time, it **drops and recreates its tables**, including tables with custom names. The values are
calculated again when they are needed.

* The database user has to be allowed to create and drop the tables.
* Don't use the same tables with 2.x and 3.0 at the same time, i.e. during a rolling update.
* If you implemented your own `PersistenceProvider`, you have to delete its values yourself.

### Closing a provider doesn't close your connections

The `DataSource` you pass to a provider stays open when the provider is replaced or unregistered. Close it yourself.

### Services registered with the ServiceLoader

Of the services in a `UCUMService`, only the validator can still be replaced with the `ServiceLoader`. The interface is now
`ValidatorServiceFactory`.
Registrations for `ValidatorService`, `CanonicalizerService`, `ConverterService`, `RelationCheckerService` and `PrinterService` are
ignored **without a warning**. Pass these services to the constructor instead.

For your own validator, implement the factory and move the registration to
`META-INF/services/io.github.fhnaumann.funcs.ValidatorServiceFactory`:

```java
class MyValidatorFactory implements ValidatorServiceFactory {
    @Override
    public ValidatorService create(UcumVersion ucumVersion) {
        return new Validator(ucumVersion); // your validator
    }
}
```

The [error feedback module](error_feedback.md) needs no changes.

### Custom services need the same version

The `UCUMService` constructor throws an exception if one of the services has another UCUM version. In 2.x, their version was
changed. `new Canonicalizer(printer, validator)` and `new Converter(printer, validator)` now use the version of the validator
instead of the configured one.

### Parsed terms from another version

A service throws an `IllegalArgumentException` if a parsed term contains a unit that is defined differently in its own version. See
[Using parsed terms with several versions](ucum_versions.md#using-parsed-terms-with-several-versions).

### Different results

| Input | 2.x | 3.0 |
|---|---|---|
| Special unit multiplied with another unit, i.e. `Cel.m` | valid | invalid, only factors are allowed, i.e. `5.Cel` |
| Undefined results, i.e. `m/0` or `0 mol/l` in `[pH]` | an exception or `0` | `NotCalculable` |
| Results too large for a `double`, i.e. `kB` | an exception | `NotCalculable`, or a result with the [exact math module](exact_math.md) |
| Very small results, i.e. `fm3` in `Gm3` | rounded to `0` | `1e-72` |
| Blank value, i.e. `convert("", "m", "cm")` | `0` | an `IllegalArgumentException` |
| `%`, `10*`, `[ppm]`, ... in an annotation, i.e. `mg{10*6}` | invalid | valid |
| Unit longer than the [limit](input_limits.md) because of its annotation | valid | invalid, annotations are counted as well |

## Changes that cause compile errors

### Setters

All setters of `UCUMService` were removed.

| Removed | Use instead |
|---|---|
| `setUCUMVersion(version)` (all services) | Create another service with this version |
| `setInputLimits(limits)` | `new UCUMService(version, limits)` |
| `setValidatorService(...)`, `setPrinterService(...)`, ... | The constructor with all services, see below |
| `Configuration#setUcumVersion(version)` | `Configuration.builder().withUCUMVersion(version)` |

```java
UcumVersion version = UcumVersion.V2_3;
ValidatorService validator = new Validator(version);
PrinterService printer = new Printer(validator);

UCUMService service = new UCUMService(
        version,
        new Canonicalizer(version, printer, validator),
        new Converter(version, printer, validator),
        validator,
        new RelationChecker(version, printer, validator),
        printer
);
```

### Persistence

The PostgreSQL, MySQL and SQLite providers take a `DataSource` instead of a `Connection`:

```java
DataSource dataSource = ConnectionPoolFactory.getOrCreate(jdbcUrl, username, password); // or your own
PersistenceRegistry.register("postgres", new PostgresPersistenceProvider(dataSource, null, null));
```

* The field `JDBCPersistenceProvider#connection` was removed.
* `new SQLitePersistenceProvider()` no longer throws a `SQLException`.
* In subclasses of `JDBCPersistenceProvider`, `executeSQLFile` also needs the table name. It replaces `${table}` in the file.
* In your own `PersistenceProvider`, use `key.toStorageKey()` and `CanonKey.fromStorageKey(storageKey)`. The key already contains the
  feature flags and the UCUM version.

### Renamed limits

The [limits](input_limits.md) also apply to calculated values now, so `Input` was removed from the names. The
`ucumate.limits.*` properties are unchanged.

| 2.x | 3.0 |
|---|---|
| `InputLimits` | `Limits` |
| `InputLimitExceeded` | `LimitExceeded` |
| `InputLimitExceededException` | `LimitExceededException` |
| `UCUMService#getInputLimits()`, `Configuration#getInputLimits()` | `getLimits()` |
| `Configuration.builder().inputLimits(...)` | `Configuration.builder().limits(...)` |

### New failure in switch statements

`CanonicalizerService.NotCalculable` is a new `FailedCanonicalization`. If you list every failure in a `switch` without a `default`,
then you have to add it.

### Your own services

`setUCUMVersion` was removed from `UcumVersioning`, and the setters for the services from `IUCUMService`. Remove them from your
implementations and set the version in the constructor.

## Python

The result classes were renamed as well: `CanonicalizationFailedInputLimitExceeded`, `ConversionFailedInputLimitExceeded` and
`RelationInputLimitExceeded` are now `CanonicalizationFailedLimitExceeded`, `ConversionFailedLimitExceeded` and
`RelationLimitExceeded`. `canonicalize` can also return the new `CanonicalizationFailedNotCalculable`.
