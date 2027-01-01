package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

final class StandardCreateTableBuilder extends CreateTableBuilder<StandardCreateTableBuilder, StandardColumnBuilder> {

    StandardCreateTableBuilder(PreparedStatementSpecFactory specFactory, String tableName) {
        super(specFactory, tableName);
    }

    @Override
    public StandardColumnBuilder column(String columnName) {
        return new StandardColumnBuilder(this, columnName);
    }
}
