package ch.lazymaple.f4j.sql.postgresql;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.function.FunctionOptionKeys;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.ast.query.Sorting;

/** The ORDER BY inside an aggregate function: each call adds a column to it. */
public abstract class OrderedAggregateBuilder<SELF extends OrderedAggregateBuilder<SELF>> {

    private final List<Sorting> sortings = new ArrayList<>();

    OrderedAggregateBuilder() {}

    abstract SELF self();

    public SELF orderBy(String column) {
        return orderBy("", column);
    }

    public SELF orderBy(String table, String column) {
        sortings.add(Sorting.by(ColumnReferenceUtil.createWithTableReference(table, column)));
        return self();
    }

    public SELF orderByDesc(String column) {
        return orderByDesc("", column);
    }

    public SELF orderByDesc(String table, String column) {
        sortings.add(Sorting.desc(ColumnReferenceUtil.createWithTableReference(table, column)));
        return self();
    }

    Map<String, Object> options() {
        Map<String, Object> options = new HashMap<>();
        if (!sortings.isEmpty()) {
            options.put(FunctionOptionKeys.ORDER_BY, OrderBy.of(sortings.toArray(Sorting[]::new)));
        }
        return options;
    }
}
