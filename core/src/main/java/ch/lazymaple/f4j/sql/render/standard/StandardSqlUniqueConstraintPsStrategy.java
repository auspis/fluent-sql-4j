package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.UNIQUE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.UniqueConstraintDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UniqueConstraintPsStrategy;

public class StandardSqlUniqueConstraintPsStrategy implements UniqueConstraintPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            UniqueConstraintDefinition constraint,
            AstToPreparedStatementSpecVisitor astToPsSpecVisitor,
            AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(UNIQUE)
                .names(constraint.columns())
                .syntax(CLOSE)
                .build();
    }
}
