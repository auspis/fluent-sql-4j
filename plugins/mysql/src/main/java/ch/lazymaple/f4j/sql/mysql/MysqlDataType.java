package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

/** The types that only MySQL has, including those that only its {@code CAST} accepts. */
public enum MysqlDataType implements SqlSyntax {
    BINARY,
    DATETIME,
    DOUBLE,
    SIGNED,
    TEXT,
    UNSIGNED;

    @Override
    public String sql() {
        return name();
    }
}
