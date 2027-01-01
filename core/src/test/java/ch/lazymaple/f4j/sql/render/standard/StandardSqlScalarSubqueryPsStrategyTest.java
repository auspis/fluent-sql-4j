package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarSubquery;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.query.AggregateCallProjection;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ScalarSubqueryPsStrategy;

class StandardSqlScalarSubqueryPsStrategyTest {

    private final ScalarSubqueryPsStrategy strategy = new StandardSqlScalarSubqueryPsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();
    private final AstContext ctx = new AstContext();

    @Test
    void scalarSubqueryWithSimpleSelect() {
        SelectStatement innerSelect = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("users", "name"))))
                .from(From.of(new TableIdentifier("users")))
                .build();

        ScalarSubquery subquery =
                ScalarSubquery.builder().tableExpression(innerSelect).build();

        PreparedStatementSpec result = strategy.handle(subquery, specFactory, ctx);

        assertThat(result.sql()).startsWith("(");
        assertThat(result.sql()).endsWith(")");
        assertThat(result.sql()).contains("SELECT");
        assertThat(result.sql()).contains("users");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void scalarSubqueryWithParameters() {
        SelectStatement innerSelect = SelectStatement.builder()
                .select(Select.of(new AggregateCallProjection(AggregateCall.countStar())))
                .from(From.of(new TableIdentifier("orders")))
                .where(Where.of(Comparison.eq(ColumnReference.of("orders", "status"), Literal.of("active"))))
                .build();

        ScalarSubquery subquery =
                ScalarSubquery.builder().tableExpression(innerSelect).build();

        PreparedStatementSpec result = strategy.handle(subquery, specFactory, ctx);

        assertThat(result.sql()).startsWith("(");
        assertThat(result.sql()).endsWith(")");
        assertThat(result.sql()).contains("SELECT COUNT(*)");
        assertThat(result.sql()).contains("WHERE");
        assertThat(result.parameters()).containsExactly("active");
    }

    @Test
    void scalarSubqueryWrappingBehavior() {
        SelectStatement innerSelect = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(Literal.of(42))))
                .build();

        ScalarSubquery subquery =
                ScalarSubquery.builder().tableExpression(innerSelect).build();

        PreparedStatementSpec result = strategy.handle(subquery, specFactory, ctx);

        assertThat(result.sql()).contains("(SELECT ?");
        assertThat(result.sql()).endsWith(")");
        assertThat(result.parameters()).containsExactly(42);
    }

    @Test
    void handle_columnsShouldNameTheirTable() {
        final ScalarSubquery subquery = new ScalarSubquery(SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("orders", "total"))))
                .from(From.of(new TableIdentifier("orders")))
                .where(Where.of(Comparison.eq(ColumnReference.of("orders", "id"), ColumnReference.of("users", "id"))))
                .build());

        final PreparedStatementSpec result = strategy.handle(subquery, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("""
                (SELECT "orders"."total" FROM "orders" WHERE "orders"."id" = "users"."id")\
                """);
    }
}
