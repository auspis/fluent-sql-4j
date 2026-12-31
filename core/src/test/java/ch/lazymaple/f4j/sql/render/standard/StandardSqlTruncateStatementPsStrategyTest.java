package ch.lazymaple.f4j.sql.render.standard;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.TruncateStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlTruncateStatementPsStrategyTest {

    @Test
    void truncate() {
        TruncateStatement stmt =
                TruncateStatement.builder().table(new TableIdentifier("users")).build();

        AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();
        PreparedStatementSpec ps = specFactory.visit(stmt, new AstContext());

        Assertions.assertThat(ps.sql()).isEqualTo("TRUNCATE TABLE \"users\"");
        Assertions.assertThat(ps.parameters()).isEmpty();
    }
}
