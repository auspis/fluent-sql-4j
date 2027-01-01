package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonExists;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;

/** Keeps the rows whose JSON document has a path, or does not: {@code .jsonExists("info", "$.email").exists()}. */
public class WhereJsonExistsBuilder<T extends SupportsWhere<T>> {

    private final T parent;
    private final ColumnReference jsonDocument;
    private final String path;
    private final LogicalCombinator combinator;
    private BehaviorKind onErrorBehavior;

    WhereJsonExistsBuilder(T parent, ColumnReference jsonDocument, String path, LogicalCombinator combinator) {
        this.parent = parent;
        this.jsonDocument = jsonDocument;
        this.path = path;
        this.combinator = combinator;
    }

    /**
     * Makes the query fail when the path cannot be looked for in the document, with {@code ERROR ON ERROR}.
     * Without it, the database decides.
     */
    public WhereJsonExistsBuilder<T> failOnError() {
        this.onErrorBehavior = BehaviorKind.ERROR;
        return this;
    }

    public T exists() {
        return addCondition(true);
    }

    public T notExists() {
        return addCondition(false);
    }

    private T addCondition(boolean expected) {
        JsonExists jsonExists = new JsonExists(jsonDocument, Literal.of(path), onErrorBehavior);
        return parent.addWhereCondition(Comparison.eq(jsonExists, Literal.of(expected)), combinator);
    }
}
