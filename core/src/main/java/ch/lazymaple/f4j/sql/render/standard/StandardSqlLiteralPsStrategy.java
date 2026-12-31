package ch.lazymaple.f4j.sql.render.standard;

import java.util.Arrays;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.LiteralPsStrategy;

public class StandardSqlLiteralPsStrategy implements LiteralPsStrategy {
    @Override
    public PreparedStatementSpec handle(Literal<?> literal, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        // In DDL context, render literals inline instead of as placeholders
        if (ctx.hasFeature(AstContext.Feature.DDL)) {
            return new PreparedStatementSpec(formatLiteralValue(literal.value()), List.of());
        }
        return new PreparedStatementSpec("?", Arrays.asList(literal.value()));
    }

    private String formatLiteralValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof String) {
            return "'" + value.toString().replace("'", "''") + "'";
        }
        return value.toString();
    }
}
