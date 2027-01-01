package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.mysql.MysqlAstToPreparedStatementSpecVisitorFactory;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlDefaultValuesPsStrategyTest {

    @Test
    void handle() {
        final AstToPreparedStatementSpecVisitor visitor = MysqlAstToPreparedStatementSpecVisitorFactory.create();
        final MysqlDefaultValuesPsStrategy strategy = new MysqlDefaultValuesPsStrategy();

        final PreparedStatementSpec result = strategy.handle(new DefaultValues(), visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("() VALUES ()");
    }
}
