package ch.lazymaple.f4j.sql.ast.ddl;

import java.util.Arrays;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.SqlTerm;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.Expression;

/**
 * A type of the database: {@code DataType.varchar(50)}, or one that you created: {@code DataType.named("mood")}.
 *
 * <p>The other types of a database are in an enum: {@code DataType.of(StandardDataType.CHAR, 10)}.
 */
public interface DataType extends Expression {

    static ParameterizedDataType varchar(int length) {
        return of(StandardDataType.VARCHAR, length);
    }

    static ParameterizedDataType decimal(int precision, int scale) {
        return of(StandardDataType.DECIMAL, precision, scale);
    }

    static SimpleDataType integer() {
        return of(StandardDataType.INTEGER);
    }

    static SimpleDataType date() {
        return of(StandardDataType.DATE);
    }

    static SimpleDataType timestamp() {
        return of(StandardDataType.TIMESTAMP);
    }

    static SimpleDataType bool() {
        return of(StandardDataType.BOOLEAN);
    }

    static <K extends Enum<K> & SqlSyntax> SimpleDataType of(K type) {
        return new SimpleDataType(SqlTerm.of(type));
    }

    static <K extends Enum<K> & SqlSyntax> ParameterizedDataType of(K type, int... parameters) {
        return new ParameterizedDataType(
                SqlTerm.of(type), Arrays.stream(parameters).boxed().toList());
    }

    /** A type that you created. Its name is quoted, so its case has to match that of the type. */
    static SimpleDataType named(String name) {
        return new SimpleDataType(SqlTerm.named(name));
    }

    static SimpleDataType named(String schema, String name) {
        return new SimpleDataType(SqlTerm.named(schema, name));
    }

    record SimpleDataType(SqlTerm name) implements DataType {

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    record ParameterizedDataType(SqlTerm name, List<Integer> parameters) implements DataType {

        public ParameterizedDataType {
            parameters = List.copyOf(parameters);
        }

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }
}
