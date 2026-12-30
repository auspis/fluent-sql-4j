package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.Statement;

/**
 * Marker interface for Data Query Language (DQL) statements.
 * DQL statements are used for retrieving data from the database.
 * Example: SELECT
 */
public interface DataQueryStatement extends Statement {}
