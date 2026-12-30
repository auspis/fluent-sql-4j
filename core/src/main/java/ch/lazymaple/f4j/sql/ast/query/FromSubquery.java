package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.AliasedTableExpression;
import ch.lazymaple.f4j.sql.ast.expression.TableExpression;

public record FromSubquery(AliasedTableExpression aliased) implements FromSource {

    public static FromSubquery of(TableExpression expression, String alias) {
        return new FromSubquery(AliasedTableExpression.of(expression, alias));
    }

    public static FromSubquery of(TableExpression expression, Alias alias) {
        return new FromSubquery(AliasedTableExpression.of(expression, alias));
    }

    // Delegate methods for convenient access
    public TableExpression getExpression() {
        return aliased.expression();
    }

    public Alias getAlias() {
        return aliased.alias();
    }

    // For backward compatibility with existing code
    public TableExpression getSubquery() {
        return aliased.expression();
    }

    public Alias getAs() {
        return aliased.alias();
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
