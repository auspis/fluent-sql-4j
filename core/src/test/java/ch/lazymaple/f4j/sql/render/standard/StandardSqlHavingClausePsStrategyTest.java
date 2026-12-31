package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.query.Having;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlHavingClausePsStrategyTest {

    private StandardSqlHavingClausePsStrategy strategy;
    private AstToPreparedStatementSpecVisitor visitor;
    private AstContext ctx;

    @BeforeEach
    void setUp() {
        strategy = new StandardSqlHavingClausePsStrategy();
        visitor = new AstToPreparedStatementSpecVisitor();
        ctx = new AstContext();
    }

    @Test
    void nullCondition() {
        Having having = Having.nullObject();

        PreparedStatementSpec result = strategy.handle(having, visitor, ctx);

        assertThat(result.sql()).isEmpty();
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void nullPredicate() {
        Having having = Having.of(new NullPredicate());

        PreparedStatementSpec result = strategy.handle(having, visitor, ctx);

        assertThat(result.sql()).isEmpty();
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void simpleComparison() {
        Having having = Having.of(Comparison.gt(AggregateCall.count(ColumnReference.of("User", "id")), Literal.of(1)));

        PreparedStatementSpec result = strategy.handle(having, visitor, ctx);

        assertThat(result.sql()).isEqualTo("COUNT(\"id\") > ?");
        assertThat(result.parameters()).containsExactly(1);
    }

    @Test
    void aggregateComparison() {
        Having having =
                Having.of(Comparison.gte(AggregateCall.sum(ColumnReference.of("Order", "amount")), Literal.of(1000)));

        PreparedStatementSpec result = strategy.handle(having, visitor, ctx);

        assertThat(result.sql()).isEqualTo("SUM(\"amount\") >= ?");
        assertThat(result.parameters()).containsExactly(1000);
    }

    @Test
    void averageComparison() {
        Having having =
                Having.of(Comparison.lt(AggregateCall.avg(ColumnReference.of("Product", "price")), Literal.of(50.0)));

        PreparedStatementSpec result = strategy.handle(having, visitor, ctx);

        assertThat(result.sql()).isEqualTo("AVG(\"price\") < ?");
        assertThat(result.parameters()).containsExactly(50.0);
    }
}
