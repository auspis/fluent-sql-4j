package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ComparisonPsStrategy;

public class StandardSqlComparisonPsStrategy implements ComparisonPsStrategy {
    @Override
    public PreparedStatementSpec handle(Comparison cmp, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        StandardSqlSyntax operator = switch (cmp.operator()) {
            case EQUALS -> StandardSqlSyntax.EQUALS;
            case NOT_EQUALS -> StandardSqlSyntax.NOT_EQUALS;
            case GREATER_THAN -> StandardSqlSyntax.GREATER_THAN;
            case GREATER_THAN_OR_EQUALS -> StandardSqlSyntax.GREATER_THAN_OR_EQUALS;
            case LESS_THAN -> StandardSqlSyntax.LESS_THAN;
            case LESS_THAN_OR_EQUALS -> StandardSqlSyntax.LESS_THAN_OR_EQUALS;
        };
        return renderer.spec()
                .append(cmp.lhs().accept(renderer, ctx.copy()))
                .syntax(operator)
                .append(cmp.rhs().accept(renderer, ctx))
                .build();
    }
}
