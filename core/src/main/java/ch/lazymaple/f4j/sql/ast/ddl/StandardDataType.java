package ch.lazymaple.f4j.sql.ast.ddl;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

/** The types of standard SQL. */
public enum StandardDataType implements SqlSyntax {
    BIGINT,
    BOOLEAN,
    CHAR,
    DATE,
    DECIMAL,
    INTEGER,
    JSON,
    NUMERIC,
    REAL,
    SMALLINT,
    TIME,
    TIMESTAMP,
    VARCHAR;

    @Override
    public String sql() {
        return name();
    }
}
