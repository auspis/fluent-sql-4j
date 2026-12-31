package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.Round;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlRoundPsStrategyTest {

    private StandardSqlRoundPsStrategy strategy;
    private AstToPreparedStatementSpecVisitor visitor;
    private AstContext ctx;

    @BeforeEach
    void setUp() {
        strategy = new StandardSqlRoundPsStrategy();
        visitor = AstToPreparedStatementSpecVisitor.builder().build();
        ctx = new AstContext();
    }

    @Test
    void roundWithLiteralOnly() {
        Round round = Round.of(Literal.of(3.14159));

        PreparedStatementSpec result = strategy.handle(round, visitor, ctx);

        assertThat(result.sql()).isEqualTo("ROUND(?)");
        assertThat(result.parameters()).containsExactly(3.14159);
    }

    @Test
    void roundWithLiteralAndDecimalPlaces() {
        Round round = new Round(Literal.of(3.14159), Literal.of(2));

        PreparedStatementSpec result = strategy.handle(round, visitor, ctx);

        assertThat(result.sql()).isEqualTo("ROUND(?, ?)");
        assertThat(result.parameters()).containsExactly(3.14159, 2);
    }

    @Test
    void roundWithColumnOnly() {
        Round round = Round.of(ColumnReference.of("products", "price"));

        PreparedStatementSpec result = strategy.handle(round, visitor, ctx);

        assertThat(result.sql()).isEqualTo("ROUND(\"price\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void roundWithColumnAndDecimalPlaces() {
        Round round = Round.of(ColumnReference.of("products", "price"), 2);

        PreparedStatementSpec result = strategy.handle(round, visitor, ctx);

        assertThat(result.sql()).isEqualTo("ROUND(\"price\", ?)");
        assertThat(result.parameters()).containsExactly(2);
    }

    @Test
    void roundWithMixedExpressions() {
        Round round = new Round(ColumnReference.of("orders", "amount"), Literal.of(3));

        PreparedStatementSpec result = strategy.handle(round, visitor, ctx);

        assertThat(result.sql()).isEqualTo("ROUND(\"amount\", ?)");
        assertThat(result.parameters()).containsExactly(3);
    }
}
