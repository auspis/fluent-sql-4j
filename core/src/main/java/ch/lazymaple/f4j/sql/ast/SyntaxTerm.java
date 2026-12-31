package ch.lazymaple.f4j.sql.ast;

import java.util.function.UnaryOperator;

record SyntaxTerm(SqlSyntax syntax) implements SqlTerm {

    @Override
    public String sql(UnaryOperator<String> quoting) {
        return syntax.sql();
    }
}
