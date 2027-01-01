package ch.lazymaple.f4j.sql.mysql;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class MysqlInsertBuilderTest {

    @Test
    void onDuplicateKeyUpdate() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();

        new MysqlInsertBuilder(MysqlUtil.preparedStatementSpecFactory(), "users")
                .set("id", 1)
                .set("name", "Ann")
                .onDuplicateKeyUpdate()
                .set("name", "Ann")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("INSERT INTO `users` (`id`, `name`) VALUES (?, ?) ON DUPLICATE KEY UPDATE `name` = ?");
    }
}
