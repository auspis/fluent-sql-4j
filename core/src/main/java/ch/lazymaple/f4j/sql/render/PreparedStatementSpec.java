package ch.lazymaple.f4j.sql.render;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.SqlTerm;

/**
 * The SQL of a statement, or of a piece of it, with the values of its {@code ?}.
 *
 * <p>Only {@link AstToPreparedStatementSpecVisitor#spec()} builds one, from pieces that say what they are, so that a
 * string that arrives at run time never becomes SQL.
 */
public final class PreparedStatementSpec {

    private final String sql;
    private final List<Object> parameters;

    private PreparedStatementSpec(String sql, List<Object> parameters) {
        this.sql = sql;
        // not List.copyOf, which refuses null: the value of a parameter can be null
        this.parameters = Collections.unmodifiableList(new ArrayList<>(parameters));
    }

    public String sql() {
        return sql;
    }

    public List<Object> parameters() {
        return parameters;
    }

    public boolean isEmpty() {
        return sql.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PreparedStatementSpec spec
                && sql.equals(spec.sql)
                && parameters.equals(spec.parameters);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sql, parameters);
    }

    @Override
    public String toString() {
        return "PreparedStatementSpec[sql=" + sql + ", parameters=" + parameters + "]";
    }

    /**
     * Writes a piece of SQL, one part after the other:
     *
     * <pre>{@code
     * AstToPreparedStatementSpecVisitor visitor = AstToPreparedStatementSpecVisitor.builder().build();
     * PreparedStatementSpec orderBy = visitor.spec()
     *         .syntax(StandardSqlSyntax.ORDER_BY)  // ORDER BY
     *         .name("created_at")                  // "created_at"
     *         .build();
     * }</pre>
     */
    public static final class Builder {

        private final IdentifierQuoting identifierQuoting;
        private final LiteralWriter literalWriter;
        private final StringBuilder sql = new StringBuilder();
        private final List<Object> parameters = new ArrayList<>();

        Builder(IdentifierQuoting identifierQuoting, StringQuoting stringQuoting) {
            this.identifierQuoting = identifierQuoting;
            this.literalWriter = new LiteralWriter(stringQuoting);
        }

        /** Writes a piece of SQL of an enum as it is, spaces included. */
        public <K extends Enum<K> & SqlSyntax> Builder syntax(K syntax) {
            sql.append(syntax.sql());
            return this;
        }

        /** Writes a name, such as that of a column, between the quotes of the dialect. */
        public Builder name(String name) {
            sql.append(identifierQuoting.quote(name));
            return this;
        }

        /** Writes some names, separated by a comma: {@code "id", "name"}. */
        public Builder names(List<String> names) {
            sql.append(String.join(
                    ", ", names.stream().map(identifierQuoting::quote).toList()));
            return this;
        }

        /** Writes the name of a function or of a type. */
        public Builder term(SqlTerm term) {
            sql.append(term.sql(identifierQuoting::quote));
            return this;
        }

        /** Writes a {@code ?} and binds {@code value}, which can be null, to it. */
        public Builder value(Object value) {
            sql.append('?');
            parameters.add(value);
            return this;
        }

        /**
         * Writes a value where the database takes no {@code ?}, such as the default of a column: {@code 'it''s'}.
         *
         * @param value a string, a number, a boolean, a {@code LocalDate}, a {@code LocalDateTime} or null; any other
         *     type is refused with an {@code IllegalArgumentException}
         */
        public Builder literal(Object value) {
            sql.append(literalWriter.write(value));
            return this;
        }

        /** Writes a whole number, such as the rows of a page. */
        public Builder number(long number) {
            sql.append(number);
            return this;
        }

        /** Writes another piece, with its parameters. */
        public Builder append(PreparedStatementSpec spec) {
            sql.append(spec.sql);
            parameters.addAll(spec.parameters);
            return this;
        }

        /** Writes some pieces with {@code separator} between them. */
        public <K extends Enum<K> & SqlSyntax> Builder join(K separator, List<PreparedStatementSpec> specs) {
            for (int i = 0; i < specs.size(); i++) {
                if (i > 0) {
                    syntax(separator);
                }
                append(specs.get(i));
            }
            return this;
        }

        public PreparedStatementSpec build() {
            return new PreparedStatementSpec(sql.toString(), parameters);
        }
    }
}
