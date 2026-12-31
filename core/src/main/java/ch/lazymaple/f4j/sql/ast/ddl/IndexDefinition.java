package ch.lazymaple.f4j.sql.ast.ddl;

import java.util.List;
import java.util.stream.Stream;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record IndexDefinition(String name, List<String> columnNames) implements Visitable {

    public IndexDefinition(String name, String... columns) {
        this(name, Stream.of(columns).toList());
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
