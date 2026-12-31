package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.InsertStatementPsStrategy;

public class StandardSqlInsertStatementPsStrategy implements InsertStatementPsStrategy {
    @Override
    public PreparedStatementSpec handle(InsertStatement stmt, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        // TableIdentifier name
        TableIdentifier table = (TableIdentifier) stmt.table();
        String tableName = table.name();
        IdentifierQuoting identifierQuoting = renderer.getIdentifierQuoting();

        InsertData data = stmt.data();

        if (data instanceof DefaultValues defaultValues) {
            // Handle DEFAULT VALUES case
            PreparedStatementSpec dataResult = defaultValues.accept(renderer, ctx);
            String sql = "INSERT INTO " + identifierQuoting.quote(tableName) + " " + dataResult.sql();
            return new PreparedStatementSpec(sql, dataResult.parameters());
        } else if (data instanceof InsertValues values) {
            // Handle explicit values case
            // Column names
            List<String> columns = stmt.columns().stream()
                    .map(ColumnReference::column)
                    .map(identifierQuoting::quote)
                    .collect(Collectors.toList());
            String columnList = String.join(", ", columns);

            // Placeholders and parameters
            List<Object> params = new ArrayList<>();
            String placeholders = values.valueExpressions().stream()
                    .map(val -> {
                        if (val instanceof Literal<?> literal) {
                            params.add(literal.value());
                        } else {
                            params.add(null); // fallback
                        }
                        return "?";
                    })
                    .collect(Collectors.joining(", "));

            String sql = "INSERT INTO " + identifierQuoting.quote(tableName) + " (" + columnList + ") VALUES ("
                    + placeholders + ")";
            return new PreparedStatementSpec(sql, params);
        } else {
            throw new UnsupportedOperationException("Unsupported InsertData type: " + data.getClass());
        }
    }
}
