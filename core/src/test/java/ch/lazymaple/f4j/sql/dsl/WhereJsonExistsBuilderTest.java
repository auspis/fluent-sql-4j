package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class WhereJsonExistsBuilderTest {

    private SqlCaptureHelper sqlCaptureHelper;
    private DSL dsl;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
        dsl = StandardSqlUtil.dsl();
    }

    @Test
    void failOnError() throws SQLException {
        dsl.select("id")
                .from("users")
                .where()
                .jsonExists("info", "$.email")
                .failOnError()
                .exists()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT \"id\" FROM \"users\" WHERE JSON_EXISTS(\"info\", ? ERROR ON ERROR) = ?");
    }

    @Test
    void exists() throws SQLException {
        dsl.select("id")
                .from("users")
                .where()
                .jsonExists("info", "$.email")
                .exists()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT \"id\" FROM \"users\" WHERE JSON_EXISTS(\"info\", ?) = ?");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.email");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, true);
    }

    @Test
    void exists_shouldFollowAnOr() throws SQLException {
        dsl.select("id")
                .from("users")
                .where()
                .jsonExists("info", "$.email")
                .exists()
                .or()
                .jsonExists("info", "$.phone")
                .exists()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo(
                        "SELECT \"id\" FROM \"users\" WHERE (JSON_EXISTS(\"info\", ?) = ?) OR (JSON_EXISTS(\"info\", ?) = ?)");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.email");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, true);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(3, "$.phone");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(4, true);
    }

    @Test
    void notExists() throws SQLException {
        dsl.select("id")
                .from("users")
                .where()
                .jsonExists("info", "$.email")
                .notExists()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT \"id\" FROM \"users\" WHERE JSON_EXISTS(\"info\", ?) = ?");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.email");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, false);
    }
}
