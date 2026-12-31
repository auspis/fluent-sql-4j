package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.function.OverClause;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.OverClausePsStrategy;

public class StandardSqlOverClausePsStrategy implements OverClausePsStrategy {

    @Override
    public PreparedStatementSpec handle(OverClause overClause, Visitor<PreparedStatementSpec> visitor, AstContext ctx) {
        StringBuilder sql = new StringBuilder("OVER (");
        List<Object> parameters = new ArrayList<>();

        if (overClause.partitionBy() != null && !overClause.partitionBy().isEmpty()) {
            List<PreparedStatementSpec> partitionResults = overClause.partitionBy().stream()
                    .map(expr -> expr.accept(visitor, ctx))
                    .toList();

            sql.append("PARTITION BY ");
            sql.append(partitionResults.stream().map(PreparedStatementSpec::sql).collect(Collectors.joining(", ")));

            partitionResults.forEach(result -> parameters.addAll(result.parameters()));
        }

        if (overClause.orderBy() != null && !overClause.orderBy().isEmpty()) {
            if (overClause.partitionBy() != null && !overClause.partitionBy().isEmpty()) {
                sql.append(" ");
            }

            List<PreparedStatementSpec> orderResults = overClause.orderBy().stream()
                    .map(sort -> sort.accept(visitor, ctx))
                    .toList();

            sql.append("ORDER BY ");
            sql.append(orderResults.stream().map(PreparedStatementSpec::sql).collect(Collectors.joining(", ")));

            orderResults.forEach(result -> parameters.addAll(result.parameters()));
        }

        sql.append(")");
        return new PreparedStatementSpec(sql.toString(), parameters);
    }
}
