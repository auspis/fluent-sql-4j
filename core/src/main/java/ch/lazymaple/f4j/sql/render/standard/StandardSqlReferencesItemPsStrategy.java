package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.REFERENCES;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ReferencesItem;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ReferencesItemPsStrategy;

public class StandardSqlReferencesItemPsStrategy implements ReferencesItemPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ReferencesItem item, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(REFERENCES)
                .name(item.table())
                .syntax(SPACE)
                .syntax(OPEN)
                .names(item.columns())
                .syntax(CLOSE)
                .build();
    }
}
