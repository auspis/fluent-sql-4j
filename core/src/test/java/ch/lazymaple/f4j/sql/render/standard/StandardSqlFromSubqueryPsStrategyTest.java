package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.query.FromSubquery;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;

class StandardSqlFromSubqueryPsStrategyTest {

    @Test
    void handleFromSubqueryWithAlias() {
        var subquery = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("User", "id"))))
                .from(ch.lazymaple.f4j.sql.ast.query.From.of(new TableIdentifier("User")))
                .build();

        var fromSubquery = FromSubquery.of(subquery, "sub");

        var strategy = new StandardSqlFromSubqueryPsStrategy();
        var visitor = new AstToPreparedStatementSpecVisitor();
        var result = strategy.handle(fromSubquery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("(SELECT \"id\" FROM \"User\") AS \"sub\"");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleFromSubqueryWithoutAlias() {
        var subquery = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("User", "id"))))
                .from(ch.lazymaple.f4j.sql.ast.query.From.of(new TableIdentifier("User")))
                .build();

        var fromSubquery = FromSubquery.of(subquery, Alias.nullObject());

        var strategy = new StandardSqlFromSubqueryPsStrategy();
        var visitor = new AstToPreparedStatementSpecVisitor();
        var result = strategy.handle(fromSubquery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("(SELECT \"id\" FROM \"User\")");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void handleFromSubqueryWithParameters() {
        var subquery = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("User", "id"))))
                .from(ch.lazymaple.f4j.sql.ast.query.From.of(new TableIdentifier("User")))
                .where(ch.lazymaple.f4j.sql.ast.query.Where.of(ch.lazymaple.f4j.sql.ast.predicate.Comparison.eq(
                        ColumnReference.of("User", "name"), ch.lazymaple.f4j.sql.ast.expression.Literal.of("John"))))
                .build();

        var fromSubquery = FromSubquery.of(subquery, new Alias("sub"));

        var strategy = new StandardSqlFromSubqueryPsStrategy();
        var visitor = new AstToPreparedStatementSpecVisitor();
        var result = strategy.handle(fromSubquery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("(SELECT \"id\" FROM \"User\" WHERE \"name\" = ?) AS \"sub\"");
        assertThat(result.parameters()).containsExactly("John");
    }
}
