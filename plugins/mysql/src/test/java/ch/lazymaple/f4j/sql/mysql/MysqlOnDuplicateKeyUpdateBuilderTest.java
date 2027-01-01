package ch.lazymaple.f4j.sql.mysql;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class MysqlOnDuplicateKeyUpdateBuilderTest {

    private final MysqlOnDuplicateKeyUpdateBuilder builder = new MysqlInsertBuilder(
                    MysqlUtil.preparedStatementSpecFactory(), "users")
            .set("id", 1)
            .onDuplicateKeyUpdate();
    private SqlCaptureHelper sqlCaptureHelper;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
    }

    @Test
    void set_text() throws SQLException {
        builder.set("name", "Ann").build(sqlCaptureHelper.getConnection());

        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, "Ann");
    }

    @Test
    void set_number() throws SQLException {
        builder.set("age", 30).build(sqlCaptureHelper.getConnection());

        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, 30);
    }

    @Test
    void set_boolean() throws SQLException {
        builder.set("active", true).build(sqlCaptureHelper.getConnection());

        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, true);
    }

    @Test
    void set_date() throws SQLException {
        final LocalDate birthdate = LocalDate.of(1999, 1, 23);

        builder.set("birthdate", birthdate).build(sqlCaptureHelper.getConnection());

        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, birthdate);
    }

    @Test
    void set_dateTime() throws SQLException {
        final LocalDateTime updatedAt = LocalDateTime.of(2027, 1, 1, 9, 30);

        builder.set("updatedAt", updatedAt).build(sqlCaptureHelper.getConnection());

        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, updatedAt);
    }

    @Test
    void set_null() throws SQLException {
        builder.set("name", (String) null).build(sqlCaptureHelper.getConnection());

        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, null);
    }

    @Test
    void set_expression() throws SQLException {
        final ScalarExpression nextAge =
                ArithmeticExpression.addition(ColumnReference.of("users", "age"), Literal.of(1));

        builder.set("age", nextAge).build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                INSERT INTO `users` (`id`) VALUES (?) \
                ON DUPLICATE KEY UPDATE `age` = (`users`.`age` + ?)""");
    }

    @Test
    void set_shouldRefuseANullExpression() {
        assertThatThrownBy(() -> builder.set("age", (ScalarExpression) null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Expression cannot be null");
    }

    @Test
    void build_shouldRefuseNoColumns() {
        final Connection connection = sqlCaptureHelper.getConnection();

        assertThatThrownBy(() -> builder.build(connection))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("onDuplicateKeyUpdate() needs at least one set(...)");
    }
}
