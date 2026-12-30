package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface LiteralPsStrategy {
    PreparedStatementSpec handle(Literal<?> literal, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
