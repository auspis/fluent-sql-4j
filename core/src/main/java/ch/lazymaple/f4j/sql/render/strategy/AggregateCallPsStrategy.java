package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface AggregateCallPsStrategy {
    PreparedStatementSpec handle(AggregateCall aggregateCall, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
