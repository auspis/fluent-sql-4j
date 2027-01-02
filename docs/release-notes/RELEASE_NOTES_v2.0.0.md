# Release Notes - v2.0.0

Release date: 2027-01-02

## Highlights

- **Security fix, upgrade if you pass names from outside your code.** Up to 1.4.4 a name (of a table, column or alias),
  a type, a function or a JSON default taken from outside your code could inject SQL. In 2.0.0 names are quoted by the
  rules of each database, and types and functions are constants or quoted names. There is no fix for 1.x.
- **New coordinates and packages.** The groupId is `ch.lazymaple.f4j`, the artifacts are `fluent-sql-4j-core`,
  `fluent-sql-4j-mysql` and `fluent-sql-4j-postgresql`, and the root package is `ch.lazymaple.f4j.sql`. A BOM,
  `fluent-sql-4j-bom`, keeps them on the same version.
- **Check your code even if it compiles.** Some code behaves differently, and the system properties are now `f4j.sql.*`:
  read the [migration guide](https://github.com/auspis/fluent-sql-4j/blob/main/docs/MIGRATION_GUIDE.md).
- **Supported databases.** PostgreSQL 17 and later, MySQL 8.0 and later.
- **New features.** Aggregates in `HAVING`, subqueries after `select()`, `INSERT ... SELECT`, `CREATE INDEX` and
  `onDuplicateKeyUpdate()` on MySQL.

## Breaking changes

- feat!: filtered on aggregates in HAVING (`eabe8ffd`)
  - having() offers countStar(), count(), countDistinct(), sum(), avg(), min() and max(), also on an alias
  - HavingConditionBuilder compares a column or an aggregate
  - Like takes a ValueExpression instead of a ScalarExpression, so its accessor returns the wider type
  - Documented the aggregates in the Javadoc of HavingBuilder and in the DSL usage guide
- fix!: wrote the types of a cast with the names that MySQL takes (`8fc60259`)
  - Cast and returning(...) take the standard types on MySQL: an INTEGER is written as SIGNED, a VARCHAR(50) as CHAR(50)
  - a TIME and a TIMESTAMP keep the microseconds
  - BOOLEAN, and NUMERIC and DECIMAL without a precision, are refused with an UnsupportedOperationException: MySQL would give wrong values
  - tests that read the converted values back on a real MySQL
  - the README of the plugin lists the types, and the migration guide describes the change
- feat!: replaced MERGE with onDuplicateKeyUpdate() on MySQL (`d610a778`)
  - mysql.insertInto(...).onDuplicateKeyUpdate() inserts a row, or updates the one with the same key
  - mergeInto() is refused on MySQL, which has no MERGE: the INSERT written in its place ignored the conditions
  - InsertBuilder is generic, so that a plugin can add its own methods
  - tests on a real MySQL, and attacks on the columns and the values to update
  - the README of the plugin shows onDuplicateKeyUpdate(), and the migration guide describes the change
- fix!: wrote the dates plus an interval in the form of the SQL standard (`8f0a03ef`)
  - DateArithmetic works on H2 and PostgreSQL too: "createdAt" + CAST(? AS INTEGER) * INTERVAL '1' DAY
  - the units that only MySQL has, such as WEEK and DAY_HOUR, are in MysqlIntervalUnit; its SQL is the same as before
  - tests that read the dates back on H2, MySQL and PostgreSQL
  - the usage guide shows DateArithmetic, and the migration guide describes the change
- fix!: gave each JSON function only its own options (`2707deaf`)
  - jsonExists, jsonValue and jsonQuery have a builder each: an option that a function does not have no longer compiles, where it used to be ignored
  - failOnError() and failOnEmpty() replace errorOnError() and errorOnEmpty()
  - in a WHERE, nullOnError() and failOnError() replace onError(...), which could write an invalid query
  - tests on MySQL and PostgreSQL of a query that fails on an error
  - the migration guide describes the change
- fix!: found the plugins with the versions that the databases report (`e3f8d5a6`)
  - dslFor takes a version such as "17.5 (Debian 17.5-1.pgdg13+1)": only the numbers at the start count
  - the PostgreSQL plugin supports 17 and later, and refuses 15 and 16
  - the MySQL plugin supports 8.0 and later, 9.7 and 26.10 included
  - a refused version gets an error that lists the supported ones
  - the tests of the DSL run on PostgreSQL 17, 18 and 19 and on MySQL 8.0, 8.4, 9.7 and 26.10
  - the README of each plugin lists the versions on which it is tested
- refactor!: moved the indexes of CREATE TABLE to the MySQL plugin (`31ffd1aa`)
  - createTable(...).index(...) is only in MysqlDSL: no other supported database has an index inside CREATE TABLE
  - CreateTableBuilder and ColumnBuilder are generic, so that a plugin can add its own methods
  - TableDefinition has no indexes, and the strategy that wrote INDEX is gone from core
  - a test on a real MySQL reads back the index of a new table
  - the README of the plugin shows index(...), and the migration guide describes the change
- fix!: refused fullJoin on MySQL (`cc0d41c5`)
  - MySQL has no FULL JOIN: fullJoin() throws an UnsupportedOperationException instead of writing a query that fails
  - the README shows the leftJoin and the rightJoin that read the same rows
  - the attack suite counts an UnsupportedOperationException as a refusal
- fix!: wrote the options of jsonQuery on MySQL (`6a6ca869`)
  - a type, a default and an error on empty or on error are written with JSON_VALUE, which needs MySQL 8.0.21
  - without a type it returns JSON, so objects and arrays are read as before
  - withWrapper() and withConditionalWrapper(), which MySQL cannot write, are refused
  - without options the SQL is the same as before
  - attacks on the default and on the type of jsonQuery on MySQL
- fix!: followed the condition of a merge on MySQL (`1c262ebf`)
  - a merge that only inserts leaves out the rows that match, with WHERE NOT EXISTS
  - a merge that updates accepts only a condition on the values that it inserts, which MySQL matches on the keys of the table, and refuses any other
  - attacks on the condition of a merge on MySQL
- fix!: wrote the options of jsonValue on MySQL (`84770e31`)
  - a type, a default and an error on empty or on error are written with JSON_VALUE, which needs MySQL 8.0.21
  - without a type it returns CHAR, since MySQL gives NULL for a text of more than 512 characters
  - without options the SQL is the same as before
  - attacks on the default and on the type of jsonValue on MySQL
- fix!: wrote the default of a column in the column (`295c40b6`)
  - defaultValue(...) of a column no longer writes the default as an element of the table, which no database accepts
  - defaultValue(...) returns the ColumnBuilder, so notNull() and the others can follow it
  - removed CreateTableBuilder.defaultConstraint(...), which had no column to write the default in
  - the attacks on the default of a column go through the DSL
- refactor!: built the SQL of every statement from pieces that say what they are (`c51f2a87`)
  - PreparedStatementSpec has no public constructor: only visitor.spec() builds one
  - its builder takes enum constants, names, values, literals, numbers and other specs, never a free string
  - StandardSqlSyntax and MysqlSyntax hold the pieces of SQL that the strategies write
  - the AST enums that become SQL implement SqlSyntax
  - every rendering strategy receives an AstToPreparedStatementSpecVisitor
  - Visitor no longer declares the quotings
  - the plugin guide and the migration guide describe the builder
- fix!: wrote the values in the SQL as the dialect reads them (`48112498`)
  - StringQuoting says how a dialect writes a text between quotes; one that does not declare it refuses the backslash
  - the default of jsonValue and of jsonQuery is always a text, no longer SQL
  - in a CREATE TABLE a literal is a string, a number, a boolean, a date or null, and any other type is refused
  - the dates and the pattern of a LIKE are valid in the DEFAULT and in the CHECK of a table
  - the attack suites cover defaults and checks, and read back the literals that are hard to write
  - the migration guide and the plugin guide describe the change
- fix!: accepted types, functions and operators only as constants or names (`7f70e44c`)
  - SqlSyntax marks the enums whose constants are written in the SQL; SqlTerm is one of them or a quoted name
  - Cast, the RETURNING of the JSON functions and the columns of a table take a DataType, whose parameters are numbers
  - a CustomFunctionCall takes a FunctionName; the arithmetic expressions take an ArithmeticOperator
  - the enums of the functions and of the types of standard SQL, MySQL and PostgreSQL replace the classes of names
  - orderBy and orderByDesc of the PostgreSQL aggregates take the name of a column
  - MySQL refuses the options that it does not know, and GROUP_CONCAT sorts by the columns of its ORDER_BY
  - the attack suites cover types, functions and options, with those that only one dialect offers
  - the migration guide and the plugin guide describe the change
- fix!: kept every name a name, whatever it contains (`ff2f225f`)
  - a quote inside the name of a table, column, alias, constraint or index is doubled, no longer the end of the name
  - an empty name, or one with NUL, a backslash or an opening brace, is refused
  - a dialect declares its quotes with IdentifierQuoting, which replaces EscapeStrategy
  - "*" is the name of a column: selectAll() and countStar() take the place of select("*") and count("*")
  - SqlInjectionAttacks attacks every name of the DSL on H2, MySQL and PostgreSQL, and is ready for other dialects
  - the tests run on PostgreSQL 19
- fix!: quoted the table aliases like the columns that refer to them (`cae736e1`)
  - the alias of a table goes through the escaping of the dialect
  - H2 tests of a join and of a MERGE with aliases
  - the expected SQL of the existing tests has quoted aliases
  - the migration guide describes the change
- fix!: the PostgreSQL plugin no longer brings its driver and Testcontainers (`8a4009ee`)
  - the PostgreSQL driver and Testcontainers are test dependencies of the plugin
  - the enforcer admits in each published module only the dependencies it needs
  - the check of the Maven version is declared once
  - the migration guide asks the users of the plugin to declare the driver
- fix!: qualified the columns selected from a subquery with its alias (`51c59919`)
  - retargeted the SELECT columns to the alias of a FROM subquery, as for a table
  - described the change of the generated SQL in the migration guide
- fix!: offered as() only right after from(table) (`d26bda84`)
  - added FromBuilder, returned by select() and selectAll(), so that the other clauses come after from()
  - added TableSelectBuilder, returned by from(table), as the only builder with as()
  - rejected as() on a kept reference once another step was added
  - removed the runtime checks for a missing FROM, which the types rule out
  - moved the tests of the two new types to their own suites
  - described the new steps in the migration guide
- refactor!: restructured the project for 2.0.0 (`9d7f2a20`)
  - merged the api and spi modules into the library and removed the test-real-deps and test-support modules
  - published the test support as the test JAR of the library
  - prefixed the artifact ids with fluent-sql-4j and moved to the ch.lazymaple.f4j groupId
  - moved the code to the ch.lazymaple.f4j.sql package and reorganized the packages by responsibility
  - removed the module descriptors, adding an Automatic-Module-Name to each JAR
  - removed Lombok and made SelectStatement and MergeStatement records
  - renamed the system properties to f4j.sql.*
  - added the migration guide from 1.4.4

## Features

- feat: took a subquery in from() after select(), and moved to Jackson 3 (`7a95c008`)
  - dsl.select() has from(subquery, alias), so an aggregate such as max(...) can read from a query
  - groupBy() has done(), like orderBy(), so a grouped query can be a subquery
  - tests on H2, an attack on the alias, and an example in the usage guide
  - JsonAssert, in the test JAR, uses Jackson 3
  - the developer guide and the publishing guide describe the modules, the CI and the release of today
  - the comments in Italian are in English
- feat: inserted expressions and the rows of a query (`c1aec3f3`)
  - insertInto(...).set(...) takes an expression, such as new CurrentDateTime(): built by hand with the nodes, it used to write NULL
  - insertInto(...).columns(...).select(...) inserts the rows of a query
  - on MySQL onDuplicateKeyUpdate() follows a query too, and can read the columns of its tables
  - tests that read the rows back on H2, MySQL and PostgreSQL, and attacks on the columns, the expressions and the query
  - the usage guide, the README of the MySQL plugin and the migration guide show the new forms
- feat: created indexes on the tables that exist (`abb036a6`)
  - createIndex("idx_email").on("users").columns("email") writes a CREATE INDEX, which H2, MySQL and PostgreSQL accept
  - tests that read the index back on the three databases
  - attacks on the name, the table and the columns of an index
  - the usage guide shows createIndex()
- feat: accepted dates in the values of a MERGE (`cb64c98c`)
  - set() takes a LocalDate or a LocalDateTime in whenMatched() and whenNotMatched(), like INSERT and UPDATE
  - the conversion of a value to a literal is in one place
  - tests that read the dates back on H2, MySQL and PostgreSQL
- feat: added the BOM of the library and of its plugins (`8033066f`)
  - added the bom module, published as fluent-sql-4j-bom with the library, its test JAR and the two plugins
  - flattened the published POM, so that the third-party versions of the parent do not reach the importers
  - documented how to import it and where to list a new published module

## Fixes

- fix: kept the table of the columns in a subquery of UPDATE, DELETE and MERGE (`947365b7`)
  - a subquery that reads the row to update or to delete no longer compares two columns of its own table, which wrote or deleted the wrong rows
  - a query with a join is accepted in an UPDATE, in a DELETE and as the source of a MERGE
  - tests that read the rows back on H2, MySQL and PostgreSQL
  - the migration guide describes the change
- fix: wrote FROM in a TRIM without characters (`8d081214`)
  - trimBoth(), trimLeading() and trimTrailing() write TRIM(BOTH FROM "name"): H2 and MySQL refused TRIM(BOTH "name")
  - tests that read the trimmed texts back on H2, MySQL and PostgreSQL
- fix: wrote defaultValues() for MySQL (`c5932433`)
  - MySQL has no DEFAULT VALUES: an INSERT without values is written as () VALUES ()
  - a test on a real MySQL reads back the row with the default of the table
  - the usage guide shows defaultValues()
- fix: kept the joins and aliases added while a join is open (`a336399e`)
  - made JoinSpecBuilder read the FROM source of the query in on(), not when the join starts
  - described the change in the migration guide

## Other changes

- chore: prepared main-v2 to become main (`cab1fc49`)
- docs: reviewed the README and the migration guide for 2.0.0 (`ee6c2042`)
- build: replaced the update scripts with the skill of fluent-devkit-4j (`634d9d2b`)
- build: updated dependencies and plugins, with Mockito as the test agent (`9203dc39`)
- build: released with fluent-devkit and published to Central on the tag (`a09867d0`)
- docs: fixed the Javadoc examples and compiled them in the tests (`7a6fce47`)
- test: ran the constructs of core on every database (`c7d0ccad`)
- docs: corrected the examples and compiled them in a test (`f3a5d7ca`)
- docs: explained which inputs are safe and what is left to the user (`b00f00a9`)
- test: attacked every entry point that takes a text or a name (`1ac4ff2d`)
- refactor: moved the documentation to docs and the scripts to scripts (`3cadbe0f`)
- build: failed the build on compiler warnings and aligned Testcontainers (`4e013b0a`)
- build: applied the whole import order and formatted only the staged files (`26a5cf8c`)
- test: checked the module names of the published jars (`88a38f7f`)
- refactor: removed the POM of the plugins (`df8bbefd`)
- chore: added main-v2 as the integration branch of 2.0.0 (`acce89bb`)
- docs: introduced AGENTS.md as the project rules (`71ae8c8c`)

## Full changelog

- https://github.com/auspis/fluent-sql-4j/compare/v1.4.4...v2.0.0

