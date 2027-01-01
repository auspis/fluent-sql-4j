package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.mysql.MysqlDataType;

class MysqlCastTypeUtilsTest {

    @ParameterizedTest
    @MethodSource("standardTypes")
    void toCastType(DataType dataType, DataType castType) {
        assertThat(MysqlCastTypeUtils.toCastType(dataType)).isEqualTo(castType);
    }

    @Test
    void toCastType_otherTypesShouldStayTheSame() {
        assertThat(MysqlCastTypeUtils.toCastType(DataType.date())).isEqualTo(DataType.date());
    }

    @Test
    void toCastType_shouldRefuseBoolean() {
        final DataType dataType = DataType.bool();

        assertThatThrownBy(() -> MysqlCastTypeUtils.toCastType(dataType))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("MySQL cannot convert to BOOLEAN: use MysqlDataType.SIGNED for a number or a JSON value, "
                        + "or compare a text with 'true'");
    }

    @ParameterizedTest
    @EnumSource(names = {"DECIMAL", "NUMERIC"})
    void toCastType_shouldRefuseANumberWithoutPrecision(StandardDataType standardDataType) {
        final DataType dataType = DataType.of(standardDataType);

        assertThatThrownBy(() -> MysqlCastTypeUtils.toCastType(dataType))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage(
                        "MySQL cannot convert to NUMERIC or DECIMAL without a precision: use DataType.decimal(10, 2)");
    }

    private static Stream<Arguments> standardTypes() {
        final DataType signed = DataType.of(MysqlDataType.SIGNED);
        return Stream.of(
                Arguments.of(DataType.integer(), signed),
                Arguments.of(DataType.of(StandardDataType.SMALLINT), signed),
                Arguments.of(DataType.of(StandardDataType.BIGINT), signed),
                Arguments.of(DataType.of(StandardDataType.VARCHAR), DataType.of(StandardDataType.CHAR)),
                Arguments.of(DataType.varchar(50), DataType.of(StandardDataType.CHAR, 50)),
                Arguments.of(DataType.of(StandardDataType.NUMERIC, 10, 2), DataType.decimal(10, 2)),
                Arguments.of(DataType.of(StandardDataType.TIME), DataType.of(StandardDataType.TIME, 6)),
                Arguments.of(DataType.timestamp(), DataType.of(MysqlDataType.DATETIME, 6)),
                Arguments.of(DataType.of(StandardDataType.TIMESTAMP, 3), DataType.of(MysqlDataType.DATETIME, 3)));
    }
}
