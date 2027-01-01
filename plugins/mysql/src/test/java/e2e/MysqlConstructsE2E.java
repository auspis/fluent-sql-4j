package e2e;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.mysql.MysqlDialectPlugin;
import ch.lazymaple.f4j.sql.testsupport.CoreConstructsOnDatabase;
import ch.lazymaple.f4j.sql.testsupport.annotation.E2ETest;

@E2ETest
@Testcontainers
class MysqlConstructsE2E extends CoreConstructsOnDatabase {

    @Container
    @SuppressWarnings("resource")
    private static final MySQLContainer MYSQL =
            new MySQLContainer("mysql:8.0").withTmpFs(Map.of("/var/lib/mysql", "rw"));

    private final DSL dsl = DSLRegistry.createWithServiceLoader()
            .dslFor(MysqlDialectPlugin.DIALECT_NAME)
            .orElseThrow();

    @Override
    protected DSL dsl() {
        return dsl;
    }

    @Override
    protected Connection openConnection() throws SQLException {
        return MYSQL.createConnection("");
    }
}
