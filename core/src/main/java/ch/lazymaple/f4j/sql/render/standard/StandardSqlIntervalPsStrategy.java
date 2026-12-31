package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INTERVAL;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IntervalPsStrategy;

public class StandardSqlIntervalPsStrategy implements IntervalPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Interval interval, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(INTERVAL)
                .append(interval.value().accept(astToPsSpecVisitor, ctx))
                .syntax(SPACE)
                .syntax(interval.unit())
                .build();
    }
}
