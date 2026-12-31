package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.DEFAULT;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.DefaultConstraintDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DefaultConstraintPsStrategy;

public class StandardSqlDefaultConstraintPsStrategy implements DefaultConstraintPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            DefaultConstraintDefinition constraint,
            AstToPreparedStatementSpecVisitor astToPsSpecVisitor,
            AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(DEFAULT)
                .append(constraint.value().accept(astToPsSpecVisitor, ctx))
                .build();
    }
}
