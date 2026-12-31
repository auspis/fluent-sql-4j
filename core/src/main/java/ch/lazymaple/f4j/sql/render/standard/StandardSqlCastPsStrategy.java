package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CastPsStrategy;

public class StandardSqlCastPsStrategy implements CastPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Cast cast, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        // Visit the inner expression to get its SQL and parameters
        PreparedStatementSpec expressionDto = cast.expression().accept(astToPsSpecVisitor, ctx);

        // Build the CAST SQL syntax
        String sql = "CAST(" + expressionDto.sql() + " AS "
                + cast.dataType().accept(astToPsSpecVisitor, ctx).sql() + ")";

        // Return the parameters from the inner expression
        return new PreparedStatementSpec(sql, expressionDto.parameters());
    }
}
