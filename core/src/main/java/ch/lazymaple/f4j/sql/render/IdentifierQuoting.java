package ch.lazymaple.f4j.sql.render;

/**
 * How a dialect quotes a name, such as that of a table or of a column, so that it stays a name whatever it contains:
 * {@code a"b} becomes {@code "a""b"}.
 *
 * <p>It refuses the names that no quoting makes safe: an empty one, and one with the NUL character, <code>\</code> or
 * <code>{</code>, which some drivers interpret inside the quotes too.
 *
 * @param opening the character before the name
 * @param closing the character after the name, doubled where the name contains it
 */
public record IdentifierQuoting(char opening, char closing) {

    private static final String REFUSED_CHARACTERS = "\0\\{";

    /** The double quotes of the SQL standard. */
    public static IdentifierQuoting standard() {
        return new IdentifierQuoting('"', '"');
    }

    public String quote(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("A name cannot be null or empty");
        }
        name.chars()
                .filter(character -> REFUSED_CHARACTERS.indexOf(character) >= 0)
                .findFirst()
                .ifPresent(character -> {
                    throw new IllegalArgumentException(
                            "The name '%s' cannot contain the character U+%04X".formatted(name, character));
                });
        String closingQuote = String.valueOf(closing);
        return opening + name.replace(closingQuote, closingQuote.repeat(2)) + closing;
    }
}
