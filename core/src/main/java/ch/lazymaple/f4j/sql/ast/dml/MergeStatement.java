package ch.lazymaple.f4j.sql.ast.dml;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;

public record MergeStatement(
        TableIdentifier targetTable, MergeUsing using, Predicate onCondition, List<MergeAction> actions)
        implements DataManipulationStatement {

    public static MergeStatementBuilder builder() {
        return new MergeStatementBuilder();
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public static final class MergeStatementBuilder {

        private TableIdentifier targetTable;
        private MergeUsing using;
        private Predicate onCondition;
        private List<MergeAction> actions;

        private MergeStatementBuilder() {}

        public MergeStatementBuilder targetTable(TableIdentifier targetTable) {
            this.targetTable = targetTable;
            return this;
        }

        public MergeStatementBuilder using(MergeUsing using) {
            this.using = using;
            return this;
        }

        public MergeStatementBuilder onCondition(Predicate onCondition) {
            this.onCondition = onCondition;
            return this;
        }

        public MergeStatementBuilder actions(List<MergeAction> actions) {
            this.actions = actions;
            return this;
        }

        public MergeStatement build() {
            return new MergeStatement(targetTable, using, onCondition, actions == null ? new ArrayList<>() : actions);
        }
    }
}
