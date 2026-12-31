package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.expression.IntersectExpression;
import ch.lazymaple.f4j.sql.ast.expression.NullSetExpression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IntersectExpressionPsStrategy;

class StandardSqlIntersectExpressionPsStrategyTest {

    private final IntersectExpressionPsStrategy strategy = new StandardSqlIntersectExpressionPsStrategy();

    @Test
    void shouldHandleIntersectDistinct() {
        // given
        var expression = IntersectExpression.intersect(new NullSetExpression(), new NullSetExpression());
        var visitor = AstToPreparedStatementSpecVisitor.builder().build();

        // when
        PreparedStatementSpec result = strategy.handle(expression, visitor, null);

        // then
        assertThat(result.sql()).isEqualTo("(() INTERSECT ())");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void shouldHandleIntersectAll() {
        // given
        var expression = IntersectExpression.intersectAll(new NullSetExpression(), new NullSetExpression());
        var visitor = AstToPreparedStatementSpecVisitor.builder().build();

        // when
        PreparedStatementSpec result = strategy.handle(expression, visitor, null);

        // then
        assertThat(result.sql()).isEqualTo("(() INTERSECT ALL ())");
        assertThat(result.parameters()).isEmpty();
    }
}
