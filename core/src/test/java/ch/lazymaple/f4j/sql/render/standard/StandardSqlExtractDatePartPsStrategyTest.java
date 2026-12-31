package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.ExtractDatePart;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlExtractDatePartPsStrategyTest {

    @Test
    void handlesExtractYearFromColumn() {
        var strategy = new StandardSqlExtractDatePartPsStrategy();
        var extractYear = ExtractDatePart.year(ColumnReference.of("orders", "created_date"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(extractYear, visitor, ctx);

        assertThat(result.sql()).isEqualTo("EXTRACT(YEAR FROM \"created_date\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }

    @Test
    void handlesExtractMonthFromLiteral() {
        var strategy = new StandardSqlExtractDatePartPsStrategy();
        var extractMonth = ExtractDatePart.month(Literal.of("2023-12-25"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(extractMonth, visitor, ctx);

        assertThat(result.sql()).isEqualTo("EXTRACT(MONTH FROM ?)");
        assertThat(result.parameters()).containsExactly("2023-12-25");
    }

    @Test
    void handlesExtractDayFromColumn() {
        var strategy = new StandardSqlExtractDatePartPsStrategy();
        var extractDay = ExtractDatePart.day(ColumnReference.of("events", "event_date"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(extractDay, visitor, ctx);

        assertThat(result.sql()).isEqualTo("EXTRACT(DAY FROM \"event_date\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handlesExtractWithComplexDateExpression() {
        var strategy = new StandardSqlExtractDatePartPsStrategy();
        var extractYear = ExtractDatePart.year(Literal.of("2023-06-15"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(extractYear, visitor, ctx);

        assertThat(result.sql()).isEqualTo("EXTRACT(YEAR FROM ?)");
        assertThat(result.parameters()).containsExactly("2023-06-15");
    }
}
