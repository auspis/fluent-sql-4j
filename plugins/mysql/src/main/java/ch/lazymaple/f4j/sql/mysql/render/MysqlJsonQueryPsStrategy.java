package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.JSON_EXTRACT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonQueryPsStrategy;

/**
 * MySQL-specific implementation of JsonQueryPsStrategy.
 * <p>
 * MySQL does not support the SQL:2016 standard JSON_QUERY function.
 * Instead, it uses JSON_EXTRACT to extract JSON objects or arrays.
 * <p>
 * <b>Standard SQL:2016:</b>
 * <pre>{@code
 * JSON_QUERY(doc, '$.path')
 * }</pre>
 * <p>
 * <b>MySQL 8.0 equivalent:</b>
 * <pre>{@code
 * JSON_EXTRACT(doc, '$.path')
 * }</pre>
 * <p>
 * Unlike JSON_VALUE (which extracts scalars), JSON_QUERY extracts JSON objects
 * or arrays. MySQL's JSON_EXTRACT handles both cases, returning the value with
 * JSON formatting preserved.
 * <p>
 * <b>Limitations:</b>
 * <ul>
 *   <li>MySQL does not support RETURNING data_type - this is ignored</li>
 *   <li>MySQL does not support wrapper behavior (WITH/WITHOUT WRAPPER) - this is ignored</li>
 *   <li>MySQL does not support ON EMPTY behavior - this is ignored</li>
 *   <li>MySQL does not support ON ERROR behavior - this is ignored</li>
 * </ul>
 *
 * @see <a href="https://dev.mysql.com/doc/refman/8.0/en/json-search-functions.html#function_json-extract">MySQL JSON_EXTRACT</a>
 */
public class MysqlJsonQueryPsStrategy implements JsonQueryPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            JsonQuery jsonQuery, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(JSON_EXTRACT)
                .append(jsonQuery.jsonDocument().accept(astToPsSpecVisitor, ctx))
                .syntax(COMMA)
                .append(jsonQuery.path().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
