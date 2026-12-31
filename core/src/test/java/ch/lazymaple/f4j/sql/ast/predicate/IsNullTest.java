package ch.lazymaple.f4j.sql.ast.predicate;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class IsNullTest {
    private SqlCaptureHelper sqlCaptureHelper;
    private PreparedStatementSpecFactory specFactory;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
        specFactory = StandardSqlUtil.preparedStatementSpecFactory();
    }

    // Basic IS NULL tests
    @Test
    void isNullSimple() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("users")
                .where()
                .column("email")
                .isNull()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL");
    }

    @Test
    void isNullOnName() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("products")
                .where()
                .column("description")
                .isNull()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL");
    }

    @Test
    void isNullOnId() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("orders")
                .where()
                .column("parent_order_id")
                .isNull()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL");
    }

    @Test
    void isNullOnTimestamp() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("events")
                .where()
                .column("deleted_at")
                .isNull()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL");
    }

    @Test
    void isNullOnNumericColumn() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("data")
                .where()
                .column("value")
                .isNull()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL");
    }

    @Test
    void isNullOnBooleanColumn() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("settings")
                .where()
                .column("enabled")
                .isNull()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL");
    }

    // IS NULL with logical operators
    @Test
    void isNullWithAnd() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("users")
                .where()
                .column("email")
                .isNull()
                .and()
                .column("phone")
                .isNull()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL").contains("AND");
    }

    @Test
    void isNullWithOr() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("users")
                .where()
                .column("email")
                .isNull()
                .or()
                .column("phone")
                .isNull()
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL").contains("OR");
    }

    @Test
    void isNullWithAndComparison() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("users")
                .where()
                .column("email")
                .isNull()
                .and()
                .column("age")
                .gt(18)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL").contains("AND");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, 18);
    }

    @Test
    void isNullWithOrComparison() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("products")
                .where()
                .column("discount")
                .isNull()
                .or()
                .column("price")
                .lt(50)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).contains("WHERE").contains("IS NULL").contains("OR");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, 50);
    }

    // IS NULL with IN, LIKE predicates
    @Test
    void isNullWithIn() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("users")
                .where()
                .column("status")
                .isNull()
                .or()
                .column("category")
                .in("A", "B", "C")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .contains("WHERE")
                .contains("IS NULL")
                .contains("OR")
                .contains("IN");
    }

    @Test
    void isNullWithLike() throws SQLException {
        new DSL(specFactory)
                .selectAll()
                .from("users")
                .where()
                .column("email")
                .isNull()
                .or()
                .column("name")
                .like("%John%")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .contains("WHERE")
                .contains("IS NULL")
                .contains("OR")
                .contains("LIKE");
    }

    // IS NULL predicate object construction
    @Test
    void isNullPredicateConstruction() {
        IsNull predicate = new IsNull(ColumnReference.of("users", "email"));

        assertThat(predicate.expression()).isNotNull();
        assertThat(predicate).isInstanceOf(Predicate.class);
    }

    @Test
    void isNullPredicateWithLiteral() {
        IsNull predicate = new IsNull(Literal.of("test"));

        assertThat(predicate.expression()).isNotNull();
    }

    @Test
    void isNullPredicateWithQualifiedColumn() {
        IsNull predicate = new IsNull(ColumnReference.of("orders", "deleted_at"));

        assertThat(predicate.expression()).isNotNull();
    }
}
