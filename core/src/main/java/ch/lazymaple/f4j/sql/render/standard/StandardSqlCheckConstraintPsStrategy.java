package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.CheckConstraintDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CheckConstraintPsStrategy;

public class StandardSqlCheckConstraintPsStrategy implements CheckConstraintPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            CheckConstraintDefinition constraint,
            AstToPreparedStatementSpecVisitor astToPsSpecVisitor,
            AstContext ctx) {
        // Check constraints are static DDL elements without parameters
        // Inline rendering logic from StandardSqlCheckConstraintRenderStrategy
        PreparedStatementSpec exprDto = constraint.expression().accept(astToPsSpecVisitor, ctx);
        String sql = "CHECK (" + exprDto.sql() + ")";
        return new PreparedStatementSpec(sql, exprDto.parameters());
    }
}
