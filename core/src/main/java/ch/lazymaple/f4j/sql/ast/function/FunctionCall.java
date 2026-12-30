package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

/**
 * Represents a standard SQL scalar function call (e.g., LENGTH, CONCAT, UPPER, LOWER, ROUND,
 * YEAR, etc.).
 *
 * <p>FunctionCall is a marker interface for all standard SQL scalar functions that produce
 * one value per row. This includes:
 * <ul>
 *   <li>String functions: LENGTH, CONCAT, SUBSTRING, UPPER, LOWER, TRIM, LEFT, RIGHT, REPLACE
 *   <li>Numeric functions: ABS, ROUND, CEIL, FLOOR, POWER, SQRT, MOD
 *   <li>Date/Time functions: YEAR, MONTH, DAY, DATE_ADD, DATE_SUB, EXTRACT, NOW, CURRENT_DATE,
 *       CURRENT_TIMESTAMP
 *   <li>JSON functions: JSON_VALUE, JSON_QUERY, JSON_EXISTS
 * </ul>
 *
 * <p><b>Semantics</b>: Standard scalar functions produce exactly one value for each row being
 * evaluated. They are:
 * <ul>
 *   <li>✅ Valid in SELECT clause
 *   <li>✅ Valid in WHERE clause
 *   <li>✅ Valid in GROUP BY clause
 *   <li>✅ Valid in HAVING clause (as operands in comparisons)
 *   <li>✅ Valid in ORDER BY clause
 * </ul>
 *
 * <p><b>Distinction from Related Interfaces</b>:
 * <ul>
 *   <li>{@link WindowFunction}: Functions that operate on a window of rows and require an OVER
 *       clause (e.g., ROW_NUMBER, RANK, LAG, LEAD) - subset of ScalarExpression
 *   <li>{@link CustomFunctionCall}: Dialect-specific scalar functions not in standard SQL
 *       (e.g., MySQL's GROUP_CONCAT, PostgreSQL's STRING_AGG) - also ScalarExpression
 *   <li>{@link ch.lazymaple.f4j.sql.ast.function.AggregateExpression}: Functions
 *       that produce one value per group (COUNT, SUM, AVG, MAX, MIN) - separate hierarchy with
 *       different usage restrictions
 * </ul>
 *
 * <p>The string, numeric, date/time and JSON implementations are in this package.
 *
 * @see ScalarExpression
 * @see WindowFunction
 * @see CustomFunctionCall
 * @see ch.lazymaple.f4j.sql.ast.function.AggregateExpression
 */
public interface FunctionCall extends ScalarExpression {}
