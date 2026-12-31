package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.MERGE_INTO;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ON;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.USING;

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

public class StandardSqlMergeStatementPsStrategy implements MergeStatementPsStrategy {

    private final WhenMatchedUpdatePsStrategy whenMatchedUpdateStrategy;
    private final WhenNotMatchedInsertPsStrategy whenNotMatchedInsertStrategy;
    private final WhenMatchedDeletePsStrategy whenMatchedDeleteStrategy;

    public StandardSqlMergeStatementPsStrategy() {
        this.whenMatchedUpdateStrategy = new StandardSqlWhenMatchedUpdatePsStrategy();
        this.whenNotMatchedInsertStrategy = new StandardSqlWhenNotMatchedInsertPsStrategy();
        this.whenMatchedDeleteStrategy = new StandardSqlWhenMatchedDeletePsStrategy();
    }

    @Override
    public PreparedStatementSpec handle(
            MergeStatement stmt, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        AstContext onCtx = new AstContext(AstContext.Feature.JOIN_ON);
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(MERGE_INTO)
                .append(stmt.targetTable().accept(astToPsSpecVisitor, ctx))
                .syntax(USING)
                .append(stmt.using().accept(astToPsSpecVisitor, ctx))
                .syntax(ON)
                .append(stmt.onCondition().accept(astToPsSpecVisitor, onCtx));
        stmt.actions().forEach(action -> spec.syntax(SPACE).append(renderAction(action, astToPsSpecVisitor, onCtx)));
        return spec.build();
    }

    private PreparedStatementSpec renderAction(
            MergeAction action, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return switch (action) {
            case WhenMatchedUpdate whenMatchedUpdate ->
                whenMatchedUpdateStrategy.handle(whenMatchedUpdate, astToPsSpecVisitor, ctx);
            case WhenNotMatchedInsert whenNotMatchedInsert ->
                whenNotMatchedInsertStrategy.handle(whenNotMatchedInsert, astToPsSpecVisitor, ctx);
            case WhenMatchedDelete whenMatchedDelete ->
                whenMatchedDeleteStrategy.handle(whenMatchedDelete, astToPsSpecVisitor, ctx);
            default -> throw new IllegalArgumentException("Unknown merge action type: " + action.getClass());
        };
    }
}
