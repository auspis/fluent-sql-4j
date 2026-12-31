package ch.lazymaple.f4j.sql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.SqlTerm;

class PreparedStatementSpecTest {

    private final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
            .identifierQuoting(new IdentifierQuoting('`', '`'))
            .stringQuoting(StringQuoting.BACKSLASH_ESCAPE)
            .build();

    @Test
    void isEmpty() {
        assertThat(visitor.spec().build().isEmpty()).isTrue();
    }

    @Test
    void equals_shouldCompareTheSqlAndTheParameters() {
        final PreparedStatementSpec spec = visitor.spec().value(1).build();

        assertThat(spec)
                .isEqualTo(visitor.spec().value(1).build())
                .hasSameHashCodeAs(visitor.spec().value(1).build())
                .isNotEqualTo(visitor.spec().value(2).build())
                .isNotEqualTo(visitor.spec().build());
    }

    @Nested
    class Builder {

        @Test
        void syntax() {
            final PreparedStatementSpec spec =
                    visitor.spec().syntax(TestSyntax.ORDER_BY).build();

            assertThat(spec.sql()).isEqualTo(" ORDER BY ");
        }

        @Test
        void name() {
            final PreparedStatementSpec spec = visitor.spec().name("a`b").build();

            assertThat(spec.sql()).isEqualTo("`a``b`");
        }

        @Test
        void names() {
            final PreparedStatementSpec spec =
                    visitor.spec().names(List.of("id", "a`b")).build();

            assertThat(spec.sql()).isEqualTo("`id`, `a``b`");
        }

        @Test
        void term() {
            final PreparedStatementSpec spec =
                    visitor.spec().term(SqlTerm.named("app", "my_func")).build();

            assertThat(spec.sql()).isEqualTo("`app`.`my_func`");
        }

        @Test
        void value() {
            final PreparedStatementSpec spec = visitor.spec().value("ann").build();

            assertThat(spec.sql()).isEqualTo("?");
            assertThat(spec.parameters()).containsExactly("ann");
        }

        @Test
        void value_canBeNull() {
            final PreparedStatementSpec spec = visitor.spec().value(null).build();

            assertThat(spec.parameters()).containsExactly((Object) null);
        }

        @Test
        void literal() {
            final PreparedStatementSpec spec = visitor.spec().literal("a\\b").build();

            assertThat(spec.sql()).isEqualTo("'a\\\\b'");
            assertThat(spec.parameters()).isEmpty();
        }

        @Test
        void literal_shouldRefuseABackslashWithoutAStringQuoting() {
            final PreparedStatementSpec.Builder spec = new AstToPreparedStatementSpecVisitor().spec();

            assertThatThrownBy(() -> spec.literal("a\\b")).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void number() {
            final PreparedStatementSpec spec = visitor.spec().number(42).build();

            assertThat(spec.sql()).isEqualTo("42");
        }

        @Test
        void append() {
            final PreparedStatementSpec value = visitor.spec().value(2).build();

            final PreparedStatementSpec spec = visitor.spec()
                    .value(1)
                    .syntax(TestSyntax.ORDER_BY)
                    .append(value)
                    .build();

            assertThat(spec.sql()).isEqualTo("? ORDER BY ?");
            assertThat(spec.parameters()).containsExactly(1, 2);
        }

        @Test
        void join() {
            final List<PreparedStatementSpec> values = List.of(
                    visitor.spec().value(1).build(), visitor.spec().value(2).build());

            final PreparedStatementSpec spec =
                    visitor.spec().join(TestSyntax.COMMA, values).build();

            assertThat(spec.sql()).isEqualTo("?, ?");
            assertThat(spec.parameters()).containsExactly(1, 2);
        }

        @Test
        void join_nothing() {
            final PreparedStatementSpec spec =
                    visitor.spec().join(TestSyntax.COMMA, List.of()).build();

            assertThat(spec.isEmpty()).isTrue();
        }
    }

    private enum TestSyntax implements SqlSyntax {
        COMMA(", "),
        ORDER_BY(" ORDER BY ");

        private final String sql;

        TestSyntax(String sql) {
            this.sql = sql;
        }

        @Override
        public String sql() {
            return sql;
        }
    }
}
