package ch.lazymaple.f4j.sql.docs;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.module.ModuleFinder;
import java.lang.module.ModuleReference;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.mysql.MysqlDSL;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDSL;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

/** The names that a {@code module-info.java} requires. */
class ModuleNamesTest {

    @ParameterizedTest
    @MethodSource("publishedJars")
    void publishedJar_shouldHaveItsModuleName(Class<?> type, String moduleName) throws URISyntaxException {
        final Path location =
                Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI());
        Assumptions.assumeTrue(Files.isRegularFile(location), "the name is in the jar, built by 'mvn verify'");

        final Set<ModuleReference> moduleReferences = ModuleFinder.of(location).findAll();

        assertThat(moduleReferences)
                .extracting(moduleReference -> moduleReference.descriptor().name())
                .containsExactly(moduleName);
    }

    private static Stream<Arguments> publishedJars() {
        return Stream.of(
                Arguments.of(DSL.class, "ch.lazymaple.f4j.sql"),
                Arguments.of(SqlCaptureHelper.class, "ch.lazymaple.f4j.sql.testsupport"),
                Arguments.of(MysqlDSL.class, "ch.lazymaple.f4j.sql.mysql"),
                Arguments.of(PostgreSqlDSL.class, "ch.lazymaple.f4j.sql.postgresql"));
    }
}
