# Migrating from 1.4.4 to 2.0.0

2.0.0 is a new start: coordinates, packages and configuration names change, and the old names are not kept as
aliases. Start from [dependencies](#1-dependencies) and [packages](#2-packages-and-classes), then fix what no longer
compiles with the sections that follow.

Some code compiles as before and behaves differently, so check it even if the build passes:

- `select("*")` and `count("*")` read a column named `*`: see [Names](#3-names);
- the alias of a table is quoted, and keeps its case: see [Aliases and columns](#4-aliases-and-columns);
- the columns of a subquery are qualified, which changes the rows that some `UPDATE`, `DELETE` and `MERGE` write: see
  [Aliases and columns](#4-aliases-and-columns);
- a second `on(...)` on the same join adds it again: see [Steps of a SELECT](#5-steps-of-a-select);
- the default of a JSON function is always a text, and on MySQL `jsonValue` and `jsonQuery` no longer ignore their
  options: see [Values written in the SQL](#8-values-written-in-the-sql);
- on MySQL `mergeInto` and `fullJoin` now throw: see [MERGE on MySQL](#11-merge-on-mysql) and
  [FULL JOIN on MySQL](#12-full-join-on-mysql);
- the old system properties are ignored: see [System properties](#14-system-properties).

## 1. Dependencies

The groupId goes from `io.github.auspis.fluentsql4j` to `ch.lazymaple.f4j`.

|    1.4.4 artifactId    |           2.0.0 artifactId            |
|------------------------|---------------------------------------|
| `api`, `core` or `spi` | `fluent-sql-4j-core`                  |
| `plugin-mysql`         | `fluent-sql-4j-mysql`                 |
| `plugin-postgresql`    | `fluent-sql-4j-postgresql`            |
| `test-support`         | `fluent-sql-4j-core`, type `test-jar` |

```xml
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-core</artifactId>
  <version>2.0.0</version>
</dependency>
```

The PostgreSQL plugin no longer brings in the JDBC driver and Testcontainers: declare `org.postgresql:postgresql`
yourself, as for MySQL, unless you already do.

A new BOM, `fluent-sql-4j-bom`, keeps the library and the plugins on the same version: import it and declare the
dependencies without a `<version>`.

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

The test helpers are now the test JAR of the library. It does not bring in JUnit, AssertJ, Mockito or Jackson,
which `JsonAssert` uses: declare the ones you need. Jackson is now version 3, `tools.jackson.core:jackson-databind`.

```xml
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-core</artifactId>
  <version>2.0.0</version>
  <type>test-jar</type>
  <scope>test</scope>
</dependency>
```

## 2. Packages and classes

The root package goes from `io.github.auspis.fluentsql4j` to `ch.lazymaple.f4j.sql`, and the classes below it are
reorganized. Class names do not change. In the table, packages are relative to the root and `*` stands for the
package and its subpackages.

|                               1.4.4                                |          2.0.0           |
|--------------------------------------------------------------------|--------------------------|
| `functional`                                                       | the root package         |
| `dsl.*`, except the two utilities below                            | `dsl`                    |
| `ast.core.clause`, `ast.core.statement`, `ast.core.identifier`     | `ast`                    |
| `ast.visitor`: `Visitor`, `Visitable`, `AstContext`                | `ast`                    |
| `ast.core.expression`, `...expression.scalar`, `...expression.set` | `ast.expression`         |
| `dsl.util.ColumnReferenceUtil`                                     | `ast.expression`         |
| `ast.core.expression.aggregate`, `...function.*`, `...window`      | `ast.function`           |
| `ast.core.predicate`                                               | `ast.predicate`          |
| `ast.dql.*`                                                        | `ast.query`              |
| `ast.dml.*`                                                        | `ast.dml`                |
| `ast.ddl.*`                                                        | `ast.ddl`                |
| the other classes of `ast.visitor`, and `ast.visitor.ps`           | `render`                 |
| `ast.visitor.ps.strategy`                                          | `render.strategy`        |
| `plugin.builtin.sql2016.ast.visitor.ps.strategy`                   | `render.standard`        |
| `plugin.builtin.sql2016.data`                                      | `render.standard`        |
| `plugin.builtin.sql2016`                                           | `plugin.standard`        |
| `hook.build.*`                                                     | `hook`                   |
| `plugin.builtin.mysql`, `...mysql.dsl.*`                           | `mysql`                  |
| `plugin.builtin.mysql.ast.visitor.ps.strategy.*`, `...mysql.data`  | `mysql.render`           |
| `plugin.builtin.postgre`, `...postgre.dsl`                         | `postgresql`             |
| `plugin.builtin.postgre.ast.visitor.ps.strategy`, `...data`        | `postgresql.render`      |
| `test.util.annotation`                                             | `testsupport.annotation` |
| the rest of `test.*`, and `dsl.util.ResultSetUtil`                 | `testsupport`            |

As many packages are split or merged, the quickest way is to delete the old imports and let your IDE add the new
ones. Logger names follow the packages: update your logging configuration too.

Some types are no longer public:

- the builders are created through `DSL` (`dsl.select(...)`, `dsl.insertInto(...)`), not with `new`; only
  `FromBuilder(PreparedStatementSpecFactory, Select)` is still public, to start a query from a `Select` node. Of the
  builders, only `SelectProjectionBuilder`, `InsertBuilder`, `CreateTableBuilder` and `ColumnBuilder` can be extended,
  so that a plugin can add its own methods. The builders of the plugins cannot: `MysqlSelectProjectionBuilder`, for
  example;
- `PsUtil`, `LiteralUtil`, `SelectClauseHelper` and `SemVerUtil` are internal;
- `ResultSetUtil` is now part of the test helpers, in the test JAR.

## 3. Names

A name (of a table, column, alias, constraint or index) is now always a name, whatever it contains:

- a quote inside it is doubled, where it used to end the name and let the rest run as SQL;
- an empty name, or one with the character NUL, `\` or `{`, throws an `IllegalArgumentException` when the statement is
  built. Values are not affected: a JSON document keeps its braces;
- `"*"` is the name of a column too: `select("*")` no longer selects every column, and `count("*")` no longer counts the
  rows.

```java
// 1.4.4
dsl.select("*").from("users")
dsl.select().count("*").from("users")
// 2.0.0
dsl.selectAll().from("users")
dsl.select().countStar().from("users")
```

For the same reason `ColumnReference.star()` and `ColumnReferenceUtil.isWildcard(...)` are gone.

## 4. Aliases and columns

The alias of a table is now quoted, like the columns that refer to it:

```sql
-- 1.4.4
SELECT "u"."name" FROM "users" AS u
-- 2.0.0
SELECT "u"."name" FROM "users" AS "u"
```

The database keeps the case of a quoted alias, so write it in the same way where you refer to it: `.as("U")` goes
with `.column("U", "name")`. Only a test that compares the text of the SQL needs a change.

The columns selected from a subquery are now qualified with its alias, as those selected from a table already were:
`dsl.select("id").from(subquery, "u")` renders `SELECT "u"."id"` where it used to render `SELECT "id"`.

The columns inside a subquery of an `UPDATE`, a `DELETE` or a `MERGE` are now qualified with their table, as in a `SELECT`.
A subquery that compared a column with one of the updated row, such as `"orders"."userId" = "users"."id"`, used to render
`"userId" = "id"`, where both columns are read from `orders`: check the rows that it wrote.

## 5. Steps of a SELECT

Each step of a SELECT now has its own type, so calls in the wrong order no longer compile:

- `dsl.select(...)` and `dsl.selectAll()` return a `FromBuilder`, which only offers `from(...)`: `where()`, the joins
  and `build(...)` come after it;
- `as(alias)` is only offered right after `from(table)`, by `TableSelectBuilder`. On a reference to it kept for later,
  `as(alias)` throws once another step has been added;
- a table joined with `innerJoin`, `leftJoin`, `rightJoin` or `fullJoin` takes its alias from the `as(alias)` of its
  join; `crossJoin` offers no alias.

A variable that holds the result of `select(...)` before `from(...)` changes its type:

```java
FromBuilder fromBuilder = dsl.select("name");
SelectBuilder selectBuilder = fromBuilder.from("users");
```

A join is added by `on(...)` to the query as it is at that moment, so a join or an alias added after `innerJoin(...)`
and the like is no longer lost. Calling `on(...)` twice on the same join now adds it twice, where the second call used to
replace the first.

A query built up in steps is declared as a `SelectBuilder`, not with `var`: `from(table)` returns a
`TableSelectBuilder`, which the later steps cannot be assigned to. For the same reason, a subclass of
`SelectProjectionBuilder` that overrides `from(String)` returns `TableSelectBuilder`.

## 6. Types, functions and operators

A type, a function name or an arithmetic operator used to be a string that ran as SQL. It is now a constant of an enum,
or the name of something that you created, which is quoted.

```java
// 1.4.4
Cast.of(age, "VARCHAR(50)")
Cast.of(age, "SIGNED")
.jsonValue("data", "$.price").returning("DECIMAL(10,2)")
new CustomFunctionCall("UPPER", arguments, Map.of())
new CustomFunctionCall("my_func", arguments, Map.of())
new BinaryArithmeticExpression(price, "*", quantity)
// 2.0.0
Cast.of(age, DataType.varchar(50))
Cast.of(age, DataType.of(MysqlDataType.SIGNED))
.jsonValue("data", "$.price").returning(DataType.decimal(10, 2))
new CustomFunctionCall(FunctionName.of(StandardFunction.UPPER), arguments, Map.of())
new CustomFunctionCall(FunctionName.named("my_func"), arguments, Map.of())
new BinaryArithmeticExpression(price, ArithmeticOperator.MULTIPLICATION, quantity)
```

- The types are in `StandardDataType`, `MysqlDataType` and `PostgreSqlDataType`, the functions in `StandardFunction`,
  `MysqlFunction` and `PostgreSqlFunction`. For one that is missing, write an enum of yours that implements `SqlSyntax`.
- `DataType.named(...)` and `FunctionName.named(...)` are for the types and the functions that you created. The name is
  quoted, so its case has to match: on PostgreSQL a function created as `My_Func` without quotes is `"my_func"`. With a
  schema: `FunctionName.named("app", "my_func")`.
- `orderBy(...)` of `stringAgg`, `arrayAgg` and `jsonbAgg` on PostgreSQL takes the name of a column:
  `.orderBy("created_at DESC")` becomes `.orderByDesc("created_at")`, and a second call adds a second column.
- `FunctionCallNames`, `MysqlFunctionCallNames` and `PostgreSqlFunctionCallNames` are gone. The keys of the options of a
  `CustomFunctionCall` are in `FunctionOptionKeys`, and the value of `ORDER_BY` is an `OrderBy`.
- On MySQL a `Cast` to `BOOLEAN`, or to a `DECIMAL` or a `NUMERIC` without a precision, is refused with an
  `UnsupportedOperationException`: MySQL would give wrong values. Write `DataType.decimal(10, 2)` for a number with
  decimals.
- On MySQL a `CustomFunctionCall` accepts only the options of `GROUP_CONCAT` (`DISTINCT`, `ORDER_BY` and `SEPARATOR`) and
  refuses any other with an `IllegalArgumentException`. The classes that wrote the options,
  `CustomFunctionCallOptions` and its implementations, are gone.

## 7. Options of the JSON functions

`jsonExists`, `jsonValue` and `jsonQuery` now offer only their own options. They used to share them all, and the ones that
a function does not have were ignored.

```java
// 1.4.4
.jsonValue("data", "$.price").errorOnEmpty().errorOnError().as("price")
.where().jsonValue("data", "$.price").returning("DECIMAL(10,2)").onError(BehaviorKind.ERROR).gt(10)
// 2.0.0
.jsonValue("data", "$.price").failOnEmpty().failOnError().as("price")
.where().jsonValue("data", "$.price").returning(DataType.decimal(10, 2)).failOnError().gt(10)
```

- `errorOnEmpty()` and `errorOnError()` are now `failOnEmpty()` and `failOnError()`. The SQL is the same: `ERROR ON EMPTY`
  and `ERROR ON ERROR`.
- `jsonExists(...)` has only `failOnError()`. Remove any other option: it had no effect. This includes `nullOnError()`,
  since neither MySQL nor PostgreSQL gives `NULL` there. On MySQL `failOnError()` adds nothing to the SQL: a text that is
  not valid JSON always makes the query fail.
- Only `jsonQuery(...)` has `withWrapper()`, `withConditionalWrapper()` and `withoutWrapper()`.
- In a `where()`, `onError(...)` is now `nullOnError()` or `failOnError()`, and `jsonExists(...)` is followed only by
  `exists()` or `notExists()`, no longer by a comparison such as `eq(...)`.
- `JsonFunctionBuilder` is now `JsonExistsBuilder`, `JsonValueBuilder` or `JsonQueryBuilder`. In a `where()`,
  `jsonExists(...)` returns a `WhereJsonExistsBuilder`.

## 8. Values written in the SQL

A database takes no `?` in a `CREATE TABLE` nor in the default of a JSON function, so there the values are written in the
SQL, each as the dialect reads it.

```java
.jsonValue("data", "$.price").defaultOnEmpty("0.00")
// 1.4.4: DEFAULT 0.00 ON EMPTY
// 2.0.0: DEFAULT '0.00' ON EMPTY
```

- The default of a JSON function is always a text: write `defaultOnEmpty("0.00")`, not `defaultOnEmpty("'0.00'")`, and
  `defaultOnEmpty("[]")`, not `defaultOnEmpty("EMPTY ARRAY")`.
- In a `CREATE TABLE`, dates are quoted and the pattern of a `LIKE` is written in the `CHECK`: both produced an invalid
  statement.
- In a `CREATE TABLE`, a `Literal` holds a string, a number, a boolean, a `LocalDate`, a `LocalDateTime` or `null`. Any
  other type is refused with an `IllegalArgumentException`.
- A dialect plugin declares how its database reads a text with `stringQuoting(...)` of the builder of
  `AstToPreparedStatementSpecVisitor`. A plugin that does not is refused the texts with
  a backslash.
- `defaultValue(...)` writes the default in its column, where it used to produce an invalid statement. It returns the
  `ColumnBuilder`, so what describes the column can follow it: `.integer().defaultValue(Literal.of(0)).notNull()`.
  `CreateTableBuilder.defaultConstraint(...)`, which had no column to write it in, is gone.
- On MySQL `jsonValue(...)` no longer ignores `returning(...)`, `defaultOnEmpty(...)`, `failOnEmpty()` and
  `failOnError()`. With one of them it writes `JSON_VALUE`, which needs MySQL 8.0.21.
- On MySQL `jsonQuery(...)` no longer ignores the same options, and writes `JSON_VALUE` too. `withWrapper()` and
  `withConditionalWrapper()`, which it also used to ignore, are refused with an `IllegalArgumentException`.

## 9. Dates and intervals

`DateArithmetic` used to work only on MySQL. It now works on the other databases too, with the form of the SQL standard:

```sql
-- 1.4.4
DATEADD(INTERVAL ? DAY, "createdAt")
-- 2.0.0
("createdAt" + CAST(? AS INTEGER) * INTERVAL '1' DAY)
```

The units that only MySQL has are in its plugin: `IntervalUnit.WEEK` is now `MysqlIntervalUnit.WEEK`. The same goes for
`QUARTER` and for the units made of two, such as `DAY_HOUR`. The SQL for MySQL is the same as before.

## 10. Versions of the databases

`dslFor` now takes the version as the database reports it, such as `17.5 (Debian 17.5-1.pgdg13+1)`: only the numbers at
the start count, and a missing one is zero. It used to need three numbers, so no PostgreSQL was found with its own
version.

```java
String version = connection.getMetaData().getDatabaseProductVersion();
DSL dsl = registry.dslFor("postgresql", version).orElseThrow();
```

- **PostgreSQL**: the plugin supports 17 and later, where it used to declare 15 only. An earlier version is refused.
  `dslFor("postgresql")`, without a version, still gives the DSL, but the plugin is not tested there, and the JSON
  functions need PostgreSQL 17.
- **MySQL**: the plugin supports 8.0 and later, where it used to refuse 9.0 and later.

The README of each plugin lists the versions on which it is tested.

## 11. MERGE on MySQL

MySQL has no `MERGE`, so `mergeInto(...)` is refused with an `UnsupportedOperationException`. It used to write an `INSERT`
that ignored the conditions, and could insert or update the wrong rows. The DSL of MySQL now has `onDuplicateKeyUpdate()`,
which inserts a row or updates the one with the same key:

```java
MysqlDSL mysql = registry.dslFor("mysql", "8.0.35", MysqlDSL.class).orElseThrow();
mysql.insertInto("users")
    .set("id", 1)
    .set("name", "Ann")
    .onDuplicateKeyUpdate()
        .set("name", "Ann")
    .build(connection);
```

- A merge that read its rows from a table reads them with a query: see
  [the README of the plugin](../plugins/mysql/README.md#insert--on-duplicate-key-update).
- `InsertBuilder` is generic, so that a plugin can add its own methods. A variable of type `InsertBuilder` still compiles,
  with a warning: write `InsertBuilder<?>`.

## 12. FULL JOIN on MySQL

MySQL has no `FULL JOIN`, so `fullJoin(...)` is refused with an `UnsupportedOperationException`, where it used to write a
query that the database refused. Use a `leftJoin(...)` and a `rightJoin(...)`, as in the
[README of the MySQL plugin](../plugins/mysql/README.md#full-join).

## 13. Indexes in CREATE TABLE

Only MySQL can create an index inside a `CREATE TABLE`, so `index(...)` is now only in the DSL of its plugin. On the other
databases it used to write a statement that the database refused.

```java
// on MySQL: ask for the DSL of MySQL
MysqlDSL mysql = registry.dslFor("mysql", "8.0.35", MysqlDSL.class).orElseThrow();
mysql.createTable("users").column("email").varchar(100).index("idx_email", "email").build(connection);

// on every database: create the index after the table
dsl.createIndex("idx_email").on("users").columns("email").build(connection);
```

- `CreateTableBuilder` and `ColumnBuilder` are generic, so that a plugin can add its own methods. A variable of type
  `CreateTableBuilder` still compiles, with a warning: write `CreateTableBuilder<?, ?>`, and for a
  `ColumnBuilder` write `ColumnBuilder<?, ?>`.
- `TableDefinition` no longer has `indexes()`, and `IndexDefinition` is no longer a node of its own: `Visitor` has no
  method for it, and `IndexDefinitionPsStrategy`, with its standard implementation and its method in the builder of
  `AstToPreparedStatementSpecVisitor`, is gone.

## 14. System properties

|                1.4.4                 |              2.0.0               |
|--------------------------------------|----------------------------------|
| `fluentsql.hooks.build.*`            | `f4j.sql.hooks.build.*`          |
| `fluentsql4j.test.database.password` | `f4j.sql.test.database.password` |

The id of the logging build hook provider changes in the same way, to `f4j.sql.hooks.build.logging`.

An old property is ignored without any warning.

## 15. Module path

The JARs have no module descriptor any more. Each one is an automatic module:

|                        1.4.4                        |               2.0.0               |
|-----------------------------------------------------|-----------------------------------|
| `io.github.auspis.fluentsql4j.api`, `.core`, `.spi` | `ch.lazymaple.f4j.sql`            |
| `io.github.auspis.fluentsql4j.plugin.mysql`         | `ch.lazymaple.f4j.sql.mysql`      |
| `io.github.auspis.fluentsql4j.plugin.postgresql`    | `ch.lazymaple.f4j.sql.postgresql` |

An automatic module declares no dependencies, so your module declares what the library needs at run time:

```java
module com.example.app {
    requires ch.lazymaple.f4j.sql;
    requires java.sql;
    requires org.slf4j;
}
```

The library cannot declare which services it uses any more. A provider in a module with its own `module-info.java`
is therefore not loaded just because it is on the module path, and nothing warns you: add
`requires com.example.dialect;` to your module, or start Java with `--add-modules com.example.dialect`. The MySQL
and PostgreSQL plugins need neither.

On the classpath nothing changes.

## 16. Your own plugins and build hooks

Rename the provider files in `META-INF/services`, and the class names they contain:

|                             1.4.4                              |                         2.0.0                          |
|----------------------------------------------------------------|--------------------------------------------------------|
| `io.github.auspis.fluentsql4j.plugin.SqlDialectPluginProvider` | `ch.lazymaple.f4j.sql.plugin.SqlDialectPluginProvider` |
| `io.github.auspis.fluentsql4j.hook.build.BuildHookProvider`    | `ch.lazymaple.f4j.sql.hook.BuildHookProvider`          |

A dialect no longer implements `EscapeStrategy`: it declares its quotes, and the library does the rest.

```java
// 1.4.4
AstToPreparedStatementSpecVisitor.builder().escapeStrategy(new MysqlEscapeStrategy())
// 2.0.0
AstToPreparedStatementSpecVisitor.builder().identifierQuoting(new IdentifierQuoting('`', '`'))
```

A rendering strategy no longer joins strings: `visitor.spec()` writes its SQL piece by piece, and
`new PreparedStatementSpec(sql, parameters)` is gone.

```java
// 1.4.4
return new PreparedStatementSpec("LENGTH(" + expression.sql() + ")", expression.parameters());
// 2.0.0
return visitor.spec().syntax(MySyntax.LENGTH).append(expression).syntax(MySyntax.CLOSE).build();
```

- A piece of SQL is a constant of an enum that implements `SqlSyntax`; those of standard SQL are in `StandardSqlSyntax`.
  A name goes through `name(...)`, in place of `renderer.getEscapeStrategy().apply(name)`, and a value through
  `value(...)`. See [Plugin Development](PLUGIN_DEVELOPMENT.md).
- Every strategy receives an `AstToPreparedStatementSpecVisitor`, where some received a `Visitor<PreparedStatementSpec>`.
- `Visitor` no longer declares `getEscapeStrategy()`.

If you registered a provider only with `provides` in `module-info.java`, add its file in `META-INF/services` when
your JAR is used on the classpath.

The builder of `AstToPreparedStatementSpecVisitor` is now its nested `Builder` class, and `builder()` works as before.

## 17. AST nodes and visitors

These changes matter only if you build or read the nodes of the AST yourself, or implement `Visitor`.

- `SelectStatement` and `MergeStatement` are now records: their accessors lose the `get` prefix (`select()` instead
  of `getSelect()`).
- `Visitor` has a new method to implement, `visit(CreateIndexStatement, AstContext)`, for
  `dsl.createIndex(...)`.
- `SortOrder.getSqlKeyword()` is now `sql()`.
- `BinaryArithmeticExpression` and `UnaryArithmeticExpression` take an `ArithmeticOperator`, where they took a string.
- `Cast.dataType()` and `returningType()` of `JsonValue` and `JsonQuery` return a `DataType`, and
  `CustomFunctionCall.functionName()` returns a `FunctionName`.
- `DataType.SimpleDataType` and `DataType.ParameterizedDataType` take and return their name as a `SqlTerm`: create them
  with `DataType.of(...)` or `DataType.named(...)`. The parameters of a type are whole numbers, a `List<Integer>`, no
  longer a list of expressions.
- `Interval.unit()` returns a `SqlTerm`.
- `Like` takes a `ValueExpression` where it took a `ScalarExpression`, so that it can compare an aggregate, and
  `expression()` returns it.
- `PreparedStatementSpec` is no longer a record: `sql()` and `parameters()` stay.

