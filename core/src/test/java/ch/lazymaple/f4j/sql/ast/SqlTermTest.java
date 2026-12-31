package ch.lazymaple.f4j.sql.ast;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.function.StandardFunction;

class SqlTermTest {

    private static final UnaryOperator<String> BRACKETS = name -> "[" + name + "]";

    @Test
    void of() {
        final String sql = SqlTerm.of(StandardFunction.UPPER).sql(BRACKETS);

        assertThat(sql).isEqualTo("UPPER");
    }

    @Test
    void named() {
        final String sql = SqlTerm.named("my_func").sql(BRACKETS);

        assertThat(sql).isEqualTo("[my_func]");
    }

    @Test
    void named_shouldQuoteTheSchemaOnItsOwn() {
        final String sql = SqlTerm.named("app", "my_func").sql(BRACKETS);

        assertThat(sql).isEqualTo("[app].[my_func]");
    }
}
