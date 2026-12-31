package ch.lazymaple.f4j.sql.ast.dml;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;

public interface MergeAction extends Visitable {

    record WhenMatchedUpdate(Predicate condition, List<UpdateItem> updateItems) implements MergeAction {
        public WhenMatchedUpdate(List<UpdateItem> updateItems) {
            this(null, updateItems);
        }

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    record WhenMatchedDelete(Predicate condition) implements MergeAction {
        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    record WhenNotMatchedInsert(Predicate condition, List<ColumnReference> columns, InsertData insertData)
            implements MergeAction {
        public WhenNotMatchedInsert(List<ColumnReference> columns, InsertData insertData) {
            this(null, columns, insertData);
        }

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }
}
