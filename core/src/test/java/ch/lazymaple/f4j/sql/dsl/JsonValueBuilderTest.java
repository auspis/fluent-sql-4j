package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class JsonValueBuilderTest {

    private SqlCaptureHelper sqlCaptureHelper;
    private DSL dsl;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
        dsl = StandardSqlUtil.dsl();
    }

    @Test
    void returning() throws SQLException {
        dsl.select()
                .jsonValue("data", "$.price")
                .returning(DataType.decimal(10, 2))
                .as("price")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT JSON_VALUE(\"data\", ? RETURNING DECIMAL(10, 2)) AS \"price\" FROM \"products\"");
    }

    @Test
    void defaultOnEmpty() throws SQLException {
        dsl.select()
                .jsonValue("data", "$.price")
                .defaultOnEmpty("0.00")
                .as("price")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT JSON_VALUE(\"data\", ? DEFAULT '0.00' ON EMPTY) AS \"price\" FROM \"products\"");
    }

    @Test
    void nullOnEmpty() throws SQLException {
        dsl.select()
                .jsonValue("data", "$.price")
                .nullOnEmpty()
                .as("price")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT JSON_VALUE(\"data\", ?) AS \"price\" FROM \"products\"");
    }

    @Test
    void failOnEmpty() throws SQLException {
        dsl.select()
                .jsonValue("data", "$.price")
                .failOnEmpty()
                .as("price")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT JSON_VALUE(\"data\", ? ERROR ON EMPTY) AS \"price\" FROM \"products\"");
    }

    @Test
    void nullOnError() throws SQLException {
        dsl.select()
                .jsonValue("data", "$.price")
                .nullOnError()
                .as("price")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT JSON_VALUE(\"data\", ?) AS \"price\" FROM \"products\"");
    }

    @Test
    void failOnError() throws SQLException {
        dsl.select()
                .jsonValue("data", "$.price")
                .failOnError()
                .as("price")
                .from("products")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT JSON_VALUE(\"data\", ? ERROR ON ERROR) AS \"price\" FROM \"products\"");
    }

    @Test
    void as() throws SQLException {
        dsl.select().jsonValue("data", "$.price").as("price").from("products").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT JSON_VALUE(\"data\", ?) AS \"price\" FROM \"products\"");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.price");
    }
}
