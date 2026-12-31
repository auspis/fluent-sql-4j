package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.CurrentDate;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlCurrentDatePsStrategyTest {

    private StandardSqlCurrentDatePsStrategy strategy;
    private AstToPreparedStatementSpecVisitor visitor;
    private AstContext ctx;

    @BeforeEach
    void setUp() {
        strategy = new StandardSqlCurrentDatePsStrategy();
        visitor = new AstToPreparedStatementSpecVisitor();
        ctx = new AstContext();
    }

    @Test
    void handleCurrentDate() {
        // Given
        CurrentDate currentDate = new CurrentDate();

        // When
        PreparedStatementSpec result = strategy.handle(currentDate, visitor, ctx);

        // Then
        assertThat(result.sql()).isEqualTo("CURRENT_DATE");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleCurrentDateMultipleCalls() {
        // Given
        CurrentDate currentDate = new CurrentDate();

        // When - multiple calls should return same result
        PreparedStatementSpec result1 = strategy.handle(currentDate, visitor, ctx);
        PreparedStatementSpec result2 = strategy.handle(currentDate, visitor, ctx);

        // Then
        assertThat(result1.sql()).isEqualTo("CURRENT_DATE");
        assertThat(result1.parameters()).isEmpty();
        assertThat(result2.sql()).isEqualTo("CURRENT_DATE");
        assertThat(result2.parameters()).isEmpty();
    }
}
