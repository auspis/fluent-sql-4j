package ch.lazymaple.f4j.sql.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.dsl.InsertBuilder;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/** Inserts a row in a table of MySQL: {@code mysql.insertInto("users").set("id", 1).set("name", "Ann")}. */
public class MysqlInsertBuilder extends InsertBuilder<MysqlInsertBuilder> {

    MysqlInsertBuilder(PreparedStatementSpecFactory specFactory, String tableName) {
        super(specFactory, tableName);
    }

    /**
     * Updates the row that already has the same key, instead of failing:
     * {@code .onDuplicateKeyUpdate().set("name", "Ann")}.
     */
    public MysqlOnDuplicateKeyUpdateBuilder onDuplicateKeyUpdate() {
        return new MysqlOnDuplicateKeyUpdateBuilder(this);
    }

    PreparedStatement build(List<UpdateItem> updateItems, Connection connection) throws SQLException {
        final InsertStatement insert = statement();
        return prepare(
                new InsertStatement(
                        insert.table(), insert.columns(), new MysqlOnDuplicateKeyUpdate(insert.data(), updateItems)),
                connection);
    }
}
