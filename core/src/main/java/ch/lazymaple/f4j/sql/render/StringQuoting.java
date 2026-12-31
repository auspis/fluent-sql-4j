package ch.lazymaple.f4j.sql.render;

import java.util.function.UnaryOperator;

/**
 * How a dialect writes a text between quotes, where it accepts no {@code ?}, so that it stays a text whatever it
 * contains: {@code it's} becomes {@code 'it''s'}.
 *
 * <p>Pick the one that reads the backslash as your database does: with the wrong one a text can end before its quote.
 * Every one refuses the NUL character.
 */
public enum StringQuoting {
    /** For a dialect that has not said how it reads the backslash: a text that contains one is refused. */
    WITHOUT_BACKSLASH(text -> "'" + doubleQuotes(refuseBackslashes(text)) + "'"),

    /** The backslash is a character like any other, as in the SQL standard: {@code 'a\b'}. */
    STANDARD(text -> "'" + doubleQuotes(text) + "'"),

    /** The backslash is an escape character, as on MySQL: {@code 'a\\b'}. */
    BACKSLASH_ESCAPE(text -> "'" + doubleQuotes(doubleBackslashes(text)) + "'"),

    /** The PostgreSQL text with escapes, which reads the same in every configuration of the server: {@code E'a\\b'}. */
    ESCAPE_STRING(text -> "E'" + doubleQuotes(doubleBackslashes(text)) + "'");

    private final UnaryOperator<String> quoting;

    StringQuoting(UnaryOperator<String> quoting) {
        this.quoting = quoting;
    }

    public String quote(String text) {
        if (text.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("A text written in the SQL cannot contain the character U+0000");
        }
        return quoting.apply(text);
    }

    private static String doubleQuotes(String text) {
        return text.replace("'", "''");
    }

    private static String refuseBackslashes(String text) {
        if (text.indexOf('\\') >= 0) {
            throw new IllegalArgumentException("A text written in the SQL cannot contain a backslash:"
                    + " the dialect has to declare how it reads one, with stringQuoting(...)");
        }
        return text;
    }

    private static String doubleBackslashes(String text) {
        return text.replace("\\", "\\\\");
    }
}
