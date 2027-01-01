package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ScalarSubquery;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ScalarSubqueryPsStrategy;

public class StandardSqlScalarSubqueryPsStrategy implements ScalarSubqueryPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ScalarSubquery subquery, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(OPEN)
                .append(subquery.tableExpression()
                        .accept(astToPsSpecVisitor, ctx.withFeatures(AstContext.Feature.SUBQUERY)))
                .syntax(CLOSE)
                .build();
    }
}
