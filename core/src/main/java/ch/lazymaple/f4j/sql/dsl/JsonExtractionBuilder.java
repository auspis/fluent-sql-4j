package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;

/** The options of the functions that read a part of a JSON document. */
abstract class JsonExtractionBuilder<
        PARENT extends SelectProjectionBuilder<PARENT>, SELF extends JsonExtractionBuilder<PARENT, SELF>> {

    private final PARENT parent;
    private final ColumnReference jsonDocument;
    private final String path;
    private DataType returningType;
    private OnEmptyBehavior onEmptyBehavior;
    private BehaviorKind onErrorBehavior;

    JsonExtractionBuilder(PARENT parent, ColumnReference jsonDocument, String path) {
        this.parent = parent;
        this.jsonDocument = jsonDocument;
        this.path = path;
    }

    abstract SELF self();

    abstract ScalarExpression function(
            ColumnReference jsonDocument,
            Literal<String> path,
            DataType returningType,
            OnEmptyBehavior onEmptyBehavior,
            BehaviorKind onErrorBehavior);

    /** Converts the value to a type: {@code .returning(DataType.decimal(10, 2))}. */
    public SELF returning(DataType type) {
        this.returningType = type;
        return self();
    }

    /**
     * Gives a default when the document does not have the path, with {@code DEFAULT ... ON EMPTY}.
     *
     * @param defaultValue the default, written as a text: {@code 0.00} becomes {@code '0.00'}
     */
    public SELF defaultOnEmpty(String defaultValue) {
        this.onEmptyBehavior = OnEmptyBehavior.defaultValue(defaultValue);
        return self();
    }

    /** Gives {@code NULL} when the document does not have the path, as without this option. */
    public SELF nullOnEmpty() {
        this.onEmptyBehavior = OnEmptyBehavior.returnNull();
        return self();
    }

    /** Makes the query fail when the document does not have the path, with {@code ERROR ON EMPTY}. */
    public SELF failOnEmpty() {
        this.onEmptyBehavior = OnEmptyBehavior.error();
        return self();
    }

    /**
     * Gives {@code NULL} for a value that does not fit the type, such as {@code "free"} as a decimal. It is what the
     * function does without this option.
     */
    public SELF nullOnError() {
        this.onErrorBehavior = BehaviorKind.NONE;
        return self();
    }

    /**
     * Makes the query fail for a value that does not fit the type, such as {@code "free"} as a decimal, with
     * {@code ERROR ON ERROR}.
     */
    public SELF failOnError() {
        this.onErrorBehavior = BehaviorKind.ERROR;
        return self();
    }

    public PARENT as(String alias) {
        return parent.expression(
                function(jsonDocument, Literal.of(path), returningType, onEmptyBehavior, onErrorBehavior), alias);
    }
}
