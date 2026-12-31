package ch.lazymaple.f4j.sql.render.standard;

import java.util.Collections;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ReferencesItem;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ReferencesItemPsStrategy;

public class StandardSqlReferencesItemPsStrategy implements ReferencesItemPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ReferencesItem item, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        IdentifierQuoting identifierQuoting = astToPsSpecVisitor.getIdentifierQuoting();

        String sql = String.format(
                "REFERENCES %s (%s)",
                identifierQuoting.quote(item.table()),
                item.columns().stream().map(identifierQuoting::quote).collect(Collectors.joining(", ")));

        return new PreparedStatementSpec(sql, Collections.emptyList());
    }
}
