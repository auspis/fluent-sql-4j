package ch.lazymaple.f4j.sql.mysql;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;

class MysqlOnDuplicateKeyUpdateTest {

    @Test
    void accept_shouldRefuseAnotherDialect() {
        final MysqlOnDuplicateKeyUpdate onDuplicateKeyUpdate =
                new MysqlOnDuplicateKeyUpdate(new DefaultValues(), List.of());
        final AstToPreparedStatementSpecVisitor standardVisitor = new AstToPreparedStatementSpecVisitor();
        final AstContext ctx = new AstContext();

        assertThatThrownBy(() -> onDuplicateKeyUpdate.accept(standardVisitor, ctx))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Only MySQL has ON DUPLICATE KEY UPDATE: use mergeInto()");
    }
}
