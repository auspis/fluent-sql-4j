package ch.lazymaple.f4j.sql.mysql;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;

class MysqlTableIndexTest {

    @Test
    void accept_shouldRefuseAnotherDialect() {
        final MysqlTableIndex mysqlTableIndex = new MysqlTableIndex(new IndexDefinition("idx_email", "email"));
        final AstToPreparedStatementSpecVisitor standardVisitor = new AstToPreparedStatementSpecVisitor();
        final AstContext ctx = new AstContext();

        assertThatThrownBy(() -> mysqlTableIndex.accept(standardVisitor, ctx))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("Only MySQL has an index inside CREATE TABLE: use createIndex()");
    }
}
