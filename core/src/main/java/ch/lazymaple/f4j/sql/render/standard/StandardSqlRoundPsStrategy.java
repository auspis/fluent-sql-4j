package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.NullScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.Round;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.RoundPsStrategy;

public class StandardSqlRoundPsStrategy implements RoundPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Round round, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec numericResult = round.numericExpression().accept(astToPsSpecVisitor, ctx);

        List<Object> parameters = new ArrayList<>(numericResult.parameters());
        String sql;

        // Check if decimalPlaces is specified (not null)
        if (round.decimalPlaces() instanceof NullScalarExpression) {
            // ROUND with only one parameter
            sql = String.format("ROUND(%s)", numericResult.sql());
        } else {
            // ROUND with two parameters
            PreparedStatementSpec decimalPlacesResult = round.decimalPlaces().accept(astToPsSpecVisitor, ctx);
            parameters.addAll(decimalPlacesResult.parameters());
            sql = String.format("ROUND(%s, %s)", numericResult.sql(), decimalPlacesResult.sql());
        }

        return new PreparedStatementSpec(sql, parameters);
    }
}
