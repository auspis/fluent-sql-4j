package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.ExtractDatePart;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ExtractDatePartPsStrategy;

public class StandardSqlExtractDatePartPsStrategy implements ExtractDatePartPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ExtractDatePart extractDatePart, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        var dateExpressionResult = extractDatePart.dateExpression().accept(astToPsSpecVisitor, ctx);
        String functionName = extractDatePart.functionName().name();

        String sql = String.format("EXTRACT(%s FROM %s)", functionName, dateExpressionResult.sql());
        return new PreparedStatementSpec(sql, dateExpressionResult.parameters());
    }
}
