package ch.lazymaple.f4j.sql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class StringQuotingTest {

    @Test
    void quote_withoutBackslash() {
        final String sql = StringQuoting.WITHOUT_BACKSLASH.quote("it's");

        assertThat(sql).isEqualTo("'it''s'");
    }

    @Test
    void quote_withoutBackslashShouldRefuseABackslash() {
        assertThatThrownBy(() -> StringQuoting.WITHOUT_BACKSLASH.quote("a\\b"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("stringQuoting");
    }

    @Test
    void quote_standardShouldDoubleTheQuotes() {
        final String sql = StringQuoting.STANDARD.quote("it's a\\b");

        assertThat(sql).isEqualTo("'it''s a\\b'");
    }

    @Test
    void quote_backslashEscapeShouldAlsoDoubleTheBackslashes() {
        final String sql = StringQuoting.BACKSLASH_ESCAPE.quote("it's a\\b");

        assertThat(sql).isEqualTo("'it''s a\\\\b'");
    }

    @Test
    void quote_escapeStringShouldStartWithE() {
        final String sql = StringQuoting.ESCAPE_STRING.quote("it's a\\b");

        assertThat(sql).isEqualTo("E'it''s a\\\\b'");
    }

    @ParameterizedTest
    @EnumSource
    void quote_shouldRefuseTheNulCharacter(StringQuoting stringQuoting) {
        assertThatThrownBy(() -> stringQuoting.quote("a\0b"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("U+0000");
    }
}
