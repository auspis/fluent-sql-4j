package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.Fetch;
import ch.lazymaple.f4j.sql.mysql.MysqlAstToPreparedStatementSpecVisitorFactory;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MySqlFetchPsStrategyTest {

    private MySqlFetchPsStrategy strategy;
    private AstToPreparedStatementSpecVisitor astToPsSpecVisitor;

    @BeforeEach
    void setUp() {
        strategy = new MySqlFetchPsStrategy();
        astToPsSpecVisitor = MysqlAstToPreparedStatementSpecVisitorFactory.create();
    }

    @Test
    void empty() {
        Fetch pagination = Fetch.nullObject();

        PreparedStatementSpec result = strategy.handle(pagination, astToPsSpecVisitor, new AstContext());
        assertThat(result.sql()).isEmpty();
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void ok() {
        Fetch pagination = new Fetch(0L, 10L);

        PreparedStatementSpec result = strategy.handle(pagination, astToPsSpecVisitor, new AstContext());
        assertThat(result.sql()).isEqualTo("LIMIT 10 OFFSET 0");
        assertThat(result.parameters()).isEmpty();

        pagination = new Fetch(16L, 8L);
        result = strategy.handle(pagination, astToPsSpecVisitor, new AstContext());
        assertThat(result.sql()).isEqualTo("LIMIT 8 OFFSET 16");
        assertThat(result.parameters()).isEmpty();
    }
}
