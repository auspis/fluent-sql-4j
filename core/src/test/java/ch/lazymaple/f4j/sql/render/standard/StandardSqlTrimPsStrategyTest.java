package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.ast.function.Trim.trim;
import static ch.lazymaple.f4j.sql.ast.function.Trim.trimBoth;
import static ch.lazymaple.f4j.sql.ast.function.Trim.trimLeading;
import static ch.lazymaple.f4j.sql.ast.function.Trim.trimTrailing;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.TrimPsStrategy;

class StandardSqlTrimPsStrategyTest {

    private final TrimPsStrategy strategy = new StandardSqlTrimPsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory =
            AstToPreparedStatementSpecVisitor.builder().build();
    private final AstContext ctx = new AstContext();

    @Test
    void simpleTrimWithLiteral() {
        var trimCall = trim(Literal.of("  hello  "));

        PreparedStatementSpec result = strategy.handle(trimCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TRIM(?)");
        assertThat(result.parameters()).containsExactly("  hello  ");
    }

    @Test
    void trimWithColumn() {
        var trimCall = trim(ColumnReference.of("users", "name"));

        PreparedStatementSpec result = strategy.handle(trimCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TRIM(\"name\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void trimBothWithLiteral() {
        var trimCall = trimBoth(Literal.of("  test  "));

        PreparedStatementSpec result = strategy.handle(trimCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TRIM(BOTH FROM ?)");
        assertThat(result.parameters()).containsExactly("  test  ");
    }

    @Test
    void trimLeadingWithColumn() {
        var trimCall = trimLeading(ColumnReference.of("users", "description"));

        PreparedStatementSpec result = strategy.handle(trimCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TRIM(LEADING FROM \"description\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void trimTrailingWithLiteral() {
        var trimCall = trimTrailing(Literal.of("  data  "));

        PreparedStatementSpec result = strategy.handle(trimCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TRIM(TRAILING FROM ?)");
        assertThat(result.parameters()).containsExactly("  data  ");
    }

    @Test
    void trimWithCharactersToRemoveAndLiteral() {
        var trimCall = trim(Literal.of("*"), Literal.of("*hello*"));

        PreparedStatementSpec result = strategy.handle(trimCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TRIM(? FROM ?)");
        assertThat(result.parameters()).containsExactly("*", "*hello*");
    }

    @Test
    void trimBothWithCharactersToRemoveAndColumn() {
        var trimCall = trimBoth(Literal.of(" "), ColumnReference.of("users", "title"));

        PreparedStatementSpec result = strategy.handle(trimCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TRIM(BOTH ? FROM \"title\")");
        assertThat(result.parameters()).containsExactly(" ");
    }

    @Test
    void trimLeadingWithCharactersToRemoveMixed() {
        var trimCall = trimLeading(ColumnReference.of("config", "prefix"), Literal.of("prefix_data"));

        PreparedStatementSpec result = strategy.handle(trimCall, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TRIM(LEADING \"prefix\" FROM ?)");
        assertThat(result.parameters()).containsExactly("prefix_data");
    }
}
