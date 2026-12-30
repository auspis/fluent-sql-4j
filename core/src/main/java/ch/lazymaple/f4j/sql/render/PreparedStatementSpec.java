package ch.lazymaple.f4j.sql.render;

import java.util.List;

public record PreparedStatementSpec(String sql, List<Object> parameters) {

    public PreparedStatementSpec() {
        this("", List.of());
    }
}
