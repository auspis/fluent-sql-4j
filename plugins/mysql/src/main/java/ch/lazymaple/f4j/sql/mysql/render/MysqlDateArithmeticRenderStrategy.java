package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.DATE_ADD;
import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.DATE_SUB;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INTERVAL;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.DateArithmetic;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DateArithmeticPsStrategy;

public class MysqlDateArithmeticRenderStrategy implements DateArithmeticPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            DateArithmetic dateArithmetic, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(dateArithmetic.isAddition() ? DATE_ADD : DATE_SUB)
                .append(dateArithmetic.dateExpression().accept(astToPsSpecVisitor, ctx))
                .syntax(COMMA)
                .syntax(INTERVAL)
                .append(dateArithmetic.interval().value().accept(astToPsSpecVisitor, ctx))
                .syntax(SPACE)
                .syntax(dateArithmetic.interval().unit())
                .syntax(CLOSE)
                .build();
    }
}
