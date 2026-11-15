# CLAUDE.md

Guidance for Claude Code when working in this repository.

## Overview

`fluent-sql-4j` is a fluent Java DSL that builds SQL as an AST and renders it into JDBC
`PreparedStatement`s, with pluggable SQL dialects. It is a multi-module Maven project and requires **Java 21**.
Always use the Maven wrapper (`./mvnw`) from the repository root.

## Modules

|            Module            |                                                        Role                                                        |
|------------------------------|--------------------------------------------------------------------------------------------------------------------|
| `api/`                       | Published artifact for DSL users (re-exports `core`)                                                               |
| `spi/`                       | Published artifact for dialect plugin developers                                                                   |
| `core/`                      | Implementation: AST, DSL builders, plugin system, hooks, and **all standard tests**                                |
| `plugins/plugin-mysql/`      | MySQL dialect plugin                                                                                               |
| `plugins/plugin-postgresql/` | PostgreSQL dialect plugin                                                                                          |
| `test-support/`              | Shared test helpers (`SqlCaptureHelper`, `SqlAssert`, `TestDatabaseUtil`, test annotations)                        |
| `test-real-deps/`            | Tests that need concrete runtime dependencies intentionally kept out of production modules and published artifacts |

Do not create additional test modules. To add a module: create the directory with its `pom.xml`
and register it under `<modules>` in the root `pom.xml`.

More docs: `data/wiki/` (`DEVELOPER_GUIDE.md`, `DSL_USAGE_GUIDE.md`, `PLUGIN_DEVELOPMENT.md`,
`BUILD_HOOK_GUIDE.md`, `PUBLISH_TO_MAVEN_CENTRAL.md`) and `core/data/`.

## Build and test

```bash
./mvnw clean compile                          # whole project
./mvnw clean compile -am -pl <module>         # one module plus its dependencies
./mvnw clean test -am -pl core                # unit + component tests (fast, no database)
./mvnw clean verify -am -pl core              # all core tests (+ integration + E2E)
./mvnw test -am -pl core -Dgroups=component   # component tests only
./mvnw verify -am -pl core -Dgroups=integration
./mvnw verify -am -pl core -Dgroups=e2e
./mvnw test -am -pl test-real-deps            # realistic backend tests
./mvnw test -Pclasspath-strict -am -pl core -Dsurefire.failIfNoSpecifiedTests=false  # SPI discovery on classpath (CI)
```

When running integration or E2E tests, run only the tests you need. They use Testcontainers, which is slow.

## Formatting (mandatory before every commit)

```bash
./mvnw spotless:apply
```

CI runs `spotless:check` and fails on any formatting drift. Spotless formats Java, sorts POMs, and formats
Markdown with flexmark. `.claude/**` is excluded so that skill frontmatter stays intact.
An optional git hook that does this automatically is in `data/scripts/pre-commit`.

## Java conventions

- Never use `var`. Always declare explicit types.
- Never use reflection to solve problems.
- Prefer immutable data structures.
- Keep modules decoupled and reusable.
- Use a builder for AST nodes with more than two fields. Otherwise an all-args constructor is fine.
- **Helper classes** (instantiable, may hold state, group shared non-core behavior) go in a `*.helper` package,
  e.g. `io.github.auspis.fluentsql4j.dsl.helper`.
- **Utility classes** go in a `*.util` package, e.g. `io.github.auspis.fluentsql4j.dsl.util`. They must be
  `final`, have only `static` methods, and have a `private` no-args constructor.

```java
public final class ColumnReferenceUtil {

    private ColumnReferenceUtil() {
        // Utility class - prevent instantiation
    }

    public static ColumnReference parseColumnReference(String column, String defaultTableReference) {
        if (column.contains(".")) {
            String[] parts = column.split("\\.", 2);
            return ColumnReference.of(parts[0], parts[1]);
        }
        return ColumnReference.of(defaultTableReference, column);
    }
}
```

## DSL builder API

- Terminal builders (`SelectBuilder`, `InsertBuilder`, `UpdateBuilder`, `DeleteBuilder`, `MergeBuilder`,
  `CreateTableBuilder`) are closed **only** by `.build(Connection)`, which returns a `PreparedStatement` with
  bound parameters.
- Intermediate builders (`WhereConditionBuilder`, `GroupByBuilder`, `HavingBuilder`, `OrderByBuilder`, …) expose
  delegation methods (`orderBy()`, `fetch()`, `offset()`, `build(Connection)`) that implicitly close the step.
  Never add an extra `.build()` before the terminal `build(Connection)`.
- The caller owns the `Connection` lifecycle. Builders never close it.

```java
PreparedStatement ps = dsl.select("id", "name")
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

Every new piece of code must be covered by tests. Use JUnit 5, AssertJ, and Mockito. Keep test method
names compact and descriptive of the expected behavior. Do not start them with `test`, `with` or `handle`.

|  Category   |            Location (in `core/src/test/java/`)             |                 Marker                 |          Infrastructure           |
|-------------|------------------------------------------------------------|----------------------------------------|-----------------------------------|
| Unit        | `io/github/auspis/fluentsql4j/…` (mirror the main package) | —                                      | none                              |
| Component   | `io/github/auspis/fluentsql4j/dsl/*ComponentTest.java`     | `@ComponentTest` (tag `component`)     | real classes, mocked JDBC         |
| Integration | `integration/…`                                            | `@IntegrationTest` (tag `integration`) | H2 in-memory or Testcontainers    |
| E2E         | `e2e/…`                                                    | `@E2ETest` (tag `e2e`)                 | real databases via Testcontainers |
| Real deps   | `test-real-deps/src/test/java/` (separate module)          | —                                      | concrete runtime dependencies     |

Test helpers from `test-support`:

- `SqlCaptureHelper` (`io.github.auspis.fluentsql4j.test.helper`) creates the mocked `Connection`,
  `PreparedStatement`, and SQL captor. Use it for unit and component tests. **Do not** use it with a real
  database; use `TestDatabaseUtil` instead.
- `SqlAssert.assertThatSql(...)` (`io.github.auspis.fluentsql4j.test`) provides fluent SQL assertions:
  `isEqualTo`, `isEqualToNormalizingWhitespace`, `contains`, `containsAll`, `containsInOrder`,
  `doesNotContain`, `startsWith`, `endsWith`.

```java
private SqlCaptureHelper sqlCaptureHelper;

@BeforeEach
void setUp() throws SQLException {
    sqlCaptureHelper = new SqlCaptureHelper();
}

@Test
void selectsNameFromUsers() throws SQLException {
    builder.build(sqlCaptureHelper.getConnection());
    assertThatSql(sqlCaptureHelper).isEqualTo("SELECT \"name\" FROM \"users\"");
    verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, value);
}
```

## Release

Use the personal `/maven-release` skill with these project settings:

- **Release notes directory**: `data/release-notes` (`RELEASE_NOTES_vX.Y.Z.md`, in English).
- **Formatter**: run `./mvnw spotless:apply` after finalizing the notes and before the release commit.
- **Tag push** `vX.Y.Z` triggers `.github/workflows/release.yml`. The workflow checks that the tag matches
  the POM version, runs the full test suite, and **deploys to Maven Central**. See
  `data/wiki/PUBLISH_TO_MAVEN_CENTRAL.md`.
- Developer scripts (dependency/plugin update reports, GPG secrets, branch pruning) are in `data/scripts/`.

