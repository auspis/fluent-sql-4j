package ch.lazymaple.f4j.sql.ast.ddl;

import java.util.List;
import java.util.stream.Stream;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record ReferencesItem(String table, List<String> columns) implements Visitable {

    public ReferencesItem(String table, String... columns) {
        this(table, Stream.of(columns).toList());
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
