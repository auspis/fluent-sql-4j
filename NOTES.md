# Notes

Wrong information still to fix. A point that is done is deleted.

## `data/wiki/DEVELOPER_GUIDE.md`

- "CI CD Pipeline" describes three stages, while `.github/workflows/ci.yml` runs all the tests with one
  `./mvnw verify`.
- The test tree shows `e2e/system/`: the folder is `e2e/`.
- The table of the test categories names `AstToPreparedStatementSpecVisitorTest` as the end-to-end example: it
  is an integration test (the end-to-end one is `StandardSQLDialectPluginE2E`). It also names
  `MysqlDialectPluginIntegrationTest`, which does not exist.
- A commented command runs `StrictSpiDiscoveryClasspathTest`, which does not exist.
- The integration test example calls `TestDatabaseUtil.createH2Connection()`, which does not exist.

## Old project name

- `JDSQL` is still in `data/wiki/DEVELOPER_GUIDE.md`, `DSL_USAGE_GUIDE.md`, `PLUGIN_DEVELOPMENT.md` and in
  `plugins/plugin-mysql/README.md`.

## Examples that do not compile

- `build()` without a `Connection`: Javadoc of `DSLRegistry` and `SqlDialectPlugin`,
  `data/wiki/PLUGIN_DEVELOPMENT.md`.
- `SqlDialectRegistry` instead of `SqlDialectPluginRegistry`: Javadoc of `SqlDialectPluginRegistry`,
  `StandardSQLDialectPluginProvider` and `MysqlDialectPluginProvider`, and of the two
  `StandardSQLDialectPlugin` integration and end-to-end tests.

## Language

- `core/data/COMPONENT_TEST_REFACTORING_GUIDE.md` is in Italian: project documentation is in English.

