package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;

/**
 * Selects a text, a number or a boolean of a JSON document:
 * {@code .jsonValue("data", "$.price").returning(DataType.decimal(10, 2)).as("price")}.
 *
 * @param <PARENT> the type of the projection builder that {@link #as(String)} goes back to
 */
public class JsonValueBuilder<PARENT extends SelectProjectionBuilder<PARENT>>
        extends JsonExtractionBuilder<PARENT, JsonValueBuilder<PARENT>> {

    JsonValueBuilder(PARENT parent, ColumnReference jsonDocument, String path) {
        super(parent, jsonDocument, path);
    }

    @Override
    JsonValueBuilder<PARENT> self() {
        return this;
    }

    @Override
    ScalarExpression function(
            ColumnReference jsonDocument,
            Literal<String> path,
            DataType returningType,
            OnEmptyBehavior onEmptyBehavior,
            BehaviorKind onErrorBehavior) {
        return new JsonValue(jsonDocument, path, returningType, onEmptyBehavior, onErrorBehavior);
    }
}
