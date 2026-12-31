package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CROSS_JOIN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.FULL_JOIN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INNER_JOIN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.LEFT_JOIN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ON;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.RIGHT_JOIN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.OnJoinPsStrategy;

public class StandardSqlOnJoinPsStrategy implements OnJoinPsStrategy {
    @Override
    public PreparedStatementSpec handle(OnJoin join, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        StandardSqlSyntax joinType = switch (join.type()) {
            case INNER -> INNER_JOIN;
            case LEFT -> LEFT_JOIN;
            case RIGHT -> RIGHT_JOIN;
            case FULL -> FULL_JOIN;
            case CROSS -> CROSS_JOIN;
        };
        PreparedStatementSpec.Builder spec = renderer.spec()
                .append(join.left().accept(renderer, ctx))
                .syntax(joinType)
                .append(join.right().accept(renderer, ctx));
        if (join.type() != OnJoin.JoinType.CROSS && join.onCondition() != null) {
            spec.syntax(ON).append(join.onCondition().accept(renderer, ctx));
        }
        return spec.build();
    }
}
