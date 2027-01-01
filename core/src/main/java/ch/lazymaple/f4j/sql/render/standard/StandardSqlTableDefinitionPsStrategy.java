package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import java.util.List;
import java.util.stream.Stream;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.ddl.TableDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.TableDefinitionPsStrategy;

public class StandardSqlTableDefinitionPsStrategy implements TableDefinitionPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            TableDefinition tableDefinition, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        List<PreparedStatementSpec> elements = Stream.<Stream<? extends Visitable>>of(
                        tableDefinition.columns().stream(),
                        Stream.ofNullable(tableDefinition.primaryKey()),
                        Stream.ofNullable(tableDefinition.constraints()).flatMap(List::stream))
                .flatMap(parts -> parts)
                .map(element -> element(element, astToPsSpecVisitor, ctx))
                .toList();
        return astToPsSpecVisitor
                .spec()
                .append(tableDefinition.table().accept(astToPsSpecVisitor, ctx))
                .syntax(SPACE)
                .syntax(OPEN)
                .join(COMMA, elements)
                .syntax(CLOSE)
                .build();
    }

    /** Writes a column or a constraint of the table. */
    protected PreparedStatementSpec element(
            Visitable element, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return element.accept(visitor, ctx);
    }
}
