package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.ast.function.WrapperBehavior;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlJsonQueryPsStrategyTest {

    @Test
    void withBasicArguments() {
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MysqlJsonQueryPsStrategy strategy = new MysqlJsonQueryPsStrategy();
        JsonQuery jsonQuery = new JsonQuery(ColumnReference.of("users", "address"), Literal.of("$"));

        PreparedStatementSpec result = strategy.handle(jsonQuery, specFactory, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_EXTRACT(`address`, ?)");
        assertThat(result.parameters()).containsExactly("$");
    }

    @Test
    void withTableQualifiedColumn() {
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MysqlJsonQueryPsStrategy strategy = new MysqlJsonQueryPsStrategy();
        JsonQuery jsonQuery = new JsonQuery(ColumnReference.of("products", "data"), Literal.of("$.items"));

        PreparedStatementSpec result = strategy.handle(jsonQuery, specFactory, new AstContext());

        // AstToPreparedStatementSpecVisitor outputs only column name when no table context
        assertThat(result.sql()).isEqualTo("JSON_EXTRACT(`data`, ?)");
        assertThat(result.parameters()).containsExactly("$.items");
    }

    @Test
    void withReturningType() {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final JsonQuery jsonQuery = new JsonQuery(
                ColumnReference.of("products", "data"),
                Literal.of("$.items"),
                DataType.of(StandardDataType.CHAR),
                null);

        final PreparedStatementSpec result =
                new MysqlJsonQueryPsStrategy().handle(jsonQuery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_VALUE(`data`, ? RETURNING CHAR)");
        assertThat(result.parameters()).containsExactly("$.items");
    }

    @Test
    void withReturningTypeOfAnotherName() {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final JsonQuery jsonQuery =
                new JsonQuery(ColumnReference.of("products", "data"), Literal.of("$.items"), DataType.integer(), null);

        final PreparedStatementSpec result =
                new MysqlJsonQueryPsStrategy().handle(jsonQuery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_VALUE(`data`, ? RETURNING SIGNED)");
    }

    @Test
    void withDefaultOnEmpty() {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final JsonQuery jsonQuery = new JsonQuery(
                ColumnReference.of("products", "data"),
                Literal.of("$.items"),
                null,
                null,
                OnEmptyBehavior.defaultValue("[]"),
                null);

        final PreparedStatementSpec result =
                new MysqlJsonQueryPsStrategy().handle(jsonQuery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_VALUE(`data`, ? RETURNING JSON DEFAULT '[]' ON EMPTY)");
        assertThat(result.parameters()).containsExactly("$.items");
    }

    @Test
    void withErrorOnError() {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final JsonQuery jsonQuery = new JsonQuery(
                ColumnReference.of("products", "data"), Literal.of("$.items"), null, null, null, BehaviorKind.ERROR);

        final PreparedStatementSpec result =
                new MysqlJsonQueryPsStrategy().handle(jsonQuery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_VALUE(`data`, ? RETURNING JSON ERROR ON ERROR)");
        assertThat(result.parameters()).containsExactly("$.items");
    }

    @Test
    void withAllOptions() {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final JsonQuery jsonQuery = new JsonQuery(
                ColumnReference.of("products", "data"),
                Literal.of("$.items"),
                DataType.of(StandardDataType.CHAR),
                WrapperBehavior.WITHOUT_WRAPPER,
                OnEmptyBehavior.defaultValue("{}"),
                BehaviorKind.ERROR);

        final PreparedStatementSpec result =
                new MysqlJsonQueryPsStrategy().handle(jsonQuery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_VALUE(`data`, ? RETURNING CHAR DEFAULT '{}' ON EMPTY ERROR ON ERROR)");
        assertThat(result.parameters()).containsExactly("$.items");
    }

    @Test
    void withoutWrapper() {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final JsonQuery jsonQuery = new JsonQuery(
                ColumnReference.of("products", "data"), Literal.of("$.items"), null, WrapperBehavior.WITHOUT_WRAPPER);

        final PreparedStatementSpec result =
                new MysqlJsonQueryPsStrategy().handle(jsonQuery, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_EXTRACT(`data`, ?)");
        assertThat(result.parameters()).containsExactly("$.items");
    }

    @Test
    void withArrayPath() {
        AstToPreparedStatementSpecVisitor specFactory = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        MysqlJsonQueryPsStrategy strategy = new MysqlJsonQueryPsStrategy();
        JsonQuery jsonQuery = new JsonQuery(ColumnReference.of("documents", "metadata"), Literal.of("$.tags[*]"));

        PreparedStatementSpec result = strategy.handle(jsonQuery, specFactory, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_EXTRACT(`metadata`, ?)");
        assertThat(result.parameters()).containsExactly("$.tags[*]");
    }

    @ParameterizedTest
    @EnumSource(names = {"WITH_WRAPPER", "WITH_CONDITIONAL_WRAPPER"})
    void wrapperIsRefused(WrapperBehavior wrapperBehavior) {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final MysqlJsonQueryPsStrategy strategy = new MysqlJsonQueryPsStrategy();
        final JsonQuery jsonQuery =
                new JsonQuery(ColumnReference.of("products", "data"), Literal.of("$.items"), null, wrapperBehavior);
        final AstContext ctx = new AstContext();

        assertThatThrownBy(() -> strategy.handle(jsonQuery, visitor, ctx))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("wrapper");
    }
}
