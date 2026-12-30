package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.SetExpression;
import ch.lazymaple.f4j.sql.ast.expression.TableExpression;

public record SelectStatement(
        Select select, From from, Where where, GroupBy groupBy, Having having, OrderBy orderBy, Fetch fetch)
        implements DataQueryStatement, TableExpression, SetExpression {

    public static SelectStatementBuilder builder() {
        return new SelectStatementBuilder();
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public static final class SelectStatementBuilder {

        private Select select;
        private From from = From.nullObject();
        private Where where = Where.nullObject();
        private GroupBy groupBy = GroupBy.nullObject();
        private Having having = Having.nullObject();
        private OrderBy orderBy = OrderBy.nullObject();
        private Fetch fetch = Fetch.nullObject();

        private SelectStatementBuilder() {}

        public SelectStatementBuilder select(Select select) {
            this.select = select;
            return this;
        }

        public SelectStatementBuilder from(From from) {
            this.from = from;
            return this;
        }

        public SelectStatementBuilder where(Where where) {
            this.where = where;
            return this;
        }

        public SelectStatementBuilder groupBy(GroupBy groupBy) {
            this.groupBy = groupBy;
            return this;
        }

        public SelectStatementBuilder having(Having having) {
            this.having = having;
            return this;
        }

        public SelectStatementBuilder orderBy(OrderBy orderBy) {
            this.orderBy = orderBy;
            return this;
        }

        public SelectStatementBuilder fetch(Fetch fetch) {
            this.fetch = fetch;
            return this;
        }

        public SelectStatement build() {
            return new SelectStatement(
                    select == null ? new Select() : select, from, where, groupBy, having, orderBy, fetch);
        }
    }
}
