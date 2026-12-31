package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.SimpleDataType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SimpleDataTypePsStrategy;

class StandardSqlSimpleDataTypePsStrategyTest {

    private final SimpleDataTypePsStrategy strategy = new StandardSqlSimpleDataTypePsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();
    private final AstContext ctx = new AstContext();

    @Test
    void integerType() {
        SimpleDataType dataType = new SimpleDataType("INTEGER");

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("INTEGER");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void varcharType() {
        SimpleDataType dataType = new SimpleDataType("VARCHAR");

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("VARCHAR");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void textType() {
        SimpleDataType dataType = new SimpleDataType("TEXT");

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TEXT");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void dateType() {
        SimpleDataType dataType = new SimpleDataType("DATE");

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("DATE");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void timestampType() {
        SimpleDataType dataType = new SimpleDataType("TIMESTAMP");

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("TIMESTAMP");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void customType() {
        SimpleDataType dataType = new SimpleDataType("CUSTOM_TYPE");

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("CUSTOM_TYPE");
        assertThat(result.parameters()).isEmpty();
    }
}
