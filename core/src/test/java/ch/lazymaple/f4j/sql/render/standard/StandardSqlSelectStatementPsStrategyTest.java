package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.CountStar;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.query.AggregateCallProjection;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.GroupBy;
import ch.lazymaple.f4j.sql.ast.query.Having;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.ast.query.Sorting;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

class StandardSqlSelectStatementPsStrategyTest {

    private final StandardSqlSelectStatementPsStrategy strategy = new StandardSqlSelectStatementPsStrategy();
    private final AstToPreparedStatementSpecVisitor astToPsSpecVisitor = new AstToPreparedStatementSpecVisitor();
    private final AstContext ctx = new AstContext();
    private final PreparedStatementSpecFactory specFactory = new PreparedStatementSpecFactory(
            AstToPreparedStatementSpecVisitor.builder().build());

    @Test
    void star() {
        SelectStatement statement = SelectStatement.builder()
                .from(From.of(new TableIdentifier("users")))
                .build();

        PreparedStatementSpec spec = strategy.handle(statement, astToPsSpecVisitor, ctx);
        assertThat(spec.sql()).isEqualTo("SELECT * FROM \"users\"");
        assertThat(spec.parameters()).isEmpty();
    }

    @Test
    void fullQueryWithWhereGroupHavingOrderFetch() {
        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(
                        new ScalarExpressionProjection(ColumnReference.of("p", "category")),
                        new AggregateCallProjection(new CountStar())))
                .from(From.fromTable("products", "p"))
                .where(Where.andOf(
                        Comparison.gt(ColumnReference.of("p", "price"), Literal.of(100)),
                        Comparison.eq(ColumnReference.of("p", "available"), Literal.of(true))))
                .groupBy(GroupBy.of(ColumnReference.of("p", "category")))
                .having(Having.of(Comparison.gt(new CountStar(), Literal.of(5))))
                .orderBy(OrderBy.of(Sorting.asc(ColumnReference.of("p", "category"))))
                .fetch(new ch.lazymaple.f4j.sql.ast.query.Fetch(10L, 3L))
                .build();

        PreparedStatementSpec spec = strategy.handle(statement, astToPsSpecVisitor, ctx);
        assertThat(spec.sql()).isEqualTo("""
            SELECT \"category\", COUNT(*) \
            FROM \"products\" AS \"p\" \
            WHERE (\"price\" > ?) \
            AND (\"available\" = ?) \
            GROUP BY \"category\" \
            HAVING COUNT(*) > ? \
            ORDER BY \"category\" ASC \
            OFFSET 10 ROWS FETCH NEXT 3 ROWS ONLY\
            """);
        assertThat(spec.parameters()).containsExactly(100, true, 5);
    }

    @Test
    void alias() {
        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(
                        new ScalarExpressionProjection(ColumnReference.of("u", "id")),
                        new ScalarExpressionProjection(ColumnReference.of("u", "name"))))
                .from(From.fromTable("users", "u"))
                .build();

        PreparedStatementSpec spec = strategy.handle(statement, astToPsSpecVisitor, ctx);
        assertThat(spec.sql()).isEqualTo("""
            SELECT \"id\", \"name\" FROM \"users\" AS \"u\"\
            """);
        assertThat(spec.parameters()).isEmpty();
    }

    @Test
    void where() {
        SelectStatement statement = SelectStatement.builder()
                .from(From.fromTable("products"))
                .where(Where.andOf(
                        Comparison.gt(ColumnReference.of("products", "price"), Literal.of(50)),
                        Comparison.eq(ColumnReference.of("products", "category"), Literal.of("electronics"))))
                .build();

        PreparedStatementSpec spec = strategy.handle(statement, astToPsSpecVisitor, ctx);
        assertThat(spec.sql()).isEqualTo("""
            SELECT * FROM \"products\" \
            WHERE (\"price\" > ?) \
            AND (\"category\" = ?)\
            """);
        assertThat(spec.parameters()).containsExactly(50, "electronics");
    }

    @Test
    void groupByAndHaving() {
        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(
                        new ScalarExpressionProjection(ColumnReference.of("employees", "department")),
                        new AggregateCallProjection(new CountStar())))
                .from(From.fromTable("employees"))
                .groupBy(GroupBy.of(ColumnReference.of("employees", "department")))
                .having(Having.of(Comparison.gt(new CountStar(), Literal.of(10))))
                .build();

        PreparedStatementSpec spec = strategy.handle(statement, astToPsSpecVisitor, ctx);
        assertThat(spec.sql()).isEqualTo("""
            SELECT \"department\", COUNT(*) \
            FROM \"employees\" \
            GROUP BY \"department\" \
            HAVING COUNT(*) > ?\
            """);
        assertThat(spec.parameters()).containsExactly(10);
    }

    @Test
    void orderBy() {
        SelectStatement statement = SelectStatement.builder()
                .from(From.of(new TableIdentifier("orders")))
                .orderBy(OrderBy.of(Sorting.desc(ColumnReference.of("orders", "orderDate"))))
                .build();

        PreparedStatementSpec spec = strategy.handle(statement, astToPsSpecVisitor, ctx);
        assertThat(spec.sql()).isEqualTo("""
            SELECT * \
            FROM \"orders\" \
            ORDER BY \"orderDate\" DESC\
            """);
        assertThat(spec.parameters()).isEmpty();
    }

    @Test
    void join() {
        var t1 = new TableIdentifier("t1");
        var t2 = new TableIdentifier("t2");
        var join = new OnJoin(
                t1,
                OnJoin.JoinType.INNER,
                t2,
                Comparison.eq(ColumnReference.of("t1", "id"), ColumnReference.of("t2", "t1_id")));
        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(
                        new ScalarExpressionProjection(ColumnReference.of("t1", "id")),
                        new ScalarExpressionProjection(ColumnReference.of("t2", "name"))))
                .from(From.of(join))
                .build();

        // Use PreparedStatementSpecFactory to trigger context-aware rendering with ContextPreparationVisitor
        PreparedStatementSpec spec = specFactory.create(statement);
        assertThat(spec.sql()).isEqualTo("""
            SELECT \"t1\".\"id\", \"t2\".\"name\" \
            FROM \"t1\" INNER JOIN \"t2\" \
            ON \"t1\".\"id\" = \"t2\".\"t1_id\"\
            """);
        assertThat(spec.parameters()).isEmpty();
    }
}
