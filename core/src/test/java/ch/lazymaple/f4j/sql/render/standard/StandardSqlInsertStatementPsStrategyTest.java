package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Expression;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlInsertStatementPsStrategyTest {

    private StandardSqlInsertStatementPsStrategy strategy;
    private AstToPreparedStatementSpecVisitor visitor;
    private AstContext ctx;

    @BeforeEach
    void setUp() {
        strategy = new StandardSqlInsertStatementPsStrategy();
        visitor = new AstToPreparedStatementSpecVisitor();
        ctx = new AstContext();
    }

    @Test
    void insertWithDefaultValues() {
        TableIdentifier table = new TableIdentifier("User");
        DefaultValues defaultValues = new DefaultValues();
        InsertStatement stmt =
                InsertStatement.builder().table(table).data(defaultValues).build();

        PreparedStatementSpec result = strategy.handle(stmt, visitor, ctx);

        assertThat(result.sql()).isEqualTo("INSERT INTO \"User\" DEFAULT VALUES");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void insertWithSingleColumn() {
        TableIdentifier table = new TableIdentifier("User");
        List<ColumnReference> columns = List.of(ColumnReference.of("User", "name"));
        List<Expression> values = List.of(Literal.of("John"));
        InsertValues insertValues = new InsertValues(values);

        InsertStatement stmt = InsertStatement.builder()
                .table(table)
                .columns(columns)
                .data(insertValues)
                .build();

        PreparedStatementSpec result = strategy.handle(stmt, visitor, ctx);

        assertThat(result.sql()).isEqualTo("INSERT INTO \"User\" (\"name\") VALUES (?)");
        assertThat(result.parameters()).containsExactly("John");
    }

    @Test
    void insertWitthMultipleColumns() {
        TableIdentifier table = new TableIdentifier("User");
        List<ColumnReference> columns = List.of(
                ColumnReference.of("User", "id"),
                ColumnReference.of("User", "name"),
                ColumnReference.of("User", "email"));
        List<Expression> values = List.of(Literal.of(1), Literal.of("John"), Literal.of("john@example.com"));
        InsertValues insertValues = new InsertValues(values);

        InsertStatement stmt = InsertStatement.builder()
                .table(table)
                .columns(columns)
                .data(insertValues)
                .build();

        PreparedStatementSpec result = strategy.handle(stmt, visitor, ctx);

        assertThat(result.sql()).isEqualTo("INSERT INTO \"User\" (\"id\", \"name\", \"email\") VALUES (?, ?, ?)");
        assertThat(result.parameters()).containsExactly(1, "John", "john@example.com");
    }

    @Test
    void insertWithMixedTypes() {
        TableIdentifier table = new TableIdentifier("Product");
        List<ColumnReference> columns = List.of(
                ColumnReference.of("Product", "id"),
                ColumnReference.of("Product", "name"),
                ColumnReference.of("Product", "price"),
                ColumnReference.of("Product", "active"));
        List<Expression> values = List.of(Literal.of(123), Literal.of("Widget"), Literal.of(29.99), Literal.of(true));
        InsertValues insertValues = new InsertValues(values);

        InsertStatement stmt = InsertStatement.builder()
                .table(table)
                .columns(columns)
                .data(insertValues)
                .build();

        PreparedStatementSpec result = strategy.handle(stmt, visitor, ctx);

        assertThat(result.sql())
                .isEqualTo("INSERT INTO \"Product\" (\"id\", \"name\", \"price\", \"active\") VALUES (?, ?, ?, ?)");
        assertThat(result.parameters()).containsExactly(123, "Widget", 29.99, true);
    }

    @Test
    void insertWithTableNameSpecialCharacters() {
        TableIdentifier table = new TableIdentifier("order_items");
        List<ColumnReference> columns = List.of(ColumnReference.of("order_items", "item_id"));
        List<Expression> values = List.of(Literal.of(42));
        InsertValues insertValues = new InsertValues(values);

        InsertStatement stmt = InsertStatement.builder()
                .table(table)
                .columns(columns)
                .data(insertValues)
                .build();

        PreparedStatementSpec result = strategy.handle(stmt, visitor, ctx);

        assertThat(result.sql()).isEqualTo("INSERT INTO \"order_items\" (\"item_id\") VALUES (?)");
        assertThat(result.parameters()).containsExactly(42);
    }

    @Test
    void handle_query() {
        final InsertSource insertSource = new InsertSource(SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("Customer", "name"))))
                .from(From.fromTable("Customer"))
                .build());
        final InsertStatement insertStatement = new InsertStatement(
                new TableIdentifier("User"), List.of(ColumnReference.of("User", "name")), insertSource);

        final PreparedStatementSpec result = strategy.handle(insertStatement, visitor, ctx);

        assertThat(result.sql()).isEqualTo("""
                INSERT INTO "User" ("name") SELECT "Customer"."name" FROM "Customer"\
                """);
    }
}
