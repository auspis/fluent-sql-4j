package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.Trim;
import ch.lazymaple.f4j.sql.ast.function.Trim.TrimMode;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.TrimPsStrategy;

public class StandardSqlTrimPsStrategy implements TrimPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Trim functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        TrimMode mode = functionCall.mode();
        ScalarExpression charactersToRemove = functionCall.charactersToRemove();
        ScalarExpression stringExpression = functionCall.stringExpression();

        StringBuilder sb = new StringBuilder();
        sb.append("TRIM(");

        if (mode != null) {
            sb.append(mode.name()).append(" ");
        }

        if (charactersToRemove != null) {
            PreparedStatementSpec charactersDto = charactersToRemove.accept(astToPsSpecVisitor, ctx);
            sb.append(charactersDto.sql()).append(" FROM ");
            PreparedStatementSpec stringDto = stringExpression.accept(astToPsSpecVisitor, ctx);
            sb.append(stringDto.sql()).append(")");

            List<Object> allParameters = new ArrayList<>(charactersDto.parameters());
            allParameters.addAll(stringDto.parameters());
            return new PreparedStatementSpec(sb.toString(), allParameters);
        } else {
            PreparedStatementSpec stringDto = stringExpression.accept(astToPsSpecVisitor, ctx);
            sb.append(stringDto.sql()).append(")");
            return new PreparedStatementSpec(sb.toString(), stringDto.parameters());
        }
    }
}
