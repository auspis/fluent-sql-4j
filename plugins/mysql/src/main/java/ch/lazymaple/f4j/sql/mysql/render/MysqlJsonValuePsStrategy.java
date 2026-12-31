package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.JSON_EXTRACT;
import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.JSON_UNQUOTE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlJsonValuePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.JsonValuePsStrategy;

/**
 * Writes a {@link JsonValue} for MySQL: {@code JSON_UNQUOTE(JSON_EXTRACT(doc, ?))}, or
 * {@code JSON_VALUE(doc, ? RETURNING CHAR DEFAULT 'none' ON EMPTY)} when it has options.
 * <p>
 * {@code JSON_VALUE} needs MySQL 8.0.21. The type has to be one that MySQL takes there, such as {@code CHAR},
 * {@code DECIMAL} or {@code SIGNED}, and not {@code VARCHAR} or {@code INTEGER}.
 *
 * @see <a href="https://dev.mysql.com/doc/refman/8.0/en/json-search-functions.html#function_json-value">MySQL JSON_VALUE</a>
 */
public class MysqlJsonValuePsStrategy implements JsonValuePsStrategy {

    private final JsonValuePsStrategy standardStrategy = new StandardSqlJsonValuePsStrategy();

    @Override
    public PreparedStatementSpec handle(
            JsonValue jsonValue, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return hasOptions(jsonValue)
                ? standardStrategy.handle(withType(jsonValue), astToPsSpecVisitor, ctx)
                : astToPsSpecVisitor
                        .spec()
                        .syntax(JSON_UNQUOTE)
                        .syntax(JSON_EXTRACT)
                        .append(jsonValue.jsonDocument().accept(astToPsSpecVisitor, ctx))
                        .syntax(COMMA)
                        .append(jsonValue.path().accept(astToPsSpecVisitor, ctx))
                        .syntax(CLOSE)
                        .syntax(CLOSE)
                        .build();
    }

    private static boolean hasOptions(JsonValue jsonValue) {
        return jsonValue.returningType() != null
                || jsonValue.onEmptyBehavior().kind() != BehaviorKind.NONE
                || jsonValue.onErrorBehavior() != BehaviorKind.NONE;
    }

    // without a type, MySQL gives NULL for a text of more than 512 characters
    private static JsonValue withType(JsonValue jsonValue) {
        return jsonValue.returningType() != null
                ? jsonValue
                : new JsonValue(
                        jsonValue.jsonDocument(),
                        jsonValue.path(),
                        DataType.of(StandardDataType.CHAR),
                        jsonValue.onEmptyBehavior(),
                        jsonValue.onErrorBehavior());
    }
}
