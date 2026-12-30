package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Substring;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface SubstringPsStrategy {
    PreparedStatementSpec handle(
            Substring substring, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx);
}
