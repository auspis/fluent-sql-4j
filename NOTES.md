# Notes

What is still to do. A point that is done is deleted.

## Before releasing 2.0.0

- Maven relocation: for each published artifact of `io.github.auspis.fluentsql4j` that users depend on (`core`,
  `api`, `spi`, `test-support`, `plugin-mysql`, `plugin-postgresql`), publish a relocation POM, version 2.0.0,
  that points to the new coordinates under `ch.lazymaple.f4j` (`test-support` points to `fluent-sql-4j-core`, whose test
  JAR has the helpers). The old namespace belongs to the old Maven Central
  account: publishing them needs its token, the new artifacts need that of the new account.

## After merging main-v2 into main

- Remove `main-v2` from the triggers of `.github/workflows/ci.yml` and the "Integration branch of 2.0.0" section of
  `AGENTS.md`, then delete the branch.

## Wrong information

### `data/wiki/DEVELOPER_GUIDE.md`

- "CI CD Pipeline" describes three stages, while `.github/workflows/ci.yml` runs all the tests with one
  `./mvnw verify`.
- The test tree shows `e2e/system/`: the folder is `e2e/`.
- The table of the test categories names `AstToPreparedStatementSpecVisitorTest` as the end-to-end example: it
  is an integration test (the end-to-end one is `StandardSQLDialectPluginE2E`). It also names
  `MysqlDialectPluginIntegrationTest`, which does not exist.
- The integration test example calls `TestDatabaseUtil.createH2Connection()`, which does not exist.

### Examples that do not compile

- `build()` without a `Connection`: Javadoc of `DSLRegistry` and `SqlDialectPlugin`,
  `data/wiki/PLUGIN_DEVELOPMENT.md`.
- `SqlDialectRegistry` instead of `SqlDialectPluginRegistry`: Javadoc of `SqlDialectPluginRegistry`,
  `StandardSQLDialectPluginProvider` and `MysqlDialectPluginProvider`, and of the two
  `StandardSQLDialectPlugin` integration and end-to-end tests.

### Language

- `core/data/COMPONENT_TEST_REFACTORING_GUIDE.md` is in Italian: project documentation is in English.

