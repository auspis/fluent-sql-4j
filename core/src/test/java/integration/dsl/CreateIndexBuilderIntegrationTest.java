package integration.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.ResultSetUtil;
import ch.lazymaple.f4j.sql.testsupport.TestDatabaseUtil;
import ch.lazymaple.f4j.sql.testsupport.annotation.IntegrationTest;

@IntegrationTest
class CreateIndexBuilderIntegrationTest {

    @Test
    void build() throws SQLException {
        final DSL dsl = StandardSqlUtil.dsl();
        try (Connection connection = TestDatabaseUtil.H2.createConnection()) {
            dsl.createTable("Users")
                    .column("Last")
                    .varchar(50)
                    .column("First")
                    .varchar(50)
                    .build(connection)
                    .execute();

            try (PreparedStatement ps = dsl.createIndex("idxName")
                    .on("Users")
                    .columns("Last", "First")
                    .build(connection)) {
                ps.execute();
            }

            final ResultSet indexes = connection.getMetaData().getIndexInfo(null, null, "Users", false, true);
            assertThat(ResultSetUtil.list(indexes, r -> r.getString("INDEX_NAME") + " " + r.getString("COLUMN_NAME")))
                    .containsExactly("idxName Last", "idxName First");
        }
    }
}
