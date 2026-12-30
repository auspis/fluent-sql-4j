package ch.lazymaple.f4j.sql.ast;

public interface Visitable {

    <T> T accept(Visitor<T> visitor, AstContext ctx);
}
