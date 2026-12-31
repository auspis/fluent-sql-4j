package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.OnJoinPsStrategy;

public class StandardSqlOnJoinPsStrategy implements OnJoinPsStrategy {
    @Override
    public PreparedStatementSpec handle(OnJoin join, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        // Visit left and right sources
        PreparedStatementSpec leftResult = join.left().accept(renderer, ctx);
        PreparedStatementSpec rightResult = join.right().accept(renderer, ctx);
        String joinType;
        switch (join.type()) {
            case INNER -> joinType = "INNER JOIN";
            case LEFT -> joinType = "LEFT JOIN";
            case RIGHT -> joinType = "RIGHT JOIN";
            case FULL -> joinType = "FULL JOIN";
            case CROSS -> joinType = "CROSS JOIN";
            default -> throw new UnsupportedOperationException("Unknown join type: " + join.type());
        }
        StringBuilder sql = new StringBuilder();
        sql.append(leftResult.sql()).append(" ").append(joinType).append(" ").append(rightResult.sql());
        List<Object> params = new ArrayList<>();
        params.addAll(leftResult.parameters());
        params.addAll(rightResult.parameters());
        // ON condition (not for CROSS JOIN)
        if (join.type() != OnJoin.JoinType.CROSS) {
            if (join.onCondition() != null) {
                // Use propagated context (already enriched with JOIN_ON by ContextPreparationVisitor)
                PreparedStatementSpec onResult = join.onCondition().accept(renderer, ctx);
                sql.append(" ON ").append(onResult.sql());
                params.addAll(onResult.parameters());
            }
        }
        return new PreparedStatementSpec(sql.toString(), params);
    }
}
