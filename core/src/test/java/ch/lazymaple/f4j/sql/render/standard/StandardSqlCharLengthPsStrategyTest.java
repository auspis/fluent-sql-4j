package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.CharLength;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlCharLengthPsStrategyTest {

    @Test
    void handlesCharLengthWithLiteralString() {
        var strategy = new StandardSqlCharLengthPsStrategy();
        var charLength = new CharLength(Literal.of("Hello World"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(charLength, visitor, ctx);

        assertThat(result.sql()).isEqualTo("CHAR_LENGTH(?)");
        assertThat(result.parameters()).containsExactly("Hello World");
    }

    @Test
    void handlesCharLengthWithColumnReference() {
        var strategy = new StandardSqlCharLengthPsStrategy();
        var charLength = new CharLength(ColumnReference.of("users", "email"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(charLength, visitor, ctx);

        assertThat(result.sql()).isEqualTo("CHAR_LENGTH(\"email\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }

    @Test
    void handlesCharLengthWithTableColumn() {
        var strategy = new StandardSqlCharLengthPsStrategy();
        var charLength = new CharLength(ColumnReference.of("products", "description"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(charLength, visitor, ctx);

        assertThat(result.sql()).isEqualTo("CHAR_LENGTH(\"description\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }

    @Test
    void handlesCharLengthWithAliasedColumn() {
        var strategy = new StandardSqlCharLengthPsStrategy();
        var charLength = new CharLength(ColumnReference.of("u", "username"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(charLength, visitor, ctx);

        assertThat(result.sql()).isEqualTo("CHAR_LENGTH(\"username\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }
}
