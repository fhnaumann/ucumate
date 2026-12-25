# Managing UCUM Versions

`ucumate` currently supports three UCUM versions: `2.1`, `2.2` and `2.3`. The default version is `2.3` but you can change
that via the properties.

```properties
# inside ucumate.properties
ucumate.ucumVersion=2.3
```

```java
ConfigurationRegistry.initialize(Configuration.builder().withUCUMVersion("2.3").build());
```

You can also specify the desired version on a per-service basis. Explicitly providing a version will override the version 
specified in the properties.

```java
UCUMService defaultService = new UCUMService(); // uses what is in the `ucumate.ucumVersion` property
UCUMService service2_1 = new UCUMService("2.1");
UCUMService service2_2 = new UCUMService("2.2");
UCUMService service2_3 = new UCUMService("2.3");
```

The version of a service can't be changed. Services with different versions don't influence each other and can be used by
several threads at the same time.

## Using parsed terms with several versions

A parsed term contains the unit definitions of the version it was parsed with. If a service gets a term with a unit that is
defined differently in its own version, it throws an `IllegalArgumentException`. Pass strings to use the same input with
several versions:

```java
UCUMService service2_2 = new UCUMService("2.2");
UCUMService service2_3 = new UCUMService("2.3");

UCUMExpression.Term from = service2_3.parseOrError("ph");
UCUMExpression.Term to = service2_3.parseOrError("lx");

service2_2.convert(service2_3.print(from), service2_3.print(to)); // instead of service2_2.convert(from, to)
```

Passing strings doesn't work for every unit:

- **Units that only exist in some versions:** a string is invalid in versions that don't have the unit. For example, `Torr` is
  only valid in 2.2 and `[Torr]` only in 2.3.
- **Units with a changed definition:** the string is valid, but it stands for a different amount. For example, `1 ph` is
  10⁻⁴ lx in 2.2 and 10⁴ lx in 2.3.

!!!info Transferring Units between Versions
Currently, `ucumate` can't transfer units from one UCUM version to another.
Please [get in contact](https://github.com/fhnaumann/ucumate/issues/new) if you need this.
!!!

## Staying on UCUM 2.2

Up to ucumate 2.0.0 the default version was `2.2`. UCUM 2.3 corrects several unit definitions, so some results differ
between the two versions (see below). To keep the old results, set the version explicitly:

```properties
ucumate.ucumVersion=2.2
```

## Differences between UCUM 2.2 and 2.3

### New units in 2.3

| Code | Name |
|---|---|
| `[acr_i]` | acre |
| `[acr_ft]` | acre-foot |
| `D` | debye |
| `[UA]` | allergen unit |
| `[Shore_A_scale]` | Shore A hardness scale |
| `[Shore_D_scale]` | Shore D hardness scale |
| `[Shore_OO_scale]` | Shore OO hardness scale |
| `[Torr]` | Torr |

### Changed definitions

These change the results of canonicalization and conversion:

| Unit | 2.2 | 2.3 |
|---|---|---|
| `ph` (phot) | 10⁻⁴ lx | 10⁴ lx |
| `%[slope]` | `100tan` on `deg` | `tanTimes100` on `rad` |
| `AU` (astronomic unit) | 149 597.870691 Mm | 149 597 870 700 m |
| `u` (unified atomic mass unit) | 1.66053906660 × 10⁻²⁴ g | 1.66053906892 × 10⁻²⁴ g |
| `[eps_0]` (permittivity of vacuum) | 8.854187817 × 10⁻¹² F/m | 8.8541878188 × 10⁻¹² F/m |
| `[mu_0]` (permeability of vacuum) | exactly 4π × 10⁻⁷ N/A² | 1.25663706127 × 10⁻⁶ N/A² |

- **`%[slope]`:** UCUM 2.2 declared the function's input in degrees, which contradicted its own definition
  `100tan(1 rad)`. In 2.3, `%[slope]` works in radians like `[p'diop]`: 1 rad converts to 155.7408 `%[slope]`
  (92.6216 with 2.2).
- **`Torr`:** UCUM 2.2 has no Torr unit. ucumate's bundled 2.2 definitions add an unofficial `Torr` (133.322 Pa)
  because the UCUM table of example codes uses it. UCUM 2.3 officially defines `[Torr]` as `atm/760` (≈ 133.3224 Pa),
  so with 2.3 only `[Torr]` is valid and plain `Torr` is not.

## Changes to the bundled definition files

ucumate ships the official UCUM essence files with these changes:

- **2.2:** adds the `Torr` unit described above.
- **2.3:** the binary prefixes (`Ki`, `Mi`, `Gi`, `Ti`) are moved to the start of the file, next to the other prefixes.
  The definitions themselves are unchanged.
