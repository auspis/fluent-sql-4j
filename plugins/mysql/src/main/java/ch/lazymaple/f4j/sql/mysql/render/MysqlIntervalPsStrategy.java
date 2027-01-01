package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INTERVAL;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IntervalPsStrategy;

/** Writes an {@link Interval} for MySQL, where it takes a {@code ?}: {@code INTERVAL ? DAY}. */
public class MysqlIntervalPsStrategy implements IntervalPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Interval interval, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(INTERVAL)
                .append(interval.value().accept(astToPsSpecVisitor, ctx))
                .syntax(SPACE)
                .term(interval.unit())
                .build();
    }
}
