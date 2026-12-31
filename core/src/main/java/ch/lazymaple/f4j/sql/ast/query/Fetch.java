package ch.lazymaple.f4j.sql.ast.query;

import java.util.Objects;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Clause;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record Fetch(Long offset, Long rows) implements Clause {

    public Fetch {
        if (offset == null) {
            offset = 0L;
        }
    }

    public static Fetch nullObject() {
        return new Fetch(0L, null);
    }

    public static Fetch of(Long rows) {
        return new Fetch(0L, rows);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public boolean isActive() {
        return !Objects.isNull(rows);
    }
}
