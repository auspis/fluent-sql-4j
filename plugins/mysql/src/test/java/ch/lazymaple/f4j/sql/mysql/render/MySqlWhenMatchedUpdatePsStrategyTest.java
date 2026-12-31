package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedUpdate;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MySqlWhenMatchedUpdatePsStrategyTest {

    @Test
    void renderWithColumnReferencesUsingValues() {
        WhenMatchedUpdate item = new WhenMatchedUpdate(List.of(
                new UpdateItem(ColumnReference.of("", "name"), ColumnReference.of("src", "name")),
                new UpdateItem(ColumnReference.of("", "status"), ColumnReference.of("src", "status"))));

        AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlWhenMatchedUpdatePsStrategy strategy = new MySqlWhenMatchedUpdatePsStrategy();
        PreparedStatementSpec result = strategy.handle(item, visitor, new AstContext());

        assertThat(result.sql())
                .isEqualTo("ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `status` = VALUES(`status`)");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void renderWithLiterals() {
        WhenMatchedUpdate item = new WhenMatchedUpdate(List.of(
                new UpdateItem(ColumnReference.of("", "status"), Literal.of("updated")),
                new UpdateItem(ColumnReference.of("", "active"), Literal.of(true))));

        AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlWhenMatchedUpdatePsStrategy strategy = new MySqlWhenMatchedUpdatePsStrategy();
        PreparedStatementSpec result = strategy.handle(item, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("ON DUPLICATE KEY UPDATE `status` = ?, `active` = ?");
        assertThat(result.parameters()).containsExactly("updated", true);
    }

    @Test
    void renderWithMixedColumnReferencesAndLiterals() {
        WhenMatchedUpdate item = new WhenMatchedUpdate(List.of(
                new UpdateItem(ColumnReference.of("", "name"), ColumnReference.of("src", "name")),
                new UpdateItem(ColumnReference.of("", "modified_at"), Literal.of("2025-01-24"))));

        AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlWhenMatchedUpdatePsStrategy strategy = new MySqlWhenMatchedUpdatePsStrategy();
        PreparedStatementSpec result = strategy.handle(item, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `modified_at` = ?");
        assertThat(result.parameters()).containsExactly("2025-01-24");
    }
}
