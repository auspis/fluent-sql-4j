package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;

class MySqlWhenMatchedDeletePsStrategyTest {

    @Test
    void throwsUnsupportedOperationException() {
        WhenMatchedDelete item = new WhenMatchedDelete(null);

        AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlWhenMatchedDeletePsStrategy strategy = new MySqlWhenMatchedDeletePsStrategy();

        AstContext ctx = new AstContext();
        assertThatThrownBy(() -> strategy.handle(item, visitor, ctx))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("MySQL does not support WHEN MATCHED THEN DELETE")
                .hasMessageContaining("INSERT...ON DUPLICATE KEY UPDATE");
    }
}
