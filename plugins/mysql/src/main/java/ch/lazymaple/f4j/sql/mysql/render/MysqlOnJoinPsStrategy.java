package ch.lazymaple.f4j.sql.mysql.render;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;
import ch.lazymaple.f4j.sql.ast.query.OnJoin.JoinType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlOnJoinPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.OnJoinPsStrategy;

/**
 * Writes an {@link OnJoin} for MySQL as the standard does, and refuses a {@code FULL JOIN}, which MySQL does not have:
 * it would read {@code FULL} as the alias of the first table.
 */
public class MysqlOnJoinPsStrategy implements OnJoinPsStrategy {

    private final OnJoinPsStrategy standardStrategy = new StandardSqlOnJoinPsStrategy();

    @Override
    public PreparedStatementSpec handle(OnJoin join, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        if (join.type() == JoinType.FULL) {
            throw new UnsupportedOperationException("MySQL does not support FULL JOIN: use a leftJoin and a rightJoin");
        }
        return standardStrategy.handle(join, visitor, ctx);
    }
}
