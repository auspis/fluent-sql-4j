package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlCastPsStrategyTest {

    private final MysqlCastPsStrategy strategy = new MysqlCastPsStrategy();

    @Test
    void handle() {
        final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .build();
        final Cast cast = Cast.of(ColumnReference.of("products", "code"), DataType.integer());

        final PreparedStatementSpec result = strategy.handle(cast, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("CAST(`code` AS SIGNED)");
    }
}
