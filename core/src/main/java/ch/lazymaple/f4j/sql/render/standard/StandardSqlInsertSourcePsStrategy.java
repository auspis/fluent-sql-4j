package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.AstContext.Feature;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.InsertSourcePsStrategy;

public class StandardSqlInsertSourcePsStrategy implements InsertSourcePsStrategy {
    @Override
    public PreparedStatementSpec handle(InsertSource item, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        PreparedStatementSpec spec = item.setExpression().accept(renderer, new AstContext(Feature.UNION));
        return new PreparedStatementSpec(spec.sql(), spec.parameters());
    }
}
