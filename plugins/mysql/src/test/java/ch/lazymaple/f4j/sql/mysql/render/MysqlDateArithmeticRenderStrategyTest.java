package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.CurrentDate;
import ch.lazymaple.f4j.sql.ast.function.DateArithmetic;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.ast.function.Interval.IntervalUnit;
import ch.lazymaple.f4j.sql.mysql.MysqlAstToPreparedStatementSpecVisitorFactory;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlDateArithmeticRenderStrategyTest {

    private MysqlDateArithmeticRenderStrategy strategy;
    private AstToPreparedStatementSpecVisitor specFactory;

    @BeforeEach
    public void setUp() {
        strategy = new MysqlDateArithmeticRenderStrategy();
        specFactory = MysqlAstToPreparedStatementSpecVisitorFactory.create();
    }

    @Test
    void add() {
        DateArithmetic exp = DateArithmetic.addition(
                ColumnReference.of("my_table", "start_date"), new Interval(Literal.of(7), IntervalUnit.DAY));
        PreparedStatementSpec result = strategy.handle(exp, specFactory, new AstContext());
        assertThat(result.sql()).isEqualTo("DATE_ADD(`start_date`, INTERVAL ? DAY)");
        assertThat(result.parameters()).containsExactly(7);
    }

    @Test
    void add_manyIntervals() {
        DateArithmetic exp = DateArithmetic.addition(
                DateArithmetic.addition(
                        ColumnReference.of("my_table", "start_date"), new Interval(Literal.of(1), IntervalUnit.YEAR)),
                new Interval(Literal.of(7), IntervalUnit.DAY));
        PreparedStatementSpec result = strategy.handle(exp, specFactory, new AstContext());
        assertThat(result.sql()).isEqualTo("DATE_ADD(DATE_ADD(`start_date`, INTERVAL ? YEAR), INTERVAL ? DAY)");
        assertThat(result.parameters()).containsExactly(1, 7);
    }

    @Test
    void subtract() {
        DateArithmetic exp = DateArithmetic.subtraction(
                ColumnReference.of("my_table", "start_date"), new Interval(Literal.of(7), IntervalUnit.DAY));
        PreparedStatementSpec result = strategy.handle(exp, specFactory, new AstContext());
        assertThat(result.sql()).isEqualTo("DATE_SUB(`start_date`, INTERVAL ? DAY)");
        assertThat(result.parameters()).containsExactly(7);
    }

    @Test
    void subtract_currrentDate() {
        DateArithmetic exp =
                DateArithmetic.subtraction(new CurrentDate(), new Interval(Literal.of(7), IntervalUnit.DAY));
        PreparedStatementSpec result = strategy.handle(exp, specFactory, new AstContext());
        assertThat(result.sql()).isEqualTo("DATE_SUB(CURDATE(), INTERVAL ? DAY)");
        assertThat(result.parameters()).containsExactly(7);
    }
}
