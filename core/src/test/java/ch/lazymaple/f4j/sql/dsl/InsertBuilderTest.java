package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.CurrentDateTime;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class InsertBuilderTest {

    private PreparedStatementSpecFactory specFactory;
    private SqlCaptureHelper sqlCaptureHelper;

    @BeforeEach
    void setUp() throws SQLException {
        specFactory = StandardSqlUtil.preparedStatementSpecFactory();
        sqlCaptureHelper = new SqlCaptureHelper();
    }

    @Test
    void insertWithDefaultValues() throws SQLException {
        new StandardInsertBuilder(specFactory, "users").defaultValues().build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
            INSERT INTO "users" DEFAULT VALUES\
            """);
    }

    @Test
    void insertWithSingleColumnAndValue() throws SQLException {
        new StandardInsertBuilder(specFactory, "users").set("name", "John").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
            INSERT INTO "users" ("name") VALUES (?)\
            """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "John");
    }

    @Test
    void insertWithMultipleColumnsAndValues() throws SQLException {
        new StandardInsertBuilder(specFactory, "users")
                .set("id", 1)
                .set("name", "John")
                .set("email", "john@example.com")
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
            INSERT INTO "users" ("id", "name", "email") VALUES (?, ?, ?)\
            """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, 1);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, "John");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(3, "john@example.com");
    }

    @Test
    void insertWithNullValue() throws SQLException {
        new StandardInsertBuilder(specFactory, "users")
                .set("name", "John")
                .set("email", (String) null)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
            INSERT INTO "users" ("name", "email") VALUES (?, ?)\
            """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "John");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, null);
    }

    @Test
    void insertWithBooleanValue() throws SQLException {
        new StandardInsertBuilder(specFactory, "users")
                .set("name", "John")
                .set("active", true)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
            INSERT INTO "users" ("name", "active") VALUES (?, ?)\
            """);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "John");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, true);
    }

    @Test
    void insertWithNumericValues() throws SQLException {
        new StandardInsertBuilder(specFactory, "products")
                .set("id", 1)
                .set("price", 19.99)
                .set("quantity", 100)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                INSERT INTO "products" ("id", "price", "quantity") VALUES (?, ?, ?)""");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, 1);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, 19.99);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(3, 100);
    }

    @Test
    void invalidTableName() {
        assertThatThrownBy(() -> new StandardInsertBuilder(specFactory, ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Table name cannot be null or empty");
    }

    @Test
    void invalidNullTableName() {
        assertThatThrownBy(() -> new StandardInsertBuilder(specFactory, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Table name cannot be null or empty");
    }

    @Test
    void invalidEmptyColumnName() {
        assertThatThrownBy(() -> new StandardInsertBuilder(specFactory, "users").set("", "value"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Column name cannot be null or empty");
    }

    @Test
    void invalidNullColumnName() {
        assertThatThrownBy(() -> new StandardInsertBuilder(specFactory, "users").set(null, "value"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Column name cannot be null or empty");
    }

    @Test
    void insertWithMixedDataTypes() throws SQLException {
        new StandardInsertBuilder(specFactory, "mixed_table")
                .set("text_col", "test")
                .set("int_col", 42)
                .set("bool_col", false)
                .set("null_col", (String) null)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                INSERT INTO "mixed_table" ("text_col", "int_col", "bool_col", "null_col") VALUES (?, ?, ?, ?)""");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "test");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, 42);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(3, false);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(4, null);
    }

    @Test
    void insertWithDateValue() throws SQLException {
        LocalDate birthdate = LocalDate.of(1999, 1, 23);
        new StandardInsertBuilder(specFactory, "users")
                .set("name", "John")
                .set("birthdate", birthdate)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("INSERT INTO \"users\" (\"name\", \"birthdate\") VALUES (?, ?)");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "John");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, birthdate);
    }

    @Test
    void buildRequiresConnection() {
        InsertBuilder<?> builder = new StandardInsertBuilder(specFactory, "users").set("name", "John");

        assertThatThrownBy(() -> builder.build(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void set_expression() throws SQLException {
        new StandardInsertBuilder(specFactory, "orders")
                .set("id", 1)
                .set("createdAt", new CurrentDateTime())
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                INSERT INTO "orders" ("id", "createdAt") VALUES (?, CURRENT_TIMESTAMP)\
                """);
    }

    @Test
    void set_shouldRefuseANullExpression() {
        final StandardInsertBuilder builder = new StandardInsertBuilder(specFactory, "orders");

        assertThatThrownBy(() -> builder.set("createdAt", (ScalarExpression) null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Expression cannot be null");
    }

    @Test
    void set_shouldRefuseToFollowAQuery() {
        final SelectBuilder users = StandardSqlUtil.dsl().select("id").from("users");
        final StandardInsertBuilder builder =
                new StandardInsertBuilder(specFactory, "archive").columns("id").select(users);

        assertThatThrownBy(() -> builder.set("name", "John"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("An INSERT takes its values from set(...) or from one query");
    }

    @Test
    void columns_shouldRefuseNoColumns() {
        final StandardInsertBuilder builder = new StandardInsertBuilder(specFactory, "archive");

        assertThatThrownBy(builder::columns)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Column names cannot be empty in columns()");
    }
}
