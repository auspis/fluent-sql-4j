package ch.lazymaple.f4j.sql.render.standard;

import java.util.Collections;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ReferencesItem;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.EscapeStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ReferencesItemPsStrategy;

public class StandardSqlReferencesItemPsStrategy implements ReferencesItemPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ReferencesItem item, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        EscapeStrategy escapeStrategy = astToPsSpecVisitor.getEscapeStrategy();

        String sql = String.format(
                "REFERENCES %s (%s)",
                escapeStrategy.apply(item.table()),
                item.columns().stream().map(escapeStrategy::apply).collect(Collectors.joining(", ")));

        return new PreparedStatementSpec(sql, Collections.emptyList());
    }
}
