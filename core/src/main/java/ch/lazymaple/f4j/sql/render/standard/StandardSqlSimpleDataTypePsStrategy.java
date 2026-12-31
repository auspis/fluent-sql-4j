package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.SimpleDataType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SimpleDataTypePsStrategy;

public class StandardSqlSimpleDataTypePsStrategy implements SimpleDataTypePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            SimpleDataType type, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        // Simple data types are static DDL elements without parameters
        // Inline rendering logic from StandardSqlSimpleDataTypeRenderStrategy
        return new PreparedStatementSpec(type.name().sql(astToPsSpecVisitor.getIdentifierQuoting()::quote), List.of());
    }
}
