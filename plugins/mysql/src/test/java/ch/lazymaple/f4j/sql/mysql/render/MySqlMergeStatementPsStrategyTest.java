package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.dml.MergeStatement;
import ch.lazymaple.f4j.sql.ast.dml.MergeUsing;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;

class MySqlMergeStatementPsStrategyTest {

    @Test
    void handle_shouldBeRefused() {
        final MySqlMergeStatementPsStrategy strategy = new MySqlMergeStatementPsStrategy();
        final MergeStatement merge = MergeStatement.builder()
                .targetTable(new TableIdentifier("users"))
                .using(new MergeUsing(new TableIdentifier("users_updates", "src")))
                .onCondition(Comparison.eq(ColumnReference.of("users", "id"), ColumnReference.of("src", "id")))
                .actions(List.of(new WhenNotMatchedInsert(
                        List.of(ColumnReference.of("", "id")), InsertValues.of(ColumnReference.of("src", "id")))))
                .build();
        final AstToPreparedStatementSpecVisitor visitor = new AstToPreparedStatementSpecVisitor();
        final AstContext ctx = new AstContext();

        assertThatThrownBy(() -> strategy.handle(merge, visitor, ctx))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("MySQL does not support MERGE: use insertInto(...) with onDuplicateKeyUpdate()");
    }
}
