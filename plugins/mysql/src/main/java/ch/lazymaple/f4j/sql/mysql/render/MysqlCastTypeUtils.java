package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.BIGINT;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.BOOLEAN;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.CHAR;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.DECIMAL;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.INTEGER;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.NUMERIC;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.SMALLINT;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.TIME;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.TIMESTAMP;
import static ch.lazymaple.f4j.sql.ast.ddl.StandardDataType.VARCHAR;
import static ch.lazymaple.f4j.sql.mysql.MysqlDataType.DATETIME;
import static ch.lazymaple.f4j.sql.mysql.MysqlDataType.SIGNED;

import java.util.List;
import java.util.Map;

import ch.lazymaple.f4j.sql.ast.SqlTerm;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.ParameterizedDataType;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.SimpleDataType;

/** The types as MySQL calls them in a {@code CAST}: an {@code INTEGER} is a {@code SIGNED}. */
final class MysqlCastTypeUtils {

    private static final Map<SqlTerm, SqlTerm> CAST_NAMES = Map.of(
            SqlTerm.of(INTEGER), SqlTerm.of(SIGNED),
            SqlTerm.of(SMALLINT), SqlTerm.of(SIGNED),
            SqlTerm.of(BIGINT), SqlTerm.of(SIGNED),
            SqlTerm.of(VARCHAR), SqlTerm.of(CHAR),
            SqlTerm.of(NUMERIC), SqlTerm.of(DECIMAL),
            SqlTerm.of(TIMESTAMP), SqlTerm.of(DATETIME));

    private MysqlCastTypeUtils() {}

    static DataType toCastType(DataType dataType) {
        if (dataType.equals(DataType.of(BOOLEAN))) {
            throw new UnsupportedOperationException(
                    "MySQL cannot convert to BOOLEAN: use MysqlDataType.SIGNED for a number or a JSON value, "
                            + "or compare a text with 'true'");
        }
        if (dataType.equals(DataType.of(NUMERIC)) || dataType.equals(DataType.of(DECIMAL))) {
            throw new UnsupportedOperationException(
                    "MySQL cannot convert to NUMERIC or DECIMAL without a precision: use DataType.decimal(10, 2)");
        }
        if (dataType.equals(DataType.of(TIME))) {
            return DataType.of(TIME, 6);
        }
        if (dataType.equals(DataType.of(TIMESTAMP))) {
            return DataType.of(DATETIME, 6);
        }
        return switch (dataType) {
            case SimpleDataType(SqlTerm name) -> new SimpleDataType(CAST_NAMES.getOrDefault(name, name));
            case ParameterizedDataType(SqlTerm name, List<Integer> parameters) ->
                new ParameterizedDataType(CAST_NAMES.getOrDefault(name, name), parameters);
            default -> dataType;
        };
    }
}
