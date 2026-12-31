package ch.lazymaple.f4j.sql.hook;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.Statement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public final class CompositeBuildHook extends BuildHook {

    private final List<BuildHook> hooks;

    CompositeBuildHook(List<BuildHook> hooks) {
        this.hooks = List.copyOf(hooks);
    }

    @Override
    protected void doBefore(Statement statement) {
        for (BuildHook hook : hooks) {
            hook.onStart(statement);
        }
    }

    @Override
    protected void doOnSuccess(PreparedStatementSpec spec) {
        for (BuildHook hook : hooks) {
            hook.onSuccess(spec);
        }
    }

    @Override
    protected void doOnError(Exception error) {
        for (BuildHook hook : hooks) {
            hook.onError(error);
        }
    }
}
