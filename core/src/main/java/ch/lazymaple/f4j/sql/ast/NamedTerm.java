package ch.lazymaple.f4j.sql.ast;

import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

record NamedTerm(List<String> nameParts) implements SqlTerm {

    @Override
    public String sql(UnaryOperator<String> quoting) {
        return nameParts.stream().map(quoting).collect(Collectors.joining("."));
    }
}
