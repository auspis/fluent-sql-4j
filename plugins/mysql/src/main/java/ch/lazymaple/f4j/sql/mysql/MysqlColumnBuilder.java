package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.dsl.ColumnBuilder;

public class MysqlColumnBuilder extends ColumnBuilder<MysqlColumnBuilder, MysqlCreateTableBuilder> {

    MysqlColumnBuilder(MysqlCreateTableBuilder tableBuilder, String columnName) {
        super(tableBuilder, columnName);
    }

    /** Ends the column and adds an index to its table: {@code .column("email").varchar(100).index("idx_email", "email")}. */
    public MysqlCreateTableBuilder index(String indexName, String... columnNames) {
        return endColumn().index(indexName, columnNames);
    }
}
