package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.TablePsStrategy;

public class StandardSqlTablePsStrategy implements TablePsStrategy {
    @Override
    public PreparedStatementSpec handle(
            TableIdentifier table, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        AstToPreparedStatementSpecVisitor astToPsSpecVisitor = (AstToPreparedStatementSpecVisitor) renderer;
        String sql = astToPsSpecVisitor.getEscapeStrategy().apply(table.name());
        String alias = table.alias() != null ? table.alias().name() : null;
        if (alias != null && !alias.isBlank()) {
            sql += " AS " + astToPsSpecVisitor.getEscapeStrategy().apply(alias);
        }
        return new PreparedStatementSpec(sql, List.of());
    }
}
