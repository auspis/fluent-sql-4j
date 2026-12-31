package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.query.Projection;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SelectClausePsStrategy;

class StandardSqlSelectClausePsStrategyTest {
    @Test
    void star() {
        SelectClausePsStrategy strategy = new StandardSqlSelectClausePsStrategy();
        Select select = Select.of();
        PreparedStatementSpec result =
                strategy.handle(select, new AstToPreparedStatementSpecVisitor(), new AstContext());
        assertThat(result.sql()).isEqualTo("*");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void singleProjection() {
        SelectClausePsStrategy strategy = new StandardSqlSelectClausePsStrategy();
        Projection proj = new ScalarExpressionProjection(Literal.of(42));
        Select select = Select.of(proj);
        PreparedStatementSpec result =
                strategy.handle(select, new AstToPreparedStatementSpecVisitor(), new AstContext());
        assertThat(result.sql()).isEqualTo("?");
        assertThat(result.parameters()).containsExactly(42);
    }

    @Test
    void multipleProjections() {
        SelectClausePsStrategy strategy = new StandardSqlSelectClausePsStrategy();
        Projection p1 = new ScalarExpressionProjection(Literal.of(1));
        Projection p2 = new ScalarExpressionProjection(Literal.of(2));
        Select select = Select.of(p1, p2);
        PreparedStatementSpec result =
                strategy.handle(select, new AstToPreparedStatementSpecVisitor(), new AstContext());
        assertThat(result.sql()).isEqualTo("?, ?");
        assertThat(result.parameters()).containsExactly(1, 2);
    }
}
