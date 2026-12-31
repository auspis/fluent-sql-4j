package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.JSON_EXTRACT;
import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.JSON_UNQUOTE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonValuePsStrategy;

/**
 * MySQL-specific implementation of JsonValuePsStrategy.
 * <p>
 * MySQL does not support the SQL:2016 standard JSON_VALUE function.
 * Instead, it uses JSON_EXTRACT to extract values, wrapped in JSON_UNQUOTE
 * to remove JSON quotes from scalar values.
 * <p>
 * <b>Standard SQL:2016:</b>
 * <pre>{@code
 * JSON_VALUE(doc, '$.path')
 * }</pre>
 * <p>
 * <b>MySQL 8.0 equivalent:</b>
 * <pre>{@code
 * JSON_UNQUOTE(JSON_EXTRACT(doc, '$.path'))
 * }</pre>
 * <p>
 * JSON_EXTRACT returns the value with JSON formatting (e.g., "string" with quotes),
 * so JSON_UNQUOTE is needed to get the raw scalar value.
 * <p>
 * <b>Limitations:</b>
 * <ul>
 *   <li>MySQL does not support RETURNING data_type - this is ignored</li>
 *   <li>MySQL does not support ON EMPTY behavior - this is ignored</li>
 *   <li>MySQL does not support ON ERROR behavior - this is ignored</li>
 *   <li>Type conversion must be done with CAST if needed</li>
 * </ul>
 *
 * @see <a href="https://dev.mysql.com/doc/refman/8.0/en/json-search-functions.html#function_json-extract">MySQL JSON_EXTRACT</a>
 * @see <a href="https://dev.mysql.com/doc/refman/8.0/en/json-modification-functions.html#function_json-unquote">MySQL JSON_UNQUOTE</a>
 */
public class MysqlJsonValuePsStrategy implements JsonValuePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            JsonValue jsonValue, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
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
}
