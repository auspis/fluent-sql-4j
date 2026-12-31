package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SelectStatementPsStrategy;

public class StandardSqlSelectStatementPsStrategy implements SelectStatementPsStrategy {
    @Override
    public PreparedStatementSpec handle(SelectStatement stmt, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        // SELECT clause
        PreparedStatementSpec selectResult = stmt.select().accept(renderer, ctx);
        sql.append("SELECT ").append(selectResult.sql());
        params.addAll(selectResult.parameters());

        // FROM clause
        PreparedStatementSpec fromResult = stmt.from().accept(renderer, ctx);
        sql.append(" FROM ").append(fromResult.sql());
        params.addAll(fromResult.parameters());

        // Create helper for optional clauses
        SelectClauseHelper clauseHelper = new SelectClauseHelper(stmt);

        // WHERE clause (optional)
        if (clauseHelper.hasWhereClause()) {
            PreparedStatementSpec whereResult = stmt.where().accept(renderer, ctx);
            clauseHelper.appendOptionalClause(sql, params, whereResult, "WHERE");
        }

        // GROUP BY clause (optional)
        if (clauseHelper.hasGroupByClause()) {
            PreparedStatementSpec groupByResult = stmt.groupBy().accept(renderer, ctx);
            clauseHelper.appendOptionalClause(sql, params, groupByResult, "GROUP BY");
        }

        // HAVING clause (optional, after GROUP BY)
        if (clauseHelper.hasHavingClause()) {
            PreparedStatementSpec havingResult = stmt.having().accept(renderer, ctx);
            clauseHelper.appendOptionalClause(sql, params, havingResult, "HAVING");
        }

        // ORDER BY clause (optional)
        if (clauseHelper.hasOrderByClause()) {
            PreparedStatementSpec orderByResult = stmt.orderBy().accept(renderer, ctx);
            clauseHelper.appendOptionalClause(sql, params, orderByResult, "ORDER BY");
        }

        // PAGINATION/FETCH clause (optional)
        if (clauseHelper.hasPaginationClause()) {
            PreparedStatementSpec paginationResult = stmt.fetch().accept(renderer, ctx);
            clauseHelper.appendClauseWithoutKeyword(sql, params, paginationResult);
        }

        return new PreparedStatementSpec(sql.toString(), params);
    }
}
