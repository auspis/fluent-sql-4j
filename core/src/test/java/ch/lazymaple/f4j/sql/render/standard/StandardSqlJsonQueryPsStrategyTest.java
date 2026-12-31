package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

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
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.JsonQueryPsStrategy;

class StandardSqlJsonQueryPsStrategyTest {

    @Test
    void withBasicArguments() {
        AstToPreparedStatementSpecVisitor specFactory =
                AstToPreparedStatementSpecVisitor.builder().build();
        JsonQueryPsStrategy strategy = new StandardSqlJsonQueryPsStrategy();
        JsonQuery jsonQuery = new JsonQuery(ColumnReference.of("products", "data"), Literal.of("$.tags"));

        PreparedStatementSpec result = strategy.handle(jsonQuery, specFactory, new AstContext());

        assertThat(result.sql()).isEqualTo("JSON_QUERY(\"data\", ?)");
        assertThat(result.parameters()).containsExactly("$.tags");
    }

    @Test
    void withAllOptions() {
        AstToPreparedStatementSpecVisitor specFactory =
                AstToPreparedStatementSpecVisitor.builder().build();
        JsonQueryPsStrategy strategy = new StandardSqlJsonQueryPsStrategy();
        JsonQuery jsonQuery = new JsonQuery(
                ColumnReference.of("products", "data"),
                Literal.of("$.tags"),
                DataType.of(StandardDataType.JSON),
                WrapperBehavior.WITH_WRAPPER,
                OnEmptyBehavior.defaultValue("EMPTY ARRAY"),
                BehaviorKind.NONE);

        PreparedStatementSpec result = strategy.handle(jsonQuery, specFactory, new AstContext());

        assertThat(result.sql())
                .isEqualTo("JSON_QUERY(\"data\", ? RETURNING JSON WITH WRAPPER DEFAULT EMPTY ARRAY ON EMPTY)");
        assertThat(result.parameters()).containsExactly("$.tags");
    }
}
