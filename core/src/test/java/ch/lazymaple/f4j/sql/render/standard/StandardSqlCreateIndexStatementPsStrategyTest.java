package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.ddl.CreateIndexStatement;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlCreateIndexStatementPsStrategyTest {

    @Test
    void handle() {
        final CreateIndexStatement statement = new CreateIndexStatement(
                new IndexDefinition("idx_name", "last", "first"), new TableIdentifier("users"));
        final StandardSqlCreateIndexStatementPsStrategy strategy = new StandardSqlCreateIndexStatementPsStrategy();

        final PreparedStatementSpec result =
                strategy.handle(statement, new AstToPreparedStatementSpecVisitor(), new AstContext());

        assertThat(result.sql()).isEqualTo("CREATE INDEX \"idx_name\" ON \"users\" (\"last\", \"first\")");
    }
}
