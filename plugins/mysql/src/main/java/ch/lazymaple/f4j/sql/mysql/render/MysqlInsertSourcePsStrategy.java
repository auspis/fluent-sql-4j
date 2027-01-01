package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlInsertSourcePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.InsertSourcePsStrategy;

/**
 * Writes the query of an insert in parentheses: {@code (SELECT ... FROM `a` CROSS JOIN `b`)}. Without them MySQL reads
 * the {@code ON} of an {@code ON DUPLICATE KEY UPDATE} as the condition of the last join.
 */
public class MysqlInsertSourcePsStrategy implements InsertSourcePsStrategy {

    private final InsertSourcePsStrategy standardStrategy = new StandardSqlInsertSourcePsStrategy();

    @Override
    public PreparedStatementSpec handle(
            InsertSource insertSource, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return visitor.spec()
                .syntax(OPEN)
                .append(standardStrategy.handle(insertSource, visitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
