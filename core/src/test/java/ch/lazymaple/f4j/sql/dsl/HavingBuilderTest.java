package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class HavingBuilderTest {

    private SqlCaptureHelper sqlCaptureHelper;
    private DSL dsl;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
        dsl = new DSL(StandardSqlUtil.preparedStatementSpecFactory());
    }

    @Test
    void countStar() throws SQLException {
        grouped().having().countStar().gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING COUNT(*) > ?");
    }

    @Test
    void count() throws SQLException {
        grouped().having().count("id").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING COUNT(\"id\") > ?");
    }

    @Test
    void count_shouldQualifyWithTheAlias() throws SQLException {
        joined().having().count("users", "id").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING COUNT(\"users\".\"id\") > ?");
    }

    @Test
    void countDistinct() throws SQLException {
        grouped().having().countDistinct("id").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING COUNT(DISTINCT \"id\") > ?");
    }

    @Test
    void countDistinct_shouldQualifyWithTheAlias() throws SQLException {
        joined().having().countDistinct("users", "id").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING COUNT(DISTINCT \"users\".\"id\") > ?");
    }

    @Test
    void sum() throws SQLException {
        grouped().having().sum("total").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING SUM(\"total\") > ?");
    }

    @Test
    void sum_shouldQualifyWithTheAlias() throws SQLException {
        joined().having().sum("users", "id").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING SUM(\"users\".\"id\") > ?");
    }

    @Test
    void avg() throws SQLException {
        grouped().having().avg("total").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING AVG(\"total\") > ?");
    }

    @Test
    void avg_shouldQualifyWithTheAlias() throws SQLException {
        joined().having().avg("users", "id").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING AVG(\"users\".\"id\") > ?");
    }

    @Test
    void min() throws SQLException {
        grouped().having().min("total").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING MIN(\"total\") > ?");
    }

    @Test
    void min_shouldQualifyWithTheAlias() throws SQLException {
        joined().having().min("users", "id").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING MIN(\"users\".\"id\") > ?");
    }

    @Test
    void max() throws SQLException {
        grouped().having().max("total").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING MAX(\"total\") > ?");
    }

    @Test
    void max_shouldQualifyWithTheAlias() throws SQLException {
        joined().having().max("users", "id").gt(5).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("HAVING MAX(\"users\".\"id\") > ?");
    }

    private GroupByBuilder grouped() {
        return dsl.select("category").from("products").groupBy().column("category");
    }

    private GroupByBuilder joined() {
        return dsl.select("name")
                .from("users")
                .innerJoin("orders")
                .on("users", "name", "orders", "user_name")
                .groupBy()
                .column("users", "name");
    }
}
