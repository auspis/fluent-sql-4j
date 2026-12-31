package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.FROM;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INSERT_INTO;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedUpdate;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.dml.MergeStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.MergeStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedDeletePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedUpdatePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenNotMatchedInsertPsStrategy;

/**
 * MySQL-specific PreparedStatement strategy for MERGE statements.
 * Converts MERGE to INSERT ... ON DUPLICATE KEY UPDATE syntax with proper parameter binding.
 * Delegates action handling to MySQL-specific strategies for each WHEN clause.
 */
public class MySqlMergeStatementPsStrategy implements MergeStatementPsStrategy {

    private final WhenMatchedUpdatePsStrategy whenMatchedUpdateStrategy;
    private final WhenNotMatchedInsertPsStrategy whenNotMatchedInsertStrategy;
    private final WhenMatchedDeletePsStrategy whenMatchedDeleteStrategy;

    public MySqlMergeStatementPsStrategy() {
        this.whenMatchedUpdateStrategy = new MySqlWhenMatchedUpdatePsStrategy();
        this.whenNotMatchedInsertStrategy = new MySqlWhenNotMatchedInsertPsStrategy();
        this.whenMatchedDeleteStrategy = new MySqlWhenMatchedDeletePsStrategy();
    }

    @Override
    public PreparedStatementSpec handle(
            MergeStatement stmt, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(INSERT_INTO)
                .name(stmt.targetTable().name())
                .syntax(SPACE)
                .append(whenNotMatchedInsertStrategy.handle(findInsertAction(stmt), astToPsSpecVisitor, ctx))
                .syntax(FROM)
                .append(stmt.using().accept(astToPsSpecVisitor, ctx));
        stmt.actions().stream()
                .filter(action -> !(action instanceof WhenNotMatchedInsert))
                .forEach(action -> spec.syntax(SPACE).append(renderAction(action, astToPsSpecVisitor, ctx)));
        return spec.build();
    }

    private WhenNotMatchedInsert findInsertAction(MergeStatement stmt) {
        return stmt.actions().stream()
                .filter(WhenNotMatchedInsert.class::isInstance)
                .map(WhenNotMatchedInsert.class::cast)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("MySQL MERGE requires a WHEN NOT MATCHED THEN INSERT clause"));
    }

    private PreparedStatementSpec renderAction(
            MergeAction action, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return switch (action) {
            case WhenMatchedUpdate whenMatchedUpdate ->
                whenMatchedUpdateStrategy.handle(whenMatchedUpdate, astToPsSpecVisitor, ctx);
            case WhenMatchedDelete whenMatchedDelete ->
                whenMatchedDeleteStrategy.handle(whenMatchedDelete, astToPsSpecVisitor, ctx);
            default -> throw new IllegalArgumentException("Unknown merge action type: " + action.getClass());
        };
    }
}
