package ch.lazymaple.f4j.sql.mysql.render;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCastPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CastPsStrategy;

/** Writes a {@link Cast} with the type that MySQL takes there: {@code CAST(`code` AS SIGNED)} for an {@code INTEGER}. */
public class MysqlCastPsStrategy implements CastPsStrategy {

    private final CastPsStrategy standardStrategy = new StandardSqlCastPsStrategy();

    @Override
    public PreparedStatementSpec handle(Cast cast, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        final Cast mysqlCast = Cast.of(cast.expression(), MysqlCastTypeUtils.toCastType(cast.dataType()));
        return standardStrategy.handle(mysqlCast, visitor, ctx);
    }
}
