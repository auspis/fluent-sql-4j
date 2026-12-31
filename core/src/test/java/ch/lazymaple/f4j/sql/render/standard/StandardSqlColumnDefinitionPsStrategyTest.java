package ch.lazymaple.f4j.sql.render.standard;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ColumnDefinitionPsStrategy;

class StandardSqlColumnDefinitionPsStrategyTest {

    private final ColumnDefinitionPsStrategy strategy = new StandardSqlColumnDefinitionPsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory =
            AstToPreparedStatementSpecVisitor.builder().build();
    private final AstContext context = new AstContext();

    @Test
    void shouldHandleNullObject() {
        ColumnDefinition nullColumnDefinition = ColumnDefinition.nullObject();

        PreparedStatementSpec result = strategy.handle(nullColumnDefinition, specFactory, context);

        Assertions.assertThat(result.sql()).isEmpty();
        Assertions.assertThat(result.parameters()).isEmpty();
    }

    @Test
    void shouldHandleSimpleColumn() {
        ColumnDefinition columnDefinition = ColumnDefinition.builder()
                .name("id")
                .type(DataType.of(StandardDataType.INTEGER))
                .build();

        PreparedStatementSpec result = strategy.handle(columnDefinition, specFactory, context);

        Assertions.assertThat(result.sql()).isEqualTo("\"id\" INTEGER");
        Assertions.assertThat(result.parameters()).isEmpty();
    }

    @Test
    void shouldHandleColumnWithDifferentDataType() {
        ColumnDefinition columnDefinition = ColumnDefinition.builder()
                .name("name")
                .type(DataType.of(StandardDataType.VARCHAR))
                .build();

        PreparedStatementSpec result = strategy.handle(columnDefinition, specFactory, context);

        Assertions.assertThat(result.sql()).isEqualTo("\"name\" VARCHAR");
        Assertions.assertThat(result.parameters()).isEmpty();
    }
}
