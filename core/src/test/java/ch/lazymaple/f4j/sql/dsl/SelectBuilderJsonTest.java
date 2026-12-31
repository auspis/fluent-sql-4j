package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonExists;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.ast.function.WrapperBehavior;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class SelectBuilderJsonTest {

    private PreparedStatementSpecFactory specFactory;
    private SqlCaptureHelper sqlCaptureHelper;

    @BeforeEach
    void setUp() throws SQLException {
        specFactory = StandardSqlUtil.preparedStatementSpecFactory();
        sqlCaptureHelper = new SqlCaptureHelper();
    }

    @Test
    void jsonExistsBasicUsage() throws SQLException {
        JsonExists jsonExists = new JsonExists(ColumnReference.of("users", "profile"), Literal.of("$.email"));

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("users", "name")),
                new ScalarExpressionProjection(jsonExists, "has_email"));

        new FromBuilder(specFactory, select).from("users").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_EXISTS("profile", ?) AS "has_email" FROM "users"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.email");
    }

    @Test
    void jsonExistsWithErrorBehavior() throws SQLException {
        JsonExists jsonExists =
                new JsonExists(ColumnReference.of("users", "profile"), Literal.of("$.email"), BehaviorKind.ERROR);

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("users", "name")),
                new ScalarExpressionProjection(jsonExists, "has_email"));

        new FromBuilder(specFactory, select).from("users").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_EXISTS("profile", ? ERROR ON ERROR) AS "has_email" \
                FROM "users"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.email");
    }

    @Test
    void jsonValueBasicUsage() throws SQLException {
        JsonValue jsonValue = new JsonValue(ColumnReference.of("products", "data"), Literal.of("$.price"));

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("products", "name")),
                new ScalarExpressionProjection(jsonValue, "price"));

        new FromBuilder(specFactory, select).from("products").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_VALUE("data", ?) AS "price" FROM "products"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.price");
    }

    @Test
    void jsonValueWithReturningType() throws SQLException {
        JsonValue jsonValue =
                new JsonValue(ColumnReference.of("products", "data"), Literal.of("$.price"), DataType.decimal(10, 2));

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("products", "name")),
                new ScalarExpressionProjection(jsonValue, "price"));

        new FromBuilder(specFactory, select).from("products").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_VALUE("data", ? RETURNING DECIMAL(10, 2)) AS "price" FROM "products"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.price");
    }

    @Test
    void jsonValueWithDefaultBehavior() throws SQLException {
        JsonValue jsonValue = new JsonValue(
                ColumnReference.of("products", "data"),
                Literal.of("$.discount"),
                DataType.decimal(10, 2),
                OnEmptyBehavior.defaultValue("0.00"),
                BehaviorKind.NONE);

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("products", "name")),
                new ScalarExpressionProjection(jsonValue, "discount"));

        new FromBuilder(specFactory, select).from("products").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_VALUE("data", ? RETURNING DECIMAL(10, 2) DEFAULT '0.00' ON EMPTY) AS "discount" FROM "products"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.discount");
    }

    @Test
    void jsonQueryBasicUsage() throws SQLException {
        JsonQuery jsonQuery = new JsonQuery(ColumnReference.of("users", "profile"), Literal.of("$.addresses"));

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("users", "name")),
                new ScalarExpressionProjection(jsonQuery, "addresses"));

        new FromBuilder(specFactory, select).from("users").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_QUERY("profile", ?) AS "addresses" FROM "users"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.addresses");
    }

    @Test
    void jsonQueryWithWrapperBehavior() throws SQLException {
        JsonQuery jsonQuery = new JsonQuery(
                ColumnReference.of("products", "data"), Literal.of("$.tags"), null, WrapperBehavior.WITH_WRAPPER);

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("products", "name")),
                new ScalarExpressionProjection(jsonQuery, "tags"));

        new FromBuilder(specFactory, select).from("products").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_QUERY("data", ? WITH WRAPPER) AS "tags" FROM "products"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.tags");
    }

    @Test
    void jsonQueryWithAllOptions() throws SQLException {
        JsonQuery jsonQuery = new JsonQuery(
                ColumnReference.of("products", "data"),
                Literal.of("$.reviews"),
                DataType.of(StandardDataType.JSON),
                WrapperBehavior.WITH_CONDITIONAL_WRAPPER,
                OnEmptyBehavior.defaultValue("[]"),
                BehaviorKind.NONE);

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("products", "id")),
                new ScalarExpressionProjection(jsonQuery, "reviews"));

        new FromBuilder(specFactory, select).from("products").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "id", JSON_QUERY("data", ? RETURNING JSON WITH CONDITIONAL WRAPPER DEFAULT '[]' ON EMPTY) AS "reviews" FROM "products"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.reviews");
    }

    @Test
    void multipleJsonFunctionsInSelect() throws SQLException {
        JsonExists jsonExists = new JsonExists(ColumnReference.of("users", "profile"), Literal.of("$.email"));

        JsonValue jsonValue =
                new JsonValue(ColumnReference.of("users", "profile"), Literal.of("$.age"), DataType.integer());

        JsonQuery jsonQuery = new JsonQuery(ColumnReference.of("users", "profile"), Literal.of("$.addresses"));

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("users", "name")),
                new ScalarExpressionProjection(jsonExists, "has_email"),
                new ScalarExpressionProjection(jsonValue, "age"),
                new ScalarExpressionProjection(jsonQuery, "addresses"));

        new FromBuilder(specFactory, select).from("users").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_EXISTS("profile", ?) AS "has_email", \
                JSON_VALUE("profile", ? RETURNING INTEGER) AS "age", \
                JSON_QUERY("profile", ?) AS "addresses" \
                FROM "users"\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.email");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, "$.age");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(3, "$.addresses");
    }

    @Test
    void jsonFunctionWithWhereClause() throws SQLException {
        JsonValue jsonValue =
                new JsonValue(ColumnReference.of("products", "data"), Literal.of("$.price"), DataType.decimal(10, 2));

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("products", "name")),
                new ScalarExpressionProjection(jsonValue, "price"));

        new FromBuilder(specFactory, select)
                .from("products")
                .where()
                .column("category")
                .eq("Electronics")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_VALUE("data", ? RETURNING DECIMAL(10, 2)) AS "price" \
                FROM "products" WHERE "category" = ?\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.price");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, "Electronics");
    }

    @Test
    void jsonFunctionWithOrderBy() throws SQLException {
        JsonValue jsonValue =
                new JsonValue(ColumnReference.of("products", "data"), Literal.of("$.rating"), DataType.decimal(3, 1));

        Select select = Select.of(
                new ScalarExpressionProjection(ColumnReference.of("products", "name")),
                new ScalarExpressionProjection(jsonValue, "rating"));

        new FromBuilder(specFactory, select)
                .from("products")
                .orderBy()
                .asc("name")
                .build()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT "name", JSON_VALUE("data", ? RETURNING DECIMAL(3, 1)) AS "rating" FROM "products" ORDER BY "name" ASC\
                """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "$.rating");
    }
}
