package ch.lazymaple.f4j.sql.ast.query;

import java.util.List;
import java.util.stream.Stream;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Clause;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record From(List<FromSource> sources) implements Clause {

    public static From fromTable(String name) {
        return new From(List.of(new TableIdentifier(name)));
    }

    public static From fromTable(String name, String alias) {
        return new From(List.of(new TableIdentifier(name, alias)));
    }

    public static From of(FromSource... fromSource) {
        return new From(Stream.of(fromSource).toList());
    }

    public static From nullObject() {
        return new From(List.of());
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
