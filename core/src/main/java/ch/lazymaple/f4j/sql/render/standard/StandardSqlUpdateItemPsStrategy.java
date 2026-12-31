package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.EQUALS;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UpdateItemPsStrategy;

public class StandardSqlUpdateItemPsStrategy implements UpdateItemPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            UpdateItem item, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .append(item.column().accept(astToPsSpecVisitor, ctx))
                .syntax(EQUALS)
                .append(item.value().accept(astToPsSpecVisitor, ctx))
                .build();
    }
}
