package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.Visitable;

/**
 * Marker interface for table sources that can be used in FROM clause.
 * Permitted implementations: TableIdentifier, FromSubquery, OnJoin
 */
public interface FromSource extends Visitable {}
