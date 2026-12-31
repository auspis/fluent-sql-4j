package ch.lazymaple.f4j.sql.ast.expression;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

public enum ArithmeticOperator implements SqlSyntax {
    ADDITION("+"),
    SUBTRACTION("-"),
    MULTIPLICATION("*"),
    DIVISION("/"),
    MODULO("%");

    private final String sql;

    ArithmeticOperator(String sql) {
        this.sql = sql;
    }

    @Override
    public String sql() {
        return sql;
    }
}
