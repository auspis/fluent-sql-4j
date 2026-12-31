package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ComparisonPsStrategy;

public class StandardSqlComparisonPsStrategy implements ComparisonPsStrategy {
    @Override
    public PreparedStatementSpec handle(Comparison cmp, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        String operator;
        switch (cmp.operator()) {
            case EQUALS -> operator = "=";
            case NOT_EQUALS -> operator = "<>";
            case GREATER_THAN -> operator = ">";
            case GREATER_THAN_OR_EQUALS -> operator = ">=";
            case LESS_THAN -> operator = "<";
            case LESS_THAN_OR_EQUALS -> operator = "<=";
            default -> throw new UnsupportedOperationException("Operator not supported: " + cmp.operator());
        }

        List<Object> params = new ArrayList<>();

        // Handle LHS (Left Hand Side)
        PreparedStatementSpec lhsResult = cmp.lhs().accept(renderer, ctx.copy());
        String lhs = lhsResult.sql();
        params.addAll(lhsResult.parameters());

        // Handle RHS (Right Hand Side)
        PreparedStatementSpec rhsResult = cmp.rhs().accept(renderer, ctx);
        String rhsSql = rhsResult.sql();
        params.addAll(rhsResult.parameters());

        return new PreparedStatementSpec(lhs + " " + operator + " " + rhsSql, params);
    }
}
