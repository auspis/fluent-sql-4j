package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonValuePsStrategy;

public class StandardSqlJsonValuePsStrategy implements JsonValuePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            JsonValue jsonValue, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        var documentResult = jsonValue.jsonDocument().accept(astToPsSpecVisitor, ctx);
        var pathResult = jsonValue.path().accept(astToPsSpecVisitor, ctx);

        List<Object> parameters = new ArrayList<>();
        parameters.addAll(documentResult.parameters());
        parameters.addAll(pathResult.parameters());

        StringBuilder sql = new StringBuilder("JSON_VALUE(");
        sql.append(documentResult.sql());
        sql.append(", ");
        sql.append(pathResult.sql());

        if (jsonValue.returningType() != null) {
            sql.append(" RETURNING ")
                    .append(jsonValue
                            .returningType()
                            .accept(astToPsSpecVisitor, ctx)
                            .sql());
        }

        if (jsonValue.onEmptyBehavior().kind() != BehaviorKind.NONE) {
            sql.append(" ");
            if (jsonValue.onEmptyBehavior().kind() == BehaviorKind.DEFAULT
                    && jsonValue.onEmptyBehavior().defaultValue() != null) {
                // written in the SQL, since a database takes no placeholder here
                sql.append("DEFAULT ")
                        .append(astToPsSpecVisitor
                                .getStringQuoting()
                                .quote(jsonValue.onEmptyBehavior().defaultValue()));
            } else {
                sql.append(jsonValue.onEmptyBehavior().kind().name());
            }
            sql.append(" ON EMPTY");
        }

        if (jsonValue.onErrorBehavior() != BehaviorKind.NONE) {
            sql.append(" ").append(jsonValue.onErrorBehavior().name()).append(" ON ERROR");
        }

        sql.append(")");
        return new PreparedStatementSpec(sql.toString(), parameters);
    }
}
