package ch.lazymaple.f4j.sql.ast.ddl;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record CreateTableStatement(TableDefinition tableDefinition) implements DataDefinitionStatement {

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
