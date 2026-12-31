package ch.lazymaple.f4j.sql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.function.DenseRank;
import ch.lazymaple.f4j.sql.ast.function.Lag;
import ch.lazymaple.f4j.sql.ast.function.Lead;
import ch.lazymaple.f4j.sql.ast.function.Ntile;
import ch.lazymaple.f4j.sql.ast.function.OverClause;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.ast.query.Sorting;

class ContextPreparationVisitorWindowFunctionsTest {

    private ContextPreparationVisitor visitor;

    @BeforeEach
    void setUp() {
        visitor = new ContextPreparationVisitor();
    }

    @Test
    void denseRankWithOverClauseDetectsWindowFeature() {
        OverClause over = OverClause.builder()
                .partitionBy(ColumnReference.of("users", "department"))
                .orderBy(Sorting.desc(ColumnReference.of("users", "salary")))
                .build();

        DenseRank denseRank = new DenseRank(over);

        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(denseRank)))
                .from(From.fromTable("users"))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.hasFeature(AstContext.Feature.WINDOW_FUNCTION)).isTrue();
    }

    @Test
    void lagWithOverClauseDetectsWindowFeature() {
        OverClause over = OverClause.builder()
                .orderBy(Sorting.asc(ColumnReference.of("users", "hire_date")))
                .build();

        Lag lag = new Lag(ColumnReference.of("users", "salary"), 1, null, over);

        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(lag)))
                .from(From.fromTable("users"))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.hasFeature(AstContext.Feature.WINDOW_FUNCTION)).isTrue();
    }

    @Test
    void leadWithoutOverClauseStillDetectsWindowFeature() {
        Lead lead = new Lead(ColumnReference.of("users", "salary"), 1, null, null);

        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(lead)))
                .from(From.fromTable("users"))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.hasFeature(AstContext.Feature.WINDOW_FUNCTION)).isTrue();
    }

    @Test
    void ntileWithOverClauseDetectsWindowFeature() {
        OverClause over = OverClause.builder()
                .orderBy(Sorting.desc(ColumnReference.of("users", "salary")))
                .build();

        Ntile ntile = new Ntile(4, over);

        SelectStatement statement = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ntile)))
                .from(From.fromTable("users"))
                .build();

        AstContext result = statement.accept(visitor, new AstContext());

        assertThat(result.hasFeature(AstContext.Feature.WINDOW_FUNCTION)).isTrue();
    }
}
