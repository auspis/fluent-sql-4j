package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;

/** An index inside a {@code CREATE TABLE}, which only MySQL has: {@code INDEX `idx_email` (`email`)}. */
public record MysqlTableIndex(IndexDefinition index) implements ConstraintDefinition {

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        throw new UnsupportedOperationException("Only MySQL has an index inside CREATE TABLE: use createIndex()");
    }
}
