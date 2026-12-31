package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Replace;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ReplacePsStrategy;

public class StandardSqlReplacePsStrategy implements ReplacePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Replace replace, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec expressionResult = replace.expression().accept(astToPsSpecVisitor, ctx);
        PreparedStatementSpec oldSubstringResult = replace.oldSubstring().accept(astToPsSpecVisitor, ctx);
        PreparedStatementSpec newSubstringResult = replace.newSubstring().accept(astToPsSpecVisitor, ctx);

        List<Object> parameters = new ArrayList<>();
        parameters.addAll(expressionResult.parameters());
        parameters.addAll(oldSubstringResult.parameters());
        parameters.addAll(newSubstringResult.parameters());

        String sql = String.format(
                "REPLACE(%s, %s, %s)", expressionResult.sql(), oldSubstringResult.sql(), newSubstringResult.sql());

        return new PreparedStatementSpec(sql, parameters);
    }
}
