package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.Length;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlLengthPsStrategyTest {

    @Test
    void handlesLengthWithLiteralString() {
        var strategy = new StandardSqlLengthPsStrategy();
        var length = new Length(Literal.of("Hello World"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(length, visitor, ctx);

        assertThat(result.sql()).isEqualTo("LENGTH(?)");
        assertThat(result.parameters()).containsExactly("Hello World");
    }

    @Test
    void handlesLengthWithColumnReference() {
        var strategy = new StandardSqlLengthPsStrategy();
        var length = new Length(ColumnReference.of("users", "email"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(length, visitor, ctx);

        assertThat(result.sql()).isEqualTo("LENGTH(\"email\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }

    @Test
    void handlesLengthWithColumnOnly() {
        var strategy = new StandardSqlLengthPsStrategy();
        var length = new Length(ColumnReference.of("products", "description"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(length, visitor, ctx);

        assertThat(result.sql()).isEqualTo("LENGTH(\"description\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }

    @Test
    void handlesLengthWithTableAlias() {
        var strategy = new StandardSqlLengthPsStrategy();
        var length = new Length(ColumnReference.of("p", "product_name"));
        var visitor = new AstToPreparedStatementSpecVisitor();
        var ctx = new AstContext();

        PreparedStatementSpec result = strategy.handle(length, visitor, ctx);

        assertThat(result.sql()).isEqualTo("LENGTH(\"product_name\")");
        assertThat(result.parameters()).isEqualTo(List.of());
    }
}
