package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.ddl.CreateIndexStatement;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

public class IndexColumnsBuilder {

    private final PreparedStatementSpecFactory specFactory;
    private final String indexName;
    private final TableIdentifier table;

    IndexColumnsBuilder(PreparedStatementSpecFactory specFactory, String indexName, TableIdentifier table) {
        this.specFactory = specFactory;
        this.indexName = indexName;
        this.table = table;
    }

    public StatementBuilder columns(String... columnNames) {
        if (columnNames == null || columnNames.length == 0) {
            throw new IllegalArgumentException("Column names cannot be empty in columns()");
        }
        CreateIndexStatement statement = new CreateIndexStatement(new IndexDefinition(indexName, columnNames), table);
        return connection -> PsUtil.preparedStatement(specFactory.create(statement), connection);
    }
}
