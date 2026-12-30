package ch.lazymaple.f4j.sql.ast.expression;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record AliasedTableExpression(TableExpression expression, Alias alias) implements TableExpression {

    public static AliasedTableExpression of(TableExpression expression, String alias) {
        return new AliasedTableExpression(expression, new Alias(alias));
    }

    public static AliasedTableExpression of(TableExpression expression, Alias alias) {
        return new AliasedTableExpression(expression, alias);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public String getTableReference() {
        return alias.name();
    }
}
