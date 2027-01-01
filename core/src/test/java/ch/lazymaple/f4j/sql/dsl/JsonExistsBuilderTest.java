package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class JsonExistsBuilderTest {

    private SqlCaptureHelper sqlCaptureHelper;
    private DSL dsl;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
        dsl = StandardSqlUtil.dsl();
    }

    @Test
    void failOnError() throws SQLException {
        dsl.select()
                .jsonExists("data", "$.tags")
                .failOnError()
                .as("has_tags")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT JSON_EXISTS(\"data\", ? ERROR ON ERROR) AS \"has_tags\" FROM \"products\"");
    }

    @Test
    void as() throws SQLException {
        dsl.select()
                .jsonExists("data", "$.tags")
                .as("has_tags")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT JSON_EXISTS(\"data\", ?) AS \"has_tags\" FROM \"products\"");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.tags");
    }
}
