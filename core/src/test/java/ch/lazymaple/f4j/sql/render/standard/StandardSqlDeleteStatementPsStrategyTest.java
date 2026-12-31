package ch.lazymaple.f4j.sql.render.standard;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.DeleteStatement;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.TableExpression;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class StandardSqlDeleteStatementPsStrategyTest {
    @Test
    void deleteWithWhere() {
        TableExpression table = new TableIdentifier("users");
        Comparison whereExpr = Comparison.eq(ColumnReference.of("", "id"), Literal.of(42));
        Where where = Where.of(whereExpr);
        DeleteStatement stmt =
                DeleteStatement.builder().table(table).where(where).build();
        AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();
        PreparedStatementSpec ps = specFactory.visit(stmt, new AstContext());
        Assertions.assertThat(ps.sql())
                .contains("DELETE FROM")
                .contains("\"users\"")
                .contains("WHERE");
        Assertions.assertThat(ps.parameters()).containsExactly(42);
    }

    @Test
    void deleteWithoutWhere() {
        TableExpression table = new TableIdentifier("users");
        DeleteStatement stmt = DeleteStatement.builder().table(table).build();
        AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();
        PreparedStatementSpec ps = specFactory.visit(stmt, new AstContext());
        Assertions.assertThat(ps.sql()).isEqualTo("DELETE FROM \"users\"");
        Assertions.assertThat(ps.parameters()).isEmpty();
    }
}
