package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AND;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OR;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.predicate.AndOr;
import ch.lazymaple.f4j.sql.ast.predicate.LogicalOperator;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AndOrPsStrategy;

public class StandardSqlAndOrPsStrategy implements AndOrPsStrategy {
    @Override
    public PreparedStatementSpec handle(AndOr expression, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        List<PreparedStatementSpec> operands = expression.operands().stream()
                .map(operand -> renderer.spec()
                        .syntax(OPEN)
                        .append(operand.accept(renderer, ctx))
                        .syntax(CLOSE)
                        .build())
                .toList();
        return renderer.spec()
                .join(expression.operator() == LogicalOperator.AND ? AND : OR, operands)
                .build();
    }
}
