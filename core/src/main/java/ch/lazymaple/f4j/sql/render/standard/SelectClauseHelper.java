package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

/**
 * Helper class for SELECT statement clause validation and assembly. Provides methods to check
 * if optional clauses are present in a SELECT statement and to append them to a SQL builder.
 * Follows the helper class conventions from the project guidelines.
 */
class SelectClauseHelper {

    private final SelectStatement selectStatement;

    public SelectClauseHelper(SelectStatement selectStatement) {
        this.selectStatement = selectStatement;
    }

    /**
     * Checks if the WHERE clause is present and has a condition.
     */
    public boolean hasWhereClause() {
        return selectStatement.where() != null && selectStatement.where().condition() != null;
    }

    /**
     * Checks if the GROUP BY clause is present and has grouping expressions.
     */
    public boolean hasGroupByClause() {
        return selectStatement.groupBy() != null
                && !selectStatement.groupBy().groupingExpressions().isEmpty();
    }

    /**
     * Checks if the HAVING clause is present and has a condition.
     */
    public boolean hasHavingClause() {
        return selectStatement.having() != null && selectStatement.having().condition() != null;
    }

    /**
     * Checks if the ORDER BY clause is present and has sorting expressions.
     */
    public boolean hasOrderByClause() {
        return selectStatement.orderBy() != null
                && !selectStatement.orderBy().sortings().isEmpty();
    }

    /**
     * Checks if the pagination (FETCH) clause is present and is active.
     */
    public boolean hasPaginationClause() {
        return selectStatement.fetch() != null && selectStatement.fetch().isActive();
    }

    public void appendOptionalClause(
            PreparedStatementSpec.Builder spec, StandardSqlSyntax keyword, PreparedStatementSpec clause) {
        if (!clause.isEmpty()) {
            spec.syntax(keyword).append(clause);
        }
    }
}
