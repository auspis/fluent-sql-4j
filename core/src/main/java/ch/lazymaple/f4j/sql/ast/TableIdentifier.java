package ch.lazymaple.f4j.sql.ast;

import ch.lazymaple.f4j.sql.ast.expression.TableExpression;
import ch.lazymaple.f4j.sql.ast.query.FromSource;

public record TableIdentifier(String name, Alias alias) implements TableExpression, FromSource {

    public TableIdentifier(String name) {
        this(name, Alias.nullObject());
    }

    public TableIdentifier(String name, String aliasName) {
        this(name, new Alias(aliasName));
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public String getTableReference() {
        return alias.name().isEmpty() ? name : alias.name();
    }

    public Alias getAs() {
        return alias;
    }
}
