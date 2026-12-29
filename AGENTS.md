# Rules for this project

`fluent-sql-4j` is a fluent Java DSL that builds SQL as an AST and renders it into JDBC `PreparedStatement`s,
with pluggable SQL dialects. It is a multi-module Maven project on Java 21. Always use the Maven wrapper
(`./mvnw`) from the repository root.

## Modules

|            Module            |                                                 Role                                                 |
|------------------------------|------------------------------------------------------------------------------------------------------|
| `api/`                       | Published artifact for DSL users (re-exports `core`)                                                 |
| `spi/`                       | Published artifact for dialect plugin developers                                                     |
| `core/`                      | Implementation: AST, DSL builders, plugin system, hooks                                              |
| `plugins/plugin-mysql/`      | MySQL dialect plugin                                                                                 |
| `plugins/plugin-postgresql/` | PostgreSQL dialect plugin                                                                            |
| `test-support/`              | Shared test helpers (`SqlCaptureHelper`, `SqlAssert`, `TestDatabaseUtil`, test annotations)          |
| `test-real-deps/`            | Tests that need runtime dependencies intentionally kept out of production and of published artifacts |

Do not create additional test modules. To add a module, create its directory with a `pom.xml` and register it
under `<modules>` in the root `pom.xml`.

More documentation is in `data/wiki/` and `core/data/`.

## Build and test

```bash
./mvnw clean compile                          # whole project
./mvnw clean compile -am -pl <module>         # one module and its dependencies
./mvnw clean test -am -pl core                # unit and component tests (fast, no database)
./mvnw clean verify -am -pl core              # also integration and E2E tests
./mvnw test -am -pl core -Dgroups=component   # component tests only
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false -Dtest.groups.slow=integration  # integration tests only
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false -Dtest.groups.slow=e2e          # E2E tests only
./mvnw test -am -pl test-real-deps            # tests with real backends
./mvnw test -Pclasspath-strict -am -pl core -Dsurefire.failIfNoSpecifiedTests=false  # SPI discovery on the classpath
```

`-Dgroups` does not filter the integration and E2E tests, whose groups the POM sets through
`test.groups.slow`; `-Dtest=NoSuchTest` leaves out the unit tests.

Integration and E2E tests use Testcontainers, which is slow: run only the ones you need.

## Formatting

Run `./mvnw spotless:apply` before every commit: CI runs `spotless:check` and fails on any difference.
Spotless formats Java and Markdown and sorts POMs. The build installs a git hook that does it
(`data/scripts/pre-commit`).

## Java code

- Never use `var`.
- Never use reflection to solve a problem.
- Prefer immutable data structures.
- Keep modules decoupled and reusable.
- Use a builder for AST nodes with more than two fields, otherwise an all-args constructor.
- Classes in a `*.helper` package are left out of the published Javadoc.

## DSL builder API

- Terminal builders (`SelectBuilder`, `InsertBuilder`, `UpdateBuilder`, `DeleteBuilder`, `MergeBuilder`,
  `CreateTableBuilder`) are closed only by `.build(Connection)`, which returns a `PreparedStatement` with bound
  parameters.
- Intermediate builders (`WhereConditionBuilder`, `GroupByBuilder`, `HavingBuilder`, `OrderByBuilder`, …) expose
  delegation methods (`orderBy()`, `fetch()`, `offset()`, `build(Connection)`) that close the step: no extra
  `.build()` before the terminal `build(Connection)`.
- The caller owns the `Connection`: builders never close it.

```java
PreparedStatement preparedStatement = dsl.select("id", "name")
    .from("orders")
    .groupBy()
    .column("customer_id")
    .orderBy()
    .asc("name")
    .fetch(10)
    .offset(5)
    .build(connection);
```

## Tests

New code is covered by tests, written with JUnit 5, AssertJ and Mockito.

|  Category   |            Location (in `src/test/java/`)             |                 Marker                 |          Infrastructure           |
|-------------|-------------------------------------------------------|----------------------------------------|-----------------------------------|
| Unit        | the package of the class under test                   | none                                   | none                              |
| Component   | `io/github/auspis/fluentsql4j/dsl/`, `…ComponentTest` | `@ComponentTest` (tag `component`)     | real classes, mocked JDBC         |
| Integration | `integration/`                                        | `@IntegrationTest` (tag `integration`) | H2 in memory or Testcontainers    |
| E2E         | `e2e/`                                                | `@E2ETest` (tag `e2e`)                 | real databases via Testcontainers |
| Real deps   | the `test-real-deps` module                           | none                                   | real runtime dependencies         |

- `SqlCaptureHelper` creates the mocked `Connection` and `PreparedStatement` and captures the SQL, for unit and
  component tests. With a real database use `TestDatabaseUtil`.
- `SqlAssert.assertThatSql(...)` offers fluent assertions on SQL.

```java
@Test
void build() throws SQLException {
    final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();

    builder.build(sqlCaptureHelper.getConnection());

    assertThatSql(sqlCaptureHelper).isEqualTo("SELECT \"name\" FROM \"users\"");
}
```

## Release

- `data/scripts/publish-new-version.sh` sets the version in every POM, writes the release notes in
  `data/release-notes/`, then commits, tags and pushes, asking for confirmation.
- Pushing a `vX.Y.Z` tag starts `.github/workflows/release.yml`, which checks the tag against the POM version,
  runs the tests and uploads the artifacts to Maven Central, where they are published by hand. See
  `data/wiki/PUBLISH_TO_MAVEN_CENTRAL.md`.

