package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import java.util.Objects;
import java.util.stream.Stream;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ColumnDefinitionPsStrategy;

public class StandardSqlColumnDefinitionPsStrategy implements ColumnDefinitionPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ColumnDefinition columnDefinition, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        if (columnDefinition.equals(ColumnDefinition.nullObject())) {
            return astToPsSpecVisitor.spec().build();
        }

        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .name(columnDefinition.name())
                .syntax(SPACE)
                .append(columnDefinition.type().accept(astToPsSpecVisitor, ctx));
        Stream.of(columnDefinition.notNullConstraint(), columnDefinition.defaultConstraint())
                .filter(Objects::nonNull)
                .forEach(constraint -> spec.syntax(SPACE).append(constraint.accept(astToPsSpecVisitor, ctx)));
        return spec.build();
    }
}
