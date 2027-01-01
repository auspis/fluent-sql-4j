package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/** Creates an index on a table that exists: {@code dsl.createIndex("idx_email").on("users").columns("email")}. */
public class CreateIndexBuilder {

    private final PreparedStatementSpecFactory specFactory;
    private final String indexName;

    CreateIndexBuilder(PreparedStatementSpecFactory specFactory, String indexName) {
        if (indexName == null || indexName.trim().isEmpty()) {
            throw new IllegalArgumentException("Index name cannot be null or empty");
        }
        this.specFactory = specFactory;
        this.indexName = indexName;
    }

    public IndexColumnsBuilder on(String tableName) {
        if (tableName == null || tableName.trim().isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        return new IndexColumnsBuilder(specFactory, indexName, new TableIdentifier(tableName));
    }
}
