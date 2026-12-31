package ch.lazymaple.f4j.sql.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ServiceLoader;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.Result;
import ch.lazymaple.f4j.sql.hook.BuildHookProvider;
import ch.lazymaple.f4j.sql.hook.LoggingBuildHookProvider;
import ch.lazymaple.f4j.sql.plugin.standard.StandardSQLDialectPlugin;

class ServiceLoaderDiscoveryTest {

    @Test
    void serviceLoaderResolvesStandardSql() {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        assertThat(registry.getSupportedDialects()).isNotEmpty();

        Result<DSL> result =
                registry.dslFor(StandardSQLDialectPlugin.DIALECT_NAME, StandardSQLDialectPlugin.DIALECT_VERSION);
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    void serviceLoaderResolvesBuildHookProvider() {
        ServiceLoader<BuildHookProvider> loader = ServiceLoader.load(BuildHookProvider.class);

        boolean found = StreamSupport.stream(loader.spliterator(), false)
                .anyMatch(provider -> provider.getClass().equals(LoggingBuildHookProvider.class));

        assertThat(found).isTrue();
    }
}
