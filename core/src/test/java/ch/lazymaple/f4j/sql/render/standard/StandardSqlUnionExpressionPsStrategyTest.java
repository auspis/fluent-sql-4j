package ch.lazymaple.f4j.sql.render.standard;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.UnionExpression;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UnionExpressionPsStrategy;

class StandardSqlUnionExpressionPsStrategyTest {
    @Test
    void unionOfTwoSimpleSelects() {
        SelectStatement select1 = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("User", "id"))))
                .from(From.of(new ch.lazymaple.f4j.sql.ast.TableIdentifier("User")))
                .where(ch.lazymaple.f4j.sql.ast.query.Where.of(ch.lazymaple.f4j.sql.ast.predicate.Comparison.eq(
                        ColumnReference.of("User", "id"), Literal.of(1))))
                .build();
        SelectStatement select2 = SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("User", "id"))))
                .from(From.of(new ch.lazymaple.f4j.sql.ast.TableIdentifier("User")))
                .where(ch.lazymaple.f4j.sql.ast.query.Where.of(ch.lazymaple.f4j.sql.ast.predicate.Comparison.eq(
                        ColumnReference.of("User", "id"), Literal.of(2))))
                .build();
        UnionExpression union = UnionExpression.union(select1, select2);
        AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();
        UnionExpressionPsStrategy strategy = new StandardSqlUnionExpressionPsStrategy();
        PreparedStatementSpec result = strategy.handle(union, specFactory, new AstContext());
        Assertions.assertThat(result.sql())
                .isEqualTo(
                        "((SELECT \"id\" FROM \"User\" WHERE \"id\" = ?) UNION (SELECT \"id\" FROM \"User\" WHERE \"id\" = ?))");
        Assertions.assertThat(result.parameters()).containsExactly(1, 2);
    }
}
