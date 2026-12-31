package ch.lazymaple.f4j.sql.render;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.CheckConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.DefaultConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.ForeignKeyConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.NotNullConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.PrimaryKeyDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.UniqueConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.CreateTableStatement;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.ParameterizedDataType;
import ch.lazymaple.f4j.sql.ast.ddl.DataType.SimpleDataType;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ReferencesItem;
import ch.lazymaple.f4j.sql.ast.ddl.TableDefinition;
import ch.lazymaple.f4j.sql.ast.dml.DeleteStatement;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedUpdate;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.dml.MergeStatement;
import ch.lazymaple.f4j.sql.ast.dml.MergeUsing;
import ch.lazymaple.f4j.sql.ast.dml.TruncateStatement;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.dml.UpdateStatement;
import ch.lazymaple.f4j.sql.ast.expression.AliasedTableExpression;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.BinaryArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.UnaryArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ExceptExpression;
import ch.lazymaple.f4j.sql.ast.expression.IntersectExpression;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.NullScalarExpression;
import ch.lazymaple.f4j.sql.ast.expression.NullSetExpression;
import ch.lazymaple.f4j.sql.ast.expression.ScalarSubquery;
import ch.lazymaple.f4j.sql.ast.expression.UnionExpression;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.ast.function.CharLength;
import ch.lazymaple.f4j.sql.ast.function.CharacterLength;
import ch.lazymaple.f4j.sql.ast.function.Concat;
import ch.lazymaple.f4j.sql.ast.function.CurrentDate;
import ch.lazymaple.f4j.sql.ast.function.CurrentDateTime;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.DateArithmetic;
import ch.lazymaple.f4j.sql.ast.function.DenseRank;
import ch.lazymaple.f4j.sql.ast.function.ExtractDatePart;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.ast.function.JsonExists;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.ast.function.Lag;
import ch.lazymaple.f4j.sql.ast.function.Lead;
import ch.lazymaple.f4j.sql.ast.function.Left;
import ch.lazymaple.f4j.sql.ast.function.Length;
import ch.lazymaple.f4j.sql.ast.function.Mod;
import ch.lazymaple.f4j.sql.ast.function.Ntile;
import ch.lazymaple.f4j.sql.ast.function.OverClause;
import ch.lazymaple.f4j.sql.ast.function.Power;
import ch.lazymaple.f4j.sql.ast.function.Rank;
import ch.lazymaple.f4j.sql.ast.function.Replace;
import ch.lazymaple.f4j.sql.ast.function.Round;
import ch.lazymaple.f4j.sql.ast.function.RowNumber;
import ch.lazymaple.f4j.sql.ast.function.Substring;
import ch.lazymaple.f4j.sql.ast.function.Trim;
import ch.lazymaple.f4j.sql.ast.function.UnaryNumeric;
import ch.lazymaple.f4j.sql.ast.function.UnaryString;
import ch.lazymaple.f4j.sql.ast.predicate.AndOr;
import ch.lazymaple.f4j.sql.ast.predicate.Between;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.In;
import ch.lazymaple.f4j.sql.ast.predicate.IsNotNull;
import ch.lazymaple.f4j.sql.ast.predicate.IsNull;
import ch.lazymaple.f4j.sql.ast.predicate.Like;
import ch.lazymaple.f4j.sql.ast.predicate.Not;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.query.AggregateCallProjection;
import ch.lazymaple.f4j.sql.ast.query.AggregateExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Fetch;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.FromSource;
import ch.lazymaple.f4j.sql.ast.query.FromSubquery;
import ch.lazymaple.f4j.sql.ast.query.GroupBy;
import ch.lazymaple.f4j.sql.ast.query.Having;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.ast.query.Sorting;
import ch.lazymaple.f4j.sql.ast.query.Where;

/**
 * A visitor that traverses an AST and enriches the context with detected features (JOIN, UNION,
 * WHERE, HAVING, GROUP_BY, WINDOW_FUNCTION, SUBQUERY). This visitor performs a pre-analysis pass
 * before rendering to enable context-aware rendering decisions.
 *
 * <p>This visitor is stateless and can be reused across multiple statements.
 */
public class ContextPreparationVisitor implements Visitor<AstContext> {

    @Override
    public IdentifierQuoting getIdentifierQuoting() {
        throw new UnsupportedOperationException("ContextPreparationVisitor does not quote identifiers");
    }

    @Override
    public StringQuoting getStringQuoting() {
        throw new UnsupportedOperationException("ContextPreparationVisitor does not quote texts");
    }

    @Override
    public AstContext visit(SelectStatement statement, AstContext ctx) {
        AstContext enriched = ctx;

        // Visit all clauses and accumulate features
        // Note: null objects won't add features since they have empty conditions/expressions
        if (statement.select() != null) {
            enriched = statement.select().accept(this, enriched);
        }
        if (statement.from() != null) {
            enriched = statement.from().accept(this, enriched);
        }
        if (statement.where() != null) {
            enriched = statement.where().accept(this, enriched);
        }
        if (statement.groupBy() != null) {
            enriched = statement.groupBy().accept(this, enriched);
        }
        if (statement.having() != null) {
            enriched = statement.having().accept(this, enriched);
        }
        if (statement.orderBy() != null) {
            enriched = statement.orderBy().accept(this, enriched);
        }
        if (statement.fetch() != null) {
            enriched = statement.fetch().accept(this, enriched);
        }

        return enriched;
    }

    @Override
    public AstContext visit(Select clause, AstContext ctx) {
        AstContext enriched = ctx;
        for (var projection : clause.projections()) {
            enriched = projection.accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(From clause, AstContext ctx) {
        AstContext enriched = ctx;
        for (FromSource source : clause.sources()) {
            enriched = source.accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(OnJoin onJoin, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.JOIN_ON);

        // Visit left, right, and condition recursively
        enriched = onJoin.left().accept(this, enriched);
        enriched = onJoin.right().accept(this, enriched);

        if (onJoin.onCondition() != null) {
            enriched = onJoin.onCondition().accept(this, enriched);
        }

        return enriched;
    }

    @Override
    public AstContext visit(FromSubquery fromSubquery, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.SUBQUERY);
        // Propagate features from inner subquery to outer context
        return fromSubquery.getExpression().accept(this, enriched);
    }

    @Override
    public AstContext visit(Where clause, AstContext ctx) {
        if (clause.condition() == null
                || clause.condition() instanceof ch.lazymaple.f4j.sql.ast.predicate.NullPredicate) {
            return ctx;
        }
        AstContext enriched = ctx.withFeatures(AstContext.Feature.WHERE);
        enriched = clause.condition().accept(this, enriched);
        return enriched;
    }

    @Override
    public AstContext visit(GroupBy clause, AstContext ctx) {
        if (clause.groupingExpressions() == null || clause.groupingExpressions().isEmpty()) {
            return ctx;
        }
        AstContext enriched = ctx.withFeatures(AstContext.Feature.GROUP_BY);
        for (var groupingExpression : clause.groupingExpressions()) {
            enriched = groupingExpression.accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(Having clause, AstContext ctx) {
        if (clause.condition() == null
                || clause.condition() instanceof ch.lazymaple.f4j.sql.ast.predicate.NullPredicate) {
            return ctx;
        }
        AstContext enriched = ctx.withFeatures(AstContext.Feature.HAVING);
        enriched = clause.condition().accept(this, enriched);
        return enriched;
    }

    @Override
    public AstContext visit(ScalarSubquery expression, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.SUBQUERY);
        if (expression.tableExpression() != null) {
            enriched = expression.tableExpression().accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(UnionExpression expression, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.UNION);
        enriched = expression.left().accept(this, enriched);
        enriched = expression.right().accept(this, enriched);
        return enriched;
    }

    @Override
    public AstContext visit(IntersectExpression expression, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.UNION);
        enriched = expression.leftSetExpression().accept(this, enriched);
        enriched = expression.rightSetExpression().accept(this, enriched);
        return enriched;
    }

    @Override
    public AstContext visit(ExceptExpression expression, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.UNION);
        enriched = expression.left().accept(this, enriched);
        enriched = expression.right().accept(this, enriched);
        return enriched;
    }

    @Override
    public AstContext visit(OverClause overClause, AstContext ctx) {
        return ctx.withFeatures(AstContext.Feature.WINDOW_FUNCTION);
    }

    @Override
    public AstContext visit(RowNumber functionCall, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.WINDOW_FUNCTION);
        if (functionCall.overClause() != null) {
            enriched = functionCall.overClause().accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(Rank functionCall, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.WINDOW_FUNCTION);
        if (functionCall.overClause() != null) {
            enriched = functionCall.overClause().accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(DenseRank functionCall, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.WINDOW_FUNCTION);
        if (functionCall.overClause() != null) {
            enriched = functionCall.overClause().accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(Ntile functionCall, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.WINDOW_FUNCTION);
        if (functionCall.overClause() != null) {
            enriched = functionCall.overClause().accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(Lag functionCall, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.WINDOW_FUNCTION);
        if (functionCall.overClause() != null) {
            enriched = functionCall.overClause().accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(Lead functionCall, AstContext ctx) {
        AstContext enriched = ctx.withFeatures(AstContext.Feature.WINDOW_FUNCTION);
        if (functionCall.overClause() != null) {
            enriched = functionCall.overClause().accept(this, enriched);
        }
        return enriched;
    }

    // Default implementations for all other visit methods - return context unchanged
    @Override
    public AstContext visit(InsertStatement insertStatement, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(UpdateStatement updateStatement, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(DeleteStatement deleteStatement, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(MergeStatement mergeStatement, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(TruncateStatement truncateStatement, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(CreateTableStatement createTableStatement, AstContext ctx) {
        return ctx.withFeatures(AstContext.Feature.DDL);
    }

    @Override
    public AstContext visit(AggregateExpressionProjection aggregateExpressionProjection, AstContext ctx) {
        // Visit the aggregate expression to detect window functions
        if (aggregateExpressionProjection.expression() != null) {
            return aggregateExpressionProjection.expression().accept(this, ctx);
        }
        return ctx;
    }

    @Override
    public AstContext visit(AggregateCallProjection aggregationFunctionProjection, AstContext ctx) {
        // Delegate to parent implementation since AggregateCallProjection extends AggregateExpressionProjection
        return visit((AggregateExpressionProjection) aggregationFunctionProjection, ctx);
    }

    @Override
    public AstContext visit(ScalarExpressionProjection scalarExpressionProjection, AstContext ctx) {
        // Visit the expression to detect window functions and subqueries
        if (scalarExpressionProjection.expression() != null) {
            return scalarExpressionProjection.expression().accept(this, ctx);
        }
        return ctx;
    }

    @Override
    public AstContext visit(OrderBy clause, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Sorting sorting, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Fetch clause, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(NullPredicate expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Between expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Comparison expression, AstContext ctx) {
        AstContext enriched = ctx;
        // Visit left and right expressions to detect subqueries
        if (expression.lhs() != null) {
            enriched = expression.lhs().accept(this, enriched);
        }
        if (expression.rhs() != null) {
            enriched = expression.rhs().accept(this, enriched);
        }
        return enriched;
    }

    @Override
    public AstContext visit(In expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(IsNotNull expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(IsNull expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Like expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(AndOr expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Not expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(AggregateCall expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(ColumnReference expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Interval interval, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Literal<?> expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(BinaryArithmeticExpression expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(UnaryArithmeticExpression expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Cast functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Concat functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(CurrentDate functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(CurrentDateTime functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(DateArithmetic functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(ExtractDatePart functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Left functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Length functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(CharLength functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(CharacterLength functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Mod functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(NullScalarExpression expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Power functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Replace functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Round functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Substring functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Trim functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(UnaryNumeric functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(UnaryString functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(JsonExists functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(JsonQuery functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(JsonValue functionCall, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(NullSetExpression expression, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(TableIdentifier item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(AliasedTableExpression item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(Alias item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(UpdateItem item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(InsertValues item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(InsertSource item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(DefaultValues item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(MergeUsing item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(WhenMatchedUpdate item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(WhenMatchedDelete item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(WhenNotMatchedInsert item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(ReferencesItem item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(TableDefinition item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(ColumnDefinition item, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(SimpleDataType type, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(ParameterizedDataType type, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(PrimaryKeyDefinition constraintDefinition, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(IndexDefinition constraintDefinition, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(NotNullConstraintDefinition constraintDefinition, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(UniqueConstraintDefinition constraintDefinition, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(ForeignKeyConstraintDefinition constraintDefinition, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(CheckConstraintDefinition constraintDefinition, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(DefaultConstraintDefinition constraintDefinition, AstContext ctx) {
        return ctx;
    }

    @Override
    public AstContext visit(CustomFunctionCall functionCall, AstContext ctx) {
        return ctx;
    }
}
