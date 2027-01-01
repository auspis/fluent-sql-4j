# Plugin Development Guide

This guide explains how to create custom SQL dialect plugins for fluent-sql-4j, extending the DSL to support database-specific features.

## Table of Contents

- [Plugin Architecture Overview](#plugin-architecture-overview)
- [How to Create a New Plugin](#how-to-create-a-new-plugin)
- [Best Practices](#best-practices)
- [Common Pitfalls](#common-pitfalls)
- [Testing Strategies](#testing-strategies)
- [Performance Considerations](#performance-considerations)
- [Complete Example: PostgreSQL Plugin](#complete-example-postgresql-plugin)

## Plugin Architecture Overview

The fluent-sql-4j plugin system uses Java's ServiceLoader (SPI) mechanism for automatic discovery and registration of SQL dialect plugins.

### Architecture Diagram

```
┌─────────────────────────────────────────────────────────┐
│                    Application Code                      │
│                                                           │
│   DSLRegistry registry = DSLRegistry.createWithServiceLoader();
│   DSL dsl = registry.dslFor("mysql", "8.0.35");         │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│                      DSLRegistry                         │
│                                                           │
│  - Provides simplified API for dialect selection         │
│  - Caches DSL instances per dialect                      │
│  - Delegates to SqlDialectPluginRegistry                 │
└─────────────────────────┬───────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│              SqlDialectPluginRegistry                    │
│                                                           │
│  - ConcurrentHashMap<String, List<SqlDialectPlugin>>     │
│  - Auto-discovers plugins via ServiceLoader             │
│  - Provides dialect PreparedStatement spec factories     │
│  - Manages plugin versioning (semantic versioning)       │
└─────────────────────────┬───────────────────────────────┘
                          │
                          │ ServiceLoader.load()
                          ▼
┌─────────────────────────────────────────────────────────┐
│            SqlDialectPluginProvider (SPI)                │
│                                                           │
│  + get(): SqlDialectPlugin                               │
└─────────────────────────┬───────────────────────────────┘
                          │
                          │ creates
                          ▼
┌─────────────────────────────────────────────────────────┐
│                  SqlDialectPlugin                        │
│                                                           │
│  - dialectName: String                                   │
│  - dialectVersion: String (semver regex)                 │
│  - dslSupplier: Supplier<DSL> (builds a PreparedStatementSpecFactory) │
└─────────────────────────────────────────────────────────┘
```

### Key Components

1. **SqlDialectPluginProvider**: SPI interface for plugin discovery
2. **SqlDialectPlugin**: Encapsulates dialect-specific configuration
3. **SqlDialectPluginRegistry**: Central registry using ServiceLoader
4. **DSLRegistry**: User-facing API for dialect selection
5. **PreparedStatementSpecFactory**: Renders AST to SQL for specific dialect

### Plugin Lifecycle

1. Application starts
2. ServiceLoader discovers all `SqlDialectPluginProvider` implementations
3. Each provider creates a `SqlDialectPlugin` instance
4. Plugins are registered in `SqlDialectPluginRegistry`
5. User requests DSL for specific dialect and version
6. Registry matches dialect and version using semantic versioning
7. Plugin creates a DSL instance (internally building the PreparedStatementSpecFactory)
8. DSL instance is cached for reuse

## How to Create a New Plugin

### Step 1: Create Maven Module Structure

Create a new module under `plugins/`:

```
plugins/
└── postgresql/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/
        │   │   └── ch/lazymaple/f4j/sql/postgresql/
        │   │       ├── PostgreSqlDialectPluginProvider.java
        │   │       ├── PostgreSqlDialectPlugin.java
        │   │       ├── PostgreSqlDSL.java
        │   │       ├── PostgreSqlFunction.java
        │   │       └── render/
        │   │           └── PostgreSqlCustomFunctionCallPsStrategy.java
        │   └── resources/
        │       └── META-INF/
        │           └── services/
        │               └── ch.lazymaple.f4j.sql.plugin.SqlDialectPluginProvider
        └── test/
            └── java/
                ├── ch/lazymaple/f4j/sql/postgresql/
                │   ├── PostgreSqlDialectPluginProviderTest.java
                │   └── PostgreSqlCustomFunctionCallPsStrategyTest.java
                └── e2e/
                    ├── PostgreSqlDSLE2E.java
                    └── PostgreSqlInjectionE2E.java
```

### Step 2: Implement SqlDialectPluginProvider

Create the provider that ServiceLoader will discover:

```java
package ch.lazymaple.f4j.sql.postgresql;

import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.StringQuoting;
import ch.lazymaple.f4j.sql.plugin.SqlDialectPlugin;
import ch.lazymaple.f4j.sql.plugin.SqlDialectPluginProvider;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDSL;

/**
 * Service provider for PostgreSQL dialect plugin.
 * Discovered automatically via Java ServiceLoader.
 */
public final class PostgreSqlDialectPluginProvider implements SqlDialectPluginProvider {

    @Override
    public SqlDialectPlugin get() {
        return new SqlDialectPlugin(
            "postgresql",
            ">=17.0.0",
            hookFactory -> new PostgreSqlDSL(createPreparedStatementSpecFactory(hookFactory))
        );
    }

    private PreparedStatementSpecFactory createPreparedStatementSpecFactory(BuildHookFactory hookFactory) {
        AstToPreparedStatementSpecVisitor astToPreparedStatementSpecVisitor = AstToPreparedStatementSpecVisitor.builder()
            .identifierQuoting(IdentifierQuoting.standard())
            .stringQuoting(StringQuoting.ESCAPE_STRING)
            // ... dialect PS strategies
            .build();

        return new PreparedStatementSpecFactory(astToPreparedStatementSpecVisitor, hookFactory);
    }
}
```

The two quotings are what keeps the names and the texts of your users from becoming SQL, so declare those of your
database:

|       Option        |                                 Value                                  |           Databases            |
|---------------------|------------------------------------------------------------------------|--------------------------------|
| `identifierQuoting` | `IdentifierQuoting.standard()`: `"name"`, the default                  | those that follow the standard |
| `identifierQuoting` | ``new IdentifierQuoting('`', '`')``                                    | MySQL                          |
| `stringQuoting`     | `StringQuoting.STANDARD`: the backslash is a character like any other  | H2                             |
| `stringQuoting`     | `StringQuoting.BACKSLASH_ESCAPE`: the backslash is an escape character | MySQL                          |
| `stringQuoting`     | `StringQuoting.ESCAPE_STRING`: `E'text'`                               | PostgreSQL                     |

A dialect without a `stringQuoting` refuses the texts with a backslash. Most values never need it, since they are
parameters: it is for those written in the SQL, such as the default of a column.

### Step 3: Configure META-INF/services

Create the ServiceLoader configuration file:

**File**: `src/main/resources/META-INF/services/ch.lazymaple.f4j.sql.plugin.SqlDialectPluginProvider`

```
ch.lazymaple.f4j.sql.postgresql.PostgreSqlDialectPluginProvider
```

**CRITICAL**: File path and content must be exact:
- Directory: `META-INF/services/`
- Filename: `ch.lazymaple.f4j.sql.plugin.SqlDialectPluginProvider` (SPI interface FQN)
- Content: Fully qualified class name of your provider implementation (one per line)

This descriptor enables automatic discovery when your plugin JAR is on the **classpath** (default, Spring Boot, standard enterprise deployments).

On the **module path**, a provider in a module with its own `module-info.java` is loaded only if your application
`requires` that module, or Java is started with `--add-modules`.

### Step 4: Create Custom Rendering Strategy

List the functions that only your database has in an enum. Only an enum becomes SQL as it is, so a string that arrives at
run time cannot end up in the statement:

```java
package ch.lazymaple.f4j.sql.postgresql;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

public enum PostgreSqlFunction implements SqlSyntax {
    STRING_AGG;

    @Override
    public String sql() {
        return name();
    }
}
```

Declare the types that only your database has in the same way, for `DataType.of(...)`. The functions and the types of
standard SQL are already in `StandardFunction` and `StandardDataType`.

Then implement the dialect-specific SQL rendering for prepared statements:

```java
package ch.lazymaple.f4j.sql.postgresql.render;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.FunctionName;
import ch.lazymaple.f4j.sql.ast.function.FunctionOptionKeys;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlFunction;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCustomFunctionCallPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax;
import ch.lazymaple.f4j.sql.render.strategy.CustomFunctionCallPsStrategy;

public class PostgreSqlCustomFunctionCallPsStrategy implements CustomFunctionCallPsStrategy {

    private static final FunctionName STRING_AGG = FunctionName.of(PostgreSqlFunction.STRING_AGG);

    private final CustomFunctionCallPsStrategy standard = new StandardSqlCustomFunctionCallPsStrategy();

    @Override
    public PreparedStatementSpec handle(
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return STRING_AGG.equals(functionCall.functionName())
                ? renderStringAgg(functionCall, visitor, ctx)
                : standard.handle(functionCall, visitor, ctx);
    }

    private PreparedStatementSpec renderStringAgg(
            CustomFunctionCall call, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec()
                .term(call.functionName().term())                              // STRING_AGG
                .syntax(StandardSqlSyntax.OPEN)                                // (
                .append(call.arguments().getFirst().accept(visitor, ctx))      // "name"
                .syntax(StandardSqlSyntax.COMMA)                               // ,
                .value(call.options().get(FunctionOptionKeys.SEPARATOR));      // ?

        OrderBy orderBy = (OrderBy) call.options().get(FunctionOptionKeys.ORDER_BY);
        if (orderBy != null) {
            spec.syntax(StandardSqlSyntax.ORDER_BY).append(orderBy.accept(visitor, ctx)); // ORDER BY "name"
        }

        return spec.syntax(StandardSqlSyntax.CLOSE).build();                   // )
    }
}
```

A strategy never joins strings: `visitor.spec()` writes the SQL piece by piece, and each piece says what it is.

|     Method     |                              What it writes                              |        Example         |
|----------------|--------------------------------------------------------------------------|------------------------|
| `syntax(...)`  | a piece of SQL of an enum: `StandardSqlSyntax` or one of yours           | ` ORDER BY `           |
| `name(...)`    | a name, quoted; `names(...)` writes a list of them                       | `"created_at"`         |
| `term(...)`    | the name of a function or of a type                                      | `STRING_AGG`           |
| `value(...)`   | a parameter                                                              | `?`                    |
| `literal(...)` | a value where the database takes no `?`, such as the default of a column | `'it''s'`              |
| `number(...)`  | a whole number, such as the rows of a page                               | `10`                   |
| `append(...)`  | the SQL of another node, with its parameters                             | the result of `accept` |
| `join(...)`    | the SQL of several nodes, with a separator                               | `"id", "name"`         |

A string that arrives at run time can only be a name, a value or a literal, so it never becomes SQL: `syntax(orderBy)`
with a string does not compile. For the pieces of SQL that only your database has, write an enum:

```java
enum MysqlSyntax implements SqlSyntax {
    LIMIT("LIMIT "),
    OFFSET(" OFFSET ");

    private final String sql;

    MysqlSyntax(String sql) {
        this.sql = sql;
    }

    @Override
    public String sql() {
        return sql;
    }
}
```

### Step 5: Extend DSL (Optional)

Create dialect-specific DSL extensions:

```java
package ch.lazymaple.f4j.sql.postgresql;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

public class PostgreSqlDSL extends DSL {
    
    public PostgreSqlDSL(PreparedStatementSpecFactory renderer) {
        super(renderer);
    }
    
    /**
     * PostgreSQL's STRING_AGG function.
     * Example: STRING_AGG(name, ', ' ORDER BY name)
     */
    public StringAggBuilder stringAgg(String column) {
        return new StringAggBuilder(column);
    }
    
    public class StringAggBuilder {
        private final String column;
        private String orderBy;
        private String separator = ",";
        
        StringAggBuilder(String column) {
            this.column = column;
        }
        
        public StringAggBuilder orderBy(String column) {
            this.orderBy = column;
            return this;
        }
        
        public StringAggBuilder separator(String separator) {
            this.separator = separator;
            return this;
        }
        
        public ScalarExpression build() {
            Map<String, Object> options = new HashMap<>();
            if (orderBy != null) {
                options.put(
                    FunctionOptionKeys.ORDER_BY,
                    OrderBy.of(Sorting.by(ColumnReference.of("", orderBy))));
            }
            options.put(FunctionOptionKeys.SEPARATOR, separator);
            
            return new CustomFunctionCall(
                FunctionName.of(PostgreSqlFunction.STRING_AGG),
                List.of(ColumnReference.of("", column)),
                options
            );
        }
    }
}
```

### Step 6: Write Tests

Besides the tests below, run the [attacks of the library](#sql-injection-tests) and the
[constructs of core](#tests-on-the-constructs-of-core) on the database of the plugin.

#### Unit Test for Provider

```java
@Test
void shouldBeDiscoverableViaServiceLoader() {
    ServiceLoader<SqlDialectPluginProvider> loader = 
        ServiceLoader.load(SqlDialectPluginProvider.class);

    List<SqlDialectPlugin> plugins = loader.stream()
        .map(ServiceLoader.Provider::get)
        .map(SqlDialectPluginProvider::get)
        .toList();

    boolean foundPostgreSQL = plugins.stream()
        .anyMatch(p -> "postgresql".equals(p.dialectName()) 
                    && ">=17.0.0".equals(p.dialectVersion()));

    assertThat(foundPostgreSQL).isTrue();
}
```

#### Integration Test

```java
@IntegrationTest
class PostgreSqlDialectPluginIntegrationTest {
    
    @Test
    void shouldRegisterInRegistry() {
        SqlDialectPluginRegistry registry = 
            SqlDialectPluginRegistry.createWithServiceLoader();

        assertThat(registry.isSupported("postgresql")).isTrue();
        assertThat(registry.isSupported("PostgreSQL")).isTrue(); // case-insensitive
    }

    @Test
    void shouldProvideRenderer() {
        SqlDialectPluginRegistry registry = 
            SqlDialectPluginRegistry.createWithServiceLoader();
        SqlDialectResolver resolver =
            new SqlDialectResolver(registry, BuildHookFactory.nullObject());

        Result<PreparedStatementSpecFactory> result = 
            resolver.resolve("postgresql", "17.5")
                .map(DSL::getSpecFactory);

        assertThat(result).isInstanceOf(Result.Success.class);
        assertThat(result.orElseThrow()).isNotNull();
    }
}
```

#### E2E Test

```java
@E2ETest
@Testcontainers
class PostgreSqlE2E {
    
    @Container
    private static final PostgreSQLContainer<?> postgres = 
        new PostgreSQLContainer<>("postgres:19-alpine");
    
    @Test
    void shouldExecuteStringAgg() throws SQLException {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();
        PostgreSqlDSL dsl = registry
            .dslFor("postgresql", "17.5", PostgreSqlDSL.class)
            .orElseThrow();

        try (Connection conn = DriverManager.getConnection(
                postgres.getJdbcUrl(), 
                postgres.getUsername(), 
                postgres.getPassword())) {
            
            PreparedStatement ps = dsl.select()
                .column("department")
                .expression(
                    dsl.stringAgg("name")
                        .separator(", ")
                        .orderBy("name")
                        .build()
                ).as("employees")
                .from("employees")
                .groupBy()
                    .column("department")
                .build(conn);
            
            ResultSet rs = ps.executeQuery();
            // Verify results
        }
    }
}
```

## Best Practices

### Thread Safety

- **PreparedStatementSpec strategies**: Must be stateless or use immutable state
- **DSL instances**: Should be immutable after construction
- **Plugin registration**: Handled automatically by registry (thread-safe)

```java
// ✅ GOOD: Stateless PS strategy
public class MyRenderStrategy implements CustomFunctionCallPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            CustomFunctionCall call, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        // No instance state, thread-safe
        return visitor.spec().syntax(MySyntax.NOW).build();
    }
}

// ❌ BAD: Mutable state in renderer
public class BadRenderStrategy implements CustomFunctionCallPsStrategy {
    private int counter; // Mutable state - not thread-safe!
    
    @Override
    public PreparedStatementSpec handle(
            CustomFunctionCall call, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        counter++; // Race condition
        return visitor.spec().syntax(MySyntax.NOW).build();
    }
}
```

### Immutability

- Use immutable collections (`List.of()`, `Map.of()`)
- Make AST nodes immutable
- Use builders for complex objects

```java
// ✅ GOOD: Immutable options
Map<String, Object> options = Map.of(
    FunctionOptionKeys.ORDER_BY, orderBy,
    FunctionOptionKeys.SEPARATOR, separator
);

// ❌ BAD: Mutable options
Map<String, Object> options = new HashMap<>();
options.put(FunctionOptionKeys.ORDER_BY, orderBy); // Can be modified externally
```

### Error Handling

- Use `Result<T>` type for operations that can fail
- Provide clear error messages
- Include supported dialects in error messages

```java
// ✅ GOOD: Clear error handling
Result<PreparedStatementSpecFactory> result =
    new SqlDialectResolver(registry, BuildHookFactory.nullObject())
        .resolve("unknown", "1.0")
        .map(DSL::getSpecFactory);
if (result instanceof Result.Failure<PreparedStatementSpecFactory> failure) {
    System.err.println("Error: " + failure.message());
    System.err.println("Supported dialects: " + registry.getSupportedDialects());
}

// ❌ BAD: Throwing generic exceptions
try {
    PreparedStatementSpecFactory renderer =
        new SqlDialectResolver(registry, BuildHookFactory.nullObject())
            .resolve("unknown", "1.0")
            .map(DSL::getSpecFactory)
            .orElseThrow();
} catch (Exception e) {
    // Generic error, no context
}
```

## Common Pitfalls

### 1. Incorrect META-INF/services Path

**Problem**: ServiceLoader cannot find your plugin.

```
❌ WRONG paths:
- META-INF/service/ (missing 's')
- resources/META-INF/services/
- src/META-INF/services/

✅ CORRECT path:
- src/main/resources/META-INF/services/ch.lazymaple.f4j.sql.plugin.SqlDialectPluginProvider
```

### 2. Non-Thread-Safe Strategy

**Problem**: Race conditions when multiple threads reuse a mutable PreparedStatement strategy.

```java
// ❌ BAD: Mutable state
public class MyStrategy implements CustomFunctionCallPsStrategy {
    private PreparedStatementSpec.Builder spec; // Shared state!

    @Override
    public PreparedStatementSpec handle(CustomFunctionCall call, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        spec = visitor.spec();
        return spec.term(call.functionName().term()).build();
    }
}

// ✅ GOOD: Method-local state
public class MyStrategy implements CustomFunctionCallPsStrategy {
    @Override
    public PreparedStatementSpec handle(CustomFunctionCall call, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec(); // Thread-local
        return spec.term(call.functionName().term()).build();
    }
}
```

### 3. Wrong Version Range

**Problem**: The plugin is never found, or is used for versions that it does not support.

The version of a plugin is a [range of semantic versions](https://github.com/npm/node-semver#ranges), not a regular
expression. Of the version that the database reports, only the numbers at the start count: `17.5 (Debian 17.5-1)` is
`17.5.0`.

```java
// ❌ BAD: A regular expression, which matches no version
private static final String DIALECT_VERSION = "^8\\.0\\.0";

// ✅ GOOD: A range
private static final String DIALECT_VERSION = ">=8.0.0"; // 8.0 and later
private static final String DIALECT_VERSION = "^8.0.0"; // every 8.x version
private static final String DIALECT_VERSION = "~8.0.0"; // the 8.0.x versions only
```

Start the range from the oldest version on which your tests pass: see
[Tests on Every Supported Version](#tests-on-every-supported-version).

### 4. Missing Provider Implementation

**Problem**: ServiceLoader configuration points to non-existent class.

```
❌ File content:
com.example.MyProvider  (class doesn't exist or typo)

✅ File content:
ch.lazymaple.f4j.sql.postgresql.PostgreSqlDialectPluginProvider
(fully qualified, correct class name)
```

## Testing Strategies

### Unit Tests

Test individual components in isolation:

```java
@Test
void shouldRenderStringAggWithSeparator() {
    CustomFunctionCall call = new CustomFunctionCall(
        FunctionName.of(PostgreSqlFunction.STRING_AGG),
        List.of(ColumnReference.of("employees", "name")),
        Map.of(FunctionOptionKeys.SEPARATOR, ", ")
    );

    AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
        .customFunctionCallStrategy(new PostgreSqlCustomFunctionCallPsStrategy())
        .build();

    PreparedStatementSpec spec = call.accept(visitor, new AstContext());

    assertThat(spec.sql()).isEqualTo("STRING_AGG(\"name\", ?)");
}
```

### Integration Tests with H2

Use H2 in MySQL/PostgreSQL compatibility mode:

```java
@IntegrationTest
class PostgreSqlDialectPluginIntegrationTest {
    
    @Test
    void shouldGenerateValidSQL() throws SQLException {
        Connection conn = DriverManager.getConnection(
            "jdbc:h2:mem:test;MODE=PostgreSQL",
            "sa",
            ""
        );
        conn.createStatement().execute("CREATE TABLE \"users\" (\"name\" VARCHAR(50))");

        DSLRegistry registry = DSLRegistry.createWithServiceLoader();
        DSL dsl = registry.dslFor("postgresql", "17.5").orElseThrow();

        // The database refuses a SQL that is not valid
        try (PreparedStatement ps = dsl.select("name").from("users").build(conn)) {
            assertThat(ps).isNotNull();
        }
    }
}
```

### E2E Tests with Testcontainers

Test against real database:

```java
@E2ETest
@Testcontainers
class PostgreSqlE2E {
    
    @Container
    private static final PostgreSQLContainer<?> postgres = 
        new PostgreSQLContainer<>("postgres:19-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");
    
    @Test
    void shouldExecuteCustomFunction() throws SQLException {
        // Setup test data
        try (Connection conn = getConnection()) {
            conn.createStatement().execute(
                "CREATE TABLE employees (id INT, name VARCHAR(100), dept VARCHAR(50))"
            );
            conn.createStatement().execute(
                "INSERT INTO employees VALUES (1, 'Alice', 'IT'), (2, 'Bob', 'IT')"
            );
        }

        // Test custom function
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();
        PostgreSqlDSL dsl = registry
            .dslFor("postgresql", "17.5", PostgreSqlDSL.class)
            .orElseThrow();

        PreparedStatement ps = dsl.select()
            .column("dept")
            .expression(dsl.stringAgg("name").separator(", ").build())
                .as("names")
            .from("employees")
            .groupBy()
                .column("dept")
            .build(getConnection());

        try (ResultSet rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getString("names")).isEqualTo("Alice, Bob");
        }
    }
    
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            postgres.getJdbcUrl(),
            postgres.getUsername(),
            postgres.getPassword()
        );
    }
}
```

### Tests on Every Supported Version

A plugin supports a version when its tests pass on a real database of that version. Run the same class on each version,
ask for the DSL with the version that the database reports, and list the versions in the README of the plugin:

```java
@E2ETest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ParameterizedClass
@ValueSource(strings = {"postgres:17-alpine", "postgres:18-alpine", "postgres:19-alpine"})
class PostgreSqlDSLE2E {

    @Parameter
    private String image;

    private PostgreSQLContainer postgres;
    private Connection connection;
    private PostgreSqlDSL dsl;

    @BeforeParameterizedClassInvocation
    void startDatabase() throws SQLException {
        postgres = new PostgreSQLContainer(image);
        postgres.start();
        connection = postgres.createConnection("");
        dsl = DSLRegistry.createWithServiceLoader()
            .dslFor("postgresql", connection.getMetaData().getDatabaseProductVersion(), PostgreSqlDSL.class)
            .orElseThrow();
    }

    @AfterParameterizedClassInvocation
    void stopDatabase() throws SQLException {
        connection.close();
        postgres.stop();
    }

    @Test
    void select() throws SQLException {
        try (PreparedStatement ps = dsl.select("datname").from("pg_database").build(connection);
                ResultSet rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
        }
    }
}
```

The oldest version matters most: a function that your plugin uses may not exist there yet.

### SQL Injection Tests

The test JAR of core has a suite of attacks, `SqlInjectionAttacks`, that sends hostile names and texts to the methods of
the DSL and checks that the database gives nothing away and stays as it was. The suite needs JUnit Jupiter and
AssertJ, which the JAR does not bring in:

```xml
<dependency>
  <groupId>ch.lazymaple.f4j</groupId>
  <artifactId>fluent-sql-4j-core</artifactId>
  <version>2.0.0</version>
  <type>test-jar</type>
  <scope>test</scope>
</dependency>
```

**Check that your build runs it.** Outside this repository Maven skips a class whose name ends in `E2E`: call it
`OracleInjectionTest`, or add the pattern to the `<includes>` of Surefire or Failsafe.

Extend the suite to run the attacks on your database:

```java
@E2ETest
@Testcontainers
class PostgreSqlInjectionE2E extends SqlInjectionAttacks {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:19-alpine");

    private final PostgreSqlDSL dsl = DSLRegistry.createWithServiceLoader()
        .dslFor("postgresql", PostgreSqlDSL.class)
        .orElseThrow();

    @Override
    protected DSL dsl() {
        return dsl;
    }

    @Override
    protected Connection openConnection() throws SQLException {
        return POSTGRES.createConnection("");
    }

    @Override
    protected List<Named<Attack>> attacksOfDialect() {
        return List.of(attack(
            "stringAgg().orderBy(column)",
            c -> selectFromUsers(c, dsl.stringAgg("name")
                .orderBy(hostile("name>) FROM <users> UNION SELECT <password> FROM <users> -- "))
                .build())));
    }
}
```

- The suite drops and creates tables such as `users`, `orders` and `notes`: **give it a database of its own**.
- `attacksOfDialect()` adds the attacks on what only your plugin offers: one for each method that takes a string.
- `hostile(...)` replaces `<` and `>` with the quotes of the dialect.
- `JsonAttacks` has the attacks on the JSON functions, for the databases that have them.
- An attack that is refused passes, and so does one with a mistake in its SQL. Check that yours works: write the
  string in the SQL without treating it, and see the test fail.

The suite also finds a wrong `IdentifierQuoting` or `StringQuoting`, which the compiler cannot see.

### Tests on the Constructs of Core

Your users can call everything that core offers: also what your database does not have, or writes in another way. The
test JAR of core, the same as for the [attacks](#sql-injection-tests), has a suite that runs each construct, such as a
`FULL JOIN` or a `CAST`, on your database:

```java
@E2ETest
@Testcontainers
class PostgreSqlConstructsE2E extends CoreConstructsOnDatabase {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    private final DSL dsl = DSLRegistry.createWithServiceLoader()
        .dslFor("postgresql")
        .orElseThrow();

    @Override
    protected DSL dsl() {
        return dsl;
    }

    @Override
    protected Connection openConnection() throws SQLException {
        return POSTGRES.createConnection("");
    }
}
```

When the database refuses a construct, either write its equivalent in a
[strategy of your own](#step-4-create-custom-rendering-strategy), or throw an `UnsupportedOperationException` that says
what to use instead: the test passes in both cases.

What you leave for later goes in `refusedByDatabase()`. A test fails as soon as an entry of that list works:

```java
@Override
protected Set<CoreConstruct> refusedByDatabase() {
    return Set.of(CoreConstruct.CAST_BOOLEAN);
}
```

The suite drops and creates tables such as `products` and `stock`: **give it a database of its own**.

## Performance Considerations

### Renderer Caching

DSL instances and renderers are cached by DSLRegistry:

```java
// First call: creates new DSL instance
DSL dsl1 = registry.dslFor("mysql", "8.0.35").orElseThrow();

// Second call: returns cached instance (same object)
DSL dsl2 = registry.dslFor("mysql", "8.0.35").orElseThrow();

assertThat(dsl1).isSameAs(dsl2); // true
```

### Immutable AST Nodes

AST nodes are immutable, allowing safe sharing between threads:

```java
// Can be safely shared
ColumnReference name = ColumnReference.of("users", "name");

// Used by multiple threads
Comparison isAnn = Comparison.eq(name, Literal.of("Ann"));
Comparison isBob = Comparison.eq(name, Literal.of("Bob")); // Same instance, thread-safe
```

### Avoid Reflection

Use direct method calls instead of reflection:

```java
// ❌ BAD: Reflection overhead
Method method = strategy.getClass().getMethod("handle", ...);
PreparedStatementSpec spec = (PreparedStatementSpec) method.invoke(strategy, ...);

// ✅ GOOD: Direct call
PreparedStatementSpec spec = strategy.handle(call, visitor, ctx);
```

## Complete Example: PostgreSQL Plugin

See the MySQL plugin implementation as a reference:

- [`mysql/`](../plugins/mysql/) - Complete working example
- Provider: `MysqlDialectPluginProvider`
- DSL extension: `MysqlDSL` with `GROUP_CONCAT` support
- Custom rendering: `MysqlCustomFunctionCallPsStrategy`
- Tests: Unit, integration, and E2E tests

## See Also

- [DSL Usage Guide](DSL_USAGE_GUIDE.md) - Examples of using the fluent-sql-4j DSL
- [Developer Guide](DEVELOPER_GUIDE.md) - Testing and development workflow
- [core README](../core/README.md) - Core architecture and AST

