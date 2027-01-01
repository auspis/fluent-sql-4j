package integration.plugin;

import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.EXCEPT_ALL;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.INTERSECT_ALL;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.JOIN_FULL;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.JSON_EXISTS;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.JSON_EXISTS_ON_ERROR;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.JSON_QUERY;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.JSON_QUERY_WITH_OPTIONS;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.JSON_QUERY_WITH_WRAPPER;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.JSON_VALUE;
import static ch.lazymaple.f4j.sql.testsupport.CoreConstruct.JSON_VALUE_WITH_OPTIONS;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Set;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.plugin.standard.StandardSQLDialectPlugin;
import ch.lazymaple.f4j.sql.testsupport.CoreConstruct;
import ch.lazymaple.f4j.sql.testsupport.CoreConstructsOnDatabase;
import ch.lazymaple.f4j.sql.testsupport.annotation.IntegrationTest;

@IntegrationTest
class StandardSqlConstructsIntegrationTest extends CoreConstructsOnDatabase {

    private final DSL dsl = DSLRegistry.createWithServiceLoader()
            .dslFor(StandardSQLDialectPlugin.DIALECT_NAME)
            .orElseThrow();

    @Override
    protected DSL dsl() {
        return dsl;
    }

    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:mem:");
    }

    @Override
    protected Set<CoreConstruct> refusedByDatabase() {
        return Set.of(
                JOIN_FULL,
                EXCEPT_ALL,
                INTERSECT_ALL,
                JSON_EXISTS,
                JSON_EXISTS_ON_ERROR,
                JSON_VALUE,
                JSON_VALUE_WITH_OPTIONS,
                JSON_QUERY,
                JSON_QUERY_WITH_OPTIONS,
                JSON_QUERY_WITH_WRAPPER);
    }
}
