package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

public enum AggregateOperator implements SqlSyntax {
    MAX,
    MIN,
    AVG,
    SUM,
    COUNT;

    @Override
    public String sql() {
        return name();
    }
}
