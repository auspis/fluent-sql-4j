package ch.lazymaple.f4j.sql.render;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Writes a value in the SQL, as its dialect reads it: {@code it's} becomes {@code 'it''s'}, 42 stays 42. */
record LiteralWriter(StringQuoting stringQuoting) {

    String write(Object value) {
        return switch (value) {
            case null -> "NULL";
            case String text -> stringQuoting.quote(text);
            case Boolean bool -> bool.toString();
            case Byte number -> number.toString();
            case Short number -> number.toString();
            case Integer number -> number.toString();
            case Long number -> number.toString();
            case BigInteger number -> number.toString();
            case BigDecimal number -> number.toString();
            // through BigDecimal, which refuses NaN and the infinities
            case Float number -> new BigDecimal(number.toString()).toString();
            case Double number -> new BigDecimal(number.toString()).toString();
            // with no DATE or TIMESTAMP before it, which MySQL refuses in a DEFAULT
            case LocalDate date -> stringQuoting.quote(date.toString());
            case LocalDateTime dateTime ->
                stringQuoting.quote(
                        dateTime.toLocalDate() + " " + dateTime.toLocalTime().format(DateTimeFormatter.ISO_LOCAL_TIME));
            // the text of any other type could be SQL
            default ->
                throw new IllegalArgumentException("A value of type %s cannot be written in the SQL"
                        .formatted(value.getClass().getName()));
        };
    }
}
