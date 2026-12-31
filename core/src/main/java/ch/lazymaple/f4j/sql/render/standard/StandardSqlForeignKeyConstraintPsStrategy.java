package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.ForeignKeyConstraintDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ForeignKeyConstraintPsStrategy;

public class StandardSqlForeignKeyConstraintPsStrategy implements ForeignKeyConstraintPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ForeignKeyConstraintDefinition constraint,
            AstToPreparedStatementSpecVisitor astToPsSpecVisitor,
            AstContext ctx) {
        // Foreign key constraints are static DDL elements without parameters
        // Inline rendering logic from StandardSqlForeignKeyConstraintRenderStrategy
        String columns = constraint.columns().stream()
                .map(c -> astToPsSpecVisitor.getIdentifierQuoting().quote(c))
                .collect(java.util.stream.Collectors.joining(", "));
        PreparedStatementSpec referencesDto = constraint.references().accept(astToPsSpecVisitor, ctx);
        String sql = String.format("FOREIGN KEY (%s) %s", columns, referencesDto.sql());
        return new PreparedStatementSpec(sql, referencesDto.parameters());
    }
}
