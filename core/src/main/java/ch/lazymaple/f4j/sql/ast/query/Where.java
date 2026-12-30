package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Clause;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.AndOr;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;

public record Where(Predicate condition) implements Clause {

    public Where {
        if (condition == null) {
            condition = new NullPredicate();
        }
    }

    public static Where nullObject() {
        return new Where(new NullPredicate());
    }

    public static Where andOf(Predicate... conditions) {
        return new Where(AndOr.and(conditions));
    }

    public static Where of(Predicate condition) {
        return new Where(condition);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
