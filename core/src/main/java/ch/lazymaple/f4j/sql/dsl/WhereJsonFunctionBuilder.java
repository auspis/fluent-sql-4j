package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.IsNotNull;
import ch.lazymaple.f4j.sql.ast.predicate.IsNull;

/**
 * Fluent builder for the JSON functions that read a part of a document (JSON_VALUE, JSON_QUERY) in WHERE conditions.
 * <p>
 * Example usage:
 * <pre>{@code
 * dsl.selectAll()
 *     .from("users")
 *     .where()
 *     .jsonValue("info", "$.city").eq("Rome")
 *     .and()
 *     .jsonQuery("info", "$.tags").isNotNull()
 *     .build(connection);
 * }</pre>
 */
public class WhereJsonFunctionBuilder<T extends SupportsWhere<T>> {

    private final T parent;
    private final ColumnReference jsonDocument;
    private final String path;
    private final JsonFunctionType functionType;
    private final LogicalCombinator combinator;

    // Configuration options
    private DataType returningType;
    private OnEmptyBehavior onEmptyBehavior;
    private BehaviorKind onErrorBehavior;

    enum JsonFunctionType {
        VALUE,
        QUERY
    }

    WhereJsonFunctionBuilder(
            T parent,
            ColumnReference jsonDocument,
            String path,
            JsonFunctionType functionType,
            LogicalCombinator combinator) {
        this.parent = parent;
        this.jsonDocument = jsonDocument;
        this.path = path;
        this.functionType = functionType;
        this.combinator = combinator;
    }

    /**
     * Specifies the return type for JSON_VALUE or JSON_QUERY functions.
     *
     * @param type the SQL data type, such as {@code DataType.decimal(10, 2)}
     * @return this builder for method chaining
     */
    public WhereJsonFunctionBuilder<T> returning(DataType type) {
        this.returningType = type;
        return this;
    }

    /**
     * Specifies behavior when the JSON path returns empty result.
     *
     * @param behavior the empty behavior
     * @return this builder for method chaining
     */
    public WhereJsonFunctionBuilder<T> onEmpty(OnEmptyBehavior behavior) {
        this.onEmptyBehavior = behavior;
        return this;
    }

    /**
     * Gives {@code NULL} for a value that does not fit the type, such as {@code "free"} as a decimal. It is what the
     * function does without this option.
     */
    public WhereJsonFunctionBuilder<T> nullOnError() {
        this.onErrorBehavior = BehaviorKind.NONE;
        return this;
    }

    /**
     * Makes the query fail for a value that does not fit the type, such as {@code "free"} as a decimal, with
     * {@code ERROR ON ERROR}.
     */
    public WhereJsonFunctionBuilder<T> failOnError() {
        this.onErrorBehavior = BehaviorKind.ERROR;
        return this;
    }

    public T eq(String value) {
        return addCondition(Comparison.eq(buildJsonFunction(), Literal.of(value)));
    }

    public T ne(String value) {
        return addCondition(Comparison.ne(buildJsonFunction(), Literal.of(value)));
    }

    public T gt(String value) {
        return addCondition(Comparison.gt(buildJsonFunction(), Literal.of(value)));
    }

    public T lt(String value) {
        return addCondition(Comparison.lt(buildJsonFunction(), Literal.of(value)));
    }

    public T gte(String value) {
        return addCondition(Comparison.gte(buildJsonFunction(), Literal.of(value)));
    }

    public T lte(String value) {
        return addCondition(Comparison.lte(buildJsonFunction(), Literal.of(value)));
    }

    public T eq(Number value) {
        return addCondition(Comparison.eq(buildJsonFunction(), Literal.of(value)));
    }

    public T ne(Number value) {
        return addCondition(Comparison.ne(buildJsonFunction(), Literal.of(value)));
    }

    public T gt(Number value) {
        return addCondition(Comparison.gt(buildJsonFunction(), Literal.of(value)));
    }

    public T lt(Number value) {
        return addCondition(Comparison.lt(buildJsonFunction(), Literal.of(value)));
    }

    public T gte(Number value) {
        return addCondition(Comparison.gte(buildJsonFunction(), Literal.of(value)));
    }

    public T lte(Number value) {
        return addCondition(Comparison.lte(buildJsonFunction(), Literal.of(value)));
    }

    public T isNull() {
        return addCondition(new IsNull(buildJsonFunction()));
    }

    public T isNotNull() {
        return addCondition(new IsNotNull(buildJsonFunction()));
    }

    private ScalarExpression buildJsonFunction() {
        return switch (functionType) {
            case VALUE -> buildJsonValue();
            case QUERY -> buildJsonQuery();
        };
    }

    private JsonValue buildJsonValue() {
        return new JsonValue(jsonDocument, Literal.of(path), returningType, onEmptyBehavior, onErrorBehavior);
    }

    private JsonQuery buildJsonQuery() {
        return new JsonQuery(jsonDocument, Literal.of(path), returningType, null, onEmptyBehavior, onErrorBehavior);
    }

    private T addCondition(ch.lazymaple.f4j.sql.ast.predicate.Predicate condition) {
        return parent.addWhereCondition(condition, combinator);
    }
}
