package ch.lazymaple.f4j.sql.postgresql;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

/** The functions that only PostgreSQL has. */
public enum PostgreSqlFunction implements SqlSyntax {
    STRING_AGG,
    ARRAY_AGG,
    JSONB_AGG,
    DATE_TRUNC,
    AGE,
    TO_CHAR;

    @Override
    public String sql() {
        return name();
    }
}
