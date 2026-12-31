package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ColumnReferencePsStrategy;

class StandardSqlColumnReferencePsStrategyTest {
    private final ColumnReferencePsStrategy strategy = new StandardSqlColumnReferencePsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();

    @Test
    void noTable() {
        ColumnReference col = ColumnReference.of("", "name");
        PreparedStatementSpec dto = strategy.handle(col, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("\"name\"");
        assertThat(dto.parameters()).isEmpty();
    }

    @Test
    void table() {
        ColumnReference col = ColumnReference.of("Customer", "name");
        PreparedStatementSpec dto = strategy.handle(col, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("\"name\"");
        assertThat(dto.parameters()).isEmpty();
    }

    @Test
    void join() {
        ColumnReference col = ColumnReference.of("Customer", "name");
        AstContext ctx = new AstContext(AstContext.Feature.JOIN_ON);
        PreparedStatementSpec dto = strategy.handle(col, specFactory, ctx);
        assertThat(dto.sql()).isEqualTo("\"Customer\".\"name\"");
        assertThat(dto.parameters()).isEmpty();
    }

    @Test
    void blankTableJoinOnContext() {
        ColumnReference col = ColumnReference.of("   ", "name");
        AstContext ctx = new AstContext(AstContext.Feature.JOIN_ON);
        PreparedStatementSpec dto = strategy.handle(col, specFactory, ctx);
        assertThat(dto.sql()).isEqualTo("\"name\"");
        assertThat(dto.parameters()).isEmpty();
    }
}
