package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface IntervalPsStrategy {
    PreparedStatementSpec handle(
            Interval interval, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx);
}
