package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.POWER;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Power;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.PowerPsStrategy;

public class StandardSqlPowerPsStrategy implements PowerPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Power power, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(POWER)
                .append(power.base().accept(astToPsSpecVisitor, ctx))
                .syntax(COMMA)
                .append(power.exponent().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
