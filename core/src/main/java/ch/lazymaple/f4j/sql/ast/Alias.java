package ch.lazymaple.f4j.sql.ast;

public record Alias(String name) implements Visitable {

    public static Alias nullObject() {
        return new Alias("");
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
