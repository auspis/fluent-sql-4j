package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CHECK;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.CheckConstraintDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CheckConstraintPsStrategy;

public class StandardSqlCheckConstraintPsStrategy implements CheckConstraintPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            CheckConstraintDefinition constraint,
            AstToPreparedStatementSpecVisitor astToPsSpecVisitor,
            AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(CHECK)
                .append(constraint.expression().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
