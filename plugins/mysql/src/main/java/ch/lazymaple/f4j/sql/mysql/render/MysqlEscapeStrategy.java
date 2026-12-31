package ch.lazymaple.f4j.sql.mysql.render;

import ch.lazymaple.f4j.sql.render.strategy.EscapeStrategy;

public class MysqlEscapeStrategy implements EscapeStrategy {

    @Override
    public String apply(String value) {
        return String.format("`%s`", value);
    }
}
