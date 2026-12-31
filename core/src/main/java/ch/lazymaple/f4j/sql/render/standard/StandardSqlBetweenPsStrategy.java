package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.Between;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.BetweenPsStrategy;

public class StandardSqlBetweenPsStrategy implements BetweenPsStrategy {
    @Override
    public PreparedStatementSpec handle(Between between, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        PreparedStatementSpec testDto = between.testExpression().accept(renderer, ctx);
        PreparedStatementSpec startDto = between.startExpression().accept(renderer, ctx);
        PreparedStatementSpec endDto = between.endExpression().accept(renderer, ctx);

        String sql = testDto.sql() + " BETWEEN " + startDto.sql() + " AND " + endDto.sql();

        List<Object> parameters = new ArrayList<>();
        parameters.addAll(testDto.parameters());
        parameters.addAll(startDto.parameters());
        parameters.addAll(endDto.parameters());

        return new PreparedStatementSpec(sql, parameters);
    }
}
