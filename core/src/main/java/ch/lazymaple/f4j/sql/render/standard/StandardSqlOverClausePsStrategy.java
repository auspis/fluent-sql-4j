package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ORDER_BY;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ORDER_BY_FIRST;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OVER;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.PARTITION_BY;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.OverClause;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.OverClausePsStrategy;

public class StandardSqlOverClausePsStrategy implements OverClausePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            OverClause overClause, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec().syntax(OVER);
        boolean hasPartitionBy =
                overClause.partitionBy() != null && !overClause.partitionBy().isEmpty();
        if (hasPartitionBy) {
            spec.syntax(PARTITION_BY)
                    .join(
                            COMMA,
                            overClause.partitionBy().stream()
                                    .map(expression -> expression.accept(visitor, ctx))
                                    .toList());
        }
        if (overClause.orderBy() != null && !overClause.orderBy().isEmpty()) {
            spec.syntax(hasPartitionBy ? ORDER_BY : ORDER_BY_FIRST)
                    .join(
                            COMMA,
                            overClause.orderBy().stream()
                                    .map(sorting -> sorting.accept(visitor, ctx))
                                    .toList());
        }
        return spec.syntax(CLOSE).build();
    }
}
