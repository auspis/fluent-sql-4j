package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlWhenNotMatchedInsertPsStrategyTest {

    private StandardSqlWhenNotMatchedInsertPsStrategy strategy;
    private AstToPreparedStatementSpecVisitor visitor;
    private AstContext ctx;

    @BeforeEach
    void setUp() {
        strategy = new StandardSqlWhenNotMatchedInsertPsStrategy();
        visitor = new AstToPreparedStatementSpecVisitor();
        ctx = new AstContext();
    }

    @Test
    void withoutConditionOrColumns() {
        InsertValues insertData = InsertValues.of(Literal.of("New Name"), Literal.of(100));
        WhenNotMatchedInsert action = new WhenNotMatchedInsert(null, List.of(), insertData);

        PreparedStatementSpec result = strategy.handle(action, visitor, ctx);

        assertThat(result.sql()).isEqualTo("WHEN NOT MATCHED THEN INSERT VALUES (?, ?)");
        assertThat(result.parameters()).containsExactly("New Name", 100);
    }

    @Test
    void withColumns() {
        List<ColumnReference> columns = List.of(ColumnReference.of("", "name"), ColumnReference.of("", "amount"));
        InsertValues insertData = InsertValues.of(Literal.of("Item"), Literal.of(250));
        WhenNotMatchedInsert action = new WhenNotMatchedInsert(null, columns, insertData);

        PreparedStatementSpec result = strategy.handle(action, visitor, ctx);

        assertThat(result.sql()).isEqualTo("WHEN NOT MATCHED THEN INSERT (\"name\", \"amount\") VALUES (?, ?)");
        assertThat(result.parameters()).containsExactly("Item", 250);
    }

    @Test
    void withCondition() {
        Comparison condition = Comparison.gt(ColumnReference.of("source", "priority"), Literal.of(5));
        InsertValues insertData = InsertValues.of(Literal.of("High Priority"));
        WhenNotMatchedInsert action = new WhenNotMatchedInsert(condition, List.of(), insertData);

        PreparedStatementSpec result = strategy.handle(action, visitor, ctx);

        assertThat(result.sql()).isEqualTo("WHEN NOT MATCHED AND \"priority\" > ? THEN INSERT VALUES (?)");
        assertThat(result.parameters()).containsExactly(5, "High Priority");
    }

    @Test
    void withConditionAndColumns() {
        Comparison condition = Comparison.eq(ColumnReference.of("source", "type"), Literal.of("new"));
        List<ColumnReference> columns =
                List.of(ColumnReference.of("", "id"), ColumnReference.of("", "name"), ColumnReference.of("", "value"));
        InsertValues insertData = InsertValues.of(Literal.of(999), Literal.of("Test"), Literal.of(42.5));
        WhenNotMatchedInsert action = new WhenNotMatchedInsert(condition, columns, insertData);

        PreparedStatementSpec result = strategy.handle(action, visitor, ctx);

        assertThat(result.sql())
                .isEqualTo(
                        "WHEN NOT MATCHED AND \"type\" = ? THEN INSERT (\"id\", \"name\", \"value\") VALUES (?, ?, ?)");
        assertThat(result.parameters()).containsExactly("new", 999, "Test", 42.5);
    }

    @Test
    void withJoinOnContext() {
        AstContext onCtx = new AstContext(AstContext.Feature.JOIN_ON);
        List<ColumnReference> columns = List.of(ColumnReference.of("", "id"), ColumnReference.of("", "name"));
        InsertValues insertData = InsertValues.of(ColumnReference.of("src", "id"), ColumnReference.of("src", "name"));
        WhenNotMatchedInsert action = new WhenNotMatchedInsert(null, columns, insertData);

        PreparedStatementSpec result = strategy.handle(action, visitor, onCtx);

        assertThat(result.sql())
                .isEqualTo("WHEN NOT MATCHED THEN INSERT (\"id\", \"name\") VALUES (\"src\".\"id\", \"src\".\"name\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void withConditionAndColumnReferencesFromSource() {
        AstContext onCtx = new AstContext(AstContext.Feature.JOIN_ON);
        Comparison condition = Comparison.eq(ColumnReference.of("source", "status"), Literal.of("active"));
        List<ColumnReference> columns = List.of(ColumnReference.of("", "id"), ColumnReference.of("", "status"));
        InsertValues insertData = InsertValues.of(ColumnReference.of("src", "id"), ColumnReference.of("src", "status"));
        WhenNotMatchedInsert action = new WhenNotMatchedInsert(condition, columns, insertData);

        PreparedStatementSpec result = strategy.handle(action, visitor, onCtx);

        assertThat(result.sql())
                .isEqualTo(
                        "WHEN NOT MATCHED AND \"source\".\"status\" = ? THEN INSERT (\"id\", \"status\") VALUES (\"src\".\"id\", \"src\".\"status\")");
        assertThat(result.parameters()).containsExactly("active");
    }
}
