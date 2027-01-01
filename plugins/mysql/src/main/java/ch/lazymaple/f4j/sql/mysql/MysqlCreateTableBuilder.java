package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.dsl.CreateTableBuilder;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/** Creates a table of MySQL, with its indexes: {@code mysql.createTable("users")...index("idx_email", "email")}. */
public class MysqlCreateTableBuilder extends CreateTableBuilder<MysqlCreateTableBuilder, MysqlColumnBuilder> {

    MysqlCreateTableBuilder(PreparedStatementSpecFactory specFactory, String tableName) {
        super(specFactory, tableName);
    }

    @Override
    public MysqlColumnBuilder column(String columnName) {
        return new MysqlColumnBuilder(this, columnName);
    }

    public MysqlCreateTableBuilder index(String indexName, String... columnNames) {
        if (indexName == null) {
            throw new IllegalArgumentException("Index name cannot be null");
        }
        if (columnNames == null || columnNames.length == 0) {
            throw new IllegalArgumentException("Column names cannot be empty in index()");
        }
        return constraint(new MysqlTableIndex(new IndexDefinition(indexName, columnNames)));
    }
}
