<p align="center">
  <img src="docs/assets/logo.png" alt="Fluent SQL 4J" width="350">
</p>

A fluent SQL builder for Java 21. You write a statement with a DSL, and get a `PreparedStatement` with the values bound
and the SQL of your database: MySQL, PostgreSQL or standard SQL, with plugins for other dialects.

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=auspis_fluent-sql-4j&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=auspis_fluent-sql-4j)
[![Reliability](https://sonarcloud.io/api/project_badges/measure?project=auspis_fluent-sql-4j&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=auspis_fluent-sql-4j)
[![Maintainability](https://sonarcloud.io/api/project_badges/measure?project=auspis_fluent-sql-4j&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=auspis_fluent-sql-4j)

[![Maven Central](https://img.shields.io/maven-central/v/ch.lazymaple.f4j/fluent-sql-4j-core)](https://central.sonatype.com/artifact/ch.lazymaple.f4j/fluent-sql-4j-core)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://github.com/auspis/fluent-sql-4j/blob/main/LICENSE)

[![CI](https://github.com/auspis/fluent-sql-4j/actions/workflows/ci.yml/badge.svg)](https://github.com/auspis/fluent-sql-4j/actions?query=workflow%3ACI)
[![Release](https://github.com/auspis/fluent-sql-4j/actions/workflows/release.yml/badge.svg)](https://github.com/auspis/fluent-sql-4j/actions?query=workflow%3A"Release+to+Maven+Central")

![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)

## Features

- **One code, your database's SQL**: MySQL, PostgreSQL and standard SQL; other dialects are
  [plugins](docs/PLUGIN_DEVELOPMENT.md) that you can write
- **Safe by construction**: values are bound and names are quoted, so a string that you pass never becomes SQL
  ([what is left to you](docs/DSL_USAGE_GUIDE.md#sql-injection-prevention))
- **A guided DSL**: the types of the builders lead you through the clauses of a `SELECT`
- **Beyond the basics**: joins, subqueries, aggregates, window functions, JSON functions, date arithmetic and
  pagination, plus `INSERT`, `UPDATE`, `DELETE`, `MERGE` or upsert, `TRUNCATE`, `CREATE TABLE` and `CREATE INDEX`
- **Light**: only SLF4J and semver4j at run time, with [build hooks](docs/BUILD_HOOK_GUIDE.md) to log what is built

## Quick Start

### 1. Add the Dependencies

Import the BOM once, so that the library and the plugins always have the same version:

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>ch.lazymaple.f4j</groupId>
      <artifactId>fluent-sql-4j-bom</artifactId>
      <version>2.0.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Then declare the library and the plugin of your database, without a version. The JDBC driver is yours to declare:

```xml
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-core</artifactId>
</dependency>
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-mysql</artifactId>
</dependency>
```

|  Database  |           Plugin           |  `dslFor(...)`  |                            Versions                             |
|------------|----------------------------|-----------------|-----------------------------------------------------------------|
| MySQL      | `fluent-sql-4j-mysql`      | `"mysql"`       | [8.0 and later](plugins/mysql/README.md#supported-versions)     |
| PostgreSQL | `fluent-sql-4j-postgresql` | `"postgresql"`  | [17 and later](plugins/postgresql/README.md#supported-versions) |
| H2         | none                       | `"standardsql"` | standard SQL                                                    |

### 2. Run a Query

```java
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.4.0").orElseThrow();

try (Connection connection = dataSource.getConnection();
        PreparedStatement ps = dsl.select("name", "email")
                .from("users")
                .where().column("age").gt(18)
                .build(connection);
        ResultSet rs = ps.executeQuery()) {
    while (rs.next()) {
        System.out.println(rs.getString("name"));
    }
}
// SELECT `name`, `email` FROM `users` WHERE `age` > ?
```

`DSL` and `DSLRegistry` are in `ch.lazymaple.f4j.sql.dsl`. The version can be the one that the database reports,
`connection.getMetaData().getDatabaseProductVersion()`. The builders never close the `Connection`: you open it and close
it, and you close the `PreparedStatement` too.

### Insert, Update and Delete

```java
PreparedStatement insert = dsl.insertInto("users")
    .set("name", "John Doe")
    .set("age", 25)
    .build(connection);

PreparedStatement update = dsl.update("users")
    .set("age", 26)
    .where().column("name").eq("John Doe")
    .build(connection);

PreparedStatement delete = dsl.deleteFrom("users")
    .where().column("age").lt(18)
    .build(connection);
```

### Join

```java
PreparedStatement ps = dsl.selectAll()
    .from("users").as("u")
    .innerJoin("orders").as("o")
    .on("u", "id", "o", "user_id")
    .where()
    .column("u", "age").gt(18)
    .and()
    .column("o", "status").eq("COMPLETED")
    .build(connection);
```

For all the statements, see the [DSL Usage Guide](docs/DSL_USAGE_GUIDE.md).

## With `module-info.java`

An application that is a Java module requires the library, SLF4J and JDBC:

```java
module com.example.orders {
    requires ch.lazymaple.f4j.sql;
    requires org.slf4j;
    requires java.sql;
}
```

The dialect plugins on the module path need no line of their own. Without `requires org.slf4j;` the application
compiles and then fails with `NoClassDefFoundError: org/slf4j/LoggerFactory`. The test helpers are the module
`ch.lazymaple.f4j.sql.testsupport`.

## Documentation

- **[DSL Usage Guide](docs/DSL_USAGE_GUIDE.md)**: examples of all the statements
- **[MySQL Plugin](plugins/mysql/README.md)** and **[PostgreSQL Plugin](plugins/postgresql/README.md)**: what each
  database adds
- **[Migration Guide](docs/MIGRATION_GUIDE.md)**: how to move from 1.4.4 to 2.0.0
- **[Plugin Development Guide](docs/PLUGIN_DEVELOPMENT.md)**: how to write a dialect plugin and test it
- **[Build Hook Guide](docs/BUILD_HOOK_GUIDE.md)**: how to log the builds and write your own `BuildHook`
- **[Developer Guide](docs/DEVELOPER_GUIDE.md)**: how to test and format the code of this project

## Building the Project

The project is a multi-module Maven project: [`core/`](core/) is the library, [`plugins/`](plugins/) holds the dialect
plugins and [`bom/`](bom/) the BOM.

```bash
./mvnw clean test      # unit and component tests, fast
./mvnw clean verify    # also integration and E2E tests, which need Docker
./mvnw clean install   # the same, and installs the artifacts locally
```

