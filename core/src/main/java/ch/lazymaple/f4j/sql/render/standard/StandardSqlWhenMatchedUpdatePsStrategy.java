package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AND;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.THEN_UPDATE_SET;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.WHEN_MATCHED;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedUpdate;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedUpdatePsStrategy;

public class StandardSqlWhenMatchedUpdatePsStrategy implements WhenMatchedUpdatePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            WhenMatchedUpdate item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec().syntax(WHEN_MATCHED);
        if (item.condition() != null) {
            spec.syntax(AND).append(item.condition().accept(visitor, ctx));
        }
        return spec.syntax(THEN_UPDATE_SET)
                .join(
                        COMMA,
                        item.updateItems().stream()
                                .map(updateItem -> updateItem.accept(visitor, ctx))
                                .toList())
                .build();
    }
}
