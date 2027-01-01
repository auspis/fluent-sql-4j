package integration.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.SelectBuilder;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.ResultSetUtil;
import ch.lazymaple.f4j.sql.testsupport.TestDatabaseUtil;
import ch.lazymaple.f4j.sql.testsupport.annotation.IntegrationTest;

@IntegrationTest
class MergeBuilderIntegrationTest {

    private Connection connection;
    private DSL dsl;

    @BeforeEach
    void setUp() throws SQLException {
        connection = TestDatabaseUtil.H2.createConnection();
        dsl = StandardSqlUtil.dsl();
        TestDatabaseUtil.H2.createUsersTable(connection);
        TestDatabaseUtil.H2.createUsersUpdatesTable(connection);
        TestDatabaseUtil.H2.insertSampleUsers(connection);
        TestDatabaseUtil.H2.insertSampleUsersUpdates(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        TestDatabaseUtil.H2.closeConnection(connection);
    }

    @Test
    void merge_aliasKeepsItsCase() throws SQLException {
        try (PreparedStatement ps = dsl.mergeInto("users")
                .as("TGT")
                .using("users_updates", "SRC")
                .on("TGT", "id", "SRC", "id")
                .whenMatched()
                .set("name", ColumnReference.of("SRC", "name"))
                .build(connection)) {
            final int updated = ps.executeUpdate();

            assertThat(updated).isPositive();
        }
    }

    @Test
    void merge_datesAreStored() throws SQLException {
        final LocalDate birthdate = LocalDate.of(1999, 1, 23);
        final LocalDateTime updatedAt = LocalDateTime.of(2027, 1, 1, 9, 30, 15);
        final LocalDateTime createdAt = LocalDateTime.of(2027, 1, 2, 18, 45, 30);

        try (PreparedStatement ps = dsl.mergeInto("users")
                .as("tgt")
                .using("users_updates", "src")
                .on("tgt", "id", "src", "id")
                .whenMatched()
                .set("birthdate", birthdate)
                .set("createdAt", updatedAt)
                .whenNotMatched()
                .set("id", ColumnReference.of("src", "id"))
                .set("birthdate", birthdate)
                .set("createdAt", createdAt)
                .build(connection)) {
            ps.executeUpdate();
        }

        final PreparedStatement users = dsl.select("birthdate", "createdAt")
                .from("users")
                .where()
                .column("id")
                .in(1, 11)
                .orderBy()
                .asc("id")
                .build(connection);
        assertThat(ResultSetUtil.list(
                        users,
                        r -> List.of(
                                r.getObject("birthdate", LocalDate.class),
                                r.getObject("createdAt", LocalDateTime.class))))
                .containsExactly(List.of(birthdate, updatedAt), List.of(birthdate, createdAt));
    }

    @Test
    void using_queryWithAJoin() throws SQLException {
        final SelectBuilder updatesOfTheUsers = dsl.select()
                .column("users_updates", "id")
                .column("users_updates", "email")
                .from("users_updates")
                .innerJoin("users")
                .on("users_updates", "id", "users", "id");

        try (PreparedStatement ps = dsl.mergeInto("users")
                .using(updatesOfTheUsers.getCurrentStatement(), "src")
                .on("users", "id", "src", "id")
                .whenMatched()
                .set("email", ColumnReference.of("src", "email"))
                .build(connection)) {
            ps.executeUpdate();
        }

        final PreparedStatement user =
                dsl.select("email").from("users").where().column("id").eq(1).build(connection);
        assertThat(ResultSetUtil.list(user, r -> r.getString("email"))).containsExactly("john.newemail@example.com");
    }
}
