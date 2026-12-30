package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.DefaultConstraintDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DefaultConstraintPsStrategy;

public class StandardSqlDefaultConstraintPsStrategy implements DefaultConstraintPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            DefaultConstraintDefinition constraint,
            AstToPreparedStatementSpecVisitor astToPsSpecVisitor,
            AstContext ctx) {
        // Default constraints are static DDL elements without parameters
        // Inline rendering logic from StandardSqlDefaultConstraintRenderStrategy
        PreparedStatementSpec valueDto = constraint.value().accept(astToPsSpecVisitor, ctx);
        String sql = String.format("DEFAULT %s", valueDto.sql());
        return new PreparedStatementSpec(sql, valueDto.parameters());
    }
}
