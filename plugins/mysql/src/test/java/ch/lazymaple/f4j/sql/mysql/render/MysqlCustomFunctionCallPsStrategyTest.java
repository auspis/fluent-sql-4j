package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.FunctionName;
import ch.lazymaple.f4j.sql.ast.function.FunctionOptionKeys;
import ch.lazymaple.f4j.sql.ast.function.StandardFunction;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.ast.query.Sorting;
import ch.lazymaple.f4j.sql.mysql.MysqlFunction;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CustomFunctionCallPsStrategy;

class MysqlCustomFunctionCallPsStrategyTest {
    private final CustomFunctionCallPsStrategy strategy = new MysqlCustomFunctionCallPsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();

    @Test
    void noArgumentsNoOptions() {
        CustomFunctionCall function = new CustomFunctionCall(FunctionName.named("MY_FUNC"), List.of(), Map.of());
        PreparedStatementSpec dto = strategy.handle(function, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("\"MY_FUNC\"()");
        assertThat(dto.parameters()).isEmpty();
    }

    @Test
    void singleArgumentNoOptions() {
        CustomFunctionCall function = new CustomFunctionCall(
                FunctionName.of(StandardFunction.UPPER), List.of(ColumnReference.of("", "name")), Map.of());
        PreparedStatementSpec dto = strategy.handle(function, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("UPPER(\"name\")");
        assertThat(dto.parameters()).isEmpty();
    }

    @Test
    void groupConcatWithSeparator() {
        CustomFunctionCall function = new CustomFunctionCall(
                FunctionName.of(MysqlFunction.GROUP_CONCAT),
                List.of(ColumnReference.of("", "name")),
                Map.of(FunctionOptionKeys.SEPARATOR, ", "));
        PreparedStatementSpec dto = strategy.handle(function, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("GROUP_CONCAT(\"name\" SEPARATOR ?)");
        assertThat(dto.parameters()).containsExactly(", ");
    }

    @Test
    void groupConcatWithParametersAndSeparator() {
        CustomFunctionCall function = new CustomFunctionCall(
                FunctionName.of(MysqlFunction.GROUP_CONCAT),
                List.of(ColumnReference.of("", "name"), Literal.of("ORDER BY"), ColumnReference.of("", "id")),
                Map.of(FunctionOptionKeys.SEPARATOR, ";"));
        PreparedStatementSpec dto = strategy.handle(function, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("GROUP_CONCAT(\"name\", ?, \"id\" SEPARATOR ?)");
        assertThat(dto.parameters()).containsExactly("ORDER BY", ";");
    }

    @Test
    void groupConcatWithDistinctAndOrderBy() {
        final CustomFunctionCall function = new CustomFunctionCall(
                FunctionName.of(MysqlFunction.GROUP_CONCAT),
                List.of(ColumnReference.of("", "name")),
                Map.of(
                        FunctionOptionKeys.DISTINCT,
                        true,
                        FunctionOptionKeys.ORDER_BY,
                        OrderBy.of(Sorting.desc(ColumnReference.of("", "name"))),
                        FunctionOptionKeys.SEPARATOR,
                        ";"));

        final PreparedStatementSpec spec = strategy.handle(function, specFactory, new AstContext());

        assertThat(spec.sql()).isEqualTo("GROUP_CONCAT(DISTINCT \"name\" ORDER BY \"name\" DESC SEPARATOR ?)");
        assertThat(spec.parameters()).containsExactly(";");
    }

    @Test
    void unknownOption_shouldBeRefused() {
        final CustomFunctionCall function = new CustomFunctionCall(
                FunctionName.of(MysqlFunction.GROUP_CONCAT),
                List.of(ColumnReference.of("", "name")),
                Map.of("OPTION1", "value1"));
        final AstContext ctx = new AstContext();

        assertThatThrownBy(() -> strategy.handle(function, specFactory, ctx))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("OPTION1");
    }

    @Test
    void optionOfAnotherFunction_shouldBeRefused() {
        final CustomFunctionCall function = new CustomFunctionCall(
                FunctionName.of(StandardFunction.UPPER),
                List.of(ColumnReference.of("", "name")),
                Map.of(FunctionOptionKeys.SEPARATOR, ";"));
        final AstContext ctx = new AstContext();

        assertThatThrownBy(() -> strategy.handle(function, specFactory, ctx))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(FunctionOptionKeys.SEPARATOR);
    }
}
