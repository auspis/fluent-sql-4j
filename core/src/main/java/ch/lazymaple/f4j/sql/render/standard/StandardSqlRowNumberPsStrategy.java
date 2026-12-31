package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ROW_NUMBER;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.RowNumber;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.RowNumberPsStrategy;

public class StandardSqlRowNumberPsStrategy implements RowNumberPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            RowNumber rowNumber, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec().syntax(ROW_NUMBER);
        if (rowNumber.overClause() != null) {
            spec.syntax(SPACE).append(rowNumber.overClause().accept(visitor, ctx));
        }
        return spec.build();
    }
}
