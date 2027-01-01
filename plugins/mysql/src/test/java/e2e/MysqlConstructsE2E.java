package e2e;

import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.CAST_BIGINT;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.CAST_BOOLEAN;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.CAST_INTEGER;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.CAST_NUMERIC;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.CAST_SMALLINT;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.CAST_TIMESTAMP;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.CAST_VARCHAR;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.mysql.MysqlDialectPlugin;
import ch.lazymaple.f4j.sql.testsupport.CoreConstruct;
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

    @Override
    protected Set<CoreConstruct> refusedByDatabase() {
        return Set.of(
                CAST_BIGINT, CAST_BOOLEAN, CAST_INTEGER, CAST_NUMERIC, CAST_SMALLINT, CAST_TIMESTAMP, CAST_VARCHAR);
    }
}
