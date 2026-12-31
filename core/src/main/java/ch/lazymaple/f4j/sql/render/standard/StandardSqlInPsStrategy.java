package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.In;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.InPsStrategy;

public class StandardSqlInPsStrategy implements InPsStrategy {
    @Override
    public PreparedStatementSpec handle(In in, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        PreparedStatementSpec expressionDto = in.expression().accept(renderer, ctx);

        List<PreparedStatementSpec> valueDtos =
                in.values().stream().map(value -> value.accept(renderer, ctx)).collect(Collectors.toList());

        String valuesSql = valueDtos.stream().map(PreparedStatementSpec::sql).collect(Collectors.joining(", "));

        String sql = expressionDto.sql() + " IN (" + valuesSql + ")";

        List<Object> parameters = new ArrayList<>();
        parameters.addAll(expressionDto.parameters());
        valueDtos.forEach(dto -> parameters.addAll(dto.parameters()));

        return new PreparedStatementSpec(sql, parameters);
    }
}
