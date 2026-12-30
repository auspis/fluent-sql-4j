package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Length;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.LengthPsStrategy;

public class StandardSqlLengthPsStrategy implements LengthPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Length length, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        var expressionResult = length.expression().accept(astToPsSpecVisitor, ctx);

        String sql = String.format("LENGTH(%s)", expressionResult.sql());
        return new PreparedStatementSpec(sql, expressionResult.parameters());
    }
}
