package ch.lazymaple.f4j.sql.render.standard;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.SqlTerm;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.ParameterizedDataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ParameterizedDataTypePsStrategy;

class StandardSqlParameterizedDataTypePsStrategyTest {

    private final ParameterizedDataTypePsStrategy strategy = new StandardSqlParameterizedDataTypePsStrategy();
    private final AstToPreparedStatementSpecVisitor specFactory = new AstToPreparedStatementSpecVisitor();
    private final AstContext ctx = new AstContext();

    @Test
    void varcharWithLiteralLength() {
        ParameterizedDataType dataType = DataType.of(StandardDataType.VARCHAR, 255);

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("VARCHAR(255)");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void decimalWithPrecisionAndScale() {
        ParameterizedDataType dataType = DataType.decimal(10, 2);

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("DECIMAL(10, 2)");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void charWithFixedLength() {
        ParameterizedDataType dataType = DataType.of(StandardDataType.CHAR, 10);

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("CHAR(10)");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void numericWithPrecision() {
        ParameterizedDataType dataType = DataType.of(StandardDataType.NUMERIC, 18);

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("NUMERIC(18)");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void customTypeWithMultipleParameters() {
        ParameterizedDataType dataType = new ParameterizedDataType(SqlTerm.named("custom"), List.of(1, 42, 3));

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("\"custom\"(1, 42, 3)");
        assertThat(result.parameters()).isEmpty();
    }

    @Test
    void typeWithoutParameters() {
        ParameterizedDataType dataType = new ParameterizedDataType(SqlTerm.named("custom"), List.of());

        PreparedStatementSpec result = strategy.handle(dataType, specFactory, ctx);

        assertThat(result.sql()).isEqualTo("\"custom\"()");
        assertThat(result.parameters()).isEmpty();
    }
}
