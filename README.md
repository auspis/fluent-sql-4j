<p align="center">
  <img src="docs/assets/logo.png" alt="Fluent SQL 4J" width="350">
</p>

A type-safe SQL builder for Java with multi-dialect support through a plugin system. Build SQL statements programmatically using a fluent DSL with compile-time validation.

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=auspis_fluent-sql-4j&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=auspis_fluent-sql-4j)
[![Reliability](https://sonarcloud.io/api/project_badges/measure?project=auspis_fluent-sql-4j&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=auspis_fluent-sql-4j)
[![Maintainability](https://sonarcloud.io/api/project_badges/measure?project=auspis_fluent-sql-4j&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=auspis_fluent-sql-4j)

[![Maven Central](https://img.shields.io/maven-central/v/ch.lazymaple.f4j/fluent-sql-4j-core)](https://central.sonatype.com/artifact/ch.lazymaple.f4j/fluent-sql-4j-core)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://github.com/auspis/fluent-sql-4j/blob/main/LICENSE)

[![CI](https://github.com/auspis/fluent-sql-4j/actions/workflows/ci.yml/badge.svg)](https://github.com/auspis/fluent-sql-4j/actions?query=workflow%3ACI)
[![Release](https://github.com/auspis/fluent-sql-4j/actions/workflows/release.yml/badge.svg)](https://github.com/auspis/fluent-sql-4j/actions?query=workflow%3A"Release+to+Maven+Central")

![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)

## Features

- ✅ Type-safe SQL building with compile-time validation
- ✅ Multi-dialect support (MySQL, PostgreSQL, Standard SQL)
- ✅ Plugin architecture for custom dialects
- ✅ Fluent DSL API
- ✅ PreparedStatement support: values are bound, names are quoted, [SQL injection is prevented](docs/DSL_USAGE_GUIDE.md#sql-injection-prevention)
- ✅ Complex queries: JOINs, subqueries, window functions, aggregates
- ✅ DDL operations: CREATE TABLE, ALTER, DROP
- ✅ DML operations: SELECT, INSERT, UPDATE, DELETE, MERGE, TRUNCATE

## Quick Start

### Basic SELECT Query

```java
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;

// Get a DSL instance for your database
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// Build and execute a query
PreparedStatement ps = dsl.select("name", "email")
    .from("users")
    .where()
    .column("age").gt(18)
    .build(connection);
```

### INSERT Statement

```java
PreparedStatement ps = dsl.insertInto("users")
    .set("name", "John Doe")
    .set("email", "john@example.com")
    .set("age", 25)
    .build(connection);
```

### Multi-Table Query with JOIN

```java
// Query with explicit cross-table column references
PreparedStatement ps = dsl.selectAll()
    .from("users").as("u")
    .innerJoin("orders").as("o")
    .on("u", "id", "o", "user_id")
    .where()
    .column("u", "age").gt(18)           // Column from users table
    .and()
    .column("o", "status").eq("COMPLETED")  // Column from orders table
    .build(connection);
```

**Note**: All builders use `.build(connection)` which binds the values and quotes the names: a string you pass never becomes SQL. What is left to you is in [SQL Injection Prevention](docs/DSL_USAGE_GUIDE.md#sql-injection-prevention). The `Connection` object must be managed by the caller (not closed automatically by the builder).

For more examples, see the [DSL Usage Guide](docs/DSL_USAGE_GUIDE.md).

## Project Structure

The project is a multi-module Maven project.

### Modules

- **[`core/`](core/)**: the library
  - Use this dependency to build SQL queries and to develop custom SQL dialect plugins
  - Provides DSL, builders (SELECT, INSERT, UPDATE, DELETE, MERGE, TRUNCATE, CREATE TABLE), PreparedStatement
    support, AST, visitors, rendering strategies and plugin registry
  - Maven dependency:

    ```xml
    <dependency>
      <groupId>ch.lazymaple.f4j</groupId>
      <artifactId>fluent-sql-4j-core</artifactId>
      <version>2.0.0</version>
    </dependency>
    ```
- **[`plugins/`](plugins/)**: Dialect-specific plugins
  - **[`plugins/mysql/`](plugins/mysql/)**: MySQL dialect plugin
  - **[`plugins/postgresql/`](plugins/postgresql/)**: PostgreSQL dialect plugin
- **[`bom/`](bom/)**: `fluent-sql-4j-bom`, the versions of the library and of its plugins

### Usage Patterns

**For Application Developers (using the DSL):**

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

Then declare the dependencies without a version:

```xml
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-core</artifactId>
</dependency>
<!-- Add dialect plugins as needed -->
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-mysql</artifactId>
</dependency>
```

**For Plugin Developers (creating custom dialects):**

```xml
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-core</artifactId>
  <version>2.0.0</version>
</dependency>
<!-- Test helpers. JUnit, AssertJ, Mockito and Jackson 3 (tools.jackson.core:jackson-databind, for JsonAssert) are not brought in: declare the ones you use -->
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-core</artifactId>
  <version>2.0.0</version>
  <type>test-jar</type>
  <scope>test</scope>
</dependency>
```

### With `module-info.java`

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

## Building the Project

To build all modules locally:

```bash
./mvnw clean install
```

To build without running tests:

```bash
./mvnw clean install -DskipTests
```

To run only unit and component tests (fast):

```bash
./mvnw clean test
```

To run all tests including integration and E2E tests:

```bash
./mvnw clean verify
```

## Documentation

- **[Migration Guide](docs/MIGRATION_GUIDE.md)**: How to move from 1.4.4 to 2.0.0
- **[DSL Usage Guide](docs/DSL_USAGE_GUIDE.md)**: Comprehensive examples for all DSL operations (SELECT, INSERT, UPDATE, DELETE, MERGE, TRUNCATE, CREATE TABLE)
- **[Developer Guide](docs/DEVELOPER_GUIDE.md)**: Testing strategies, code coverage, formatting guidelines
- **[Plugin Development Guide](docs/PLUGIN_DEVELOPMENT.md)**: How to create custom dialect plugins
- **[Build Hook Guide](docs/BUILD_HOOK_GUIDE.md)**: How to enable build logging (property-based or programmatic), compose hook factories, and create custom BuildHook providers

