package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.LAG;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Lag;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.LagPsStrategy;

public class StandardSqlLagPsStrategy implements LagPsStrategy {

    @Override
    public PreparedStatementSpec handle(Lag lag, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec()
                .syntax(LAG)
                .append(lag.expression().accept(visitor, ctx))
                .syntax(COMMA)
                .number(lag.offset());
        if (lag.defaultValue() != null) {
            spec.syntax(COMMA).append(lag.defaultValue().accept(visitor, ctx));
        }
        spec.syntax(CLOSE);
        if (lag.overClause() != null) {
            spec.syntax(SPACE).append(lag.overClause().accept(visitor, ctx));
        }
        return spec.build();
    }
}
