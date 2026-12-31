package ch.lazymaple.f4j.sql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LiteralWriterTest {

    private final LiteralWriter literalWriter = new LiteralWriter(StringQuoting.STANDARD);

    @ParameterizedTest
    @MethodSource("values")
    void write(Object value, String expectedSql) {
        final String sql = literalWriter.write(value);

        assertThat(sql).isEqualTo(expectedSql);
    }

    @Test
    void write_null() {
        assertThat(literalWriter.write(null)).isEqualTo("NULL");
    }

    @ParameterizedTest
    @MethodSource("refusedValues")
    void write_shouldRefuseAnyOtherValue(Object value) {
        assertThatThrownBy(() -> literalWriter.write(value)).isInstanceOf(IllegalArgumentException.class);
    }

    static Stream<Arguments> values() {
        return Stream.of(
                Arguments.of("it's", "'it''s'"),
                Arguments.of(true, "true"),
                Arguments.of((byte) 1, "1"),
                Arguments.of((short) 2, "2"),
                Arguments.of(-42, "-42"),
                Arguments.of(123456789L, "123456789"),
                Arguments.of(new BigInteger("9223372036854775808"), "9223372036854775808"),
                Arguments.of(new BigDecimal("999.99"), "999.99"),
                Arguments.of(2.5f, "2.5"),
                Arguments.of(3.14159, "3.14159"),
                Arguments.of(LocalDate.of(2026, 12, 31), "'2026-12-31'"),
                Arguments.of(LocalDateTime.of(2026, 12, 31, 14, 30), "'2026-12-31 14:30:00'"));
    }

    static Stream<Object> refusedValues() {
        return Stream.of(new StringBuilder("SELECT 1"), Double.NaN, Float.POSITIVE_INFINITY);
    }
}
