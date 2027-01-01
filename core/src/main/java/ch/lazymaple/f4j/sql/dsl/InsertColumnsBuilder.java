package ch.lazymaple.f4j.sql.dsl;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;

/** The columns of an insert that reads its rows from a query. */
public class InsertColumnsBuilder<T extends InsertBuilder<T>> {

    private final InsertBuilder<T> insertBuilder;
    private final List<ColumnReference> columns;

    InsertColumnsBuilder(InsertBuilder<T> insertBuilder, List<ColumnReference> columns) {
        this.insertBuilder = insertBuilder;
        this.columns = columns;
    }

    /**
     * Inserts the rows of a query, which reads a value for each column, in the same order:
     * {@code .columns("id", "name").select(dsl.select("id", "name").from("users"))}.
     */
    public T select(SelectBuilder query) {
        if (query == null) {
            throw new IllegalArgumentException("Query cannot be null");
        }
        return insertBuilder.insertRows(columns, new InsertSource(query.getCurrentStatement()));
    }
}
