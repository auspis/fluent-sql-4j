package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.WrapperBehavior;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonQueryPsStrategy;

public class StandardSqlJsonQueryPsStrategy implements JsonQueryPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            JsonQuery jsonQuery, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        var documentResult = jsonQuery.jsonDocument().accept(astToPsSpecVisitor, ctx);
        var pathResult = jsonQuery.path().accept(astToPsSpecVisitor, ctx);

        List<Object> parameters = new ArrayList<>();
        parameters.addAll(documentResult.parameters());
        parameters.addAll(pathResult.parameters());

        StringBuilder sql = new StringBuilder("JSON_QUERY(");
        sql.append(documentResult.sql());
        sql.append(", ");
        sql.append(pathResult.sql());

        if (jsonQuery.returningType() != null) {
            sql.append(" RETURNING ")
                    .append(jsonQuery
                            .returningType()
                            .accept(astToPsSpecVisitor, ctx)
                            .sql());
        }

        if (jsonQuery.wrapperBehavior() != WrapperBehavior.NONE) {
            sql.append(" ").append(jsonQuery.wrapperBehavior().name().replace("_", " "));
        }

        if (jsonQuery.onEmptyBehavior().kind() != BehaviorKind.NONE) {
            sql.append(" ");
            if (jsonQuery.onEmptyBehavior().kind() == BehaviorKind.DEFAULT
                    && jsonQuery.onEmptyBehavior().defaultValue() != null) {
                // written in the SQL, since a database takes no placeholder here
                sql.append("DEFAULT ")
                        .append(astToPsSpecVisitor
                                .getStringQuoting()
                                .quote(jsonQuery.onEmptyBehavior().defaultValue()));
            } else {
                sql.append(jsonQuery.onEmptyBehavior().kind().name());
            }
            sql.append(" ON EMPTY");
        }

        if (jsonQuery.onErrorBehavior() != BehaviorKind.NONE) {
            sql.append(" ").append(jsonQuery.onErrorBehavior().name()).append(" ON ERROR");
        }

        sql.append(")");
        return new PreparedStatementSpec(sql.toString(), parameters);
    }
}
