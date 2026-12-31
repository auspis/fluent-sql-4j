package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.UnaryString;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UnaryStringPsStrategy;

public class StandardSqlUnaryStringPsStrategy implements UnaryStringPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            UnaryString functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(functionCall.functionName())
                .syntax(OPEN)
                .append(functionCall.expression().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
