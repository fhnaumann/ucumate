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
    <version>3.0.0</version>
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
// Any DataSource works, i.e. the one your application already has
DataSource dataSource = ConnectionPoolFactory.getOrCreate(jdbcUrl, username, password);
// null uses the default table names, the tables are created if they do not exist
PersistenceRegistry.register("postgres", new PostgresPersistenceProvider(dataSource, null, null));
// now any reads or writes will happen to the postgres db
```

A connection is borrowed from the `DataSource` for every read and write. Use a connection pool, otherwise a new connection is
opened every time. The `DataSource` is not closed when the provider is replaced or unregistered.

MySQL limits the length of a key. Units with more than about 750 characters (including annotations) are not stored there, they are
calculated again when they are needed.

The library will write any encountered code
into the provided storage. On read, it first looks through the cache (if enabled) and only if it can't find it in the cache, it will query
the data storage for it. If it's not in there yet, then it will be calculated once and stored both in cache (if enabled)
and in the data storage.

### Updating ucumate

The stored values are only a cache. If the tables were written by a ucumate version with another storage format, then they are
**dropped and created again** when the provider is registered (the documents are deleted in MongoDB). This also applies to custom
table names. The values are calculated again when they are needed.

* The database user has to be allowed to create and drop these tables.
* Don't store anything else in these tables.
* Don't use the same tables with different ucumate versions at the same time.

Services with different UCUM versions can use the same tables.

### Custom Providers

You can also add your own persistence provider by implementing `PersistenceProvider` and registering it using `PersistenceRegistry#register`.
