# fluent-sql-4j MySQL Plugin

Dialect plugin providing MySQL-specific functionality for the fluent-sql-4j SQL builder.

## Supported Versions

- **MySQL 8.0, 8.4, 9.7 and 26.10**: supported. Each build runs the tests of the DSL on a real database of each of these
  versions.
- **Other versions after 8.0**: accepted, but not tested yet.
- **Versions before 8.0**: refused.

## Installation

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>ch.lazymaple.f4j</groupId>
    <artifactId>fluent-sql-4j-mysql</artifactId>
    <version>${fluent-sql-4j.version}</version>
</dependency>
```

The plugin is automatically discovered via Java ServiceLoader.

## Usage

### Getting the MySQL DSL

Ask for the DSL with the version that the database reports, such as `8.0.46`:

```java
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.mysql.MysqlDSL;

String version = connection.getMetaData().getDatabaseProductVersion();

DSLRegistry registry = DSLRegistry.createWithServiceLoader();
MysqlDSL mysql = registry.dslFor("mysql", version, MysqlDSL.class).orElseThrow();
```

## MySQL-Specific Features

### CAST

In a `CAST`, MySQL calls some types by another name. Ask for the standard type, and the plugin writes the name that MySQL
takes:

```java
PreparedStatement ps = mysql.select()
    .expression(Cast.of(ColumnReference.of("products", "code"), DataType.integer()), "code_number")
    .from("products")
    .orderBy()
        .asc("code_number")
    .build(connection);
```

**Generated SQL:**

```sql
SELECT CAST(`code` AS SIGNED) AS `code_number`
FROM `products`
ORDER BY `code_number` ASC
```

|              Type               |                 In a `CAST`                 |
|---------------------------------|---------------------------------------------|
| `INTEGER`, `SMALLINT`, `BIGINT` | `SIGNED`                                    |
| `VARCHAR(50)`                   | `CHAR(50)`                                  |
| `NUMERIC(10, 2)`                | `DECIMAL(10, 2)`                            |
| `TIME`                          | `TIME(6)`, which keeps the microseconds     |
| `TIMESTAMP`                     | `DATETIME(6)`, which keeps the microseconds |
| `TIMESTAMP(3)`                  | `DATETIME(3)`                               |

- `SIGNED` is an integer of 64 bits: a number that is too large for an `INTEGER`, such as `5000000000`, is not refused.
- `BOOLEAN` is refused with an `UnsupportedOperationException`. For a number or a JSON value use
  `DataType.of(MysqlDataType.SIGNED)`, which gives `1` for `true`; compare a text with `'true'`.
- `NUMERIC` and `DECIMAL` without a precision are refused in the same way: MySQL would keep only ten digits and no
  decimals.

### JSON_VALUE

`jsonValue` reads a value in a JSON document. With a type or a default it needs MySQL 8.0.21:

```java
PreparedStatement ps = mysql.select()
    .jsonValue("data", "$.price")
        .returning(DataType.decimal(10, 2))
        .defaultOnEmpty("0.00")
        .as("price")
    .from("products")
    .build(connection);
```

**Generated SQL:**

```sql
SELECT JSON_VALUE(`data`, ? RETURNING DECIMAL(10, 2) DEFAULT '0.00' ON EMPTY) AS `price`
FROM `products`
```

The types are written as in a [`CAST`](#cast): `returning(DataType.integer())` becomes `RETURNING SIGNED`.

### JSON_QUERY

`jsonQuery` reads an object or an array in a JSON document. MySQL has no `JSON_QUERY`: it becomes `JSON_EXTRACT`, or
`JSON_VALUE` with a type or a default, which needs MySQL 8.0.21:

```java
PreparedStatement ps = mysql.select()
    .jsonQuery("data", "$.tags")
        .defaultOnEmpty("[]")
        .as("tags")
    .from("products")
    .build(connection);
```

**Generated SQL:**

```sql
SELECT JSON_VALUE(`data`, ? RETURNING JSON DEFAULT '[]' ON EMPTY) AS `tags`
FROM `products`
```

- The default has to be valid JSON, unless `returning(...)` asks for another type.
- A path that finds more than one value, such as `$.tags[*]`, gives an array. With a type or a default it gives `NULL`,
  and with `failOnError()` an error.
- `withWrapper()` and `withConditionalWrapper()` are refused with an `IllegalArgumentException`: MySQL has no equivalent.

### INSERT ... ON DUPLICATE KEY UPDATE

`onDuplicateKeyUpdate` inserts a row, or updates the one that already has the same key:

```java
PreparedStatement ps = mysql.insertInto("products")
    .set("id", 1)
    .set("name", "Lamp")
    .set("quantity", 50)
    .onDuplicateKeyUpdate()
        .set("quantity", ArithmeticExpression.addition(ColumnReference.of("products", "quantity"), Literal.of(50)))
    .build(connection);
```

**Generated SQL:**

```sql
INSERT INTO `products` (`id`, `name`, `quantity`) VALUES (?, ?, ?)
ON DUPLICATE KEY UPDATE `quantity` = (`products`.`quantity` + ?)
```

- A column in an expression, such as `quantity` above, is the one of the row in the table. MySQL updates the columns in
  the order of the `set` calls, so an expression reads the new value of a column that is already set.
- MySQL finds the row on the primary key and on the unique keys of the table: without one of them it always inserts.
- `executeUpdate()` returns 2 when it changes the row in the table, and 1 when it inserts a new one or when the row in the
  table already has the same values.

The rows can also come from a query, whose columns are named with their table, such as `deliveries` here:

```java
PreparedStatement ps = mysql.insertInto("products")
    .columns("id", "name", "quantity")
    .select(mysql.select("id", "name", "quantity").from("deliveries"))
    .onDuplicateKeyUpdate()
        .set("quantity", ColumnReference.of("deliveries", "quantity"))
    .build(connection);
```

**Generated SQL:**

```sql
INSERT INTO `products` (`id`, `name`, `quantity`)
(SELECT `deliveries`.`id`, `deliveries`.`name`, `deliveries`.`quantity` FROM `deliveries`)
ON DUPLICATE KEY UPDATE `quantity` = `deliveries`.`quantity`
```

### MERGE

MySQL has no `MERGE`: `mergeInto` is refused with an `UnsupportedOperationException`. Use
[`onDuplicateKeyUpdate`](#insert--on-duplicate-key-update), with the values of a row or with a query.

### FULL JOIN

MySQL has no `FULL JOIN`: `fullJoin` is refused with an `UnsupportedOperationException`. Two queries read the same rows:
the first those of `users`, with their role if they have one, the second the roles without users.

```java
PreparedStatement users = mysql.select()
    .column("u", "name")
    .column("r", "title")
    .from("users").as("u")
    .leftJoin("roles").as("r").on("u", "role_id", "r", "id")
    .build(connection);

PreparedStatement rolesWithoutUsers = mysql.select()
    .column("u", "name")
    .column("r", "title")
    .from("users").as("u")
    .rightJoin("roles").as("r").on("u", "role_id", "r", "id")
    .where().column("u", "id").isNull()
    .build(connection);
```

### Indexes in CREATE TABLE

MySQL can create the indexes of a table together with the table:

```java
PreparedStatement ps = mysql.createTable("users")
    .column("id").integer().notNull()
    .column("email").varchar(100)
    .primaryKey("id")
    .index("idx_email", "email")
    .build(connection);
```

**Generated SQL:**

```sql
CREATE TABLE `users` (`id` INTEGER NOT NULL, `email` VARCHAR(100), PRIMARY KEY (`id`), INDEX `idx_email` (`email`))
```

Other databases do not have it: `createIndex`, which works on all of them, creates an index on a table that exists.

### Intervals

`MysqlIntervalUnit` has the units that only MySQL has, such as `WEEK`, `QUARTER` and `DAY_HOUR`:

```java
PreparedStatement ps = mysql.select()
    .expression(DateArithmetic.addition(
        ColumnReference.of("users", "createdAt"),
        new Interval(Literal.of(2), MysqlIntervalUnit.WEEK)))
    .as("trial_end")
    .from("users")
    .build(connection);
```

**Generated SQL:**

```sql
SELECT DATE_ADD(`createdAt`, INTERVAL ? WEEK) AS `trial_end`
FROM `users`
```

A unit made of two takes a text: `new Interval(Literal.of("1 2"), MysqlIntervalUnit.DAY_HOUR)` is one day and two hours.

### GROUP_CONCAT

MySQL's `GROUP_CONCAT` function aggregates strings with custom separators and ordering.

#### Basic Usage

```java
PreparedStatement ps = mysql.select()
    .column("department")
    .groupConcat("name").separator(", ").as("employee_names")
    .from("employees")
    .groupBy()
        .column("department")
    .build(connection);
```

**Generated SQL:**

```sql
SELECT `department`, GROUP_CONCAT(`name` SEPARATOR ?) AS `employee_names`
FROM `employees`
GROUP BY `department`
```

#### Advanced Usage with ORDER BY

The order goes through `CustomFunctionCall`, whose options are `DISTINCT`, `ORDER_BY` and `SEPARATOR`:

```java
CustomFunctionCall topProducts = new CustomFunctionCall(
    FunctionName.of(MysqlFunction.GROUP_CONCAT),
    List.of(ColumnReference.of("", "product_name")),
    Map.of(
        FunctionOptionKeys.ORDER_BY, OrderBy.of(Sorting.desc(ColumnReference.of("", "price"))),
        FunctionOptionKeys.SEPARATOR, " | "));

PreparedStatement ps = mysql.select()
    .column("category")
    .expression(topProducts).as("top_products")
    .from("products")
    .groupBy()
        .column("category")
    .build(connection);
```

**Generated SQL:**

```sql
SELECT `category`, GROUP_CONCAT(`product_name` ORDER BY `price` DESC SEPARATOR ?) AS `top_products`
FROM `products`
GROUP BY `category`
```

#### Complex Query Example

```java
PreparedStatement ps = mysql.select()
    .column("department")
    .groupConcat("name").separator(", ").as("employees")
    .avg("salary").as("avg_salary")
    .count("id").as("employee_count")
    .from("employees")
    .groupBy()
        .column("department")
    .having()
        .column("employee_count").gt(1)
    .orderBy()
        .desc("avg_salary")
    .build(connection);
```

**Generated SQL:**

```sql
SELECT `department`,
       GROUP_CONCAT(`name` SEPARATOR ?) AS `employees`,
       AVG(`salary`) AS `avg_salary`,
       COUNT(`id`) AS `employee_count`
FROM `employees`
GROUP BY `department`
HAVING `employee_count` > ?
ORDER BY `avg_salary` DESC
```

### Combining Standard and MySQL-Specific Features

You can use both standard SQL features and MySQL-specific functions:

```java
PreparedStatement ps = mysql.select()
    .column("department")
    .rank().orderByDesc("department").as("department_rank")
    .groupConcat("name").separator(" > ").as("employees")
    .sum("salary").as("total_salary")
    .from("employees")
    .groupBy()
        .column("department")
    .build(connection);
```

**Generated SQL:**

```sql
SELECT `department`,
       RANK() OVER (ORDER BY `department` DESC) AS `department_rank`,
       GROUP_CONCAT(`name` SEPARATOR ?) AS `employees`,
       SUM(`salary`) AS `total_salary`
FROM `employees`
GROUP BY `department`
```

## Additional Resources

- **[Core Documentation](../../core/)**: SQL AST and plugin architecture
- **[DSL Usage Guide](../../docs/DSL_USAGE_GUIDE.md)**: Complete DSL reference
- **[Plugin Development Guide](../../docs/PLUGIN_DEVELOPMENT.md)**: How to create custom plugins

