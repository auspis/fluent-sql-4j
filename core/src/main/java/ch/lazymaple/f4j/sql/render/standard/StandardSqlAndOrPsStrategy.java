package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.AndOr;
import ch.lazymaple.f4j.sql.ast.predicate.LogicalOperator;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AndOrPsStrategy;

public class StandardSqlAndOrPsStrategy implements AndOrPsStrategy {
    @Override
    public PreparedStatementSpec handle(AndOr expression, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        String operator = expression.operator() == LogicalOperator.AND ? "AND" : "OR";
        List<String> sqlParts = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        for (Predicate expr : expression.operands()) {
            PreparedStatementSpec res = expr.accept(renderer, ctx);
            sqlParts.add("(" + res.sql() + ")");
            params.addAll(res.parameters());
        }
        String sql = String.join(" " + operator + " ", sqlParts);
        return new PreparedStatementSpec(sql, params);
    }
}
