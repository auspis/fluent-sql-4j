package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.CheckConstraintDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface CheckConstraintPsStrategy {
    PreparedStatementSpec handle(
            CheckConstraintDefinition constraint, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx);
}
