package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.FROM;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.GROUP_BY;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.HAVING;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ORDER_BY;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SELECT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.WHERE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SelectStatementPsStrategy;

public class StandardSqlSelectStatementPsStrategy implements SelectStatementPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            SelectStatement stmt, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        PreparedStatementSpec.Builder spec = renderer.spec()
                .syntax(SELECT)
                .append(stmt.select().accept(renderer, ctx))
                .syntax(FROM)
                .append(stmt.from().accept(renderer, ctx));

        SelectClauseHelper clauseHelper = new SelectClauseHelper(stmt);
        if (clauseHelper.hasWhereClause()) {
            clauseHelper.appendOptionalClause(spec, WHERE, stmt.where().accept(renderer, ctx));
        }
        if (clauseHelper.hasGroupByClause()) {
            clauseHelper.appendOptionalClause(spec, GROUP_BY, stmt.groupBy().accept(renderer, ctx));
        }
        if (clauseHelper.hasHavingClause()) {
            clauseHelper.appendOptionalClause(spec, HAVING, stmt.having().accept(renderer, ctx));
        }
        if (clauseHelper.hasOrderByClause()) {
            clauseHelper.appendOptionalClause(spec, ORDER_BY, stmt.orderBy().accept(renderer, ctx));
        }
        if (clauseHelper.hasPaginationClause()) {
            clauseHelper.appendOptionalClause(spec, SPACE, stmt.fetch().accept(renderer, ctx));
        }
        return spec.build();
    }
}
