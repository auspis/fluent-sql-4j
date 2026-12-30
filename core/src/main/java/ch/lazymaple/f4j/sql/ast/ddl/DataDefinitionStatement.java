package ch.lazymaple.f4j.sql.ast.ddl;

import ch.lazymaple.f4j.sql.ast.Statement;

/**
 * Marker interface for Data Definition Language (DDL) statements.
 * DDL statements define or modify the structure of database objects.
 * Examples: CREATE, DROP, ALTER
 */
public interface DataDefinitionStatement extends Statement {}
