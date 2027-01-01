package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.JSON_CONTAINS_PATH;
import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.ONE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.JsonExists;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonExistsPsStrategy;

/**
 * MySQL-specific implementation of JsonExistsPsStrategy.
 * <p>
 * MySQL does not support the SQL:2016 standard JSON_EXISTS function.
 * Instead, it uses JSON_CONTAINS_PATH to check if a JSON path exists.
 * <p>
 * <b>Standard SQL:2016:</b>
 * <pre>{@code
 * JSON_EXISTS(doc, '$.path')
 * }</pre>
 * <p>
 * <b>MySQL 8.0 equivalent:</b>
 * <pre>{@code
 * JSON_CONTAINS_PATH(doc, 'one', '$.path')
 * }</pre>
 * <p>
 * The 'one' parameter means "return true if at least one path exists".
 * MySQL also supports 'all' to check if all paths exist.
 * <p>
 * <b>Limitations:</b>
 * <ul>
 *   <li>MySQL has no ON ERROR clause: a text that is not valid JSON always makes the query fail, which is what
 *   ERROR ON ERROR asks for</li>
 *   <li>JSON_CONTAINS_PATH returns 1/0 instead of TRUE/FALSE</li>
 * </ul>
 *
 * @see <a href="https://dev.mysql.com/doc/refman/8.0/en/json-search-functions.html#function_json-contains-path">MySQL JSON_CONTAINS_PATH</a>
 */
public class MysqlJsonExistsPsStrategy implements JsonExistsPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            JsonExists jsonExists, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        // MySQL syntax: JSON_CONTAINS_PATH(doc, 'one', path)
        return astToPsSpecVisitor
                .spec()
                .syntax(JSON_CONTAINS_PATH)
                .append(jsonExists.jsonDocument().accept(astToPsSpecVisitor, ctx))
                .syntax(ONE)
                .append(jsonExists.path().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
