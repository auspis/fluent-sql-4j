package e2e;

import java.sql.Connection;
import java.sql.SQLException;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDialectPlugin;
import ch.lazymaple.f4j.sql.testsupport.CoreConstructsOnDatabase;
import ch.lazymaple.f4j.sql.testsupport.annotation.E2ETest;

@E2ETest
@Testcontainers
class PostgreSqlConstructsE2E extends CoreConstructsOnDatabase {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    private final DSL dsl = DSLRegistry.createWithServiceLoader()
            .dslFor(PostgreSqlDialectPlugin.DIALECT_NAME)
            .orElseThrow();

    @Override
    protected DSL dsl() {
        return dsl;
    }

    @Override
    protected Connection openConnection() throws SQLException {
        return POSTGRES.createConnection("");
    }
}
