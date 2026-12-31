package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.JSON_QUERY;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ON_EMPTY;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ON_ERROR;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.RETURNING;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.ast.function.WrapperBehavior;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonQueryPsStrategy;

public class StandardSqlJsonQueryPsStrategy implements JsonQueryPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            JsonQuery jsonQuery, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(JSON_QUERY)
                .append(jsonQuery.jsonDocument().accept(astToPsSpecVisitor, ctx))
                .syntax(COMMA)
                .append(jsonQuery.path().accept(astToPsSpecVisitor, ctx));
        if (jsonQuery.returningType() != null) {
            spec.syntax(RETURNING).append(jsonQuery.returningType().accept(astToPsSpecVisitor, ctx));
        }
        if (jsonQuery.wrapperBehavior() != WrapperBehavior.NONE) {
            spec.syntax(SPACE).syntax(jsonQuery.wrapperBehavior());
        }
        OnEmptyBehavior onEmptyBehavior = jsonQuery.onEmptyBehavior();
        if (onEmptyBehavior.kind() != BehaviorKind.NONE) {
            spec.syntax(SPACE).syntax(onEmptyBehavior.kind());
            if (onEmptyBehavior.kind() == BehaviorKind.DEFAULT && onEmptyBehavior.defaultValue() != null) {
                // written in the SQL, since a database takes no placeholder here
                spec.syntax(SPACE).literal(onEmptyBehavior.defaultValue());
            }
            spec.syntax(ON_EMPTY);
        }
        if (jsonQuery.onErrorBehavior() != BehaviorKind.NONE) {
            spec.syntax(SPACE).syntax(jsonQuery.onErrorBehavior()).syntax(ON_ERROR);
        }
        return spec.syntax(CLOSE).build();
    }
}
