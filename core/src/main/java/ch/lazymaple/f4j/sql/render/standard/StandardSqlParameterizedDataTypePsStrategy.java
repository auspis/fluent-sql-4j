package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.ParameterizedDataType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ParameterizedDataTypePsStrategy;

public class StandardSqlParameterizedDataTypePsStrategy implements ParameterizedDataTypePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ParameterizedDataType type, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        // written in the SQL, since a database takes no placeholder inside a type
        String parameters = type.parameters().stream().map(String::valueOf).collect(Collectors.joining(", "));

        return new PreparedStatementSpec(
                type.name().sql(astToPsSpecVisitor.getIdentifierQuoting()::quote) + "(" + parameters + ")", List.of());
    }
}
