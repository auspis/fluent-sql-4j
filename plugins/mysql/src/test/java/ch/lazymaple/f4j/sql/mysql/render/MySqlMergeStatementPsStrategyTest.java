package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedUpdate;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.dml.MergeStatement;
import ch.lazymaple.f4j.sql.ast.dml.MergeUsing;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MySqlMergeStatementPsStrategyTest {

    @Test
    void mergeWithMatchedAndNotMatched_generatesParametrizedMySqlSyntax() {
        MergeStatement stmt = MergeStatement.builder()
                .targetTable(new TableIdentifier("users", "tgt"))
                .using(new MergeUsing(new TableIdentifier("users_updates", "src")))
                .onCondition(Comparison.eq(ColumnReference.of("tgt", "id"), ColumnReference.of("src", "id")))
                .actions(List.of(
                        new WhenMatchedUpdate(List.of(
                                new UpdateItem(ColumnReference.of("", "name"), ColumnReference.of("src", "name")),
                                new UpdateItem(ColumnReference.of("", "status"), Literal.of("updated")))),
                        new WhenNotMatchedInsert(
                                List.of(
                                        ColumnReference.of("", "id"),
                                        ColumnReference.of("", "name"),
                                        ColumnReference.of("", "status")),
                                InsertData.InsertValues.of(
                                        ColumnReference.of("src", "id"),
                                        ColumnReference.of("src", "name"),
                                        Literal.of("new")))))
                .build();

        // TODO: use TestDialectPreparedStatementSpecFactoryFactory
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlMergeStatementPsStrategy strategy = new MySqlMergeStatementPsStrategy();
        PreparedStatementSpec result = strategy.handle(stmt, specFactory, new AstContext());

        assertThat(result.sql()).isEqualTo("""
                    INSERT INTO `users` (`id`, `name`, `status`) \
                    SELECT `src`.`id`, `src`.`name`, ? \
                    FROM `users_updates` AS `src` \
                    ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `status` = ?""");
        assertThat(result.parameters()).containsExactly("new", "updated");
    }

    @Test
    void mergeWithOnlyNotMatched_generatesInsertOnly() {
        MergeStatement stmt = MergeStatement.builder()
                .targetTable(new TableIdentifier("users"))
                .using(new MergeUsing(new TableIdentifier("users_updates", "src")))
                .onCondition(Comparison.eq(ColumnReference.of("users", "id"), ColumnReference.of("src", "id")))
                .actions(List.of(new WhenNotMatchedInsert(
                        List.of(ColumnReference.of("", "id"), ColumnReference.of("", "name")),
                        InsertData.InsertValues.of(ColumnReference.of("src", "id"), Literal.of("John")))))
                .build();

        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlMergeStatementPsStrategy strategy = new MySqlMergeStatementPsStrategy();
        PreparedStatementSpec result = strategy.handle(stmt, specFactory, new AstContext());

        assertThat(result.sql()).isEqualTo("""
                    INSERT INTO `users` (`id`, `name`) \
                    SELECT `src`.`id`, ? \
                    FROM `users_updates` AS `src`""");
        assertThat(result.parameters()).containsExactly("John");
    }

    @Test
    void mergeWithLiterals_generatesParametrizedSql() {
        MergeStatement stmt = MergeStatement.builder()
                .targetTable(new TableIdentifier("users"))
                .using(new MergeUsing(new TableIdentifier("users_updates", "src")))
                .onCondition(Comparison.eq(ColumnReference.of("users", "id"), Literal.of(1)))
                .actions(List.of(
                        new WhenMatchedUpdate(
                                List.of(new UpdateItem(ColumnReference.of("", "status"), Literal.of("active")))),
                        new WhenNotMatchedInsert(
                                List.of(ColumnReference.of("", "id"), ColumnReference.of("", "status")),
                                InsertData.InsertValues.of(Literal.of(2), Literal.of("pending")))))
                .build();

        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlMergeStatementPsStrategy strategy = new MySqlMergeStatementPsStrategy();
        PreparedStatementSpec result = strategy.handle(stmt, specFactory, new AstContext());

        assertThat(result.sql()).isEqualTo("""
                    INSERT INTO `users` (`id`, `status`) \
                    SELECT ?, ? \
                    FROM `users_updates` AS `src` \
                    ON DUPLICATE KEY UPDATE `status` = ?""");
        assertThat(result.parameters()).containsExactly(2, "pending", "active");
    }

    @Test
    void missingWhenNotMatchedThrowsException() {
        MergeStatement stmt = MergeStatement.builder()
                .targetTable(new TableIdentifier("users"))
                .using(new MergeUsing(new TableIdentifier("users_updates", "src")))
                .onCondition(Comparison.eq(ColumnReference.of("users", "id"), ColumnReference.of("src", "id")))
                .actions(List.of(new WhenMatchedUpdate(
                        List.of(new UpdateItem(ColumnReference.of("", "status"), Literal.of("active"))))))
                .build();

        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlMergeStatementPsStrategy strategy = new MySqlMergeStatementPsStrategy();
        assertThatThrownBy(() -> strategy.handle(stmt, specFactory, new AstContext()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("MySQL MERGE requires a WHEN NOT MATCHED THEN INSERT clause");
    }

    @Test
    void mergeWithWhenMatchedDelete_throwsUnsupportedOperationException() {
        MergeStatement stmt = MergeStatement.builder()
                .targetTable(new TableIdentifier("users"))
                .using(new MergeUsing(new TableIdentifier("users_updates", "src")))
                .onCondition(Comparison.eq(ColumnReference.of("users", "id"), ColumnReference.of("src", "id")))
                .actions(List.of(
                        new WhenMatchedDelete(null),
                        new WhenNotMatchedInsert(
                                List.of(ColumnReference.of("", "id"), ColumnReference.of("", "name")),
                                InsertData.InsertValues.of(ColumnReference.of("src", "id"), Literal.of("John")))))
                .build();

        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MySqlMergeStatementPsStrategy strategy = new MySqlMergeStatementPsStrategy();
        AstContext ctx = new AstContext();
        assertThatThrownBy(() -> strategy.handle(stmt, specFactory, ctx))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("MySQL does not support WHEN MATCHED THEN DELETE");
    }
}
