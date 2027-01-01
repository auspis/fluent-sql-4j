package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class JsonQueryBuilderTest {

    private SqlCaptureHelper sqlCaptureHelper;
    private DSL dsl;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
        dsl = StandardSqlUtil.dsl();
    }

    @Test
    void withWrapper() throws SQLException {
        dsl.select()
                .jsonQuery("data", "$.tags")
                .withWrapper()
                .as("tags")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT JSON_QUERY(\"data\", ? WITH WRAPPER) AS \"tags\" FROM \"products\"");
    }

    @Test
    void withConditionalWrapper() throws SQLException {
        dsl.select()
                .jsonQuery("data", "$.tags")
                .withConditionalWrapper()
                .as("tags")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT JSON_QUERY(\"data\", ? WITH CONDITIONAL WRAPPER) AS \"tags\" FROM \"products\"");
    }

    @Test
    void withoutWrapper() throws SQLException {
        dsl.select()
                .jsonQuery("data", "$.tags")
                .withoutWrapper()
                .as("tags")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT JSON_QUERY(\"data\", ? WITHOUT WRAPPER) AS \"tags\" FROM \"products\"");
    }

    @Test
    void as() throws SQLException {
        dsl.select().jsonQuery("data", "$.tags").as("tags").from("products").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT JSON_QUERY(\"data\", ?) AS \"tags\" FROM \"products\"");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.tags");
    }

    @Test
    void as_shouldWriteAllTheOptions() throws SQLException {
        dsl.select()
                .jsonQuery("data", "$.tags")
                .returning(DataType.varchar(500))
                .withWrapper()
                .defaultOnEmpty("[]")
                .failOnError()
                .as("tags")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo(
                        "SELECT JSON_QUERY(\"data\", ? RETURNING VARCHAR(500) WITH WRAPPER DEFAULT '[]' ON EMPTY ERROR ON ERROR) AS \"tags\" FROM \"products\"");
    }
}
