package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AND;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.THEN_INSERT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.VALUES;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.WHEN_NOT_MATCHED;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.expression.Expression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.WhenNotMatchedInsertPsStrategy;

public class StandardSqlWhenNotMatchedInsertPsStrategy implements WhenNotMatchedInsertPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            WhenNotMatchedInsert item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec().syntax(WHEN_NOT_MATCHED);
        if (item.condition() != null) {
            spec.syntax(AND).append(item.condition().accept(visitor, ctx));
        }
        spec.syntax(THEN_INSERT);
        if (!item.columns().isEmpty()) {
            spec.syntax(SPACE)
                    .syntax(OPEN)
                    .join(
                            COMMA,
                            item.columns().stream()
                                    .map(column -> column.accept(visitor, ctx))
                                    .toList())
                    .syntax(CLOSE);
        }
        if (item.insertData() instanceof InsertValues(List<Expression> valueExpressions)) {
            return spec.syntax(VALUES)
                    .join(
                            COMMA,
                            valueExpressions.stream()
                                    .map(expression -> expression.accept(visitor, ctx))
                                    .toList())
                    .syntax(CLOSE)
                    .build();
        }
        return spec.syntax(SPACE).append(item.insertData().accept(visitor, ctx)).build();
    }
}
