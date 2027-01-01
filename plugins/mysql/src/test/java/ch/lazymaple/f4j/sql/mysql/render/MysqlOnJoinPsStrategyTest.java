package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;
import ch.lazymaple.f4j.sql.ast.query.OnJoin.JoinType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlOnJoinPsStrategyTest {

    private final MysqlOnJoinPsStrategy strategy = new MysqlOnJoinPsStrategy();
    private final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
            .identifierQuoting(new IdentifierQuoting('`', '`'))
            .build();

    @ParameterizedTest
    @EnumSource(names = {"INNER", "LEFT", "RIGHT"})
    void handle(JoinType joinType) {
        final OnJoin join = usersWithRoles(joinType);

        final PreparedStatementSpec result = strategy.handle(join, visitor, new AstContext(AstContext.Feature.JOIN_ON));

        assertThat(result.sql())
                .isEqualTo("`users` %s JOIN `roles` ON `users`.`role_id` = `roles`.`id`".formatted(joinType));
    }

    @Test
    void handle_fullJoinShouldBeRefused() {
        final OnJoin join = usersWithRoles(JoinType.FULL);
        final AstContext ctx = new AstContext();

        assertThatThrownBy(() -> strategy.handle(join, visitor, ctx))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("MySQL does not support FULL JOIN: use a leftJoin and a rightJoin");
    }

    private static OnJoin usersWithRoles(JoinType joinType) {
        return new OnJoin(
                new TableIdentifier("users"),
                joinType,
                new TableIdentifier("roles"),
                Comparison.eq(ColumnReference.of("users", "role_id"), ColumnReference.of("roles", "id")));
    }
}
