package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.IsNotNull;
import ch.lazymaple.f4j.sql.ast.predicate.IsNull;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;

/**
 * Builder for specifying the comparison condition in MySQL IF function.
 * Provides methods for various comparison operators.
 */
public class MysqlIfConditionBuilder {

    private final MysqlSelectProjectionBuilder parent;
    private final MysqlDSL dsl;
    private final ColumnReference column;

    MysqlIfConditionBuilder(MysqlSelectProjectionBuilder parent, MysqlDSL dsl, String table, String column) {
        this.parent = parent;
        this.dsl = dsl;
        java.util.Objects.requireNonNull(column, "Column must not be null");
        this.column = ColumnReferenceUtil.createWithTableReference(table, column);
    }

    /**
     * Tests if column is greater than or equal to the specified value.
     *
     * @param value the value to compare against
     * @return builder for specifying the true-case value
     */
    public MysqlIfThenBuilder gte(Object value) {
        Predicate condition = Comparison.gte(column, Literal.of(String.valueOf(value)));
        return new MysqlIfThenBuilder(parent, dsl, condition);
    }

    /**
     * Tests if column is greater than the specified value.
     *
     * @param value the value to compare against
     * @return builder for specifying the true-case value
     */
    public MysqlIfThenBuilder gt(Object value) {
        Predicate condition = Comparison.gt(column, Literal.of(String.valueOf(value)));
        return new MysqlIfThenBuilder(parent, dsl, condition);
    }

    /**
     * Tests if column is less than or equal to the specified value.
     *
     * @param value the value to compare against
     * @return builder for specifying the true-case value
     */
    public MysqlIfThenBuilder lte(Object value) {
        Predicate condition = Comparison.lte(column, Literal.of(String.valueOf(value)));
        return new MysqlIfThenBuilder(parent, dsl, condition);
    }

    /**
     * Tests if column is less than the specified value.
     *
     * @param value the value to compare against
     * @return builder for specifying the true-case value
     */
    public MysqlIfThenBuilder lt(Object value) {
        Predicate condition = Comparison.lt(column, Literal.of(String.valueOf(value)));
        return new MysqlIfThenBuilder(parent, dsl, condition);
    }

    /**
     * Tests if column equals the specified value.
     *
     * @param value the value to compare against
     * @return builder for specifying the true-case value
     */
    public MysqlIfThenBuilder eq(Object value) {
        Predicate condition = Comparison.eq(column, Literal.of(String.valueOf(value)));
        return new MysqlIfThenBuilder(parent, dsl, condition);
    }

    /**
     * Tests if column is not equal to the specified value.
     *
     * @param value the value to compare against
     * @return builder for specifying the true-case value
     */
    public MysqlIfThenBuilder neq(Object value) {
        Predicate condition = Comparison.ne(column, Literal.of(String.valueOf(value)));
        return new MysqlIfThenBuilder(parent, dsl, condition);
    }

    /**
     * Tests if column is NULL.
     *
     * @return builder for specifying the true-case value
     */
    public MysqlIfThenBuilder isNull() {
        Predicate condition = new IsNull(column);
        return new MysqlIfThenBuilder(parent, dsl, condition);
    }

    /**
     * Tests if column is NOT NULL.
     *
     * @return builder for specifying the true-case value
     */
    public MysqlIfThenBuilder isNotNull() {
        Predicate condition = new IsNotNull(column);
        return new MysqlIfThenBuilder(parent, dsl, condition);
    }
}
