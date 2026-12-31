package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AND;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.THEN_DELETE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.WHEN_MATCHED;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedDeletePsStrategy;

public class StandardSqlWhenMatchedDeletePsStrategy implements WhenMatchedDeletePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            WhenMatchedDelete item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec().syntax(WHEN_MATCHED);
        if (item.condition() != null) {
            spec.syntax(AND).append(item.condition().accept(visitor, ctx));
        }
        return spec.syntax(THEN_DELETE).build();
    }
}
