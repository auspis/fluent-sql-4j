package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INSERT_INTO;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.VALUES;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.InsertStatementPsStrategy;

public class StandardSqlInsertStatementPsStrategy implements InsertStatementPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            InsertStatement stmt, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        PreparedStatementSpec.Builder spec = renderer.spec()
                .syntax(INSERT_INTO)
                .name(((TableIdentifier) stmt.table()).name())
                .syntax(SPACE);
        return switch (stmt.data()) {
            case DefaultValues defaultValues ->
                spec.append(defaultValues.accept(renderer, ctx)).build();
            case InsertValues insertValues ->
                spec.syntax(OPEN)
                        .names(stmt.columns().stream()
                                .map(ColumnReference::column)
                                .toList())
                        .syntax(CLOSE)
                        .syntax(VALUES)
                        .join(
                                COMMA,
                                insertValues.valueExpressions().stream()
                                        .map(expression -> renderer.spec()
                                                .value(
                                                        expression instanceof Literal<?> literal
                                                                ? literal.value()
                                                                : null)
                                                .build())
                                        .toList())
                        .syntax(CLOSE)
                        .build();
            default ->
                throw new UnsupportedOperationException(
                        "Unsupported InsertData type: " + stmt.data().getClass());
        };
    }
}
