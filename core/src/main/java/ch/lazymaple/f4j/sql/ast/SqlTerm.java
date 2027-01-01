package ch.lazymaple.f4j.sql.ast;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * What a function, a type or a unit of time is called: a word of the database, such as {@code UPPER}, or the name of one
 * that you created, such as {@code "my_func"}, which is quoted.
 */
public sealed interface SqlTerm permits SyntaxTerm, NamedTerm {

    /** The SQL of this term, with its name, if it has one, quoted by {@code quoting}. */
    String sql(UnaryOperator<String> quoting);

    static <K extends Enum<K> & SqlSyntax> SqlTerm of(K syntax) {
        return new SyntaxTerm(syntax);
    }

    static SqlTerm named(String name) {
        return new NamedTerm(Stream.of(name).toList());
    }

    static SqlTerm named(String schema, String name) {
        return new NamedTerm(Stream.of(schema, name).toList());
    }
}
