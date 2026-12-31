package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.DeleteStatement;
import ch.lazymaple.f4j.sql.ast.expression.TableExpression;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DeleteStatementPsStrategy;

public class StandardSqlDeleteStatementPsStrategy implements DeleteStatementPsStrategy {
    @Override
    public PreparedStatementSpec handle(DeleteStatement stmt, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        TableExpression table = stmt.table();
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();

        // Use renderer to properly escape table name
        PreparedStatementSpec tableDto = table.accept(renderer, ctx);
        sql.append("DELETE FROM ").append(tableDto.sql());
        params.addAll(tableDto.parameters());

        Where where = stmt.where();
        if (where != null
                && where.condition() != null
                && !(where.condition() instanceof ch.lazymaple.f4j.sql.ast.predicate.NullPredicate)) {
            PreparedStatementSpec whereDto = where.accept(renderer, ctx);
            sql.append(" WHERE ").append(whereDto.sql());
            params.addAll(whereDto.parameters());
        }
        return new PreparedStatementSpec(sql.toString(), params);
    }
}
