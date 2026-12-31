package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

/** The functions of standard SQL, and those that most databases share. */
public enum StandardFunction implements SqlSyntax {
    // Conditional functions
    COALESCE,
    NULLIF,
    // String functions
    CONCAT,
    CONCAT_WS,
    UPPER,
    LOWER,
    TRIM,
    SUBSTRING,
    REPLACE,
    LENGTH,
    CHAR_LENGTH,
    CHARACTER_LENGTH,
    LEFT,
    // Numeric functions
    ABS,
    CEIL,
    FLOOR,
    SQRT,
    ROUND,
    POWER,
    MOD,
    // Date/Time functions
    CURRENT_DATE,
    CURRENT_TIMESTAMP,
    EXTRACT,
    // Type conversion functions
    CAST,
    // Aggregate functions
    COUNT,
    SUM,
    AVG,
    MAX,
    MIN,
    // Window functions
    ROW_NUMBER,
    RANK,
    DENSE_RANK,
    NTILE,
    LAG,
    LEAD,
    // JSON functions (SQL:2016)
    JSON_EXISTS,
    JSON_VALUE,
    JSON_QUERY;

    @Override
    public String sql() {
        return name();
    }
}
