package ch.lazymaple.f4j.sql.postgresql;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

/** The types that only PostgreSQL has. */
public enum PostgreSqlDataType implements SqlSyntax {
    BYTEA,
    JSONB,
    TEXT,
    TIMESTAMPTZ,
    UUID;

    @Override
    public String sql() {
        return name();
    }
}
