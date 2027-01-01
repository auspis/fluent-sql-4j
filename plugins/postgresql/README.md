# fluent-sql-4j PostgreSQL Plugin

Dialect plugin providing PostgreSQL-specific functionality for the fluent-sql-4j SQL builder.

## Supported Versions

- **PostgreSQL 17, 18 and 19**: supported. Each build runs the tests of the DSL on a real database of each of these
  versions.
- **Later versions**: accepted, but not tested yet.
- **Versions before 17**: refused.

## Installation

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>ch.lazymaple.f4j</groupId>
    <artifactId>fluent-sql-4j-postgresql</artifactId>
    <version>${fluent-sql-4j.version}</version>
</dependency>
```

The plugin is automatically discovered via Java ServiceLoader.

## Usage

Ask for the DSL with the version that the database reports, such as `17.5`:

```java
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDSL;

String version = connection.getMetaData().getDatabaseProductVersion();

DSLRegistry registry = DSLRegistry.createWithServiceLoader();
PostgreSqlDSL postgresql = registry.dslFor("postgresql", version, PostgreSqlDSL.class).orElseThrow();
```

