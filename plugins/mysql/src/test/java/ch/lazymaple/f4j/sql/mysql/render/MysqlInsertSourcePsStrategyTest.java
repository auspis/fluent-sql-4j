package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlInsertSourcePsStrategyTest {

    private final MysqlInsertSourcePsStrategy strategy = new MysqlInsertSourcePsStrategy();

    @Test
    void handle() {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final InsertSource insertSource = new InsertSource(SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("staff", "name"))))
                .from(From.fromTable("staff"))
                .build());

        final PreparedStatementSpec result = strategy.handle(insertSource, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("(SELECT `staff`.`name` FROM `staff`)");
    }
}
