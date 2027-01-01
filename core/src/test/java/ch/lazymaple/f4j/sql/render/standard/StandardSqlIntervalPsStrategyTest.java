package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlIntervalPsStrategyTest {

    @Test
    void handlesIntervalWithLiteral() {
        var strategy = new StandardSqlIntervalPsStrategy();
        var interval = new Interval(Literal.of(30), Interval.IntervalUnit.DAY);
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(interval, visitor, ctx);

        assertThat(result.sql()).isEqualTo("CAST(? AS INTEGER) * INTERVAL '1' DAY");
        assertThat(result.parameters()).containsExactly(30);
    }
}
