package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

import java.util.List;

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
        List<PreparedStatementSpec> parameters = type.parameters().stream()
                .map(parameter -> astToPsSpecVisitor.spec().number(parameter).build())
                .toList();
        return astToPsSpecVisitor
                .spec()
                .term(type.name())
                .syntax(OPEN)
                .join(COMMA, parameters)
                .syntax(CLOSE)
                .build();
    }
}
