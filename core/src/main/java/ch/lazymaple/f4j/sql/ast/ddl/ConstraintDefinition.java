package ch.lazymaple.f4j.sql.ast.ddl;

import java.util.List;
import java.util.stream.Stream;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;

public interface ConstraintDefinition extends Visitable {

    public static record PrimaryKeyDefinition(List<String> columns) implements ConstraintDefinition {

        public PrimaryKeyDefinition(String... columns) {
            this(Stream.of(columns).toList());
        }

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    public static record NotNullConstraintDefinition() implements ConstraintDefinition {
        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    public static record UniqueConstraintDefinition(List<String> columns) implements ConstraintDefinition {

        public UniqueConstraintDefinition(String... columns) {
            this(Stream.of(columns).toList());
        }

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    public static record ForeignKeyConstraintDefinition(List<String> columns, ReferencesItem references)
            implements ConstraintDefinition {

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    public static record CheckConstraintDefinition(Predicate expression) implements ConstraintDefinition {

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    public static record DefaultConstraintDefinition(ScalarExpression value) implements ConstraintDefinition {

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }
}
