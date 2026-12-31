package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.Projection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SelectClausePsStrategy;

public class StandardSqlSelectClausePsStrategy implements SelectClausePsStrategy {
    @Override
    public PreparedStatementSpec handle(Select select, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        List<Projection> projections = select.projections();
        if (projections.isEmpty()) {
            return new PreparedStatementSpec("*", List.of());
        }

        List<Object> allParameters = new ArrayList<>();
        String sql = projections.stream()
                .map(p -> {
                    PreparedStatementSpec result = p.accept(renderer, ctx);
                    allParameters.addAll(result.parameters());
                    return result.sql();
                })
                .collect(Collectors.joining(", "));
        return new PreparedStatementSpec(sql, allParameters);
    }
}
