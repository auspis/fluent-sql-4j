package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlJsonValuePsStrategyTest {

    @Test
    void withBasicArguments() {
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MysqlJsonValuePsStrategy strategy = new MysqlJsonValuePsStrategy();
        JsonValue jsonValue = new JsonValue(ColumnReference.of("users", "address"), Literal.of("$.city"));

        PreparedStatementSpec result = strategy.handle(jsonValue, specFactory, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_UNQUOTE(JSON_EXTRACT(`address`, ?))");
        assertThat(result.parameters()).containsExactly("$.city");
    }

    @Test
    void withTableQualifiedColumn() {
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MysqlJsonValuePsStrategy strategy = new MysqlJsonValuePsStrategy();
        JsonValue jsonValue = new JsonValue(ColumnReference.of("products", "data"), Literal.of("$.price"));

        PreparedStatementSpec result = strategy.handle(jsonValue, specFactory, new AstContext());

        // AstToPreparedStatementSpecVisitor outputs only column name when no table context
        assertThat(result.sql()).isEqualTo("JSON_UNQUOTE(JSON_EXTRACT(`data`, ?))");
        assertThat(result.parameters()).containsExactly("$.price");
    }

    @Test
    void withReturningTypeIsIgnored() {
        // MySQL does not support RETURNING - it should be ignored
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MysqlJsonValuePsStrategy strategy = new MysqlJsonValuePsStrategy();
        JsonValue jsonValue =
                new JsonValue(ColumnReference.of("products", "price"), Literal.of("$.amount"), DataType.decimal(10, 2));

        PreparedStatementSpec result = strategy.handle(jsonValue, specFactory, new AstContext());

        // RETURNING type should be ignored
        assertThat(result.sql()).isEqualTo("JSON_UNQUOTE(JSON_EXTRACT(`price`, ?))");
        assertThat(result.parameters()).containsExactly("$.amount");
    }

    @Test
    void withOnEmptyAndOnErrorBehaviorsAreIgnored() {
        // MySQL does not support ON EMPTY or ON ERROR - they should be ignored
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MysqlJsonValuePsStrategy strategy = new MysqlJsonValuePsStrategy();
        JsonValue jsonValue = new JsonValue(
                ColumnReference.of("products", "data"),
                Literal.of("$.discount"),
                DataType.decimal(10, 2),
                OnEmptyBehavior.defaultValue("0.00"),
                BehaviorKind.ERROR);

        PreparedStatementSpec result = strategy.handle(jsonValue, specFactory, new AstContext());

        // ON EMPTY and ON ERROR should be ignored
        assertThat(result.sql()).isEqualTo("JSON_UNQUOTE(JSON_EXTRACT(`data`, ?))");
        assertThat(result.parameters()).containsExactly("$.discount");
    }

    @Test
    void withNestedJsonPath() {
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MysqlJsonValuePsStrategy strategy = new MysqlJsonValuePsStrategy();
        JsonValue jsonValue = new JsonValue(ColumnReference.of("orders", "metadata"), Literal.of("$.customer.name"));

        PreparedStatementSpec result = strategy.handle(jsonValue, specFactory, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_UNQUOTE(JSON_EXTRACT(`metadata`, ?))");
        assertThat(result.parameters()).containsExactly("$.customer.name");
    }
}
