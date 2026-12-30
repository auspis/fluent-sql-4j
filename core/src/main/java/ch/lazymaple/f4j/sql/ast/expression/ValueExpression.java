package ch.lazymaple.f4j.sql.ast.expression;

/**
 * Marker interface for expressions that produce values (as opposed to boolean predicates or set
 * operations).
 *
 * <p>ValueExpression includes:
 * <ul>
 *   <li>{@link ch.lazymaple.f4j.sql.ast.expression.ScalarExpression} - produces a value
 *       per row
 *   <li>{@link ch.lazymaple.f4j.sql.ast.function.AggregateExpression} - produces
 *       a value per group
 * </ul>
 *
 * <p>This interface is used in contexts where both scalar and aggregate expressions are valid,
 * such as:
 * <ul>
 *   <li>Comparison operands (for WHERE and HAVING clauses)
 *   <li>ORDER BY expressions
 *   <li>SELECT projections
 * </ul>
 *
 * <p>Note: {@link ch.lazymaple.f4j.sql.ast.predicate.Predicate} and
 * {@link ch.lazymaple.f4j.sql.ast.expression.SetExpression} do NOT extend ValueExpression
 * because they have different semantics and usage constraints.
 */
public interface ValueExpression extends Expression {}
