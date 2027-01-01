package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

final class StandardInsertBuilder extends InsertBuilder<StandardInsertBuilder> {

    StandardInsertBuilder(PreparedStatementSpecFactory specFactory, String tableName) {
        super(specFactory, tableName);
    }
}
