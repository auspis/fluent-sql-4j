package ch.lazymaple.f4j.sql.mysql;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;

/**
 * The data of an insert, with the columns to update when the key exists, which only MySQL has:
 * {@code VALUES (?, ?) ON DUPLICATE KEY UPDATE `name` = ?}.
 */
public record MysqlOnDuplicateKeyUpdate(InsertData insertData, List<UpdateItem> updateItems) implements InsertData {

    public MysqlOnDuplicateKeyUpdate {
        updateItems = List.copyOf(updateItems);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        throw new UnsupportedOperationException("Only MySQL has ON DUPLICATE KEY UPDATE: use mergeInto()");
    }
}
