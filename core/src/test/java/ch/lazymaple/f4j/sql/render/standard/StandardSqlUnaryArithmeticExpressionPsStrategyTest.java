package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.UnaryArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlUnaryArithmeticExpressionPsStrategyTest {

    private StandardSqlUnaryArithmeticExpressionPsStrategy strategy;
    private AstToPreparedStatementSpecVisitor visitor;

    @BeforeEach
    void setUp() {
        strategy = new StandardSqlUnaryArithmeticExpressionPsStrategy();
        visitor = new AstToPreparedStatementSpecVisitor();
    }

    @Test
    void negationLiteral() {
        UnaryArithmeticExpression expression = ArithmeticExpression.negation(Literal.of(10));
        PreparedStatementSpec result = strategy.handle(expression, visitor, new AstContext());
        assertThat(result.sql()).isEqualTo("(-?)");
        assertThat(result.parameters()).containsExactly(10);
    }

    @Test
    void negationColumnReference() {
        UnaryArithmeticExpression expression = ArithmeticExpression.negation(ColumnReference.of("Customer", "score"));
        PreparedStatementSpec result = strategy.handle(expression, visitor, new AstContext());
        assertThat(result.sql()).isEqualTo("(-\"score\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void nestedNegation() {
        UnaryArithmeticExpression inner = ArithmeticExpression.negation(Literal.of(5));
        UnaryArithmeticExpression outer = ArithmeticExpression.negation(inner);
        PreparedStatementSpec result = strategy.handle(outer, visitor, new AstContext());
        assertThat(result.sql()).isEqualTo("(-(-?))");
        assertThat(result.parameters()).containsExactly(5);
    }
}
