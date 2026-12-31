package ch.lazymaple.f4j.sql.postgresql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlAstToPreparedStatementSpecVisitorFactory;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDSL;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

class PostgreSqlCustomFunctionCallPsStrategyTest {

    private final PreparedStatementSpecFactory specFactory =
            PostgreSqlAstToPreparedStatementSpecVisitorFactory.dialectRendererPostgreSql();
    private final PostgreSqlDSL dsl = new PostgreSqlDSL(specFactory);
    private final PostgreSqlCustomFunctionCallPsStrategy strategy = new PostgreSqlCustomFunctionCallPsStrategy();

    @Test
    void stringAgg() {
        final PreparedStatementSpec spec = handle(
                dsl.stringAgg("name").distinct().orderBy("name").separator("; ").build());

        assertThat(spec.sql()).isEqualTo("STRING_AGG(DISTINCT \"name\", ? ORDER BY \"name\")");
        assertThat(spec.parameters()).containsExactly("; ");
    }

    @Test
    void stringAgg_shouldOrderByEveryColumn() {
        final PreparedStatementSpec spec = handle(
                dsl.stringAgg("name").orderByDesc("created_at").orderBy("name").build());

        assertThat(spec.sql()).isEqualTo("STRING_AGG(\"name\", ? ORDER BY \"created_at\" DESC, \"name\")");
    }

    @Test
    void arrayAgg() {
        final PreparedStatementSpec spec =
                handle(dsl.arrayAgg("name").orderByDesc("name").build());

        assertThat(spec.sql()).isEqualTo("ARRAY_AGG(\"name\" ORDER BY \"name\" DESC)");
        assertThat(spec.parameters()).isEmpty();
    }

    @Test
    void anyOtherFunction() {
        final PreparedStatementSpec spec = handle(dsl.age(ColumnReference.of("", "born_on")));

        assertThat(spec.sql()).isEqualTo("AGE(\"born_on\")");
    }

    private PreparedStatementSpec handle(ScalarExpression expression) {
        return strategy.handle((CustomFunctionCall) expression, specFactory.astVisitor(), new AstContext());
    }
}
