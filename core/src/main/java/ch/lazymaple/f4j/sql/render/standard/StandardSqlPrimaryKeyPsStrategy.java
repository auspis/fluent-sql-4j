package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.PrimaryKeyDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.PrimaryKeyPsStrategy;
import java.util.List;

public class StandardSqlPrimaryKeyPsStrategy implements PrimaryKeyPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            PrimaryKeyDefinition item, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        // Primary key constraints are static DDL elements without parameters
        // Inline rendering logic from StandardSqlPrimaryKeyRenderStrategy
        String columns = item.columns().stream()
                .map(c -> astToPsSpecVisitor.getEscapeStrategy().apply(c))
                .collect(java.util.stream.Collectors.joining(", "));
        String sql = String.format("PRIMARY KEY (%s)", columns);
        return new PreparedStatementSpec(sql, List.of());
    }
}
