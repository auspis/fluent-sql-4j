package ch.lazymaple.f4j.sql.render.standard;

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
        var parameterResults = type.parameters().stream()
                .map(param -> param.accept(astToPsSpecVisitor, ctx))
                .collect(Collectors.toList());

        var combinedParameters = parameterResults.stream()
                .flatMap(dto -> dto.parameters().stream())
                .collect(Collectors.toList());

        var parameterSql =
                parameterResults.stream().map(PreparedStatementSpec::sql).collect(Collectors.joining(", "));

        var sql = String.format("%s(%s)", type.name(), parameterSql);

        return new PreparedStatementSpec(sql, combinedParameters);
    }
}
