package ch.lazymaple.f4j.sql.dsl;

import java.util.Arrays;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/** The step of a SELECT that names what to select from. */
public final class FromBuilder {
    private final PreparedStatementSpecFactory specFactory;
    private final Select select;

    public FromBuilder(PreparedStatementSpecFactory specFactory, Select select) {
        this.specFactory = specFactory;
        this.select = select;
    }

    FromBuilder(PreparedStatementSpecFactory specFactory, String... columns) {
        this(specFactory, selectOf(columns));
    }

    private static Select selectOf(String... columns) {
        if (columns == null || columns.length == 0) {
            return null;
        }
        return Select.of(Arrays.stream(columns)
                .map(column -> new ScalarExpressionProjection(ColumnReferenceUtil.createWithTableReference("", column)))
                .toArray(ScalarExpressionProjection[]::new));
    }

    public TableSelectBuilder from(String tableName) {
        if (tableName == null || tableName.trim().isEmpty()) {
            throw new IllegalArgumentException("TableIdentifier name cannot be null or empty");
        }

        return new TableSelectBuilder(specFactory, select, new TableIdentifier(tableName));
    }

    public SelectBuilder from(SelectBuilder subquery, String alias) {
        if (subquery == null) {
            throw new IllegalArgumentException("Subquery cannot be null");
        }
        if (alias == null || alias.trim().isEmpty()) {
            throw new IllegalArgumentException("Alias cannot be null or empty for subquery");
        }

        return new SelectBuilder(specFactory, select, subquery, alias);
    }
}
