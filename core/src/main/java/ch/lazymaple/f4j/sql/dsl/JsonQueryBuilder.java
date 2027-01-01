package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.ast.function.WrapperBehavior;

/**
 * Selects an object or an array of a JSON document: {@code .jsonQuery("data", "$.tags").as("tags")}.
 *
 * @param <PARENT> the type of the projection builder that {@link #as(String)} goes back to
 */
public class JsonQueryBuilder<PARENT extends SelectProjectionBuilder<PARENT>>
        extends JsonExtractionBuilder<PARENT, JsonQueryBuilder<PARENT>> {

    private WrapperBehavior wrapperBehavior;

    JsonQueryBuilder(PARENT parent, ColumnReference jsonDocument, String path) {
        super(parent, jsonDocument, path);
    }

    /** Puts what the path finds in an array, with {@code WITH WRAPPER}. */
    public JsonQueryBuilder<PARENT> withWrapper() {
        this.wrapperBehavior = WrapperBehavior.WITH_WRAPPER;
        return this;
    }

    /** Puts what the path finds in an array only when needed, with {@code WITH CONDITIONAL WRAPPER}. */
    public JsonQueryBuilder<PARENT> withConditionalWrapper() {
        this.wrapperBehavior = WrapperBehavior.WITH_CONDITIONAL_WRAPPER;
        return this;
    }

    /** Gives what the path finds as it is, with {@code WITHOUT WRAPPER}. */
    public JsonQueryBuilder<PARENT> withoutWrapper() {
        this.wrapperBehavior = WrapperBehavior.WITHOUT_WRAPPER;
        return this;
    }

    @Override
    JsonQueryBuilder<PARENT> self() {
        return this;
    }

    @Override
    ScalarExpression function(
            ColumnReference jsonDocument,
            Literal<String> path,
            DataType returningType,
            OnEmptyBehavior onEmptyBehavior,
            BehaviorKind onErrorBehavior) {
        return new JsonQuery(jsonDocument, path, returningType, wrapperBehavior, onEmptyBehavior, onErrorBehavior);
    }
}
