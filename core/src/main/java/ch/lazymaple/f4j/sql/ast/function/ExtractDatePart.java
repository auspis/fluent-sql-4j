package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record ExtractDatePart(FunctionName functionName, ScalarExpression dateExpression) implements FunctionCall {

    public enum FunctionName implements SqlSyntax {
        YEAR,
        MONTH,
        DAY;

        @Override
        public String sql() {
            return name();
        }
    }

    public static ExtractDatePart year(ScalarExpression dateExpression) {
        return new ExtractDatePart(FunctionName.YEAR, dateExpression);
    }

    public static ExtractDatePart month(ScalarExpression dateExpression) {
        return new ExtractDatePart(FunctionName.MONTH, dateExpression);
    }

    public static ExtractDatePart day(ScalarExpression dateExpression) {
        return new ExtractDatePart(FunctionName.DAY, dateExpression);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
