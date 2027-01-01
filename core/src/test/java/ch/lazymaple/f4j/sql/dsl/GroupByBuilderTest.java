package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class GroupByBuilderTest {

    private final DSL dsl = StandardSqlUtil.dsl();

    @Test
    void done() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();

        final SelectBuilder customers = dsl.select("customer_id")
                .from("orders")
                .groupBy()
                .column("customer_id")
                .done();

        customers.build(sqlCaptureHelper.getConnection());
        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT \"customer_id\" FROM \"orders\" GROUP BY \"customer_id\"");
    }

    @Test
    void done_shouldRejectMissingColumns() {
        final GroupByBuilder groupByBuilder =
                dsl.select("customer_id").from("orders").groupBy();

        assertThatThrownBy(groupByBuilder::done)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("GROUP BY must contain at least one column");
    }
}
