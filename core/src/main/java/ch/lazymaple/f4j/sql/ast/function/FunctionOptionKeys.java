package ch.lazymaple.f4j.sql.ast.function;

/** The keys of the options of a {@link CustomFunctionCall}. */
public final class FunctionOptionKeys {

    private FunctionOptionKeys() {}

    /** An {@link ch.lazymaple.f4j.sql.ast.query.OrderBy}. */
    public static final String ORDER_BY = "ORDER_BY";

    /** A {@code String}. */
    public static final String SEPARATOR = "SEPARATOR";

    /** A {@code Boolean}. */
    public static final String DISTINCT = "DISTINCT";
}
