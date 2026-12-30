package ch.lazymaple.f4j.sql.plugin;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

public final class TestDialectPlugin {

    public static final String OTHER_DIALECT_NAME = "other-dialect";

    public static final String DIALECT_NAME = "test-dialect";
    public static final String DIALECT_VERSION = "3.4.5";

    private static final SqlDialectPlugin INSTANCE =
            new SqlDialectPlugin(DIALECT_NAME, DIALECT_VERSION, TestDialectPlugin::createDSL);

    private TestDialectPlugin() {}

    public static SqlDialectPlugin instance() {
        return INSTANCE;
    }

    private static DSL createDSL(BuildHookFactory hookFactory) {
        return new TestDialectDSL(createPreparedStatementSpecFactory(hookFactory));
    }

    private static PreparedStatementSpecFactory createPreparedStatementSpecFactory(BuildHookFactory hookFactory) {
        return new PreparedStatementSpecFactory(
                AstToPreparedStatementSpecVisitor.builder().build(), hookFactory);
    }
}
