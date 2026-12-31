package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.EQUALS;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SET;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.UPDATE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.WHERE;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.UpdateStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UpdateStatementPsStrategy;

public class StandardSqlUpdateStatementPsStrategy implements UpdateStatementPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            UpdateStatement stmt, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        List<PreparedStatementSpec> updateItems = stmt.set().stream()
                .map(item -> astToPsSpecVisitor
                        .spec()
                        .append(item.column().accept(astToPsSpecVisitor, ctx))
                        .syntax(EQUALS)
                        .append(item.value().accept(astToPsSpecVisitor, ctx))
                        .build())
                .toList();
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(UPDATE)
                .append(stmt.table().accept(astToPsSpecVisitor, ctx))
                .syntax(SET)
                .join(COMMA, updateItems);
        if (stmt.where() != null) {
            PreparedStatementSpec whereSpec = stmt.where().accept(astToPsSpecVisitor, ctx);
            if (!whereSpec.isEmpty()) {
                spec.syntax(WHERE).append(whereSpec);
            }
        }
        return spec.build();
    }
}
