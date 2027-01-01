package ch.lazymaple.f4j.sql.testsupport;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition.ColumnDefinitionBuilder;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.PrimaryKeyDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.CreateTableStatement;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.ast.ddl.TableDefinition;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.render.ContextPreparationVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

/**
 * Runs every {@link CoreConstruct} on the real database of a dialect: a test passes when the database accepts the SQL,
 * or when the dialect refuses the construct before the database does.
 *
 * <pre>{@code
 * @E2ETest
 * class OracleConstructsE2E extends CoreConstructsOnDatabase {
 *
 *     @Override
 *     protected DSL dsl() {
 *         return registry.dslFor("oracle").orElseThrow();
 *     }
 *
 *     @Override
 *     protected Connection openConnection() throws SQLException {
 *         return DriverManager.getConnection(url, user, password);
 *     }
 *
 *     @Override
 *     protected Set<CoreConstruct> refusedByDatabase() {
 *         return Set.of(CoreConstruct.CREATE_TABLE_TIME);
 *     }
 * }
 * }</pre>
 *
 * The tests drop and create the tables {@code products}, {@code deliveries}, {@code stock} and {@code created}: give
 * them a database of their own.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class CoreConstructsOnDatabase {

    private Connection connection;

    /** The DSL of the dialect. */
    protected abstract DSL dsl();

    /** A new connection to the database, which each test closes. */
    protected abstract Connection openConnection() throws SQLException;

    /** The constructs that the dialect writes although its database refuses them, such as FULL JOIN on H2. */
    protected Set<CoreConstruct> refusedByDatabase() {
        return Set.of();
    }

    @BeforeEach
    void createTables() throws SQLException {
        connection = openConnection();
        for (String table : List.of("created", "stock", "deliveries", "products")) {
            JdbcUtil.executeSql(connection, "DROP TABLE IF EXISTS " + quoting().quote(table));
        }
        execute(createProducts());
        execute(createQuantities("deliveries"));
        execute(createQuantities("stock"));
        insertProduct();
        insertQuantity("deliveries", 5);
        insertQuantity("stock", 2);
    }

    @AfterEach
    void closeConnection() throws SQLException {
        connection.close();
    }

    @ParameterizedTest
    @MethodSource("otherConstructs")
    void construct_shouldNotBeRefusedByTheDatabase(CoreConstruct construct) {
        assertThatCode(() -> run(construct)).doesNotThrowAnyException();
    }

    @ParameterizedTest(allowZeroInvocations = true)
    @MethodSource("refusedByDatabase")
    void refusedByDatabase_shouldBeRefusedByTheDatabase(CoreConstruct construct) {
        assertThatThrownBy(() -> run(construct)).isInstanceOf(SQLException.class);
    }

    protected final Set<CoreConstruct> otherConstructs() {
        final Set<CoreConstruct> constructs = EnumSet.allOf(CoreConstruct.class);
        constructs.removeAll(refusedByDatabase());
        return constructs;
    }

    private void run(CoreConstruct construct) throws SQLException {
        try {
            execute(construct.node());
        } catch (UnsupportedOperationException | IllegalArgumentException e) {
            return; // refused by the dialect, before the database
        }
    }

    private void execute(Visitable node) throws SQLException {
        final AstContext context = node.accept(new ContextPreparationVisitor(), new AstContext());
        final PreparedStatementSpec spec = node.accept(dsl().getSpecFactory().astVisitor(), context);
        try (PreparedStatement preparedStatement = connection.prepareStatement(spec.sql())) {
            for (int i = 0; i < spec.parameters().size(); i++) {
                preparedStatement.setObject(i + 1, spec.parameters().get(i));
            }
            preparedStatement.execute();
        }
    }

    private void insertProduct() throws SQLException {
        try (PreparedStatement insert = dsl().insertInto("products")
                .set("id", 1)
                .set("code", "42")
                .set("price", new BigDecimal("1.25"))
                .set("made", LocalDate.of(2027, 1, 1))
                .build(connection)) {
            insert.executeUpdate();
        }
    }

    private void insertQuantity(String table, int quantity) throws SQLException {
        try (PreparedStatement insert = dsl().insertInto(table)
                .set("product_id", 1)
                .set("quantity", quantity)
                .build(connection)) {
            insert.executeUpdate();
        }
    }

    private IdentifierQuoting quoting() {
        return dsl().getSpecFactory().astVisitor().getIdentifierQuoting();
    }

    private static CreateTableStatement createProducts() {
        return new CreateTableStatement(TableDefinition.builder()
                .name("products")
                .column(ColumnDefinitionBuilder.integer("id").build())
                .column(ColumnDefinitionBuilder.varchar("code").build())
                .column(ColumnDefinition.builder("price", DataType.decimal(10, 2))
                        .build())
                .column(ColumnDefinitionBuilder.date("made").build())
                .column(ColumnDefinition.builder("details", DataType.of(StandardDataType.JSON))
                        .build())
                .primaryKey(new PrimaryKeyDefinition("id"))
                .build());
    }

    private static CreateTableStatement createQuantities(String table) {
        return new CreateTableStatement(TableDefinition.builder()
                .name(table)
                .column(ColumnDefinitionBuilder.integer("product_id").build())
                .column(ColumnDefinitionBuilder.integer("quantity").build())
                .build());
    }
}
