package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.ast.function.UnaryNumeric.abs;
import static ch.lazymaple.f4j.sql.ast.function.UnaryNumeric.ceil;
import static ch.lazymaple.f4j.sql.ast.function.UnaryNumeric.floor;
import static ch.lazymaple.f4j.sql.ast.function.UnaryNumeric.sqrt;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UnaryNumericPsStrategy;

class StandardSqlUnaryNumericPsStrategyTest {

    private final UnaryNumericPsStrategy strategy = new StandardSqlUnaryNumericPsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory =
            AstToPreparedStatementSpecVisitor.builder().build();
    private final AstContext ctx = new AstContext();

    @Test
    void absWithLiteral() {
        var absCall = abs(-42);

        PreparedStatementSpec result = strategy.handle(absCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("ABS(?)");
        assertThat(result.parameters()).containsExactly(-42);
    }

    @Test
    void absWithColumn() {
        var absCall = abs(ColumnReference.of("transactions", "amount"));

        PreparedStatementSpec result = strategy.handle(absCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("ABS(\"amount\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void ceilWithLiteral() {
        var ceilCall = ceil(3.14);

        PreparedStatementSpec result = strategy.handle(ceilCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("CEIL(?)");
        assertThat(result.parameters()).containsExactly(3.14);
    }

    @Test
    void floorWithColumn() {
        var floorCall = floor(ColumnReference.of("sales", "price"));

        PreparedStatementSpec result = strategy.handle(floorCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("FLOOR(\"price\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void sqrtWithLiteral() {
        var sqrtCall = sqrt(Literal.of(16));

        PreparedStatementSpec result = strategy.handle(sqrtCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("SQRT(?)");
        assertThat(result.parameters()).containsExactly(16);
    }

    @Test
    void sqrtWithColumn() {
        var sqrtCall = sqrt(ColumnReference.of("geometry", "area"));

        PreparedStatementSpec result = strategy.handle(sqrtCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("SQRT(\"area\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void ceilWithExpressionLiteral() {
        var ceilCall = ceil(Literal.of(2.9));

        PreparedStatementSpec result = strategy.handle(ceilCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("CEIL(?)");
        assertThat(result.parameters()).containsExactly(2.9);
    }

    @Test
    void absWithFloatValue() {
        var absCall = abs(-7.5f);

        PreparedStatementSpec result = strategy.handle(absCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("ABS(?)");
        assertThat(result.parameters()).containsExactly(-7.5f);
    }
}
