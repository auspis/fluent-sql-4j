package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface AggregateCallPsStrategy {
    PreparedStatementSpec handle(
            AggregateCall aggregateCall, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
