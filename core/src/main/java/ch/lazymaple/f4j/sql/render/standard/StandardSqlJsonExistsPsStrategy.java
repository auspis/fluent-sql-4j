package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.JSON_EXISTS;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ON_ERROR;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonExists;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonExistsPsStrategy;

public class StandardSqlJsonExistsPsStrategy implements JsonExistsPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            JsonExists jsonExists, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(JSON_EXISTS)
                .append(jsonExists.jsonDocument().accept(astToPsSpecVisitor, ctx))
                .syntax(COMMA)
                .append(jsonExists.path().accept(astToPsSpecVisitor, ctx));
        if (jsonExists.onErrorBehavior() != BehaviorKind.NONE) {
            spec.syntax(SPACE).syntax(jsonExists.onErrorBehavior()).syntax(ON_ERROR);
        }
        return spec.syntax(CLOSE).build();
    }
}
