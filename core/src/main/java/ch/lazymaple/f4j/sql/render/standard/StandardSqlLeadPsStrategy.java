package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.LEAD;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Lead;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.LeadPsStrategy;

public class StandardSqlLeadPsStrategy implements LeadPsStrategy {

    @Override
    public PreparedStatementSpec handle(Lead lead, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec()
                .syntax(LEAD)
                .append(lead.expression().accept(visitor, ctx))
                .syntax(COMMA)
                .number(lead.offset());
        if (lead.defaultValue() != null) {
            spec.syntax(COMMA).append(lead.defaultValue().accept(visitor, ctx));
        }
        spec.syntax(CLOSE);
        if (lead.overClause() != null) {
            spec.syntax(SPACE).append(lead.overClause().accept(visitor, ctx));
        }
        return spec.build();
    }
}
