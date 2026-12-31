package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IndexDefinitionPsStrategy;

public class StandardSqlIndexDefinitionPsStrategy implements IndexDefinitionPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            IndexDefinition index, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        // Index definitions are static DDL elements without parameters
        // Inline rendering logic from StandardSqlIndexDefinitionRenderStrategy
        String sql = String.format(
                "INDEX %s (%s)",
                astToPsSpecVisitor.getIdentifierQuoting().quote(index.name()),
                index.columnNames().stream()
                        .map(astToPsSpecVisitor.getIdentifierQuoting()::quote)
                        .collect(java.util.stream.Collectors.joining(", ")));
        return new PreparedStatementSpec(sql, List.of());
    }
}
