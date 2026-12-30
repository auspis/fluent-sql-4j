package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.query.FromSource;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;

public class JoinSpecBuilder {
    private final SelectBuilder parent;
    private final FromSource left;
    private final OnJoin.JoinType joinType;
    private final String rightTableName;
    private String rightTableAlias;

    JoinSpecBuilder(SelectBuilder parent, FromSource left, OnJoin.JoinType joinType, String rightTableName) {
        this.parent = parent;
        this.left = left;
        this.joinType = joinType;
        this.rightTableName = rightTableName;
    }

    public JoinSpecBuilder as(String alias) {
        if (alias == null || alias.trim().isEmpty()) {
            throw new IllegalArgumentException("Alias cannot be null or empty");
        }
        this.rightTableAlias = alias;
        return this;
    }

    public SelectBuilder on(
            String leftTableReference, String leftColumn, String rightTableReference, String rightColumn) {
        ColumnReference leftColRef = ColumnReferenceUtil.createValidated(leftTableReference, leftColumn);
        ColumnReference rightColRef = ColumnReferenceUtil.createValidated(rightTableReference, rightColumn);

        FromSource right = rightTableAlias != null
                ? new TableIdentifier(rightTableName, rightTableAlias)
                : new TableIdentifier(rightTableName);

        JoinBuilder joinBuilder = new JoinBuilder(parent, left, joinType, right);
        return joinBuilder.on(leftColRef, rightColRef);
    }
}
