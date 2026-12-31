package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CHARACTER_LENGTH;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.CharacterLength;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CharacterLengthPsStrategy;

public class StandardSqlCharacterLengthPsStrategy implements CharacterLengthPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            CharacterLength characterLength, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(CHARACTER_LENGTH)
                .append(characterLength.expression().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
