package ch.lazymaple.f4j.sql.plugin;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

public class TestDialectDSL extends DSL {

    public TestDialectDSL(PreparedStatementSpecFactory specFactory) {
        super(specFactory);
    }
}
