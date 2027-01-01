package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.NO_VALUES;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DefaultValuesPsStrategy;

/** Writes {@link DefaultValues} for MySQL, which has no {@code DEFAULT VALUES}: {@code () VALUES ()}. */
public class MysqlDefaultValuesPsStrategy implements DefaultValuesPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            DefaultValues defaultValues, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return visitor.spec().syntax(NO_VALUES).build();
    }
}
