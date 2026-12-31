package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CREATE_TABLE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.CreateTableStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CreateTableStatementPsStrategy;

public class StandardSqlCreateTableStatementPsStrategy implements CreateTableStatementPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            CreateTableStatement createTableStatement,
            AstToPreparedStatementSpecVisitor astToPsSpecVisitor,
            AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(CREATE_TABLE)
                .append(createTableStatement.tableDefinition().accept(astToPsSpecVisitor, ctx))
                .build();
    }
}
