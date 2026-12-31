package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record Trim(ScalarExpression stringExpression, TrimMode mode, ScalarExpression charactersToRemove)
        implements FunctionCall {

    public enum TrimMode implements SqlSyntax {
        BOTH,
        LEADING,
        TRAILING;

        @Override
        public String sql() {
            return name();
        }
    }

    public static Trim trim(ScalarExpression stringExpression) {
        return new Trim(stringExpression, null, null);
    }

    public static Trim trimBoth(ScalarExpression stringExpression) {
        return new Trim(stringExpression, TrimMode.BOTH, null);
    }

    public static Trim trimLeading(ScalarExpression stringExpression) {
        return new Trim(stringExpression, TrimMode.LEADING, null);
    }

    public static Trim trimTrailing(ScalarExpression stringExpression) {
        return new Trim(stringExpression, TrimMode.TRAILING, null);
    }

    public static Trim trim(ScalarExpression charactersToRemove, ScalarExpression stringExpression) {
        return new Trim(stringExpression, null, charactersToRemove);
    }

    public static Trim trimBoth(ScalarExpression charactersToRemove, ScalarExpression stringExpression) {
        return new Trim(stringExpression, TrimMode.BOTH, charactersToRemove);
    }

    public static Trim trimLeading(ScalarExpression charactersToRemove, ScalarExpression stringExpression) {
        return new Trim(stringExpression, TrimMode.LEADING, charactersToRemove);
    }

    public static Trim trimTrailing(ScalarExpression charactersToRemove, ScalarExpression stringExpression) {
        return new Trim(stringExpression, TrimMode.TRAILING, charactersToRemove);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
