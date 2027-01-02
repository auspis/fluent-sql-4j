package ch.lazymaple.f4j.sql.render;

import java.util.Objects;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Statement;
import ch.lazymaple.f4j.sql.hook.BuildHook;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;

/**
 * Factory for creating {@link PreparedStatementSpec} instances from SQL statements.
 * <p>
 * This class coordinates two-phase rendering:
 * <ol>
 *   <li><b>Context preparation</b>: Analyzes the AST to enrich context with metadata (e.g., JOIN detection)</li>
 *   <li><b>SQL generation</b>: Delegates to {@link AstToPreparedStatementSpecVisitor} for dialect-specific rendering</li>
 * </ol>
 * <p>
 * This separation ensures rendering strategies receive the necessary context without managing it themselves.
 * <p>
 * <b>Example usage:</b>
 * <pre>{@code
 * AstToPreparedStatementSpecVisitor astToPsSpecVisitor = AstToPreparedStatementSpecVisitor.builder()
 *     .identifierQuoting(new IdentifierQuoting('`', '`'))
 *     .build();
 * PreparedStatementSpecFactory specFactory = new PreparedStatementSpecFactory(astToPsSpecVisitor);
 * // Create PreparedStatementSpec
 * PreparedStatementSpec spec = specFactory.create(
 *     TruncateStatement.builder().table(new TableIdentifier("orders")).build());
 * String sql = spec.sql();
 * List<Object> params = spec.parameters();
 * }</pre>
 *
 * @param astVisitor the AstToPreparedStatementSpecVisitor astVisitor for this dialect
 * @param buildHookFactory factory that creates a build hook for each create invocation
 * @since 1.0
 */
public record PreparedStatementSpecFactory(
        AstToPreparedStatementSpecVisitor astVisitor, BuildHookFactory buildHookFactory) {

    private static final ContextPreparationVisitor CONTEXT_ANALYZER = new ContextPreparationVisitor();

    public PreparedStatementSpecFactory {
        Objects.requireNonNull(astVisitor, "AstToPreparedStatementSpecVisitor must not be null");
        buildHookFactory = (buildHookFactory == null) ? BuildHookFactory.nullObject() : buildHookFactory;
    }

    /**
     * Backward-compatible constructor using a no-op hook factory.
     *
     * @param astVisitor the AstToPreparedStatementSpecVisitor astVisitor for this dialect
     */
    public PreparedStatementSpecFactory(AstToPreparedStatementSpecVisitor astVisitor) {
        this(astVisitor, BuildHookFactory.nullObject());
    }

    /**
     * Creates a PreparedStatementSpec from a SQL statement.
     *
     * @param statement the statement to render
     * @return the PreparedStatementSpec with SQL and parameters
     */
    public PreparedStatementSpec create(Statement statement) {
        BuildHook hook = BuildHook.nullObject();
        try {
            hook = buildHookFactory.create();
            hook.onStart(statement);
            AstContext enrichedCtx = statement.accept(CONTEXT_ANALYZER, new AstContext());
            PreparedStatementSpec result = statement.accept(astVisitor, enrichedCtx);
            hook.onSuccess(result);
            return result;
        } catch (Exception t) {
            hook.onError(t);
            throw t;
        }
    }
}
