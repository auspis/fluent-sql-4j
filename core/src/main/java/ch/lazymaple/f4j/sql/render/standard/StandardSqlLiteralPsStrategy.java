package ch.lazymaple.f4j.sql.render.standard;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.StringQuoting;
import ch.lazymaple.f4j.sql.render.strategy.LiteralPsStrategy;

public class StandardSqlLiteralPsStrategy implements LiteralPsStrategy {

    @Override
    public PreparedStatementSpec handle(Literal<?> literal, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        // In DDL context, render literals inline instead of as placeholders
        if (ctx.hasFeature(AstContext.Feature.DDL)) {
            return new PreparedStatementSpec(inline(literal.value(), renderer.getStringQuoting()), List.of());
        }

        return new PreparedStatementSpec("?", Arrays.asList(literal.value()));
    }

    private String inline(Object value, StringQuoting stringQuoting) {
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
