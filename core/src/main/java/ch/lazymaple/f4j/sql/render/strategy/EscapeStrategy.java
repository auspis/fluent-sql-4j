package ch.lazymaple.f4j.sql.render.strategy;

public interface EscapeStrategy {
    String apply(String value);
}
