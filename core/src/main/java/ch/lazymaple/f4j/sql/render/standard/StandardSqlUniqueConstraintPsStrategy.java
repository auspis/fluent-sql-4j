package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.UniqueConstraintDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UniqueConstraintPsStrategy;
import java.util.List;

public class StandardSqlUniqueConstraintPsStrategy implements UniqueConstraintPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            UniqueConstraintDefinition constraint,
            AstToPreparedStatementSpecVisitor astToPsSpecVisitor,
            AstContext ctx) {
        // Unique constraints are static DDL elements without parameters
        // Inline rendering logic from StandardSqlUniqueConstraintRenderStrategy
        String columns = constraint.columns().stream()
                .map(c -> astToPsSpecVisitor.getEscapeStrategy().apply(c))
                .collect(java.util.stream.Collectors.joining(", "));
        String sql = String.format("UNIQUE (%s)", columns);
        return new PreparedStatementSpec(sql, List.of());
    }
}
