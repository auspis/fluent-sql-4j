package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.expression.Expression;

public abstract class Projection implements Visitable {

    protected final Expression expression;
    protected final Alias as;

    protected Projection(Expression expression) {
        this(expression, Alias.nullObject());
    }

    protected Projection(Expression expression, String as) {
        this(expression, new Alias(as));
    }

    protected Projection(Expression expression, Alias as) {
        this.expression = expression;
        this.as = as;
    }

    public Alias as() {
        return as;
    }

    public Expression expression() {
        return expression;
    }
}
