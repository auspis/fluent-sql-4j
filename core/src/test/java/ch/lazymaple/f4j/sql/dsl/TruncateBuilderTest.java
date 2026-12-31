package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class TruncateBuilderTest {

    private static SqlCaptureHelper sqlCaptureHelper;
    private static PreparedStatementSpecFactory specFactory;

    @BeforeAll
    static void beforeAll() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
        specFactory = new PreparedStatementSpecFactory(new AstToPreparedStatementSpecVisitor());
    }

    @Test
    void ok() throws SQLException {
        new TruncateBuilder(specFactory, "users").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("TRUNCATE TABLE \"users\"");
    }

    @Test
    void invalidTableName() {
        assertThatThrownBy(() -> new TruncateBuilder(specFactory, ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Table name cannot be null or empty");
    }
}
