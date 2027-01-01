package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonExists;

/**
 * Selects whether a JSON document has a path: {@code .jsonExists("data", "$.email").as("has_email")}.
 *
 * @param <PARENT> the type of the projection builder that {@link #as(String)} goes back to
 */
public class JsonExistsBuilder<PARENT extends SelectProjectionBuilder<PARENT>> {

    private final PARENT parent;
    private final ColumnReference jsonDocument;
    private final String path;
    private BehaviorKind onErrorBehavior;

    JsonExistsBuilder(PARENT parent, ColumnReference jsonDocument, String path) {
        this.parent = parent;
        this.jsonDocument = jsonDocument;
        this.path = path;
    }

    /**
     * Makes the query fail when the path cannot be looked for in the document, with {@code ERROR ON ERROR}.
     * Without it, the database decides.
     */
    public JsonExistsBuilder<PARENT> failOnError() {
        this.onErrorBehavior = BehaviorKind.ERROR;
        return this;
    }

    public PARENT as(String alias) {
        return parent.expression(new JsonExists(jsonDocument, Literal.of(path), onErrorBehavior), alias);
    }
}
