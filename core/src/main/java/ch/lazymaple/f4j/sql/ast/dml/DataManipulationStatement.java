package ch.lazymaple.f4j.sql.ast.dml;

import ch.lazymaple.f4j.sql.ast.Statement;

/**
 * Marker interface for Data Manipulation Language (DML) statements.
 * DML statements modify data within database objects.
 * Examples: INSERT, UPDATE, DELETE, TRUNCATE
 */
public interface DataManipulationStatement extends Statement {}
