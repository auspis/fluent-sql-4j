package ch.lazymaple.f4j.sql.mysql;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class MysqlColumnBuilderTest {

    @Test
    void index() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();
        final MysqlColumnBuilder columnBuilder =
                new MysqlCreateTableBuilder(MysqlUtil.preparedStatementSpecFactory(), "users").column("email");

        columnBuilder.varchar(100).index("idx_email", "email").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("CREATE TABLE `users` (`email` VARCHAR(100), INDEX `idx_email` (`email`))");
    }
}
