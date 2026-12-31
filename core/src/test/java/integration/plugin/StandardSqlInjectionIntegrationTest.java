package integration.plugin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.plugin.standard.StandardSQLDialectPlugin;
import ch.lazymaple.f4j.sql.testsupport.SqlInjectionAttacks;
import ch.lazymaple.f4j.sql.testsupport.annotation.IntegrationTest;

@IntegrationTest
class StandardSqlInjectionIntegrationTest extends SqlInjectionAttacks {

    private final DSL dsl = DSLRegistry.createWithServiceLoader()
            .dslFor(StandardSQLDialectPlugin.DIALECT_NAME)
            .orElseThrow();

    @Override
    protected DSL dsl() {
        return dsl;
    }

    @Override
    protected Connection openConnection() throws SQLException {
        // no DATABASE_TO_LOWER, which hides the names that are not quoted
        return DriverManager.getConnection("jdbc:h2:mem:");
    }
}
