package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlCastPsStrategyTest {

    private StandardSqlCastPsStrategy strategy;
    private AstToPreparedStatementSpecVisitor specFactory;
    private AstContext ctx;

    @BeforeEach
    void setUp() {
        strategy = new StandardSqlCastPsStrategy();
        specFactory = new AstToPreparedStatementSpecVisitor();
        ctx = new AstContext();
    }

    @Test
    void handleCastWithLiteral() {
        // Given
        Cast cast = Cast.of(Literal.of("hello"), DataType.varchar(100));

        // When
        PreparedStatementSpec result = strategy.handle(cast, specFactory, ctx);

        // Then
        assertThat(result.sql()).isEqualTo("CAST(? AS VARCHAR(100))");
        assertThat(result.parameters()).containsExactly("hello");
    }

    @Test
    void handleCastWithColumnReference() {
        // Given
        Cast cast = Cast.of(ColumnReference.of("users", "user_id"), DataType.varchar(50));

        // When
        PreparedStatementSpec result = strategy.handle(cast, specFactory, ctx);

        // Then
        assertThat(result.sql()).isEqualTo("CAST(\"user_id\" AS VARCHAR(50))");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleCastWithDifferentDataTypes() {
        // Given INT cast
        Cast intCast = Cast.of(Literal.of("123"), DataType.integer());

        // When
        PreparedStatementSpec intResult = strategy.handle(intCast, specFactory, ctx);

        // Then
        assertThat(intResult.sql()).isEqualTo("CAST(? AS INTEGER)");
        assertThat(intResult.parameters()).containsExactly("123");

        // Given DATE cast
        Cast dateCast = Cast.of(Literal.of("2023-01-01"), DataType.date());

        // When
        PreparedStatementSpec dateResult = strategy.handle(dateCast, specFactory, ctx);

        // Then
        assertThat(dateResult.sql()).isEqualTo("CAST(? AS DATE)");
        assertThat(dateResult.parameters()).containsExactly("2023-01-01");
    }
}
