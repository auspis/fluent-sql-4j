# Developer Guide

This guide covers the development workflow, testing strategies, code coverage, and maintenance tasks for fluent-sql-4j.

## Table of Contents

- [Dialect Resolution](#dialect-resolution)
- [Running Tests](#running-tests)
  - [Test Categories](#test-categories)
  - [Project Structure](#project-structure)
  - [Basic Commands](#basic-commands)
  - [Selective Test Execution](#selective-test-execution)
  - [Development Workflow](#development-workflow)
  - [CI/CD Pipeline](#ci-cd-pipeline)
  - [Writing Tests](#writing-tests)
  - [Test Annotations](#test-annotations)
- [Code Coverage](#code-coverage)
  - [Generating Coverage Reports](#generating-coverage-reports)
  - [Viewing Reports](#viewing-reports)
  - [Coverage Metrics](#coverage-metrics)
  - [Configuration](#configuration)
- [Code Formatting](#code-formatting)
  - [Install GIT Hook](#install-git-hook)
  - [Manually Format Code](#manually-format-code)
- [Dependency Management](#dependency-management)
  - [Check Updates](#check-updates)

## Dialect Resolution

Dialect resolution is split into three focused components:

- `SqlDialectPluginRegistry`: metadata lookup only (`getPlugin(...)`)
- `SqlDialectResolver`: runtime DSL materialization with a `BuildHookFactory`
- `DSLRegistry`: user-facing API with dialect/version cache

Typical flow:

```java
SqlDialectPluginRegistry pluginRegistry = SqlDialectPluginRegistry.createWithServiceLoader();
SqlDialectResolver resolver = new SqlDialectResolver(pluginRegistry, new ServiceLoaderBuildHookFactory());

Result<DSL> dsl = resolver.resolve("mysql", "8.0.35");
```

When using `DSLRegistry`, this flow is already wired internally:

```java
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();
```

## Running Tests

Each module holds its own tests. The helpers that they share, such as `SqlCaptureHelper` and `TestDatabaseUtil`, are in the
`testsupport` package of `core`. The E2E tests start their databases with Testcontainers, so they need Docker.

### Test Categories

The tests have four categories:

|     Level      |              Type               |    Isolation    |  Dependencies  |  Database   | Speed |                               Examples                                |
|----------------|---------------------------------|-----------------|----------------|-------------|-------|-----------------------------------------------------------------------|
| 🧱 Unit        | Individual classes in isolation | Complete        | None           | No          | 🚀    | `SemVerUtilTest`, `StandardSqlColumnReferencePsStrategyTest`          |
| 🔗 Component   | DSL + AST + Visitor + Renderer  | Real components | Mocked JDBC    | No (mocked) | 🚀    | `SelectDSLComponentTest`, `DSLRegistryComponentTest`                  |
| 🔗 Integration | DSL/Plugin + H2 database        | Complete API    | H2 (embedded)  | Yes (H2)    | 🏃    | `SelectBuilderIntegrationTest`, `StandardSqlInjectionIntegrationTest` |
| 🌐 End-to-End  | Complete system workflow        | Entire System   | Testcontainers | Yes (real)  | 🐌    | `MysqlDSLE2E`, `PostgreSqlInjectionE2E`                               |

### Project Structure

```
core/src/test/java/
├── ch/lazymaple/f4j/sql/                    # Unit tests, in the package of the class under test
├── ch/lazymaple/f4j/sql/dsl/*ComponentTest  # Component tests
├── ch/lazymaple/f4j/sql/testsupport/        # Shared helpers, published as the test JAR
├── integration/                             # Integration tests
└── e2e/                                     # E2E tests

plugins/<plugin>/src/test/java/
├── ch/lazymaple/f4j/sql/<plugin>/           # Unit and component tests
└── e2e/                                     # E2E tests on the database of the plugin

docs-tests/src/test/java/                    # Tests of the documentation and of the published artifacts
```

### Basic Commands

```bash
# Run unit + component tests (fast feedback, no database)
./mvnw test -pl core

# Run all the tests of core (unit + component + integration + e2e)
./mvnw verify -am -pl core

# Run all the tests of a plugin, and of core that it depends on
./mvnw verify -am -pl plugins/mysql
```

### Selective Test Execution

```bash
# Run only unit tests
./mvnw test -pl core -Dgroups="\!component,\!integration,\!e2e"

# Run unit + component tests (fast feedback, no database)
./mvnw test -pl core -Dgroups="\!integration,\!e2e"

# Run only component tests
./mvnw test -pl core -Dgroups=component

# Run only integration tests
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false -Dtest.groups.slow=integration

# Run only e2e tests
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false -Dtest.groups.slow=e2e

# Run integration + e2e (skip unit + component)
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false
```

`-Dgroups` does not filter the integration and e2e tests, whose groups the POM sets through `test.groups.slow`;
`-Dtest=NoSuchTest` leaves out the unit and component tests.

### Development Workflow

```bash
# Fast feedback loop (unit + component tests only, no database)
./mvnw clean test

# Pre-commit check (all tests)
./mvnw clean verify

# Integration check (skip unit + component tests)
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false -Dtest.groups.slow=integration

# Full e2e validation with real databases
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false -Dtest.groups.slow=e2e
```

### CI CD Pipeline

`.github/workflows/ci.yml` runs one job, on every push to the main branch and on every pull request to it:

1. `./mvnw spotless:check` fails if a file is not formatted
2. `./mvnw verify jacoco:report` runs all the tests, unit to E2E, and measures the coverage
3. SonarCloud analyses the code and the coverage

The reports of the tests are attached to the run, also when it fails.

### Writing Tests

#### Unit Test

```java
@Test
void shouldDoSomething() {
    // Fast, isolated test with no external dependencies
    assertThat(result).isEqualTo(expected);
}
```

#### Component Test

```java
@ComponentTest  // includes @Tag("component")
class SelectDSLComponentTest {

    private final DSL dsl = StandardSqlUtil.dsl();

    @Test
    void select() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper(); // mocked JDBC

        dsl.select("id", "name")
                .from("users")
                .where()
                .column("age")
                .gt(18)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT \"id\", \"name\" FROM \"users\" WHERE \"age\" > ?");
    }
}
```

#### Integration Test

```java
@IntegrationTest  // includes @Tag("integration")
class SelectBuilderIntegrationTest {

    private final DSL dsl = StandardSqlUtil.dsl();

    @Test
    void countStar() throws SQLException {
        try (Connection connection = TestDatabaseUtil.H2.createConnection()) {
            TestDatabaseUtil.H2.createUsersTable(connection);
            TestDatabaseUtil.H2.insertSampleUsers(connection);

            final PreparedStatement ps = dsl.select().countStar().from("users").build(connection);

            assertThat(ResultSetUtil.list(ps, r -> r.getInt(1))).containsExactly(10);
        }
    }
}
```

#### E2E Test

```java
@E2ETest  // includes @Tag("e2e")
@Testcontainers
class PostgreSqlSelectE2E {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:19-alpine");

    private final DSL dsl = DSLRegistry.createWithServiceLoader().dslFor("postgresql").orElseThrow();

    @Test
    void select() throws SQLException {
        try (Connection connection = POSTGRES.createConnection("")) {
            final PreparedStatement ps = dsl.select("datname").from("pg_database").build(connection);

            assertThat(ResultSetUtil.list(ps, r -> r.getString("datname"))).contains("postgres");
        }
    }
}
```

### Test Annotations

Custom test annotations are located in `ch.lazymaple.f4j.sql.testsupport.annotation`:

- `@ComponentTest` - Marks component tests (tagged with `component`)
- `@IntegrationTest` - Marks integration tests (tagged with `integration`)
- `@E2ETest` - Marks end-to-end tests (tagged with `e2e`)

Each annotation includes the JUnit tag that Maven filters by. Apply it at the **class level** only.

## Code Coverage

This project uses [JaCoCo](https://www.jacoco.org/jacoco/) for code coverage analysis. JaCoCo is configured centrally in the root `pom.xml` and inherited by all modules.

### Generating Coverage Reports

#### Unit Tests Only

To generate coverage reports for unit tests only (fast feedback):

```bash
./mvnw clean test jacoco:report
```

#### Full Verification (Unit + Integration + E2E)

To generate coverage reports after running all tests:

```bash
./mvnw clean verify jacoco:report
```

#### Module-Specific Coverage

To generate coverage for a specific module and its dependencies:

```bash
./mvnw clean test -pl core -am jacoco:report
./mvnw clean verify -pl core -am jacoco:report
```

### Viewing Reports

Coverage reports are generated as HTML files in each module's `target/site/jacoco/` directory:

- `core/target/site/jacoco/index.html`
- `plugins/mysql/target/site/jacoco/index.html`
- `plugins/postgresql/target/site/jacoco/index.html`

Open the `index.html` file in your browser to view detailed coverage information including:
- Overall coverage percentages (instructions, branches, lines, methods, classes)
- Coverage breakdown by package and class
- Source code highlighting showing covered/uncovered lines

### Coverage Metrics

- **Instructions**: Bytecode instructions executed
- **Branches**: Decision points (if/else, loops) covered
- **Lines**: Source code lines executed
- **Methods**: Methods called during tests
- **Classes**: Classes instantiated during tests

### Configuration

JaCoCo is configured in the root `pom.xml` under the `<plugins>` section, ensuring consistent coverage settings across all modules. The configuration includes:

- Coverage data collection during test execution
- HTML report generation

## Code Formatting

### Install GIT Hook

To reduce conflicts, a hook is provided to automatically format code with Spotless on each commit.

Every Maven build installs it, from `scripts/pre-commit`:

```bash
./mvnw initialize
```

The hook formats the staged Java sources, `pom.xml` and Markdown files and stages the result. It formats nothing
else, so untracked files and unstaged work stay as they are, and it stops a commit when a staged file also has
unstaged changes, since formatting it would commit those too.

### Manually Format Code

You can manually format all code at any time:

```bash
./mvnw spotless:apply
```

This command will:
- Format all Java files according to the project's code style
- Sort POM files
- Format Markdown files

**IMPORTANT**: Always run this before committing changes to ensure the CI/CD pipeline succeeds.

## Dependency Management

### Check Updates

The project provides scripts to check for available updates to dependencies and plugins.

#### Dependencies

```bash
scripts/dependency-updates-show.sh
```

This script displays available updates for all project dependencies.

#### Plugins

```bash
scripts/plugin-updates-show.sh
```

This script displays available updates for all Maven plugins.

## See Also

- [DSL Usage Guide](DSL_USAGE_GUIDE.md) - Examples of using the fluent-sql-4j DSL
- [Plugin Development Guide](PLUGIN_DEVELOPMENT.md) - Creating custom dialect plugins

