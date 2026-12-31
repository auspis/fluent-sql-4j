package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CustomFunctionCallPsStrategy;

class StandardSqlCustomFunctionCallPsStrategyTest {
    private final CustomFunctionCallPsStrategy strategy = new StandardSqlCustomFunctionCallPsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();

    @Test
    void noArguments() {
        CustomFunctionCall function = new CustomFunctionCall("MY_FUNC", List.of(), Map.of());
        PreparedStatementSpec dto = strategy.handle(function, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("MY_FUNC()");
        assertThat(dto.parameters()).isEmpty();
    }

    @Test
    void singleArgument() {
        CustomFunctionCall function =
                new CustomFunctionCall("UPPER", List.of(ColumnReference.of("", "name")), Map.of());
        PreparedStatementSpec dto = strategy.handle(function, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("UPPER(\"name\")");
        assertThat(dto.parameters()).isEmpty();
    }

    @Test
    void multipleArguments() {
        CustomFunctionCall function = new CustomFunctionCall(
                FunctionCallNames.CONCAT,
                List.of(ColumnReference.of("", "first_name"), Literal.of(" "), ColumnReference.of("", "last_name")),
                Map.of());
        PreparedStatementSpec dto = strategy.handle(function, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("CONCAT(\"first_name\", ?, \"last_name\")");
        assertThat(dto.parameters()).containsExactly(" ");
    }

    @Test
    void withParameters() {
        CustomFunctionCall function = new CustomFunctionCall(
                "SUBSTR", List.of(ColumnReference.of("", "text"), Literal.of(1), Literal.of(10)), Map.of());
        PreparedStatementSpec dto = strategy.handle(function, specFactory, new AstContext());
        assertThat(dto.sql()).isEqualTo("SUBSTR(\"text\", ?, ?)");
        assertThat(dto.parameters()).containsExactly(1, 10);
    }
}
