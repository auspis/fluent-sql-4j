package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;
import ch.lazymaple.f4j.sql.ast.query.FromSource;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;

public class JoinBuilder {
    private final SelectBuilder parent;
    private final FromSource left;
    private final OnJoin.JoinType joinType;
    private final FromSource right;

    JoinBuilder(SelectBuilder parent, FromSource left, OnJoin.JoinType joinType, FromSource right) {
        this.parent = parent;
        this.left = left;
        this.joinType = joinType;
        this.right = right;
    }

    public SelectBuilder on(ColumnReference leftColumn, ColumnReference rightColumn) {
        if (leftColumn == null) {
            throw new IllegalArgumentException("Left column cannot be null");
        }
        if (rightColumn == null) {
            throw new IllegalArgumentException("Right column cannot be null");
        }

        Predicate onCondition = Comparison.eq(leftColumn, rightColumn);
        OnJoin join = new OnJoin(left, joinType, right, onCondition);

        return parent.addJoin(join);
    }
}
