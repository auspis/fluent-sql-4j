package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CREATE_INDEX;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ON;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.CreateIndexStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CreateIndexStatementPsStrategy;

public class StandardSqlCreateIndexStatementPsStrategy implements CreateIndexStatementPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            CreateIndexStatement createIndexStatement, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return visitor.spec()
                .syntax(CREATE_INDEX)
                .name(createIndexStatement.index().name())
                .syntax(ON)
                .append(createIndexStatement.table().accept(visitor, ctx))
                .syntax(SPACE)
                .syntax(OPEN)
                .names(createIndexStatement.index().columnNames())
                .syntax(CLOSE)
                .build();
    }
}
