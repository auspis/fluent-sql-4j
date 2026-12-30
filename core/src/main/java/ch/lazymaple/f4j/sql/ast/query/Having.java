package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Clause;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;

public record Having(Predicate condition) implements Clause {

    public Having() {
        this(new NullPredicate());
    }

    public static Having of(Predicate condition) {
        return new Having(condition);
    }

    public static Having nullObject() {
        return new Having(new NullPredicate());
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
