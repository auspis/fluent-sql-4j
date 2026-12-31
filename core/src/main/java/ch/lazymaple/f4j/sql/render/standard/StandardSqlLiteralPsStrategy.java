package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.LiteralPsStrategy;

public class StandardSqlLiteralPsStrategy implements LiteralPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Literal<?> literal, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        // a statement that creates a table takes no parameters
        return ctx.hasFeature(AstContext.Feature.DDL)
                ? renderer.spec().literal(literal.value()).build()
                : renderer.spec().value(literal.value()).build();
    }
}
