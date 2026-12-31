package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.Power;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlPowerPsStrategyTest {

    @Test
    void handlesPowerWithTwoLiterals() {
        var strategy = new StandardSqlPowerPsStrategy();
        var power = new Power(Literal.of(2), Literal.of(8));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(power, visitor, ctx);

        assertThat(result.sql()).isEqualTo("POWER(?, ?)");
        assertThat(result.parameters()).containsExactly(2, 8);
    }

    @Test
    void handlesPowerWithColumnAndLiteral() {
        var strategy = new StandardSqlPowerPsStrategy();
        var power = new Power(ColumnReference.of("calculations", "base"), Literal.of(3));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(power, visitor, ctx);

        assertThat(result.sql()).isEqualTo("POWER(\"base\", ?)");
        assertThat(result.parameters()).containsExactly(3);
    }

    @Test
    void handlesPowerWithTwoColumns() {
        var strategy = new StandardSqlPowerPsStrategy();
        var power = new Power(ColumnReference.of("math", "base"), ColumnReference.of("math", "exponent"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(power, visitor, ctx);

        assertThat(result.sql()).isEqualTo("POWER(\"base\", \"exponent\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }

    @Test
    void handlesPowerWithLiteralAndColumn() {
        var strategy = new StandardSqlPowerPsStrategy();
        var power = new Power(Literal.of(10), ColumnReference.of("settings", "log_level"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(power, visitor, ctx);

        assertThat(result.sql()).isEqualTo("POWER(?, \"log_level\")");
        assertThat(result.parameters()).containsExactly(10);
    }
}
