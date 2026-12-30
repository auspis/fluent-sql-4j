package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.SimpleDataType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface SimpleDataTypePsStrategy {
    PreparedStatementSpec handle(
            SimpleDataType simpleDataType, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx);
}
