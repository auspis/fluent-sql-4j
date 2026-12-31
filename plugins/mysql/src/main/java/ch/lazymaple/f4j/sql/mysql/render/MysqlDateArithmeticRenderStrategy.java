package ch.lazymaple.f4j.sql.mysql.render;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.DateArithmetic;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DateArithmeticPsStrategy;

public class MysqlDateArithmeticRenderStrategy implements DateArithmeticPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            DateArithmetic dateArithmetic, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec dateExprDto = dateArithmetic.dateExpression().accept(astToPsSpecVisitor, ctx);
        PreparedStatementSpec valueDto = dateArithmetic.interval().value().accept(astToPsSpecVisitor, ctx);

        String sql = String.format(
                "%s(%s, INTERVAL %s %s)",
                dateArithmetic.isAddition() ? "DATE_ADD" : "DATE_SUB",
                dateExprDto.sql(),
                valueDto.sql(),
                dateArithmetic.interval().unit().name());

        List<Object> allParameters = new ArrayList<>();
        allParameters.addAll(dateExprDto.parameters());
        allParameters.addAll(valueDto.parameters());

        return new PreparedStatementSpec(sql, allParameters);
    }
}
