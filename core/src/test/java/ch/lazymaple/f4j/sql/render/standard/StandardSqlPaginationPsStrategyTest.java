package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.Fetch;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.FetchPsStrategy;

class StandardSqlPaginationPsStrategyTest {

    private final FetchPsStrategy strategy = new StandardSqlPaginationPsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();
    private final AstContext ctx = new AstContext();

    @Test
    void handleLimitOnly() {
        Fetch pagination = new Fetch(0L, 10L);

        PreparedStatementSpec result = strategy.handle(pagination, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("FETCH NEXT 10 ROWS ONLY");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleLimitWithOffsetPage1() {
        Fetch pagination = new Fetch(0L, 5L);

        PreparedStatementSpec result = strategy.handle(pagination, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("FETCH NEXT 5 ROWS ONLY");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleLimitWithOffsetPage2() {
        Fetch pagination = new Fetch(10L, 10L);

        PreparedStatementSpec result = strategy.handle(pagination, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("OFFSET 10 ROWS FETCH NEXT 10 ROWS ONLY");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleLimitWithOffsetPage3() {
        Fetch pagination = new Fetch(10L, 5L);

        PreparedStatementSpec result = strategy.handle(pagination, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("OFFSET 10 ROWS FETCH NEXT 5 ROWS ONLY");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleLimitWithOffsetLargePage() {
        Fetch pagination = new Fetch(80L, 20L);

        PreparedStatementSpec result = strategy.handle(pagination, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("OFFSET 80 ROWS FETCH NEXT 20 ROWS ONLY");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleLimitWithOffsetCalculation() {
        Fetch pagination = new Fetch(45L, 15L);

        PreparedStatementSpec result = strategy.handle(pagination, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("OFFSET 45 ROWS FETCH NEXT 15 ROWS ONLY");
        assertThat(result.parameters()).isEmpty();
    }
}
