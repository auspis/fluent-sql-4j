package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.InsertValuesPsStrategy;

public class StandardSqlInsertValuesPsStrategy implements InsertValuesPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            InsertValues insertValues, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .join(
                        COMMA,
                        insertValues.valueExpressions().stream()
                                .map(expression -> renderer.spec()
                                        .value(expression instanceof Literal<?> literal ? literal.value() : null)
                                        .build())
                                .toList())
                .build();
    }
}
