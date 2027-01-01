package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.INDEX;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.TableDefinition;
import ch.lazymaple.f4j.sql.mysql.MysqlTableIndex;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlTableDefinitionPsStrategy;

/** Writes a {@link TableDefinition} for MySQL as the standard does, and the {@link MysqlTableIndex}es that it holds. */
public class MysqlTableDefinitionPsStrategy extends StandardSqlTableDefinitionPsStrategy {

    @Override
    protected PreparedStatementSpec element(
            Visitable element, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return element instanceof MysqlTableIndex mysqlTableIndex
                ? index(mysqlTableIndex.index(), visitor)
                : super.element(element, visitor, ctx);
    }

    private static PreparedStatementSpec index(
            IndexDefinition indexDefinition, AstToPreparedStatementSpecVisitor visitor) {
        return visitor.spec()
                .syntax(INDEX)
                .name(indexDefinition.name())
                .syntax(SPACE)
                .syntax(OPEN)
                .names(indexDefinition.columnNames())
                .syntax(CLOSE)
                .build();
    }
}
