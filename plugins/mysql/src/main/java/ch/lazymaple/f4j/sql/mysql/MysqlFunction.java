package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

/** The functions that only MySQL has. */
public enum MysqlFunction implements SqlSyntax {
    GROUP_CONCAT,
    IF,
    IFNULL,
    DATE_FORMAT;

    @Override
    public String sql() {
        return name();
    }
}
