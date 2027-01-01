package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.TableDefinition;
import ch.lazymaple.f4j.sql.mysql.MysqlTableIndex;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlTableDefinitionPsStrategyTest {

    @Test
    void handle() {
        final TableDefinition tableDefinition = TableDefinition.builder()
                .name("users")
                .column(ColumnDefinition.builder()
                        .name("age")
                        .type(DataType.integer())
                        .build())
                .constraint(new MysqlTableIndex(new IndexDefinition("idx_name", "last", "first")))
                .build();
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final MysqlTableDefinitionPsStrategy strategy = new MysqlTableDefinitionPsStrategy();

        final PreparedStatementSpec result = strategy.handle(tableDefinition, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("`users` (`age` INTEGER, INDEX `idx_name` (`last`, `first`))");
    }
}
