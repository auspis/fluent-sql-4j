# Rules for this project

`fluent-sql-4j` is a fluent Java DSL that builds SQL as an AST and renders it into JDBC `PreparedStatement`s,
with pluggable SQL dialects. It is a multi-module Maven project on Java 21. Always use the Maven wrapper
(`./mvnw`) from the repository root.

## Integration branch of 2.0.0

Until 2.0.0 is ready, `main-v2` takes the place of `main`: each branch starts from it and is merged back into it.
A fix made on `main` is brought into `main-v2` right away. When 2.0.0 is ready, `main` is advanced to `main-v2`
without squashing its commits.

Once `main-v2` is merged into `main`, remove this section, and `main-v2` from the triggers of
`.github/workflows/ci.yml`.

## Modules

|        Module         |                               Role                                |
|-----------------------|-------------------------------------------------------------------|
| `core/`               | The published library: AST, DSL builders, plugin system, hooks    |
| `plugins/mysql/`      | MySQL dialect plugin                                              |
| `plugins/postgresql/` | PostgreSQL dialect plugin                                         |
| `bom/`                | The published BOM: the versions of the library and of the plugins |
| `docs-tests/`         | Tests of the documentation, never published                       |

Shared test helpers (`SqlCaptureHelper`, `SqlAssert`, `TestDatabaseUtil`, test annotations) are in the
`testsupport` package of the tests of `core`, published as its test JAR. `docs-tests/` is the only module of tests
alone: it has no code in `src/main`, is never published and holds only tests of the documentation and of the
published artifacts. Do not create other test modules. To add a module, create its directory with a `pom.xml` and
register it under `<modules>` in the root `pom.xml`. A new published module is also listed in `bom/pom.xml` and in
`ModuleNamesTest`, with the `Automatic-Module-Name` of its `pom.xml`.

More documentation is in `docs/`.

## What core offers

`core` offers only what is in the SQL standard, or what all the supported databases accept in the same form, such as
`CREATE INDEX`. What only one database has, such as an index inside `CREATE TABLE` on MySQL, is offered by its plugin
alone.

- A new construct of `core` gets a constant in `CoreConstruct`, in the same change: `CoreConstructsOnDatabase` runs it
  on H2, MySQL and PostgreSQL. No test notices that the constant is missing, or that the construct is not standard.
- When a database does not have a construct of `core`, its plugin writes the equivalent, such as `LIMIT` on MySQL, or
  throws an `UnsupportedOperationException` that says what to use instead, such as for `FULL JOIN` on MySQL.
- `refusedByDatabase()` lists the exceptions: what a dialect writes although its database refuses it, such as the JSON
  functions on H2.

## Build and test

```bash
./mvnw clean compile                          # whole project
./mvnw clean compile -am -pl <module>         # one module and its dependencies
./mvnw clean test -am -pl core                # unit and component tests (fast, no database)
./mvnw clean verify -am -pl core              # also integration and E2E tests
./mvnw test -am -pl core -Dgroups=component   # component tests only
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false -Dtest.groups.slow=integration  # integration tests only
./mvnw verify -am -pl core -Dtest=NoSuchTest -Dsurefire.failIfNoSpecifiedTests=false -Dtest.groups.slow=e2e          # E2E tests only
```

`-Dgroups` does not filter the integration and E2E tests, whose groups the POM sets through
`test.groups.slow`; `-Dtest=NoSuchTest` leaves out the unit tests.

Integration and E2E tests use Testcontainers, which is slow: run only the ones you need.

## Formatting

Run `./mvnw spotless:apply` before every commit: CI runs `spotless:check` and fails on any difference.
Spotless formats Java and Markdown and sorts POMs. The build installs a git hook
(`scripts/pre-commit`) that formats the staged files.

## Java code

- Never use `var`.
- Never use reflection to solve a problem.
- Prefer immutable data structures.
- Keep modules decoupled and reusable.
- Use a builder for AST nodes with more than two fields, otherwise an all-args constructor.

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

|  Category   |        Location (in `src/test/java/`)         |                 Marker                 |          Infrastructure           |
|-------------|-----------------------------------------------|----------------------------------------|-----------------------------------|
| Unit        | the package of the class under test           | none                                   | none                              |
| Component   | `ch/lazymaple/f4j/sql/dsl/`, `…ComponentTest` | `@ComponentTest` (tag `component`)     | real classes, mocked JDBC         |
| Integration | `integration/`                                | `@IntegrationTest` (tag `integration`) | H2 in memory or Testcontainers    |
| E2E         | `e2e/`                                        | `@E2ETest` (tag `e2e`)                 | real databases via Testcontainers |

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

## Dependencies and plugins

Their updates are found and applied with the `update-maven-dependencies-and-plugins` skill of `auspis/fluent-devkit-4j`.

## Release

- A release is made with the `publish-new-version` skill of `auspis/fluent-devkit-4j`, which sets the version in every
  POM, writes the release notes in `docs/release-notes/`, then commits, tags and pushes.
- Pushing a `vX.Y.Z` tag starts `.github/workflows/release.yml`, which checks the tag against the POM version,
  runs the tests and publishes the artifacts to Maven Central. See `docs/PUBLISH_TO_MAVEN_CENTRAL.md`.

