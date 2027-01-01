package ch.lazymaple.f4j.sql.mysql.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.mysql.MysqlOnDuplicateKeyUpdate;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class MysqlInsertStatementPsStrategyTest {

    private static final InsertValues VALUES = InsertValues.of(Literal.of(1), Literal.of("Ann"));

    private final MysqlInsertStatementPsStrategy strategy = new MysqlInsertStatementPsStrategy();
    private final AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder()
            .identifierQuoting(new IdentifierQuoting('`', '`'))
            .build();

    @Test
    void handle() {
        final InsertStatement insert = insertUser(VALUES);

        final PreparedStatementSpec result = strategy.handle(insert, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("INSERT INTO `users` (`id`, `name`) VALUES (?, ?)");
    }

    @Test
    void handle_onDuplicateKeyUpdate() {
        final InsertStatement insert = insertUser(new MysqlOnDuplicateKeyUpdate(
                VALUES, List.of(UpdateItem.of("name", Literal.of("Bob")), UpdateItem.of("age", Literal.of(30)))));

        final PreparedStatementSpec result = strategy.handle(insert, visitor, new AstContext());

        assertThat(result.sql()).isEqualTo("""
                INSERT INTO `users` (`id`, `name`) VALUES (?, ?) \
                ON DUPLICATE KEY UPDATE `name` = ?, `age` = ?""");
        assertThat(result.parameters()).containsExactly(1, "Ann", "Bob", 30);
    }

    private static InsertStatement insertUser(InsertData insertData) {
        return new InsertStatement(
                new TableIdentifier("users"),
                List.of(ColumnReference.of("users", "id"), ColumnReference.of("users", "name")),
                insertData);
    }
}
