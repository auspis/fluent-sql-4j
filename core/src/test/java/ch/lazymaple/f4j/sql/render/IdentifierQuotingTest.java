package ch.lazymaple.f4j.sql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class IdentifierQuotingTest {

    @Test
    void standard() {
        final IdentifierQuoting identifierQuoting = IdentifierQuoting.standard();

        assertThat(identifierQuoting).isEqualTo(new IdentifierQuoting('"', '"'));
    }

    @Test
    void quote() {
        final IdentifierQuoting identifierQuoting = new IdentifierQuoting('[', ']');

        final String quoted = identifierQuoting.quote("users");

        assertThat(quoted).isEqualTo("[users]");
    }

    @Test
    void quote_shouldDoubleTheClosingCharacter() {
        final IdentifierQuoting identifierQuoting = new IdentifierQuoting('[', ']');

        final String quoted = identifierQuoting.quote("a]b[c]");

        assertThat(quoted).isEqualTo("[a]]b[c]]]");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void quote_missingNameShouldBeRefused(String name) {
        final IdentifierQuoting identifierQuoting = IdentifierQuoting.standard();

        assertThatThrownBy(() -> identifierQuoting.quote(name))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A name cannot be null or empty");
    }

    @ParameterizedTest
    @ValueSource(strings = {"a\0b", "a\\b", "a{b"})
    void quote_unsafeCharacterShouldBeRefused(String name) {
        final IdentifierQuoting identifierQuoting = IdentifierQuoting.standard();

        assertThatThrownBy(() -> identifierQuoting.quote(name))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The name '%s' cannot contain the character U+%04X", name, (int) name.charAt(1));
    }
}
