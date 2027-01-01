package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.ast.function.Interval.IntervalUnit;
import ch.lazymaple.f4j.sql.mysql.MysqlAstToPreparedStatementSpecVisitorFactory;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlIntervalPsStrategyTest {

    @Test
    void handle() {
        final Interval interval = new Interval(Literal.of(30), IntervalUnit.DAY);
        final AstToPreparedStatementSpecVisitor visitor = MysqlAstToPreparedStatementSpecVisitorFactory.create();
        final MysqlIntervalPsStrategy strategy = new MysqlIntervalPsStrategy();

        final PreparedStatementSpec result = strategy.handle(interval, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("INTERVAL ? DAY");
        assertThat(result.parameters()).containsExactly(30);
    }
}
