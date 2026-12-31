package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MySqlWhenNotMatchedInsertPsStrategyTest {

    @Test
    void renderWithColumnListAndValueExpressions() {
        WhenNotMatchedInsert item = new WhenNotMatchedInsert(
                List.of(ColumnReference.of("", "id"), ColumnReference.of("", "name")),
                InsertData.InsertValues.of(ColumnReference.of("src", "id"), Literal.of("John")));

        AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlWhenNotMatchedInsertPsStrategy strategy = new MySqlWhenNotMatchedInsertPsStrategy();
        PreparedStatementSpec result = strategy.handle(item, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("(`id`, `name`) SELECT `src`.`id`, ?");
        assertThat(result.parameters()).containsExactly("John");
    }

    @Test
    void renderWithoutColumnList() {
        WhenNotMatchedInsert item = new WhenNotMatchedInsert(
                List.of(), InsertData.InsertValues.of(Literal.of(1), Literal.of("Alice"), Literal.of("active")));

        AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlWhenNotMatchedInsertPsStrategy strategy = new MySqlWhenNotMatchedInsertPsStrategy();
        PreparedStatementSpec result = strategy.handle(item, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo(" SELECT ?, ?, ?");
        assertThat(result.parameters()).containsExactly(1, "Alice", "active");
    }

    @Test
    void renderWithMixedLiteralsAndColumnReferences() {
        WhenNotMatchedInsert item = new WhenNotMatchedInsert(
                List.of(ColumnReference.of("", "id"), ColumnReference.of("", "name"), ColumnReference.of("", "status")),
                InsertData.InsertValues.of(ColumnReference.of("src", "id"), Literal.of("Bob"), Literal.of("pending")));

        AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlWhenNotMatchedInsertPsStrategy strategy = new MySqlWhenNotMatchedInsertPsStrategy();
        PreparedStatementSpec result = strategy.handle(item, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("(`id`, `name`, `status`) SELECT `src`.`id`, ?, ?");
        assertThat(result.parameters()).containsExactly("Bob", "pending");
    }
}
