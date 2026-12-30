package ch.lazymaple.f4j.sql.ast.query;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SelectStatementTest {

    @Test
    void builder_shouldNotShareDefaultSelectBetweenBuilds() {
        final SelectStatement.SelectStatementBuilder selectStatementBuilder = SelectStatement.builder();

        final SelectStatement first = selectStatementBuilder.build();
        final SelectStatement second = selectStatementBuilder.build();

        assertThat(second.select().projections()).isNotSameAs(first.select().projections());
    }
}
