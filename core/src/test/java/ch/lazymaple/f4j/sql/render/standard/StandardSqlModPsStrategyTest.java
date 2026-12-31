package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.Mod;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlModPsStrategyTest {

    @Test
    void handlesModWithTwoLiterals() {
        var strategy = new StandardSqlModPsStrategy();
        var mod = new Mod(Literal.of(10), Literal.of(3));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(mod, visitor, ctx);

        assertThat(result.sql()).isEqualTo("MOD(?, ?)");
        assertThat(result.parameters()).containsExactly(10, 3);
    }

    @Test
    void handlesModWithColumnAndLiteral() {
        var strategy = new StandardSqlModPsStrategy();
        var mod = new Mod(ColumnReference.of("orders", "total"), Literal.of(100));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(mod, visitor, ctx);

        assertThat(result.sql()).isEqualTo("MOD(\"total\", ?)");
        assertThat(result.parameters()).containsExactly(100);
    }

    @Test
    void handlesModWithTwoColumns() {
        var strategy = new StandardSqlModPsStrategy();
        var mod =
                new Mod(ColumnReference.of("calculations", "dividend"), ColumnReference.of("calculations", "divisor"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(mod, visitor, ctx);

        assertThat(result.sql()).isEqualTo("MOD(\"dividend\", \"divisor\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }

    @Test
    void handlesModWithLiteralAndColumn() {
        var strategy = new StandardSqlModPsStrategy();
        var mod = new Mod(Literal.of(25), ColumnReference.of("settings", "page_size"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(mod, visitor, ctx);

        assertThat(result.sql()).isEqualTo("MOD(?, \"page_size\")");
        assertThat(result.parameters()).containsExactly(25);
    }
}
