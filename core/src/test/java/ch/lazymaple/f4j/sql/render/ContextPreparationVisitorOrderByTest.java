package ch.lazymaple.f4j.sql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.ast.query.Sorting;

class ContextPreparationVisitorOrderByTest {

    private ContextPreparationVisitor visitor;

    @BeforeEach
    void setUp() {
        visitor = new ContextPreparationVisitor();
    }

    @Test
    void orderByClauseDoesNotAddFeatures() {
        // SELECT id, name FROM users ORDER BY id ASC
        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(
                        new ScalarExpressionProjection(ColumnReference.of("users", "id")),
                        new ScalarExpressionProjection(ColumnReference.of("users", "name"))))
                .from(From.fromTable("users"))
                .orderBy(OrderBy.of(Sorting.asc(ColumnReference.of("users", "id"))))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.features()).isEmpty();
    }

    @Test
    void multipleOrderByColumnsDoesNotAddFeatures() {
        // SELECT * FROM users ORDER BY name ASC, age DESC, created_at DESC
        SelectStatement statement = SelectStatement.builder()
                .from(From.fromTable("users"))
                .orderBy(OrderBy.of(
                        Sorting.asc(ColumnReference.of("users", "name")),
                        Sorting.desc(ColumnReference.of("users", "age")),
                        Sorting.desc(ColumnReference.of("users", "created_at"))))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.features()).isEmpty();
    }

    @Test
    void orderByAfterWherePreservesWhereFeature() {
        // SELECT * FROM users WHERE active = true ORDER BY name ASC
        SelectStatement statement = SelectStatement.builder()
                .from(From.fromTable("users"))
                .where(ch.lazymaple.f4j.sql.ast.query.Where.of(ch.lazymaple.f4j.sql.ast.predicate.Comparison.eq(
                        ColumnReference.of("users", "active"), Literal.of(true))))
                .orderBy(OrderBy.of(Sorting.asc(ColumnReference.of("users", "name"))))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.hasFeature(AstContext.Feature.WHERE)).isTrue();
        assertThat(result.features()).hasSize(1);
    }

    @Test
    void orderByWithExpressionSortingDoesNotAddFeatures() {
        // SELECT id, price FROM products ORDER BY price * quantity DESC
        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(
                        new ScalarExpressionProjection(ColumnReference.of("products", "id")),
                        new ScalarExpressionProjection(ColumnReference.of("products", "price"))))
                .from(From.fromTable("products"))
                .orderBy(
                        OrderBy.of(Sorting.desc(ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.multiplication(
                                ColumnReference.of("products", "price"), ColumnReference.of("products", "quantity")))))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.features()).isEmpty();
    }

    @Test
    void sortingDirectionAscendingDoesNotAddFeatures() {
        Sorting sorting = Sorting.asc(ColumnReference.of("table", "column"));
        AstContext ctx = new AstContext();

        AstContext result = sorting.accept(visitor, ctx);

        assertThat(result.features()).isEmpty();
        assertThat(result).isEqualTo(ctx);
    }

    @Test
    void sortingDirectionDescendingDoesNotAddFeatures() {
        Sorting sorting = Sorting.desc(ColumnReference.of("table", "column"));
        AstContext ctx = new AstContext();

        AstContext result = sorting.accept(visitor, ctx);

        assertThat(result.features()).isEmpty();
        assertThat(result).isEqualTo(ctx);
    }

    @Test
    void sortingDefaultDoesNotAddFeatures() {
        Sorting sorting = Sorting.by(ColumnReference.of("table", "column"));
        AstContext ctx = new AstContext();

        AstContext result = sorting.accept(visitor, ctx);

        assertThat(result.features()).isEmpty();
        assertThat(result).isEqualTo(ctx);
    }

    @Test
    void orderByWithExistingContextPreservesAllFeatures() {
        // SELECT * FROM t1 JOIN t2 ORDER BY t1.id ASC
        ch.lazymaple.f4j.sql.ast.query.OnJoin join = new ch.lazymaple.f4j.sql.ast.query.OnJoin(
                new ch.lazymaple.f4j.sql.ast.TableIdentifier("t1"),
                ch.lazymaple.f4j.sql.ast.query.OnJoin.JoinType.INNER,
                new ch.lazymaple.f4j.sql.ast.TableIdentifier("t2"),
                ch.lazymaple.f4j.sql.ast.predicate.Comparison.eq(
                        ColumnReference.of("t1", "id"), ColumnReference.of("t2", "t1_id")));

        SelectStatement statement = SelectStatement.builder()
                .from(From.of(join))
                .orderBy(OrderBy.of(Sorting.asc(ColumnReference.of("t1", "id"))))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.hasFeature(AstContext.Feature.JOIN_ON)).isTrue();
        assertThat(result.features()).hasSize(1);
    }
}
