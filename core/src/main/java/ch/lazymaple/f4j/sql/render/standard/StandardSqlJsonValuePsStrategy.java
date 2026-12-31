package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.JSON_VALUE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ON_EMPTY;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ON_ERROR;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.RETURNING;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonValuePsStrategy;

public class StandardSqlJsonValuePsStrategy implements JsonValuePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            JsonValue jsonValue, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(JSON_VALUE)
                .append(jsonValue.jsonDocument().accept(astToPsSpecVisitor, ctx))
                .syntax(COMMA)
                .append(jsonValue.path().accept(astToPsSpecVisitor, ctx));
        if (jsonValue.returningType() != null) {
            spec.syntax(RETURNING).append(jsonValue.returningType().accept(astToPsSpecVisitor, ctx));
        }
        OnEmptyBehavior onEmptyBehavior = jsonValue.onEmptyBehavior();
        if (onEmptyBehavior.kind() != BehaviorKind.NONE) {
            spec.syntax(SPACE).syntax(onEmptyBehavior.kind());
            if (onEmptyBehavior.kind() == BehaviorKind.DEFAULT && onEmptyBehavior.defaultValue() != null) {
                // written in the SQL, since a database takes no placeholder here
                spec.syntax(SPACE).literal(onEmptyBehavior.defaultValue());
            }
            spec.syntax(ON_EMPTY);
        }
        if (jsonValue.onErrorBehavior() != BehaviorKind.NONE) {
            spec.syntax(SPACE).syntax(jsonValue.onErrorBehavior()).syntax(ON_ERROR);
        }
        return spec.syntax(CLOSE).build();
    }
}
