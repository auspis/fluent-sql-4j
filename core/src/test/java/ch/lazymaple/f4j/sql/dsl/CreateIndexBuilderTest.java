package ch.lazymaple.f4j.sql.dsl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

class CreateIndexBuilderTest {

    private final PreparedStatementSpecFactory specFactory =
            new PreparedStatementSpecFactory(new AstToPreparedStatementSpecVisitor());

    @Test
    void new_shouldRefuseAnEmptyName() {
        assertThatThrownBy(() -> new CreateIndexBuilder(specFactory, " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Index name cannot be null or empty");
    }

    @Test
    void on_shouldRefuseAnEmptyTableName() {
        final CreateIndexBuilder createIndexBuilder = new CreateIndexBuilder(specFactory, "idx_email");

        assertThatThrownBy(() -> createIndexBuilder.on(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Table name cannot be null or empty");
    }
}
