package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.NullScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.Substring;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SubstringPsStrategy;

public class StandardSqlSubstringPsStrategy implements SubstringPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Substring substring, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec expressionResult = substring.expression().accept(astToPsSpecVisitor, ctx);
        PreparedStatementSpec startPositionResult = substring.startPosition().accept(astToPsSpecVisitor, ctx);

        List<Object> parameters = new ArrayList<>(expressionResult.parameters());
        parameters.addAll(startPositionResult.parameters());

        String sql;
        // Check if length is specified (not null)
        if (substring.length() instanceof NullScalarExpression) {
            // SUBSTRING with only expression and start position
            sql = String.format("SUBSTRING(%s, %s)", expressionResult.sql(), startPositionResult.sql());
        } else {
            // SUBSTRING with expression, start position and length
            PreparedStatementSpec lengthResult = substring.length().accept(astToPsSpecVisitor, ctx);
            parameters.addAll(lengthResult.parameters());
            sql = String.format(
                    "SUBSTRING(%s, %s, %s)", expressionResult.sql(), startPositionResult.sql(), lengthResult.sql());
        }

        return new PreparedStatementSpec(sql, parameters);
    }
}
