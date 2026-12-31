package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.predicate.Like;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.LikePsStrategy;

public class StandardSqlLikePsStrategy implements LikePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Like like, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec expressionDto = like.expression().accept(astToPsSpecVisitor, ctx);
        PreparedStatementSpec patternDto = Literal.of(like.pattern()).accept(astToPsSpecVisitor, ctx);

        List<Object> parameters = new ArrayList<>(expressionDto.parameters());
        parameters.addAll(patternDto.parameters());

        return new PreparedStatementSpec(expressionDto.sql() + " LIKE " + patternDto.sql(), parameters);
    }
}
