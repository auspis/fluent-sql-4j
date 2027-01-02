# DSL Usage Guide

This guide provides comprehensive examples of using the fluent-sql-4j DSL to build SQL statements programmatically with type safety and compile-time validation.

## Table of Contents

- [Getting Started](#getting-started)
- [SQL Injection Prevention](#sql-injection-prevention)
- [Connection and Statement](#connection-and-statement)
- [CREATE TABLE](#create-table)
- [CREATE INDEX](#create-index)
- [SELECT Queries](#select-queries)
  - [Basic SELECT](#basic-select)
  - [WHERE Clause](#where-clause)
  - [JOIN Operations](#join-operations)
  - [GROUP BY](#group-by)
  - [HAVING Clause](#having-clause)
  - [Subqueries](#subqueries)
  - [ORDER BY and Pagination](#order-by-and-pagination)
  - [Aggregate Functions](#aggregate-functions)
  - [Date Arithmetic](#date-arithmetic)
- [INSERT Statements](#insert-statements)
- [UPDATE Statements](#update-statements)
- [DELETE Statements](#delete-statements)
- [TRUNCATE Statements](#truncate-statements)
- [MERGE Statements](#merge-statements)

## Getting Started

The DSL provides a fluent API for building SQL statements. Get started by obtaining a DSL instance for your target database:

```java
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;

// Create a registry and get a DSL instance for your database
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();
```

The version can be the one that the database reports: `connection.getMetaData().getDatabaseProductVersion()`. Each plugin
lists the versions on which it is tested: [MySQL](../plugins/mysql/README.md#supported-versions),
[PostgreSQL](../plugins/postgresql/README.md#supported-versions).

## SQL Injection Prevention

A string that you pass to the DSL never becomes SQL, whatever it contains:

```java
String userInput = "'; DROP TABLE users; --";
PreparedStatement ps = dsl.select("name", "email")
    .from("users")
    .where().column("name").eq(userInput)
    .build(connection);
// SELECT "name", "email" FROM "users" WHERE "name" = ?
```

What happens to it depends on where you pass it:

|                   What you pass                   |                           Example                           |                            What the library does                             |
|---------------------------------------------------|-------------------------------------------------------------|------------------------------------------------------------------------------|
| A value                                           | `.eq(text)`, `.set("name", text)`, a JSON path, a separator | Binds it to a `?`                                                            |
| A name of a table, a column, an alias or an index | `.from(table)`, `.asc(column)`                              | Writes it between the quotes of the dialect and doubles the quotes inside it |
| A value where databases take no `?`               | the default of a column, a `CHECK`, `defaultOnEmpty(text)`  | Writes it as a literal of the dialect, `'it''s'`                             |
| A type, a function or an operator                 | `DataType.varchar(50)`, `FunctionName.named("my_func")`     | Takes a constant of the code, or a name that it quotes                       |

A name that is null or empty, or that contains `\`, `{` or the character U+0000, is refused with an
`IllegalArgumentException`: some JDBC drivers interpret these characters even between quotes. Bound values have no
such limit, so JSON is accepted as it is.

This is tested with hostile input on H2, MySQL 8.0 and PostgreSQL 19. A plugin for another database runs the same
attacks on its own: see [SQL Injection Tests](PLUGIN_DEVELOPMENT.md#sql-injection-tests).

### What Is Left to You

- **Which names a user can choose.** A quoted name is still the name of a column: if a request chooses it, it can
  choose `password` too. Accept only the names you expect:

  ```java
  private static final Set<String> SORTABLE = Set.of("name", "created_at");

  if (!SORTABLE.contains(sort)) {
      throw new IllegalArgumentException("Unknown sort: " + sort);
  }
  dsl.select("name").from("users").orderBy().asc(sort).build(connection);
  ```
- **The wildcards of `like(text)`.** `%` and `_` keep their meaning inside a bound value.
- **What a JSON path reads.** The path is bound, but a user who chooses it chooses what to read in the document.
- **The SQL you write without the DSL**, and the plugins you install, which are code like any other.

## Connection and Statement

Your code opens and closes the `Connection`: the builders never close it. Close the `PreparedStatement` too, for
example with try-with-resources:

```java
try (Connection conn = dataSource.getConnection();
     PreparedStatement ps = dsl.select("name").from("users").build(conn);
     ResultSet rs = ps.executeQuery()) {
    // Process results
}
```

## CREATE TABLE

Create tables with column definitions and constraints:

```java
// Get a DSL instance for your database dialect
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// Simple table with primary key
PreparedStatement ps = dsl.createTable("users")
    .column("id").integer().notNull()
    .column("name").varchar(100)
    .column("email").varchar(255)
    .primaryKey("id")
    .build(connection);

// Table with multiple data types
PreparedStatement ps = dsl.createTable("products")
    .column("id").integer().notNull()
    .column("name").varchar(100).notNull()
    .column("price").decimal(10, 2)
    .column("quantity").integer().defaultValue(Literal.of(0))
    .column("active").bool()
    .column("created_at").timestamp()
    .column("birth_date").date()
    .primaryKey("id")
    .build(connection);
```

## CREATE INDEX

Create an index on a table that exists:

```java
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// Index on one column
PreparedStatement ps = dsl.createIndex("idx_email")
    .on("users")
    .columns("email")
    .build(connection);
// → CREATE INDEX `idx_email` ON `users` (`email`)

// Index on several columns
PreparedStatement ps = dsl.createIndex("idx_name")
    .on("users")
    .columns("last_name", "first_name")
    .build(connection);
// → CREATE INDEX `idx_name` ON `users` (`last_name`, `first_name`)
```

## SELECT Queries

### Basic SELECT

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// Select specific columns
PreparedStatement ps = dsl.select("name", "email")
    .from("users")
    .build(connection);

// Select all columns
PreparedStatement ps = dsl.selectAll()
    .from("users")
    .build(connection);

// Column API with alias
PreparedStatement ps = dsl.select()
    .column("name")
    .column("email").as("emailAddress")
    .from("users")
    .build(connection);
```

### WHERE Clause

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// Equal condition
PreparedStatement ps = dsl.select("name", "age")
    .from("users")
    .where()
    .column("name").eq("John Doe")
    .build(connection);

// Greater than
PreparedStatement ps = dsl.select("name", "age")
    .from("users")
    .where()
    .column("age").gt(25)
    .build(connection);

// Multiple conditions with AND
PreparedStatement ps = dsl.select("name", "age", "active")
    .from("users")
    .where()
    .column("age").gt(18)
    .and()
    .column("active").eq(true)
    .build(connection);

// Multiple conditions with OR
PreparedStatement ps = dsl.select("name", "age")
    .from("users")
    .where()
    .column("name").eq("John Doe")
    .or()
    .column("name").eq("Jane Smith")
    .build(connection);

// Complex conditions (AND + OR)
PreparedStatement ps = dsl.select("name", "age", "active")
    .from("users")
    .where()
    .column("age").gt(20)
    .and()
    .column("active").eq(true)
    .or()
    .column("name").eq("Bob")
    .build(connection);

// WHERE with multiple JOINs (cross-table references with explicit aliases)
PreparedStatement ps = dsl.selectAll()
    .from("users").as("u")
    .innerJoin("orders").as("o")
    .on("u", "id", "o", "user_id")
    .where()
    .column("u", "age").gt(18)           // Column from users table
    .and()
    .column("o", "status").eq("COMPLETED")  // Column from orders table
    .and()
    .column("u", "active").eq(true)     // Column from users table
    .build(connection);

// Complex multi-table WHERE with multiple JOINs
PreparedStatement ps = dsl.selectAll()
    .from("customers").as("c")
    .leftJoin("orders").as("o")
    .on("c", "id", "o", "customer_id")
    .innerJoin("products").as("p")
    .on("o", "product_id", "p", "id")
    .where()
    .column("c", "country").eq("IT")     // Customer from Italy
    .and()
    .column("o", "total").gte(1000)      // Order total >= 1000
    .and()
    .column("p", "category").eq("Electronics")  // Electronics products
    .build(connection);
```

**Note on cross-table references**: Use `column(alias, columnName)` syntax for explicit table references in multi-table queries. Dot notation (e.g., `"users.age"`) is not supported and will throw `IllegalArgumentException`.

### JOIN Operations

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// INNER JOIN
PreparedStatement ps = dsl.selectAll()
    .from("users")
    .innerJoin("orders")
    .on("users", "id", "orders", "user_id")
    .build(connection);

// LEFT JOIN
PreparedStatement ps = dsl.selectAll()
    .from("users")
    .leftJoin("profiles")
    .on("users", "id", "profiles", "user_id")
    .build(connection);

// RIGHT JOIN
PreparedStatement ps = dsl.selectAll()
    .from("users")
    .rightJoin("departments")
    .on("users", "dept_id", "departments", "id")
    .build(connection);

// FULL JOIN, which MySQL does not have
DSL postgresql = registry.dslFor("postgresql", "17.5").orElseThrow();
PreparedStatement ps = postgresql.selectAll()
    .from("users")
    .fullJoin("roles")
    .on("users", "role_id", "roles", "id")
    .build(connection);

// CROSS JOIN
PreparedStatement ps = dsl.selectAll()
    .from("users")
    .crossJoin("settings")
    .build(connection);

// JOIN with table aliases
PreparedStatement ps = dsl.selectAll()
    .from("users").as("u")
    .innerJoin("orders").as("o")
    .on("u", "id", "o", "user_id")
    .build(connection);

// Multiple JOINs
PreparedStatement ps = dsl.selectAll()
    .from("users").as("u")
    .innerJoin("orders").as("o")
    .on("u", "id", "o", "user_id")
    .leftJoin("products").as("p")
    .on("o", "product_id", "p", "id")
    .build(connection);

// JOIN with WHERE clause
PreparedStatement ps = dsl.selectAll()
    .from("users").as("u")
    .innerJoin("orders").as("o")
    .on("u", "id", "o", "user_id")
    .where()
    .column("status").eq("active")
    .build(connection);
```

### GROUP BY

The GROUP BY clause uses a fluent builder API for type-safe column specification. For multi-table queries with JOINs, use the two-parameter `.column(alias, column)` method to explicitly specify which table each grouping column belongs to.

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// Single-table GROUP BY with one column
PreparedStatement ps = dsl.select("customer_id")
    .from("orders")
    .groupBy()
        .column("customer_id")
    .build(connection);

// Single-table GROUP BY with multiple columns
PreparedStatement ps = dsl.select("customer_id", "status")
    .from("orders")
    .groupBy()
        .column("customer_id")
        .column("status")
    .build(connection);

// Multi-table GROUP BY with explicit table aliases (recommended for JOINs)
PreparedStatement ps = dsl.select()
    .column("o", "customer_id")
    .column("o", "status")
    .sum("o", "total").as("total_amount")
    .from("orders").as("o")
    .innerJoin("customers").as("c")
    .on("o", "customer_id", "c", "id")
    .groupBy()
        .column("o", "customer_id")  // Explicit alias required for multi-table
        .column("o", "status")
    .build(connection);

// GROUP BY with aggregate functions and HAVING clause
PreparedStatement ps = dsl.select()
    .column("country")
    .countStar().as("total")
    .from("customers")
    .groupBy()
        .column("country")
    .having()
        .column("country").ne("USA")
    .orderBy()
        .asc("country")
    .build(connection);
```

### HAVING Clause

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// HAVING with single condition
PreparedStatement ps = dsl.select("customer_id")
    .from("orders")
    .groupBy()
        .column("customer_id")
    .having()
    .column("customer_id").gt(100)
    .build(connection);

// HAVING with AND condition
PreparedStatement ps = dsl.select("region")
    .from("sales")
    .groupBy()
        .column("region")
    .having()
    .column("region").ne("South")
    .andHaving()
    .column("region").ne("East")
    .build(connection);

// HAVING with OR condition
PreparedStatement ps = dsl.select("category")
    .from("inventory")
    .groupBy()
        .column("category")
    .having()
    .column("category").eq("Electronics")
    .orHaving()
    .column("category").eq("Books")
    .build(connection);

// HAVING on aggregates
PreparedStatement ps = dsl.select()
    .column("category")
    .countStar().as("total")
    .from("inventory")
    .groupBy()
        .column("category")
    .having()
    .countStar().gt(5)
    .andHaving()
    .sum("price").lte(1000)
    .build(connection);

// Complete query with WHERE, GROUP BY, HAVING, and ORDER BY
PreparedStatement ps = dsl.select("user_id")
    .from("transactions")
    .where()
    .column("status").eq("completed")
    .groupBy()
        .column("user_id")
    .having()
    .column("user_id").gt(0)
    .orderBy()
        .asc("user_id")
    .build(connection);

// HAVING with cross-table references (multiple JOINs)
PreparedStatement ps = dsl.select()
    .column("o", "customer_id")
    .column("c", "country")
    .from("orders").as("o")
    .innerJoin("customers").as("c")
    .on("o", "customer_id", "c", "id")
    .groupBy()
        .column("o", "customer_id")
        .column("c", "country")
    .having()
    .column("o", "customer_id").gt(100)  // Condition on orders table
    .andHaving()
    .column("c", "country").eq("IT")     // Condition on customers table
    .build(connection);
```

### Subqueries

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// FROM subquery
SelectBuilder subquery = dsl.select("name", "age")
    .from("users")
    .where().column("age").gt(20);

PreparedStatement ps = dsl.select("name", "age")
    .from(subquery, "u")
    .build(connection);

// FROM subquery with additional WHERE
SelectBuilder subquery = dsl.select("name", "age")
    .from("users")
    .where().column("active").eq(true);

PreparedStatement ps = dsl.select("name", "age")
    .from(subquery, "u")
    .where().column("age").gte(30)
    .build(connection);

// Aggregate of a FROM subquery: the size of the largest group of adults of the same age
SelectBuilder adultsByAge = dsl.select()
    .countStar().as("userCount")
    .from("users")
    .where().column("age").gte(18)
    .groupBy().column("age")
    .done();

PreparedStatement ps = dsl.select()
    .max("userCount").as("largestGroup")
    .from(adultsByAge, "byAge")
    .build(connection);

// Scalar subquery in WHERE clause
SelectBuilder avgAgeSubquery = dsl.select("age")
    .from("users")
    .fetch(1);

PreparedStatement ps = dsl.select("name", "age")
    .from("users")
    .where().column("age").gte(avgAgeSubquery)
    .build(connection);
```

### ORDER BY and Pagination

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// ORDER BY ascending
PreparedStatement ps = dsl.select("name", "age")
    .from("users")
    .orderBy()
        .asc("age")
    .build(connection);

// ORDER BY descending
PreparedStatement ps = dsl.select("name", "age")
    .from("users")
    .orderBy()
        .desc("age")
    .build(connection);

// FETCH (LIMIT)
PreparedStatement ps = dsl.select("name")
    .from("users")
    .fetch(2)
    .build(connection);

// OFFSET
PreparedStatement ps = dsl.select("name")
    .from("users")
    .offset(2)
    .fetch(2)
    .build(connection);

// Complete query with all clauses
PreparedStatement ps = dsl.select("name", "email", "age")
    .from("users")
    .where().column("age").gte(18)
    .and().column("active").eq(true)
    .orderBy()
        .desc("age")
    .fetch(2)
    .offset(0)
    .build(connection);
```

### Aggregate Functions

The DSL supports SQL aggregate functions with a fluent API:

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("standardsql", "2008").orElseThrow();

// COUNT all users
PreparedStatement ps = dsl.select().countStar().from("users").build(connection);
// → SELECT COUNT(*) FROM "users"

// SUM with GROUP BY
PreparedStatement ps = dsl.select()
    .sum("amount").as("total")
    .from("orders")
    .groupBy()
        .column("customer_id")
    .build(connection);
// → SELECT SUM("amount") AS "total" FROM "orders" GROUP BY "customer_id"

// AVG with HAVING clause
PreparedStatement ps = dsl.select()
    .avg("salary")
    .from("employees")
    .groupBy()
        .column("department")
    .having()
    .column("department").ne("HR")
    .build(connection);
// → SELECT AVG("salary") FROM "employees" GROUP BY "department" HAVING "department" <> ?

// COUNT DISTINCT with WHERE
PreparedStatement ps = dsl.select()
    .countDistinct("email").as("unique_emails")
    .from("users")
    .where().column("active").eq(true)
    .build(connection);
// → SELECT COUNT(DISTINCT "email") AS "unique_emails" FROM "users" WHERE "active" = ?

// Multiple aggregates
PreparedStatement ps = dsl.select()
    .sum("score").as("total_score")
    .max("createdAt").as("latest")
    .from("users")
    .build(connection);
// → SELECT SUM("score") AS "total_score", MAX("createdAt") AS "latest" FROM "users"

// Table-qualified columns
PreparedStatement ps = dsl.select()
    .sum("o", "amount").as("total_amount")
    .from("users").as("u")
    .innerJoin("orders").as("o").on("u", "id", "o", "user_id")
    .build(connection);
// → SELECT SUM("o"."amount") AS "total_amount" FROM "users" AS "u"
//   INNER JOIN "orders" AS "o" ON "u"."id" = "o"."user_id"
```

### Date Arithmetic

`DateArithmetic` adds a span of time to a date, or takes it away:

```java
// 30 days after the creation
PreparedStatement ps = dsl.select()
    .expression(DateArithmetic.addition(
        ColumnReference.of("users", "createdAt"),
        new Interval(Literal.of(30), Interval.IntervalUnit.DAY)))
    .as("trial_end")
    .from("users")
    .build(connection);
// → SELECT ("createdAt" + CAST(? AS INTEGER) * INTERVAL '1' DAY) AS "trial_end" FROM "users"

// One month less, in an UPDATE
PreparedStatement ps = dsl.update("users")
    .set("createdAt", DateArithmetic.subtraction(
        ColumnReference.of("users", "createdAt"),
        new Interval(Literal.of(1), Interval.IntervalUnit.MONTH)))
    .where().column("id").eq(1)
    .build(connection);
// → UPDATE "users" SET "createdAt" = ("createdAt" - CAST(? AS INTEGER) * INTERVAL '1' MONTH) WHERE "id" = ?
```

- The units are `YEAR`, `MONTH`, `DAY`, `HOUR`, `MINUTE` and `SECOND`, and the number is a whole one.
- On PostgreSQL the result is a timestamp, also when the column is a `DATE`.
- MySQL has [other units](../plugins/mysql/README.md#intervals), such as `WEEK`.

## INSERT Statements

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// Simple INSERT
PreparedStatement ps = dsl.insertInto("users")
    .set("id", 1)
    .set("name", "John")
    .build(connection);

// INSERT with multiple columns and mixed types
PreparedStatement ps = dsl.insertInto("users")
    .set("id", 2)
    .set("name", "Jane")
    .set("email", "jane@example.com")
    .set("age", 25)
    .set("active", true)
    .set("birthdate", LocalDate.of(1999, 5, 15))
    .set("createdAt", LocalDateTime.of(2023, 10, 10, 12, 0, 0))
    .build(connection);

// INSERT of a row with the default values of the table
PreparedStatement ps = dsl.insertInto("orders")
    .defaultValues()
    .build(connection);

// INSERT of a value that the database computes
PreparedStatement ps = dsl.insertInto("orders")
    .set("id", 1)
    .set("createdAt", new CurrentDateTime())
    .build(connection);
```

### Inserting the Rows of a Query

`columns(...)` names the columns to fill, and `select(...)` takes the query that reads their values, in the same order:

```java
PreparedStatement ps = dsl.insertInto("archived_users")
    .columns("id", "name")
    .select(dsl.select("id", "name").from("users").where().column("active").eq(false))
    .build(connection);
// INSERT INTO `archived_users` (`id`, `name`)
// (SELECT `users`.`id`, `users`.`name` FROM `users` WHERE `users`.`active` = ?)
```

An insert takes its values either from `set(...)` or from one query: using both throws an `IllegalStateException`.

### Retrieving Auto-Generated Keys

The `build(connection)` method returns a `PreparedStatement` that is automatically configured to capture auto-generated keys (via `Statement.RETURN_GENERATED_KEYS`). This is useful when you need to retrieve the database-generated identifier (e.g., auto-increment ID) after inserting a new row.

After executing the INSERT statement, use `ps.getGeneratedKeys()` to retrieve the generated keys as a `ResultSet`:

```java
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

try (PreparedStatement ps = dsl.insertInto("users")
    .set("name", "Alice")
    .set("email", "alice@example.com")
    .build(connection)) {
    
    ps.executeUpdate();
    
    // Retrieve auto-generated keys
    try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
        if (generatedKeys.next()) {
            long userId = generatedKeys.getLong(1);  // Get the generated ID
            System.out.println("New user ID: " + userId);
        }
    }
}
```

Note: The number and type of generated keys depend on your database schema. For most single-column auto-increment primary keys, `getLong(1)` retrieves the ID. Check your JDBC driver documentation for specific behavior with databases that support multiple generated columns.

## UPDATE Statements

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// UPDATE with WHERE condition
PreparedStatement ps = dsl.update("users")
    .set("name", "Johnny")
    .where().column("id").eq(1)
    .build(connection);

// UPDATE multiple columns
PreparedStatement ps = dsl.update("users")
    .set("name", "Johnny")
    .set("age", 35)
    .where().column("id").eq(1)
    .build(connection);

// UPDATE with complex WHERE conditions
PreparedStatement ps = dsl.update("users")
    .set("email", "jane.updated@example.com")
    .where().column("age").gt(18)
    .and().column("name").eq("Jane Smith")
    .build(connection);
```

## DELETE Statements

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// DELETE with WHERE condition
PreparedStatement ps = dsl.deleteFrom("users")
    .where().column("id").eq(2)
    .build(connection);

// DELETE with complex conditions
PreparedStatement ps = dsl.deleteFrom("users")
    .where().column("age").lt(18)
    .build(connection);

// DELETE with AND condition
PreparedStatement ps = dsl.deleteFrom("users")
    .where().column("age").gt(18)
    .and().column("name").eq("Alice")
    .build(connection);
```

## TRUNCATE Statements

```java
// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();

// TRUNCATE a table
PreparedStatement ps = dsl.truncateTable("users")
    .build(connection);

// TRUNCATE another table
PreparedStatement ps = dsl.truncateTable("orders")
    .build(connection);
```

**Note:** `TRUNCATE` removes all rows from a table and does not support `WHERE` clauses. The name of the table is written between the quotes of the dialect (for example `"users"` in Standard SQL and `` `users` `` in MySQL).

## MERGE Statements

```java
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;

// Get a DSL instance
DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("postgresql", "17").orElseThrow();

// Basic MERGE with WHEN MATCHED and WHEN NOT MATCHED
PreparedStatement ps = dsl.mergeInto("users")
    .as("tgt")
    .using("users_updates", "src")
    .on("tgt", "id", "src", "id")
    .whenMatched()
    .set("name", ColumnReference.of("src", "name"))
    .set("email", ColumnReference.of("src", "email"))
    .whenNotMatched()
    .set("id", ColumnReference.of("src", "id"))
    .set("name", ColumnReference.of("src", "name"))
    .set("email", ColumnReference.of("src", "email"))
    .build(connection);

// MERGE with multiple columns
PreparedStatement ps = dsl.mergeInto("users")
    .as("tgt")
    .using("users_updates", "src")
    .on("tgt", "id", "src", "id")
    .whenMatched()
    .set("name", ColumnReference.of("src", "name"))
    .set("email", ColumnReference.of("src", "email"))
    .set("age", ColumnReference.of("src", "age"))
    .set("active", ColumnReference.of("src", "active"))
    .whenNotMatched()
    .set("id", ColumnReference.of("src", "id"))
    .set("name", ColumnReference.of("src", "name"))
    .set("email", ColumnReference.of("src", "email"))
    .set("age", ColumnReference.of("src", "age"))
    .set("active", ColumnReference.of("src", "active"))
    .build(connection);

// MERGE with additional columns (timestamps, etc.)
PreparedStatement ps = dsl.mergeInto("users")
    .as("tgt")
    .using("users_updates", "src")
    .on("tgt", "id", "src", "id")
    .whenMatched()
    .set("name", ColumnReference.of("src", "name"))
    .set("email", ColumnReference.of("src", "email"))
    .set("age", ColumnReference.of("src", "age"))
    .set("active", ColumnReference.of("src", "active"))
    .set("birthdate", ColumnReference.of("src", "birthdate"))
    .set("createdAt", ColumnReference.of("src", "createdAt"))
    .whenNotMatched()
    .set("id", ColumnReference.of("src", "id"))
    .set("name", ColumnReference.of("src", "name"))
    .set("email", ColumnReference.of("src", "email"))
    .set("age", ColumnReference.of("src", "age"))
    .set("active", ColumnReference.of("src", "active"))
    .set("birthdate", ColumnReference.of("src", "birthdate"))
    .set("createdAt", ColumnReference.of("src", "createdAt"))
    .build(connection);
```

**Note:** MySQL has no `MERGE`: its plugin offers
[`onDuplicateKeyUpdate`](../plugins/mysql/README.md#insert--on-duplicate-key-update) instead.

## See Also

- [Developer Guide](DEVELOPER_GUIDE.md) - Testing, code coverage, and development workflow
- [Plugin Development Guide](PLUGIN_DEVELOPMENT.md) - Creating custom dialect plugins

