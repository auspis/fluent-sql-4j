package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IntervalPsStrategy;

public class StandardSqlIntervalPsStrategy implements IntervalPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Interval interval, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        var valueResult = interval.value().accept(astToPsSpecVisitor, ctx);
        String unitName = interval.unit().name();

        String sql = String.format("INTERVAL %s %s", valueResult.sql(), unitName);
        return new PreparedStatementSpec(sql, valueResult.parameters());
    }
}
