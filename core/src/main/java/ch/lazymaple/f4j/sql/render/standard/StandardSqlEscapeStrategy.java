package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.render.strategy.EscapeStrategy;

public class StandardSqlEscapeStrategy implements EscapeStrategy {

    @Override
    public String apply(String value) {
        return String.format("\"%s\"", value);
    }
}
