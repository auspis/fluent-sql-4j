package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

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
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        // MERGE INTO target
        PreparedStatementSpec targetDto = stmt.targetTable().accept(astToPsSpecVisitor, ctx);
        sql.append("MERGE INTO ").append(targetDto.sql());
        params.addAll(targetDto.parameters());

        // USING source
        PreparedStatementSpec usingDto = stmt.using().accept(astToPsSpecVisitor, ctx);
        sql.append(" USING ").append(usingDto.sql());
        params.addAll(usingDto.parameters());

        // ON condition - use JOIN_ON scope to qualify column references
        AstContext onCtx = new AstContext(AstContext.Feature.JOIN_ON);
        PreparedStatementSpec onDto = stmt.onCondition().accept(astToPsSpecVisitor, onCtx);
        sql.append(" ON ").append(onDto.sql());
        params.addAll(onDto.parameters());

        // WHEN MATCHED / WHEN NOT MATCHED actions - delegate to individual strategies
        for (MergeAction action : stmt.actions()) {
            if (action instanceof WhenMatchedUpdate whenMatched) {
                PreparedStatementSpec actionSpec =
                        whenMatchedUpdateStrategy.handle(whenMatched, astToPsSpecVisitor, onCtx);
                sql.append(" ").append(actionSpec.sql());
                params.addAll(actionSpec.parameters());
            } else if (action instanceof WhenNotMatchedInsert whenNotMatched) {
                PreparedStatementSpec actionSpec =
                        whenNotMatchedInsertStrategy.handle(whenNotMatched, astToPsSpecVisitor, onCtx);
                sql.append(" ").append(actionSpec.sql());
                params.addAll(actionSpec.parameters());
            } else if (action instanceof WhenMatchedDelete whenMatchedDelete) {
                PreparedStatementSpec actionSpec =
                        whenMatchedDeleteStrategy.handle(whenMatchedDelete, astToPsSpecVisitor, onCtx);
                sql.append(" ").append(actionSpec.sql());
                params.addAll(actionSpec.parameters());
            } else {
                // Unknown action type - shouldn't happen
                throw new IllegalArgumentException("Unknown merge action type: " + action.getClass());
            }
        }

        return new PreparedStatementSpec(sql.toString(), params);
    }
}
