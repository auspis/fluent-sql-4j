package ch.lazymaple.f4j.sql.mysql;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class MysqlCreateTableBuilderTest {

    private final MysqlCreateTableBuilder createTableBuilder =
            new MysqlCreateTableBuilder(MysqlUtil.preparedStatementSpecFactory(), "users");

    @Test
    void index() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();

        createTableBuilder.columnIntegerPrimaryKey("id").index("idx_id", "id").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("CREATE TABLE `users` (`id` INTEGER NOT NULL, PRIMARY KEY (`id`), INDEX `idx_id` (`id`))");
    }

    @Test
    void index_shouldRefuseANullName() {
        assertThatThrownBy(() -> createTableBuilder.index(null, "email"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Index name cannot be null");
    }

    @Test
    void index_shouldRefuseNoColumns() {
        assertThatThrownBy(() -> createTableBuilder.index("idx_email"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Column names cannot be empty in index()");
    }
}
