package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class IndexColumnsBuilderTest {

    private final IndexColumnsBuilder indexColumnsBuilder = new IndexColumnsBuilder(
            new PreparedStatementSpecFactory(new AstToPreparedStatementSpecVisitor()),
            "idx_email",
            new TableIdentifier("users"));

    @Test
    void columns() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();

        indexColumnsBuilder.columns("email").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("CREATE INDEX \"idx_email\" ON \"users\" (\"email\")");
    }

    @Test
    void columns_shouldRefuseNoColumns() {
        assertThatThrownBy(() -> indexColumnsBuilder.columns())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Column names cannot be empty in columns()");
    }
}
