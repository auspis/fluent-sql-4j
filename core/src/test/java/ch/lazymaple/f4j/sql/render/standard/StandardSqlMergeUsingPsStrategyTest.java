package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.MergeUsing;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlMergeUsingPsStrategyTest {

    private StandardSqlMergeUsingPsStrategy strategy;
    private AstToPreparedStatementSpecVisitor visitor;
    private AstContext ctx;

    @BeforeEach
    void setUp() {
        strategy = new StandardSqlMergeUsingPsStrategy();
        visitor = new AstToPreparedStatementSpecVisitor();
        ctx = new AstContext();
    }

    @Test
    void tableSource() {
        TableIdentifier sourceTable = new TableIdentifier("source_table", "src");
        MergeUsing mergeUsing = new MergeUsing(sourceTable);

        PreparedStatementSpec result = strategy.handle(mergeUsing, visitor, ctx);

        assertThat(result.sql()).isEqualTo("\"source_table\" AS \"src\"");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void tableSourceWithoutAlias() {
        TableIdentifier sourceTable = new TableIdentifier("staging");
        MergeUsing mergeUsing = new MergeUsing(sourceTable);

        PreparedStatementSpec result = strategy.handle(mergeUsing, visitor, ctx);

        assertThat(result.sql()).isEqualTo("\"staging\"");
        assertThat(result.parameters()).isEmpty();
    }
}
