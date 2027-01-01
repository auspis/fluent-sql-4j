package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.JSON_EXTRACT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.ast.function.WrapperBehavior;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlJsonValuePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.JsonQueryPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.JsonValuePsStrategy;

/**
 * Writes a {@link JsonQuery} for MySQL, which has no {@code JSON_QUERY}: {@code JSON_EXTRACT(doc, ?)}, or
 * {@code JSON_VALUE(doc, ? RETURNING JSON DEFAULT '[]' ON EMPTY)} when it has options.
 * <p>
 * {@code JSON_VALUE} needs MySQL 8.0.21, and has no wrapper: a query that asks for one is refused. For a path that finds
 * more than one value {@code JSON_EXTRACT} gives an array, {@code JSON_VALUE} gives {@code NULL}.
 *
 * @see <a href="https://dev.mysql.com/doc/refman/8.0/en/json-search-functions.html#function_json-value">MySQL JSON_VALUE</a>
 */
public class MysqlJsonQueryPsStrategy implements JsonQueryPsStrategy {

    private final JsonValuePsStrategy jsonValueStrategy = new StandardSqlJsonValuePsStrategy();

    @Override
    public PreparedStatementSpec handle(
            JsonQuery jsonQuery, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        requireNoWrapper(jsonQuery.wrapperBehavior());
        return hasOptions(jsonQuery)
                ? jsonValueStrategy.handle(toJsonValue(jsonQuery), astToPsSpecVisitor, ctx)
                : astToPsSpecVisitor
                        .spec()
                        .syntax(JSON_EXTRACT)
                        .append(jsonQuery.jsonDocument().accept(astToPsSpecVisitor, ctx))
                        .syntax(COMMA)
                        .append(jsonQuery.path().accept(astToPsSpecVisitor, ctx))
                        .syntax(CLOSE)
                        .build();
    }

    private static void requireNoWrapper(WrapperBehavior wrapperBehavior) {
        if (wrapperBehavior == WrapperBehavior.WITH_WRAPPER
                || wrapperBehavior == WrapperBehavior.WITH_CONDITIONAL_WRAPPER) {
            throw new IllegalArgumentException("MySQL has no array wrapper for jsonQuery: " + wrapperBehavior);
        }
    }

    private static boolean hasOptions(JsonQuery jsonQuery) {
        return jsonQuery.returningType() != null
                || jsonQuery.onEmptyBehavior().kind() != BehaviorKind.NONE
                || jsonQuery.onErrorBehavior() != BehaviorKind.NONE;
    }

    private static JsonValue toJsonValue(JsonQuery jsonQuery) {
        return new JsonValue(
                jsonQuery.jsonDocument(),
                jsonQuery.path(),
                jsonQuery.returningType() != null
                        ? MysqlCastTypeUtils.toCastType(jsonQuery.returningType())
                        : DataType.of(StandardDataType.JSON),
                jsonQuery.onEmptyBehavior(),
                jsonQuery.onErrorBehavior());
    }
}
