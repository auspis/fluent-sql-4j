package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.SqlTerm;

/**
 * The name of a function: {@code FunctionName.of(StandardFunction.UPPER)} for one of the database, or
 * {@code FunctionName.named("my_func")} for one that you created.
 *
 * <p>A name given to {@code named} is quoted, so its case has to match that of the function.
 */
public record FunctionName(SqlTerm term) {

    public static <K extends Enum<K> & SqlSyntax> FunctionName of(K function) {
        return new FunctionName(SqlTerm.of(function));
    }

    public static FunctionName named(String name) {
        return new FunctionName(SqlTerm.named(name));
    }

    public static FunctionName named(String schema, String name) {
        return new FunctionName(SqlTerm.named(schema, name));
    }
}
