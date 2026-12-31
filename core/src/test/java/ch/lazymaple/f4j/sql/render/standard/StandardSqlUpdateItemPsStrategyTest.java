package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UpdateItemPsStrategy;

class StandardSqlUpdateItemPsStrategyTest {

    private final UpdateItemPsStrategy strategy = new StandardSqlUpdateItemPsStrategy();

    @Test
    void shouldHandleUpdateItem() {
        // given
        var updateItem = new UpdateItem(ColumnReference.of("table", "name"), Literal.of("John"));
        var visitor = AstToPreparedStatementSpecVisitor.builder().build();
        var ctx = new AstContext();

        // when
        PreparedStatementSpec result = strategy.handle(updateItem, visitor, ctx);

        // then
        assertThat(result.sql()).isEqualTo("\"name\" = ?");
        assertThat(result.parameters()).containsExactly("John");
    }

    @Test
    void shouldHandleUpdateItemWithoutTableAlias() {
        // given
        var updateItem = UpdateItem.of("email", Literal.of("john@example.com"));
        var visitor = AstToPreparedStatementSpecVisitor.builder().build();
        var ctx = new AstContext();

        // when
        PreparedStatementSpec result = strategy.handle(updateItem, visitor, ctx);

        // then
        assertThat(result.sql()).isEqualTo("\"email\" = ?");
        assertThat(result.parameters()).containsExactly("john@example.com");
    }
}
