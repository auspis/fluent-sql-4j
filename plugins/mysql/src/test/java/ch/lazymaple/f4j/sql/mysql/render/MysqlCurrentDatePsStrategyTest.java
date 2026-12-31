package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.CurrentDate;
import ch.lazymaple.f4j.sql.mysql.MysqlAstToPreparedStatementSpecVisitorFactory;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlCurrentDatePsStrategyTest {

    private MysqlCurrentDatePsStrategy strategy;
    private AstToPreparedStatementSpecVisitor astToPsSpecVisitor;

    @BeforeEach
    public void setUp() {
        strategy = new MysqlCurrentDatePsStrategy();
        astToPsSpecVisitor = MysqlAstToPreparedStatementSpecVisitorFactory.create();
    }

    @Test
    void ok() {
        PreparedStatementSpec result = strategy.handle(new CurrentDate(), astToPsSpecVisitor, new AstContext());
        assertThat(result.sql()).isEqualTo("CURDATE()");
        assertThat(result.parameters()).isEmpty();
    }
}
