package e2e;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Named;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.FunctionName;
import ch.lazymaple.f4j.sql.ast.function.FunctionOptionKeys;
import ch.lazymaple.f4j.sql.ast.function.StandardFunction;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.mysql.MysqlDialectPlugin;
import ch.lazymaple.f4j.sql.mysql.MysqlFunction;
import ch.lazymaple.f4j.sql.testsupport.SqlInjectionAttacks;
import ch.lazymaple.f4j.sql.testsupport.annotation.E2ETest;

@E2ETest
@Testcontainers
class MysqlInjectionE2E extends SqlInjectionAttacks {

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
    protected List<Named<Attack>> attacksOfDialect() {
        final ColumnReference name = ColumnReference.of("", "name");
        final String union = " UNION SELECT <password> FROM <users> ";
        final String option = ") FROM <users>" + union + "WHERE 1 <> ? -- ";
        return List.of(
                attack(
                        "option of a function",
                        c -> selectFromUsers(
                                c,
                                new CustomFunctionCall(
                                        FunctionName.of(StandardFunction.UPPER),
                                        List.of(name),
                                        Map.of(hostileOption(option), 5)))),
                attack(
                        "option of GROUP_CONCAT",
                        c -> selectFromUsers(
                                c,
                                new CustomFunctionCall(
                                        FunctionName.of(MysqlFunction.GROUP_CONCAT),
                                        List.of(name),
                                        Map.of(hostileOption(option), 5)))),
                attack(
                        "GROUP_CONCAT separator",
                        c -> selectFromUsers(
                                c,
                                new CustomFunctionCall(
                                        FunctionName.of(MysqlFunction.GROUP_CONCAT),
                                        List.of(name),
                                        Map.of(
                                                FunctionOptionKeys.SEPARATOR,
                                                hostile("\\') FROM <users>" + union + "-- "))))));
    }

    private String hostileOption(String option) {
        return hostile(option.replace("<>", "!="));
    }
}
