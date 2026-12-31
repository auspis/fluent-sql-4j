package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.BinaryArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticOperator;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlScalarExpressionProjectionPsStrategyTest {

    private StandardSqlScalarExpressionProjectionPsStrategy strategy;
    private AstToPreparedStatementSpecVisitor specFactory;

    @BeforeEach
    public void beforeEach() {
        strategy = new StandardSqlScalarExpressionProjectionPsStrategy();
        specFactory = new AstToPreparedStatementSpecVisitor();
    }

    @Test
    void noAlias() {
        ScalarExpression expr = Literal.of(1);
        ScalarExpressionProjection projection = new ScalarExpressionProjection(expr);
        PreparedStatementSpec dto = strategy.handle(projection, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("?");
        assertThat(dto.parameters()).containsExactly(1);
    }

    @Test
    void alias() {
        ScalarExpression expr = ColumnReference.of("", "bar");
        ScalarExpressionProjection projection = new ScalarExpressionProjection(expr, new Alias("aliasName"));
        PreparedStatementSpec dto = strategy.handle(projection, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("\"bar\" AS \"aliasName\"");
        assertThat(dto.parameters()).isEmpty();
    }

    @Test
    void doesNotAddAliasIfAliasIsBlank() {
        ScalarExpression expr = Literal.of("x");
        ScalarExpressionProjection projection = new ScalarExpressionProjection(expr, new Alias("   "));
        PreparedStatementSpec dto = strategy.handle(projection, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("?");
        assertThat(dto.parameters()).containsExactly("x");
    }

    @Test
    void propagatesParametersFromExpression() {
        ScalarExpression expr =
                new BinaryArithmeticExpression(Literal.of(42), ArithmeticOperator.ADDITION, Literal.of("foo"));
        ScalarExpressionProjection projection = new ScalarExpressionProjection(expr, new Alias("a"));
        PreparedStatementSpec dto = strategy.handle(projection, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("(? + ?) AS \"a\"");
        assertThat(dto.parameters()).containsExactly(42, "foo");
    }
}
