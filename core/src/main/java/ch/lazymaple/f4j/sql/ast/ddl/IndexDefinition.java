package ch.lazymaple.f4j.sql.ast.ddl;

import java.util.List;
import java.util.stream.Stream;

public record IndexDefinition(String name, List<String> columnNames) {

    public IndexDefinition(String name, String... columns) {
        this(name, Stream.of(columns).toList());
    }
}
