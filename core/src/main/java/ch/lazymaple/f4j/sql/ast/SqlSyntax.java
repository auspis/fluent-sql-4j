package ch.lazymaple.f4j.sql.ast;

/**
 * A piece of SQL that is written in the code, such as a keyword.
 *
 * <pre>{@code
 * public enum MyFunction implements SqlSyntax {
 *     SOUNDEX;
 *
 *     @Override
 *     public String sql() {
 *         return name();
 *     }
 * }
 * }</pre>
 *
 * Only an enum is accepted where one is asked for, so that a string that arrives at run time never becomes SQL.
 */
public interface SqlSyntax {

    String sql();
}
