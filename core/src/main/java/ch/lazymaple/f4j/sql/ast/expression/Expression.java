package ch.lazymaple.f4j.sql.ast.expression;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.Visitor;

/** A part of a statement that has a result, such as a value, a condition or a set of rows. */
public interface Expression extends Visitable {

    @Override
    <T> T accept(Visitor<T> visitor, AstContext ctx);
}
