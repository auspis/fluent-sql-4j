package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.ast.function.UnaryString.lower;
import static ch.lazymaple.f4j.sql.ast.function.UnaryString.upper;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UnaryStringPsStrategy;

class StandardSqlUnaryStringPsStrategyTest {

    private final UnaryStringPsStrategy strategy = new StandardSqlUnaryStringPsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory =
            AstToPreparedStatementSpecVisitor.builder().build();
    private final AstContext ctx = new AstContext();

    @Test
    void lowerWithLiteral() {
        var lowerCall = lower(Literal.of("HELLO WORLD"));

        PreparedStatementSpec result = strategy.handle(lowerCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("LOWER(?)");
        assertThat(result.parameters()).containsExactly("HELLO WORLD");
    }

    @Test
    void lowerWithColumn() {
        var lowerCall = lower(ColumnReference.of("users", "name"));

        PreparedStatementSpec result = strategy.handle(lowerCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("LOWER(\"name\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void upperWithLiteral() {
        var upperCall = upper(Literal.of("hello world"));

        PreparedStatementSpec result = strategy.handle(upperCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("UPPER(?)");
        assertThat(result.parameters()).containsExactly("hello world");
    }

    @Test
    void upperWithColumn() {
        var upperCall = upper(ColumnReference.of("products", "description"));

        PreparedStatementSpec result = strategy.handle(upperCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("UPPER(\"description\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void lowerWithEmptyString() {
        var lowerCall = lower(Literal.of(""));

        PreparedStatementSpec result = strategy.handle(lowerCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("LOWER(?)");
        assertThat(result.parameters()).containsExactly("");
    }

    @Test
    void upperWithSpecialCharacters() {
        var upperCall = upper(Literal.of("test@email.com"));

        PreparedStatementSpec result = strategy.handle(upperCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("UPPER(?)");
        assertThat(result.parameters()).containsExactly("test@email.com");
    }
}
