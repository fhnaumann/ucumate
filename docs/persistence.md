---
order: 80
---
# Data Persistence

The `core` library ships with a default caffeine cache for validation and canonicalization results ([except for mol units](mol_mass_conversion.md#caching-and-storing-behaviour). On top of that it
is also possible to add another persistent data storage. If a persistent data storage is set up, then on startup all saved
codes will be read into the cache (if the cache is enabled).

Add the additional dependency:

```xml
<dependency>
    <groupId>io.github.fhnaumann</groupId>
    <artifactId>ucumate-persistence</artifactId>
    <version>2.1.1</version>
</dependency>
```

The module defines 4 persistence providers out of the box:

* SQLite Provider
* PostgreSQL Provider
* MySQL Provider
* MongoDB Provider

No provider is enabled by default: adding the `ucumate-persistence` dependency alone does not store anything. The module also
does not include any database drivers, so you have to add the one for your database as well (i.e. `org.xerial:sqlite-jdbc` for SQLite).

### SQLite

Enable the SQLite provider in your `ucumate.properties` file:

```properties
ucumate.persistence.sqlite.enable=true
# Optional, this is the default value
ucumate.persistence.sqlite.dbpath=${user.dir}/ucumate.db
```

### Other Databases

If you want to use a different database option, leave the SQLite provider disabled and register the provider with
`PersistenceRegistry#register`.

```java
// Make sure you added the ucumate-persistence dependency and the PostgreSQL driver
Connection connection = DriverManager.getConnection(jdbcUrl, username, password);
// null uses the default table names, the tables are created if they do not exist
PersistenceRegistry.register("postgres", new PostgresPersistenceProvider(connection, null, null));
// now any reads or writes will happen to the postgres db
```

The library will write any encountered code
into the provided storage. On read, it first looks through the cache (if enabled) and only if it can't find it in the cache, it will query
the data storage for it. If it's not in there yet, then it will be calculated once and stored both in cache (if enabled)
and in the data storage.

You can also add your own persistence provider by implementing `PersistenceProvider` and registering it using `PersistenceRegistry#register`.
