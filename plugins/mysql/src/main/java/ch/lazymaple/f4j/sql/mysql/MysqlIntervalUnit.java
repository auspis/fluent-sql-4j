package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

/**
 * The units of an interval that only MySQL has: {@code new Interval(Literal.of(2), MysqlIntervalUnit.WEEK)}.
 *
 * <p>A unit made of two takes a text: {@code new Interval(Literal.of("1 2"), MysqlIntervalUnit.DAY_HOUR)} is one day
 * and two hours.
 */
public enum MysqlIntervalUnit implements SqlSyntax {
    WEEK,
    QUARTER,
    YEAR_MONTH,
    DAY_HOUR,
    DAY_MINUTE,
    DAY_SECOND,
    HOUR_MINUTE,
    HOUR_SECOND,
    MINUTE_SECOND;

    @Override
    public String sql() {
        return name();
    }
}
