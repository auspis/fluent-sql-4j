package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/** A SELECT from a table that can still be given an alias. */
public class TableSelectBuilder extends SelectBuilder {
    private final SelectStatement statementFromTable;

    TableSelectBuilder(PreparedStatementSpecFactory specFactory, Select select, TableIdentifier table) {
        super(specFactory, select, table);
        statementFromTable = getCurrentStatement();
    }

    public SelectBuilder as(String alias) {
        if (alias == null || alias.trim().isEmpty()) {
            throw new IllegalArgumentException("Alias cannot be null or empty");
        }

        // A kept reference can call this after other steps, which already name the table
        if (!getCurrentStatement().equals(statementFromTable)) {
            throw new IllegalStateException("as() must follow from(table)");
        }

        return aliasTable(alias);
    }
}
