---
order: 85
---
# Limits

Some inputs are valid UCUM syntax but take very long to canonicalize or convert, i.e. `10*999999` or `[pi]99999`.
Very long or deeply nested units (i.e. thousands of parentheses) can also cause a `StackOverflowError`. If you process
unit codes from external sources (i.e. a FHIR validation server), you probably want to reject these.

By default, `ucumate` rejects such inputs before processing them. The default limits are far above anything found in
common UCUM codes.

The result of a special unit can also be very large even if the input is small, i.e. `1 GB` (gigabel) is `10^(10^9)`. That
is why `maxValueDigits` also applies to the values that are calculated for special units. Only their size is limited, their
decimal places are not counted.

Below are the properties to control the limits.

| Property Name                   | Default Value | Description                                                                                                  |
|---------------------------------|---------------|--------------------------------------------------------------------------------------------------------------|
| ucumate.limits.enable           | true          | Enables/Disables the Limits                                                                                  |
| ucumate.limits.maxUnitLength    | 1000          | Max length of a unit. Text inside annotations (`{...}`) is not counted                                       |
| ucumate.limits.maxTotalExponent | 300           | Max sum of all exponents in a unit (ignoring the sign). A unit without an exponent counts as 1, i.e. `m2/s` is 3 |
| ucumate.limits.maxValueDigits   | 1000          | Max number of digits of a value (input, or calculated for a special unit), i.e. `5e3` (= `5000`) has 4 digits |

!!!info Thread Stack Size

The default `maxUnitLength` works with the default JVM thread stack size (1 MB). If you process units on threads with a
smaller stack, lower `maxUnitLength` as well.

!!!

If a limit is exceeded, `validate` returns a `Failure` (and `validateToBool` returns `false`). `canonicalize`,
`convert`, `checkRelation` and `checkCommensurable` return a `LimitExceeded` containing the reason.

!!!info Units without a result

`NotCalculable` is a different failure and does not depend on the limits. It is returned if there is no result at all,
i.e. for a division by zero (`m/0`) or for `0 mol/l` in `[pH]`. It is also returned if a result is too large for a
`double` (i.e. `1 kB`), which is only the case without the [exact math module](exact_math.md).

!!!

### Property File

```properties
# Inside a file called ucumate.properties
ucumate.limits.enable=true
ucumate.limits.maxUnitLength=1000
ucumate.limits.maxTotalExponent=300
ucumate.limits.maxValueDigits=1000
```

### Builder

```java
Configuration configuration = Configuration.builder()
        .limits(new Limits(true, 1000, 300, 1000))
        .build();
ConfigurationRegistry.initialize(configuration);
```

### Per UCUMService

You can also set the limits for a single `UCUMService`. This overrides the global configuration for that instance.

```java
UCUMService service = new UCUMService(); // uses the global configuration
UCUMService unlimitedService = new UCUMService(UcumVersion.V2_2, Limits.unlimited());
```

To turn the limits off completely, set `ucumate.limits.enable=false` or use `Limits.unlimited()`.
