package ch.lazymaple.f4j.sql.ast.dml;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MergeStatementTest {

    @Test
    void builder_shouldNotShareDefaultActionsBetweenBuilds() {
        final MergeStatement.MergeStatementBuilder mergeStatementBuilder = MergeStatement.builder();

        final MergeStatement first = mergeStatementBuilder.build();
        final MergeStatement second = mergeStatementBuilder.build();

        assertThat(second.actions()).isNotSameAs(first.actions());
    }
}
