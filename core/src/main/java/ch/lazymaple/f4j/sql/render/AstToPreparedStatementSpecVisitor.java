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
import ch.lazymaple.f4j.sql.ast.ddl.CreateIndexStatement;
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
import ch.lazymaple.f4j.sql.render.standard.StandardSqlAggregateCallPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlAggregationFunctionProjectionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlAliasedTableExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlAndOrPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlAsPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlBetweenPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlBinaryArithmeticExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCastPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCharLengthPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCharacterLengthPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCheckConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlColumnDefinitionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlColumnReferencePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlComparisonPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlConcatPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCreateIndexStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCreateTableStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCurrentDatePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCurrentDateTimePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCustomFunctionCallPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlDateArithmeticPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlDefaultConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlDefaultValuesPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlDeleteStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlDenseRankPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlExceptExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlExtractDatePartPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlForeignKeyConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlFromClausePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlFromSubqueryPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlGroupByClausePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlHavingClausePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlInPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlIndexDefinitionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlInsertSourcePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlInsertStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlInsertValuesPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlIntersectExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlIntervalPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlIsNotNullPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlIsNullPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlJsonExistsPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlJsonQueryPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlJsonValuePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlLagPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlLeadPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlLeftPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlLengthPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlLikePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlLiteralPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlMergeStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlMergeUsingPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlModPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlNotNullConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlNotPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlNtilePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlNullPredicatePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlNullScalarExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlNullSetExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlOnJoinPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlOrderByClausePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlOverClausePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlPaginationPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlParameterizedDataTypePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlPowerPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlPrimaryKeyPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlRankPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlReferencesItemPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlReplacePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlRoundPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlRowNumberPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlScalarExpressionProjectionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlScalarSubqueryPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlSelectClausePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlSelectStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlSimpleDataTypePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlSortingPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlSubstringPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlTableDefinitionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlTablePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlTrimPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlTruncateStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlUnaryArithmeticExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlUnaryNumericPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlUnaryStringPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlUnionExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlUniqueConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlUpdateItemPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlUpdateStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlWhenMatchedDeletePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlWhenMatchedUpdatePsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlWhenNotMatchedInsertPsStrategy;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlWhereClausePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.AggregateCallPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.AggregationFunctionProjectionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.AliasedTableExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.AndOrPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.AsPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.BetweenPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.BinaryArithmeticExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CastPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CharLengthPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CharacterLengthPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CheckConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ColumnDefinitionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ColumnReferencePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ComparisonPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ConcatPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CreateIndexStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CreateTableStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CurrentDatePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CurrentDateTimePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CustomFunctionCallPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.DateArithmeticPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.DefaultConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.DefaultValuesPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.DeleteStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.DenseRankPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ExceptExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ExtractDatePartPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.FetchPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ForeignKeyConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.FromClausePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.FromSubqueryPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.GroupByClausePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.HavingClausePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.InPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.IndexDefinitionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.InsertSourcePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.InsertStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.InsertValuesPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.IntersectExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.IntervalPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.IsNotNullPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.IsNullPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.JsonExistsPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.JsonQueryPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.JsonValuePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.LagPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.LeadPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.LeftPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.LengthPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.LikePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.LiteralPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.MergeStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.MergeUsingPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ModPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.NotNullConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.NotPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.NtilePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.NullPredicatePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.NullScalarExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.NullSetExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.OnJoinPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.OrderByClausePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.OverClausePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ParameterizedDataTypePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.PowerPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.PrimaryKeyPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.RankPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ReferencesItemPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ReplacePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.RoundPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.RowNumberPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ScalarExpressionProjectionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.ScalarSubqueryPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.SelectClausePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.SelectStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.SimpleDataTypePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.SortingPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.SubstringPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.TableDefinitionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.TablePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.TrimPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.TruncateStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.UnaryArithmeticExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.UnaryNumericPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.UnaryStringPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.UnionExpressionPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.UniqueConstraintPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.UpdateItemPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.UpdateStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedDeletePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedUpdatePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenNotMatchedInsertPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhereClausePsStrategy;

public class AstToPreparedStatementSpecVisitor implements Visitor<PreparedStatementSpec> {
    private final IdentifierQuoting identifierQuoting;
    private final StringQuoting stringQuoting;

    private final SelectClausePsStrategy selectClauseStrategy;

    private final FromClausePsStrategy fromClauseStrategy;

    private final WhereClausePsStrategy whereClauseStrategy;

    private final GroupByClausePsStrategy groupByClauseStrategy;

    private final HavingClausePsStrategy havingClauseStrategy;

    private final OrderByClausePsStrategy orderByClauseStrategy;

    private final TablePsStrategy tableStrategy;

    private final ColumnReferencePsStrategy columnReferenceStrategy;

    private final ComparisonPsStrategy comparisonStrategy;

    private final LiteralPsStrategy literalStrategy;

    private final SortingPsStrategy sortingStrategy;

    private final OnJoinPsStrategy onJoinStrategy;

    private final AndOrPsStrategy andOrStrategy;

    private final NotPsStrategy notStrategy;

    private final AggregationFunctionProjectionPsStrategy aggregationFunctionProjectionStrategy;

    private final ScalarExpressionProjectionPsStrategy scalarExpressionProjectionStrategy;

    private final AggregateCallPsStrategy aggregateCallStrategy;

    private final InsertValuesPsStrategy insertValuesStrategy;

    private final InsertSourcePsStrategy insertSourceStrategy;

    private final DefaultValuesPsStrategy defaultValuesStrategy;

    private final IsNullPsStrategy isNullStrategy;

    private final IsNotNullPsStrategy isNotNullStrategy;

    private final InsertStatementPsStrategy insertStatementStrategy;

    private final SelectStatementPsStrategy selectStatementStrategy;

    private final FetchPsStrategy paginationStrategy;

    private final LikePsStrategy likeStrategy;

    private final UnionExpressionPsStrategy unionExpressionStrategy;

    private final BetweenPsStrategy betweenStrategy;

    private final BinaryArithmeticExpressionPsStrategy binaryArithmeticExpressionStrategy;

    private final UnaryArithmeticExpressionPsStrategy unaryArithmeticExpressionStrategy;

    private final CastPsStrategy castStrategy;

    private final ConcatPsStrategy concatStrategy;

    private final CustomFunctionCallPsStrategy customFunctionCallStrategy;

    private final CurrentDatePsStrategy currentDateStrategy;

    private final CurrentDateTimePsStrategy currentDateTimeStrategy;

    private final DateArithmeticPsStrategy dateArithmeticStrategy;

    private final ExceptExpressionPsStrategy exceptExpressionStrategy;

    private final ExtractDatePartPsStrategy extractDatePartStrategy;

    private final IntersectExpressionPsStrategy intersectExpressionStrategy;

    private final IntervalPsStrategy intervalStrategy;

    private final LeftPsStrategy leftStrategy;

    private final LengthPsStrategy lengthStrategy;

    private final ModPsStrategy modStrategy;

    private final NullScalarExpressionPsStrategy nullScalarExpressionStrategy;

    private final NullSetExpressionPsStrategy nullSetExpressionStrategy;

    private final PowerPsStrategy powerStrategy;

    private final ReplacePsStrategy replaceStrategy;

    private final ReferencesItemPsStrategy referencesItemStrategy;

    private final TableDefinitionPsStrategy tableDefinitionStrategy;

    private final ColumnDefinitionPsStrategy columnDefinitionStrategy;

    private final SimpleDataTypePsStrategy simpleDataTypeStrategy;

    private final ParameterizedDataTypePsStrategy parameterizedDataTypeStrategy;

    private final PrimaryKeyPsStrategy primaryKeyDefinitionStrategy;

    private final IndexDefinitionPsStrategy indexDefinitionStrategy;

    private final NotNullConstraintPsStrategy notNullConstraintDefinitionStrategy;

    private final UniqueConstraintPsStrategy uniqueConstraintStrategy;

    private final ForeignKeyConstraintPsStrategy foreignKeyConstraintStrategy;

    private final CheckConstraintPsStrategy checkConstraintStrategy;

    private final DefaultConstraintPsStrategy defaultConstraintStrategy;

    private final RoundPsStrategy roundStrategy;

    private final SubstringPsStrategy substringStrategy;

    private final TrimPsStrategy trimStrategy;

    private final UnaryNumericPsStrategy unaryNumericStrategy;

    private final UnaryStringPsStrategy unaryStringStrategy;

    private final JsonExistsPsStrategy jsonExistsStrategy;

    private final JsonQueryPsStrategy jsonQueryStrategy;

    private final JsonValuePsStrategy jsonValueStrategy;

    private final ScalarSubqueryPsStrategy scalarSubqueryStrategy;

    private final CreateTableStatementPsStrategy createTableStatementStrategy;

    private final CreateIndexStatementPsStrategy createIndexStatementStrategy;

    private final CharLengthPsStrategy charLengthStrategy;

    private final CharacterLengthPsStrategy characterLengthStrategy;

    private final InPsStrategy inStrategy;

    private final AsPsStrategy asStrategy;

    private final FromSubqueryPsStrategy fromSubqueryStrategy;

    private final NullPredicatePsStrategy nullPredicateStrategy;

    private final UpdateItemPsStrategy updateItemStrategy;

    private final UpdateStatementPsStrategy updateStatementStrategy;

    private final DeleteStatementPsStrategy deleteStatementStrategy;

    private final MergeStatementPsStrategy mergeStatementStrategy;

    private final TruncateStatementPsStrategy truncateStatementStrategy;

    private final MergeUsingPsStrategy mergeUsingStrategy;

    private final WhenMatchedUpdatePsStrategy whenMatchedUpdateStrategy;

    private final WhenMatchedDeletePsStrategy whenMatchedDeleteStrategy;

    private final WhenNotMatchedInsertPsStrategy whenNotMatchedInsertStrategy;

    private final RowNumberPsStrategy rowNumberStrategy;

    private final RankPsStrategy rankStrategy;

    private final DenseRankPsStrategy denseRankStrategy;

    private final NtilePsStrategy ntileStrategy;

    private final LagPsStrategy lagStrategy;

    private final LeadPsStrategy leadStrategy;

    private final OverClausePsStrategy overClauseStrategy;

    private final AliasedTableExpressionPsStrategy aliasedTableExpressionStrategy;

    public AstToPreparedStatementSpecVisitor() {
        this(new Builder());
    }

    private AstToPreparedStatementSpecVisitor(Builder builder) {
        this.identifierQuoting = builder.identifierQuoting;
        this.stringQuoting = builder.stringQuoting;
        this.selectClauseStrategy = builder.selectClauseStrategy;
        this.fromClauseStrategy = builder.fromClauseStrategy;
        this.whereClauseStrategy = builder.whereClauseStrategy;
        this.groupByClauseStrategy = builder.groupByClauseStrategy;
        this.havingClauseStrategy = builder.havingClauseStrategy;
        this.orderByClauseStrategy = builder.orderByClauseStrategy;
        this.tableStrategy = builder.tableStrategy;
        this.columnReferenceStrategy = builder.columnReferenceStrategy;
        this.comparisonStrategy = builder.comparisonStrategy;
        this.literalStrategy = builder.literalStrategy;
        this.sortingStrategy = builder.sortingStrategy;
        this.onJoinStrategy = builder.onJoinStrategy;
        this.andOrStrategy = builder.andOrStrategy;
        this.notStrategy = builder.notStrategy;
        this.aggregationFunctionProjectionStrategy = builder.aggregationFunctionProjectionStrategy;
        this.scalarExpressionProjectionStrategy = builder.scalarExpressionProjectionStrategy;
        this.aggregateCallStrategy = builder.aggregateCallStrategy;
        this.insertValuesStrategy = builder.insertValuesStrategy;
        this.insertSourceStrategy = builder.insertSourceStrategy;
        this.defaultValuesStrategy = builder.defaultValuesStrategy;
        this.isNullStrategy = builder.isNullStrategy;
        this.isNotNullStrategy = builder.isNotNullStrategy;
        this.insertStatementStrategy = builder.insertStatementStrategy;
        this.selectStatementStrategy = builder.selectStatementStrategy;
        this.paginationStrategy = builder.paginationStrategy;
        this.likeStrategy = builder.likeStrategy;
        this.unionExpressionStrategy = builder.unionExpressionStrategy;
        this.betweenStrategy = builder.betweenStrategy;
        this.binaryArithmeticExpressionStrategy = builder.binaryArithmeticExpressionStrategy;
        this.unaryArithmeticExpressionStrategy = builder.unaryArithmeticExpressionStrategy;
        this.castStrategy = builder.castStrategy;
        this.concatStrategy = builder.concatStrategy;
        this.customFunctionCallStrategy = builder.customFunctionCallStrategy;
        this.currentDateStrategy = builder.currentDateStrategy;
        this.currentDateTimeStrategy = builder.currentDateTimeStrategy;
        this.dateArithmeticStrategy = builder.dateArithmeticStrategy;
        this.exceptExpressionStrategy = builder.exceptExpressionStrategy;
        this.extractDatePartStrategy = builder.extractDatePartStrategy;
        this.intersectExpressionStrategy = builder.intersectExpressionStrategy;
        this.intervalStrategy = builder.intervalStrategy;
        this.leftStrategy = builder.leftStrategy;
        this.lengthStrategy = builder.lengthStrategy;
        this.modStrategy = builder.modStrategy;
        this.nullScalarExpressionStrategy = builder.nullScalarExpressionStrategy;
        this.nullSetExpressionStrategy = builder.nullSetExpressionStrategy;
        this.powerStrategy = builder.powerStrategy;
        this.replaceStrategy = builder.replaceStrategy;
        this.referencesItemStrategy = builder.referencesItemStrategy;
        this.tableDefinitionStrategy = builder.tableDefinitionStrategy;
        this.columnDefinitionStrategy = builder.columnDefinitionStrategy;
        this.simpleDataTypeStrategy = builder.simpleDataTypeStrategy;
        this.parameterizedDataTypeStrategy = builder.parameterizedDataTypeStrategy;
        this.primaryKeyDefinitionStrategy = builder.primaryKeyDefinitionStrategy;
        this.indexDefinitionStrategy = builder.indexDefinitionStrategy;
        this.notNullConstraintDefinitionStrategy = builder.notNullConstraintDefinitionStrategy;
        this.uniqueConstraintStrategy = builder.uniqueConstraintStrategy;
        this.foreignKeyConstraintStrategy = builder.foreignKeyConstraintStrategy;
        this.checkConstraintStrategy = builder.checkConstraintStrategy;
        this.defaultConstraintStrategy = builder.defaultConstraintStrategy;
        this.roundStrategy = builder.roundStrategy;
        this.substringStrategy = builder.substringStrategy;
        this.trimStrategy = builder.trimStrategy;
        this.unaryNumericStrategy = builder.unaryNumericStrategy;
        this.unaryStringStrategy = builder.unaryStringStrategy;
        this.jsonExistsStrategy = builder.jsonExistsStrategy;
        this.jsonQueryStrategy = builder.jsonQueryStrategy;
        this.jsonValueStrategy = builder.jsonValueStrategy;
        this.scalarSubqueryStrategy = builder.scalarSubqueryStrategy;
        this.createTableStatementStrategy = builder.createTableStatementStrategy;
        this.createIndexStatementStrategy = builder.createIndexStatementStrategy;
        this.charLengthStrategy = builder.charLengthStrategy;
        this.characterLengthStrategy = builder.characterLengthStrategy;
        this.inStrategy = builder.inStrategy;
        this.asStrategy = builder.asStrategy;
        this.fromSubqueryStrategy = builder.fromSubqueryStrategy;
        this.nullPredicateStrategy = builder.nullPredicateStrategy;
        this.updateItemStrategy = builder.updateItemStrategy;
        this.updateStatementStrategy = builder.updateStatementStrategy;
        this.deleteStatementStrategy = builder.deleteStatementStrategy;
        this.mergeStatementStrategy = builder.mergeStatementStrategy;
        this.truncateStatementStrategy = builder.truncateStatementStrategy;
        this.mergeUsingStrategy = builder.mergeUsingStrategy;
        this.whenMatchedUpdateStrategy = builder.whenMatchedUpdateStrategy;
        this.whenMatchedDeleteStrategy = builder.whenMatchedDeleteStrategy;
        this.whenNotMatchedInsertStrategy = builder.whenNotMatchedInsertStrategy;
        this.rowNumberStrategy = builder.rowNumberStrategy;
        this.rankStrategy = builder.rankStrategy;
        this.denseRankStrategy = builder.denseRankStrategy;
        this.ntileStrategy = builder.ntileStrategy;
        this.lagStrategy = builder.lagStrategy;
        this.leadStrategy = builder.leadStrategy;
        this.overClauseStrategy = builder.overClauseStrategy;
        this.aliasedTableExpressionStrategy = builder.aliasedTableExpressionStrategy;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** An empty piece of SQL, to write with the quotings of this dialect. */
    public PreparedStatementSpec.Builder spec() {
        return new PreparedStatementSpec.Builder(identifierQuoting, stringQuoting);
    }

    public IdentifierQuoting getIdentifierQuoting() {
        return identifierQuoting;
    }

    @Override
    public PreparedStatementSpec visit(InsertStatement stmt, AstContext ctx) {
        return insertStatementStrategy.handle(stmt, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(SelectStatement stmt, AstContext ctx) {
        return selectStatementStrategy.handle(stmt, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Select select, AstContext ctx) {
        return selectClauseStrategy.handle(select, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(TableIdentifier table, AstContext ctx) {
        return tableStrategy.handle(table, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ColumnReference col, AstContext ctx) {
        return columnReferenceStrategy.handle(col, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Comparison cmp, AstContext ctx) {
        return comparisonStrategy.handle(cmp, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Where where, AstContext ctx) {
        return whereClauseStrategy.handle(where, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Literal<?> literal, AstContext ctx) {
        return literalStrategy.handle(literal, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(UpdateStatement updateStatement, AstContext ctx) {
        return updateStatementStrategy.handle(updateStatement, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(DeleteStatement deleteStatement, AstContext ctx) {
        return deleteStatementStrategy.handle(deleteStatement, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(MergeStatement mergeStatement, AstContext ctx) {
        return mergeStatementStrategy.handle(mergeStatement, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(TruncateStatement truncateStatement, AstContext ctx) {
        return truncateStatementStrategy.handle(truncateStatement, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(CreateTableStatement createTableStatement, AstContext ctx) {
        return createTableStatementStrategy.handle(createTableStatement, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(CreateIndexStatement createIndexStatement, AstContext ctx) {
        return createIndexStatementStrategy.handle(createIndexStatement, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(AggregateExpressionProjection aggregateExpressionProjection, AstContext ctx) {
        return aggregationFunctionProjectionStrategy.handle(aggregateExpressionProjection, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(AggregateCallProjection aggregationFunctionProjection, AstContext ctx) {
        return aggregationFunctionProjectionStrategy.handle(aggregationFunctionProjection, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ScalarExpressionProjection scalarExpressionProjection, AstContext ctx) {
        return scalarExpressionProjectionStrategy.handle(scalarExpressionProjection, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(From clause, AstContext ctx) {
        return fromClauseStrategy.handle(clause, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(OnJoin join, AstContext ctx) {
        return onJoinStrategy.handle(join, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(FromSubquery fromSubquery, AstContext ctx) {
        return fromSubqueryStrategy.handle(fromSubquery, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(GroupBy clause, AstContext ctx) {
        return groupByClauseStrategy.handle(clause, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Having clause, AstContext ctx) {
        return havingClauseStrategy.handle(clause, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(OrderBy clause, AstContext ctx) {
        return orderByClauseStrategy.handle(clause, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Sorting sorting, AstContext ctx) {
        return sortingStrategy.handle(sorting, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Fetch clause, AstContext ctx) {
        return paginationStrategy.handle(clause, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(NullPredicate expression, AstContext ctx) {
        return nullPredicateStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Between expression, AstContext ctx) {
        return betweenStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(In expression, AstContext ctx) {
        return inStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(AndOr expression, AstContext ctx) {
        return andOrStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Not expression, AstContext ctx) {
        return notStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(BinaryArithmeticExpression expression, AstContext ctx) {
        return binaryArithmeticExpressionStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(UnaryArithmeticExpression expression, AstContext ctx) {
        return unaryArithmeticExpressionStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Cast functionCall, AstContext ctx) {
        return castStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Concat functionCall, AstContext ctx) {
        return concatStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(CurrentDate functionCall, AstContext ctx) {
        return currentDateStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(CurrentDateTime functionCall, AstContext ctx) {
        return currentDateTimeStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(DateArithmetic functionCall, AstContext ctx) {
        return dateArithmeticStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ExtractDatePart functionCall, AstContext ctx) {
        return extractDatePartStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Left functionCall, AstContext ctx) {
        return leftStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Length functionCall, AstContext ctx) {
        return lengthStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(CharLength functionCall, AstContext ctx) {
        return charLengthStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(CharacterLength functionCall, AstContext ctx) {
        return characterLengthStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Mod functionCall, AstContext ctx) {
        return modStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(NullScalarExpression expression, AstContext ctx) {
        return nullScalarExpressionStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Power functionCall, AstContext ctx) {
        return powerStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Replace functionCall, AstContext ctx) {
        return replaceStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Round functionCall, AstContext ctx) {
        return roundStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Substring functionCall, AstContext ctx) {
        return substringStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Trim functionCall, AstContext ctx) {
        return trimStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(UnaryNumeric functionCall, AstContext ctx) {
        return unaryNumericStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(UnaryString functionCall, AstContext ctx) {
        return unaryStringStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(JsonExists functionCall, AstContext ctx) {
        return jsonExistsStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(JsonQuery functionCall, AstContext ctx) {
        return jsonQueryStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(JsonValue functionCall, AstContext ctx) {
        return jsonValueStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(NullSetExpression expression, AstContext ctx) {
        return nullSetExpressionStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ExceptExpression expression, AstContext ctx) {
        return exceptExpressionStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(IntersectExpression expression, AstContext ctx) {
        return intersectExpressionStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(UnionExpression expression, AstContext ctx) {
        return unionExpressionStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Alias item, AstContext ctx) {
        return asStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(UpdateItem item, AstContext ctx) {
        return updateItemStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ReferencesItem item, AstContext ctx) {
        return referencesItemStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(TableDefinition item, AstContext ctx) {
        return tableDefinitionStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ColumnDefinition item, AstContext ctx) {
        return columnDefinitionStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(SimpleDataType type, AstContext ctx) {
        return simpleDataTypeStrategy.handle(type, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ParameterizedDataType type, AstContext ctx) {
        return parameterizedDataTypeStrategy.handle(type, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(PrimaryKeyDefinition constraintDefinition, AstContext ctx) {
        return primaryKeyDefinitionStrategy.handle(constraintDefinition, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(IndexDefinition constraintDefinition, AstContext ctx) {
        return indexDefinitionStrategy.handle(constraintDefinition, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(NotNullConstraintDefinition constraintDefinition, AstContext ctx) {
        return notNullConstraintDefinitionStrategy.handle(constraintDefinition, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(UniqueConstraintDefinition constraintDefinition, AstContext ctx) {
        return uniqueConstraintStrategy.handle(constraintDefinition, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ForeignKeyConstraintDefinition constraintDefinition, AstContext ctx) {
        return foreignKeyConstraintStrategy.handle(constraintDefinition, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(CheckConstraintDefinition constraintDefinition, AstContext ctx) {
        return checkConstraintStrategy.handle(constraintDefinition, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(DefaultConstraintDefinition constraintDefinition, AstContext ctx) {
        return defaultConstraintStrategy.handle(constraintDefinition, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(ScalarSubquery expression, AstContext ctx) {
        return scalarSubqueryStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Interval interval, AstContext ctx) {
        return intervalStrategy.handle(interval, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(AggregateCall expression, AstContext ctx) {
        return aggregateCallStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(InsertValues item, AstContext ctx) {
        return insertValuesStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(InsertSource item, AstContext ctx) {
        return insertSourceStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(DefaultValues item, AstContext ctx) {
        return defaultValuesStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(MergeUsing item, AstContext ctx) {
        return mergeUsingStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(AliasedTableExpression item, AstContext ctx) {
        return aliasedTableExpressionStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(WhenMatchedUpdate item, AstContext ctx) {
        return whenMatchedUpdateStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(WhenMatchedDelete item, AstContext ctx) {
        return whenMatchedDeleteStrategy.handle(item, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(WhenNotMatchedInsert item, AstContext ctx) {
        return whenNotMatchedInsertStrategy.handle(item, this, ctx);
    }

    // Handle FromSource dispatch for FROM clause
    public PreparedStatementSpec visit(FromSource source, AstContext ctx) {
        return source.accept(this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Like expression, AstContext ctx) {
        return likeStrategy.handle(expression, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(IsNull expr, AstContext ctx) {
        return isNullStrategy.handle(expr, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(IsNotNull expr, AstContext ctx) {
        return isNotNullStrategy.handle(expr, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(RowNumber functionCall, AstContext ctx) {
        return rowNumberStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Rank functionCall, AstContext ctx) {
        return rankStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(DenseRank functionCall, AstContext ctx) {
        return denseRankStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Ntile functionCall, AstContext ctx) {
        return ntileStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Lag functionCall, AstContext ctx) {
        return lagStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(Lead functionCall, AstContext ctx) {
        return leadStrategy.handle(functionCall, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(OverClause overClause, AstContext ctx) {
        return overClauseStrategy.handle(overClause, this, ctx);
    }

    @Override
    public PreparedStatementSpec visit(CustomFunctionCall functionCall, AstContext ctx) {
        return customFunctionCallStrategy.handle(functionCall, this, ctx);
    }

    public static final class Builder {

        private IdentifierQuoting identifierQuoting = IdentifierQuoting.standard();
        private StringQuoting stringQuoting = StringQuoting.WITHOUT_BACKSLASH;
        private SelectClausePsStrategy selectClauseStrategy = new StandardSqlSelectClausePsStrategy();
        private FromClausePsStrategy fromClauseStrategy = new StandardSqlFromClausePsStrategy();
        private WhereClausePsStrategy whereClauseStrategy = new StandardSqlWhereClausePsStrategy();
        private GroupByClausePsStrategy groupByClauseStrategy = new StandardSqlGroupByClausePsStrategy();
        private HavingClausePsStrategy havingClauseStrategy = new StandardSqlHavingClausePsStrategy();
        private OrderByClausePsStrategy orderByClauseStrategy = new StandardSqlOrderByClausePsStrategy();
        private TablePsStrategy tableStrategy = new StandardSqlTablePsStrategy();
        private ColumnReferencePsStrategy columnReferenceStrategy = new StandardSqlColumnReferencePsStrategy();
        private ComparisonPsStrategy comparisonStrategy = new StandardSqlComparisonPsStrategy();
        private LiteralPsStrategy literalStrategy = new StandardSqlLiteralPsStrategy();
        private SortingPsStrategy sortingStrategy = new StandardSqlSortingPsStrategy();
        private OnJoinPsStrategy onJoinStrategy = new StandardSqlOnJoinPsStrategy();
        private AndOrPsStrategy andOrStrategy = new StandardSqlAndOrPsStrategy();
        private NotPsStrategy notStrategy = new StandardSqlNotPsStrategy();
        private AggregationFunctionProjectionPsStrategy aggregationFunctionProjectionStrategy =
                new StandardSqlAggregationFunctionProjectionPsStrategy();
        private ScalarExpressionProjectionPsStrategy scalarExpressionProjectionStrategy =
                new StandardSqlScalarExpressionProjectionPsStrategy();
        private AggregateCallPsStrategy aggregateCallStrategy = new StandardSqlAggregateCallPsStrategy();
        private InsertValuesPsStrategy insertValuesStrategy = new StandardSqlInsertValuesPsStrategy();
        private InsertSourcePsStrategy insertSourceStrategy = new StandardSqlInsertSourcePsStrategy();
        private DefaultValuesPsStrategy defaultValuesStrategy = new StandardSqlDefaultValuesPsStrategy();
        private IsNullPsStrategy isNullStrategy = new StandardSqlIsNullPsStrategy();
        private IsNotNullPsStrategy isNotNullStrategy = new StandardSqlIsNotNullPsStrategy();
        private InsertStatementPsStrategy insertStatementStrategy = new StandardSqlInsertStatementPsStrategy();
        private SelectStatementPsStrategy selectStatementStrategy = new StandardSqlSelectStatementPsStrategy();
        private FetchPsStrategy paginationStrategy = new StandardSqlPaginationPsStrategy();
        private LikePsStrategy likeStrategy = new StandardSqlLikePsStrategy();
        private UnionExpressionPsStrategy unionExpressionStrategy = new StandardSqlUnionExpressionPsStrategy();
        private BetweenPsStrategy betweenStrategy = new StandardSqlBetweenPsStrategy();
        private BinaryArithmeticExpressionPsStrategy binaryArithmeticExpressionStrategy =
                new StandardSqlBinaryArithmeticExpressionPsStrategy();
        private UnaryArithmeticExpressionPsStrategy unaryArithmeticExpressionStrategy =
                new StandardSqlUnaryArithmeticExpressionPsStrategy();
        private CastPsStrategy castStrategy = new StandardSqlCastPsStrategy();
        private ConcatPsStrategy concatStrategy = new StandardSqlConcatPsStrategy();
        private CustomFunctionCallPsStrategy customFunctionCallStrategy = new StandardSqlCustomFunctionCallPsStrategy();
        private CurrentDatePsStrategy currentDateStrategy = new StandardSqlCurrentDatePsStrategy();
        private CurrentDateTimePsStrategy currentDateTimeStrategy = new StandardSqlCurrentDateTimePsStrategy();
        private DateArithmeticPsStrategy dateArithmeticStrategy = new StandardSqlDateArithmeticPsStrategy();
        private ExceptExpressionPsStrategy exceptExpressionStrategy = new StandardSqlExceptExpressionPsStrategy();
        private ExtractDatePartPsStrategy extractDatePartStrategy = new StandardSqlExtractDatePartPsStrategy();
        private IntersectExpressionPsStrategy intersectExpressionStrategy =
                new StandardSqlIntersectExpressionPsStrategy();
        private IntervalPsStrategy intervalStrategy = new StandardSqlIntervalPsStrategy();
        private LeftPsStrategy leftStrategy = new StandardSqlLeftPsStrategy();
        private LengthPsStrategy lengthStrategy = new StandardSqlLengthPsStrategy();
        private ModPsStrategy modStrategy = new StandardSqlModPsStrategy();
        private NullScalarExpressionPsStrategy nullScalarExpressionStrategy =
                new StandardSqlNullScalarExpressionPsStrategy();
        private NullSetExpressionPsStrategy nullSetExpressionStrategy = new StandardSqlNullSetExpressionPsStrategy();
        private PowerPsStrategy powerStrategy = new StandardSqlPowerPsStrategy();
        private ReplacePsStrategy replaceStrategy = new StandardSqlReplacePsStrategy();
        private ReferencesItemPsStrategy referencesItemStrategy = new StandardSqlReferencesItemPsStrategy();
        private TableDefinitionPsStrategy tableDefinitionStrategy = new StandardSqlTableDefinitionPsStrategy();
        private ColumnDefinitionPsStrategy columnDefinitionStrategy = new StandardSqlColumnDefinitionPsStrategy();
        private SimpleDataTypePsStrategy simpleDataTypeStrategy = new StandardSqlSimpleDataTypePsStrategy();
        private ParameterizedDataTypePsStrategy parameterizedDataTypeStrategy =
                new StandardSqlParameterizedDataTypePsStrategy();
        private PrimaryKeyPsStrategy primaryKeyDefinitionStrategy = new StandardSqlPrimaryKeyPsStrategy();
        private IndexDefinitionPsStrategy indexDefinitionStrategy = new StandardSqlIndexDefinitionPsStrategy();
        private NotNullConstraintPsStrategy notNullConstraintDefinitionStrategy =
                new StandardSqlNotNullConstraintPsStrategy();
        private UniqueConstraintPsStrategy uniqueConstraintStrategy = new StandardSqlUniqueConstraintPsStrategy();
        private ForeignKeyConstraintPsStrategy foreignKeyConstraintStrategy =
                new StandardSqlForeignKeyConstraintPsStrategy();
        private CheckConstraintPsStrategy checkConstraintStrategy = new StandardSqlCheckConstraintPsStrategy();
        private DefaultConstraintPsStrategy defaultConstraintStrategy = new StandardSqlDefaultConstraintPsStrategy();
        private RoundPsStrategy roundStrategy = new StandardSqlRoundPsStrategy();
        private SubstringPsStrategy substringStrategy = new StandardSqlSubstringPsStrategy();
        private TrimPsStrategy trimStrategy = new StandardSqlTrimPsStrategy();
        private UnaryNumericPsStrategy unaryNumericStrategy = new StandardSqlUnaryNumericPsStrategy();
        private UnaryStringPsStrategy unaryStringStrategy = new StandardSqlUnaryStringPsStrategy();
        private JsonExistsPsStrategy jsonExistsStrategy = new StandardSqlJsonExistsPsStrategy();
        private JsonQueryPsStrategy jsonQueryStrategy = new StandardSqlJsonQueryPsStrategy();
        private JsonValuePsStrategy jsonValueStrategy = new StandardSqlJsonValuePsStrategy();
        private ScalarSubqueryPsStrategy scalarSubqueryStrategy = new StandardSqlScalarSubqueryPsStrategy();
        private CreateTableStatementPsStrategy createTableStatementStrategy =
                new StandardSqlCreateTableStatementPsStrategy();
        private CreateIndexStatementPsStrategy createIndexStatementStrategy =
                new StandardSqlCreateIndexStatementPsStrategy();
        private CharLengthPsStrategy charLengthStrategy = new StandardSqlCharLengthPsStrategy();
        private CharacterLengthPsStrategy characterLengthStrategy = new StandardSqlCharacterLengthPsStrategy();
        private InPsStrategy inStrategy = new StandardSqlInPsStrategy();
        private AsPsStrategy asStrategy = new StandardSqlAsPsStrategy();
        private FromSubqueryPsStrategy fromSubqueryStrategy = new StandardSqlFromSubqueryPsStrategy();
        private NullPredicatePsStrategy nullPredicateStrategy = new StandardSqlNullPredicatePsStrategy();
        private UpdateItemPsStrategy updateItemStrategy = new StandardSqlUpdateItemPsStrategy();
        private UpdateStatementPsStrategy updateStatementStrategy = new StandardSqlUpdateStatementPsStrategy();
        private DeleteStatementPsStrategy deleteStatementStrategy = new StandardSqlDeleteStatementPsStrategy();
        private MergeStatementPsStrategy mergeStatementStrategy = new StandardSqlMergeStatementPsStrategy();
        private TruncateStatementPsStrategy truncateStatementStrategy = new StandardSqlTruncateStatementPsStrategy();
        private MergeUsingPsStrategy mergeUsingStrategy = new StandardSqlMergeUsingPsStrategy();
        private WhenMatchedUpdatePsStrategy whenMatchedUpdateStrategy = new StandardSqlWhenMatchedUpdatePsStrategy();
        private WhenMatchedDeletePsStrategy whenMatchedDeleteStrategy = new StandardSqlWhenMatchedDeletePsStrategy();
        private WhenNotMatchedInsertPsStrategy whenNotMatchedInsertStrategy =
                new StandardSqlWhenNotMatchedInsertPsStrategy();
        private RowNumberPsStrategy rowNumberStrategy = new StandardSqlRowNumberPsStrategy();
        private RankPsStrategy rankStrategy = new StandardSqlRankPsStrategy();
        private DenseRankPsStrategy denseRankStrategy = new StandardSqlDenseRankPsStrategy();
        private NtilePsStrategy ntileStrategy = new StandardSqlNtilePsStrategy();
        private LagPsStrategy lagStrategy = new StandardSqlLagPsStrategy();
        private LeadPsStrategy leadStrategy = new StandardSqlLeadPsStrategy();
        private OverClausePsStrategy overClauseStrategy = new StandardSqlOverClausePsStrategy();
        private AliasedTableExpressionPsStrategy aliasedTableExpressionStrategy =
                new StandardSqlAliasedTableExpressionPsStrategy();

        private Builder() {}

        public Builder identifierQuoting(IdentifierQuoting identifierQuoting) {
            this.identifierQuoting = identifierQuoting;
            return this;
        }

        public Builder stringQuoting(StringQuoting stringQuoting) {
            this.stringQuoting = stringQuoting;
            return this;
        }

        public Builder selectClauseStrategy(SelectClausePsStrategy selectClauseStrategy) {
            this.selectClauseStrategy = selectClauseStrategy;
            return this;
        }

        public Builder fromClauseStrategy(FromClausePsStrategy fromClauseStrategy) {
            this.fromClauseStrategy = fromClauseStrategy;
            return this;
        }

        public Builder whereClauseStrategy(WhereClausePsStrategy whereClauseStrategy) {
            this.whereClauseStrategy = whereClauseStrategy;
            return this;
        }

        public Builder groupByClauseStrategy(GroupByClausePsStrategy groupByClauseStrategy) {
            this.groupByClauseStrategy = groupByClauseStrategy;
            return this;
        }

        public Builder havingClauseStrategy(HavingClausePsStrategy havingClauseStrategy) {
            this.havingClauseStrategy = havingClauseStrategy;
            return this;
        }

        public Builder orderByClauseStrategy(OrderByClausePsStrategy orderByClauseStrategy) {
            this.orderByClauseStrategy = orderByClauseStrategy;
            return this;
        }

        public Builder tableStrategy(TablePsStrategy tableStrategy) {
            this.tableStrategy = tableStrategy;
            return this;
        }

        public Builder columnReferenceStrategy(ColumnReferencePsStrategy columnReferenceStrategy) {
            this.columnReferenceStrategy = columnReferenceStrategy;
            return this;
        }

        public Builder comparisonStrategy(ComparisonPsStrategy comparisonStrategy) {
            this.comparisonStrategy = comparisonStrategy;
            return this;
        }

        public Builder literalStrategy(LiteralPsStrategy literalStrategy) {
            this.literalStrategy = literalStrategy;
            return this;
        }

        public Builder sortingStrategy(SortingPsStrategy sortingStrategy) {
            this.sortingStrategy = sortingStrategy;
            return this;
        }

        public Builder onJoinStrategy(OnJoinPsStrategy onJoinStrategy) {
            this.onJoinStrategy = onJoinStrategy;
            return this;
        }

        public Builder andOrStrategy(AndOrPsStrategy andOrStrategy) {
            this.andOrStrategy = andOrStrategy;
            return this;
        }

        public Builder notStrategy(NotPsStrategy notStrategy) {
            this.notStrategy = notStrategy;
            return this;
        }

        public Builder aggregationFunctionProjectionStrategy(
                AggregationFunctionProjectionPsStrategy aggregationFunctionProjectionStrategy) {
            this.aggregationFunctionProjectionStrategy = aggregationFunctionProjectionStrategy;
            return this;
        }

        public Builder scalarExpressionProjectionStrategy(
                ScalarExpressionProjectionPsStrategy scalarExpressionProjectionStrategy) {
            this.scalarExpressionProjectionStrategy = scalarExpressionProjectionStrategy;
            return this;
        }

        public Builder aggregateCallStrategy(AggregateCallPsStrategy aggregateCallStrategy) {
            this.aggregateCallStrategy = aggregateCallStrategy;
            return this;
        }

        public Builder insertValuesStrategy(InsertValuesPsStrategy insertValuesStrategy) {
            this.insertValuesStrategy = insertValuesStrategy;
            return this;
        }

        public Builder insertSourceStrategy(InsertSourcePsStrategy insertSourceStrategy) {
            this.insertSourceStrategy = insertSourceStrategy;
            return this;
        }

        public Builder defaultValuesStrategy(DefaultValuesPsStrategy defaultValuesStrategy) {
            this.defaultValuesStrategy = defaultValuesStrategy;
            return this;
        }

        public Builder isNullStrategy(IsNullPsStrategy isNullStrategy) {
            this.isNullStrategy = isNullStrategy;
            return this;
        }

        public Builder isNotNullStrategy(IsNotNullPsStrategy isNotNullStrategy) {
            this.isNotNullStrategy = isNotNullStrategy;
            return this;
        }

        public Builder insertStatementStrategy(InsertStatementPsStrategy insertStatementStrategy) {
            this.insertStatementStrategy = insertStatementStrategy;
            return this;
        }

        public Builder selectStatementStrategy(SelectStatementPsStrategy selectStatementStrategy) {
            this.selectStatementStrategy = selectStatementStrategy;
            return this;
        }

        public Builder paginationStrategy(FetchPsStrategy paginationStrategy) {
            this.paginationStrategy = paginationStrategy;
            return this;
        }

        public Builder likeStrategy(LikePsStrategy likeStrategy) {
            this.likeStrategy = likeStrategy;
            return this;
        }

        public Builder unionExpressionStrategy(UnionExpressionPsStrategy unionExpressionStrategy) {
            this.unionExpressionStrategy = unionExpressionStrategy;
            return this;
        }

        public Builder betweenStrategy(BetweenPsStrategy betweenStrategy) {
            this.betweenStrategy = betweenStrategy;
            return this;
        }

        public Builder binaryArithmeticExpressionStrategy(
                BinaryArithmeticExpressionPsStrategy binaryArithmeticExpressionStrategy) {
            this.binaryArithmeticExpressionStrategy = binaryArithmeticExpressionStrategy;
            return this;
        }

        public Builder unaryArithmeticExpressionStrategy(
                UnaryArithmeticExpressionPsStrategy unaryArithmeticExpressionStrategy) {
            this.unaryArithmeticExpressionStrategy = unaryArithmeticExpressionStrategy;
            return this;
        }

        public Builder castStrategy(CastPsStrategy castStrategy) {
            this.castStrategy = castStrategy;
            return this;
        }

        public Builder concatStrategy(ConcatPsStrategy concatStrategy) {
            this.concatStrategy = concatStrategy;
            return this;
        }

        public Builder customFunctionCallStrategy(CustomFunctionCallPsStrategy customFunctionCallStrategy) {
            this.customFunctionCallStrategy = customFunctionCallStrategy;
            return this;
        }

        public Builder currentDateStrategy(CurrentDatePsStrategy currentDateStrategy) {
            this.currentDateStrategy = currentDateStrategy;
            return this;
        }

        public Builder currentDateTimeStrategy(CurrentDateTimePsStrategy currentDateTimeStrategy) {
            this.currentDateTimeStrategy = currentDateTimeStrategy;
            return this;
        }

        public Builder dateArithmeticStrategy(DateArithmeticPsStrategy dateArithmeticStrategy) {
            this.dateArithmeticStrategy = dateArithmeticStrategy;
            return this;
        }

        public Builder exceptExpressionStrategy(ExceptExpressionPsStrategy exceptExpressionStrategy) {
            this.exceptExpressionStrategy = exceptExpressionStrategy;
            return this;
        }

        public Builder extractDatePartStrategy(ExtractDatePartPsStrategy extractDatePartStrategy) {
            this.extractDatePartStrategy = extractDatePartStrategy;
            return this;
        }

        public Builder intersectExpressionStrategy(IntersectExpressionPsStrategy intersectExpressionStrategy) {
            this.intersectExpressionStrategy = intersectExpressionStrategy;
            return this;
        }

        public Builder intervalStrategy(IntervalPsStrategy intervalStrategy) {
            this.intervalStrategy = intervalStrategy;
            return this;
        }

        public Builder leftStrategy(LeftPsStrategy leftStrategy) {
            this.leftStrategy = leftStrategy;
            return this;
        }

        public Builder lengthStrategy(LengthPsStrategy lengthStrategy) {
            this.lengthStrategy = lengthStrategy;
            return this;
        }

        public Builder modStrategy(ModPsStrategy modStrategy) {
            this.modStrategy = modStrategy;
            return this;
        }

        public Builder nullScalarExpressionStrategy(NullScalarExpressionPsStrategy nullScalarExpressionStrategy) {
            this.nullScalarExpressionStrategy = nullScalarExpressionStrategy;
            return this;
        }

        public Builder nullSetExpressionStrategy(NullSetExpressionPsStrategy nullSetExpressionStrategy) {
            this.nullSetExpressionStrategy = nullSetExpressionStrategy;
            return this;
        }

        public Builder powerStrategy(PowerPsStrategy powerStrategy) {
            this.powerStrategy = powerStrategy;
            return this;
        }

        public Builder replaceStrategy(ReplacePsStrategy replaceStrategy) {
            this.replaceStrategy = replaceStrategy;
            return this;
        }

        public Builder referencesItemStrategy(ReferencesItemPsStrategy referencesItemStrategy) {
            this.referencesItemStrategy = referencesItemStrategy;
            return this;
        }

        public Builder tableDefinitionStrategy(TableDefinitionPsStrategy tableDefinitionStrategy) {
            this.tableDefinitionStrategy = tableDefinitionStrategy;
            return this;
        }

        public Builder columnDefinitionStrategy(ColumnDefinitionPsStrategy columnDefinitionStrategy) {
            this.columnDefinitionStrategy = columnDefinitionStrategy;
            return this;
        }

        public Builder simpleDataTypeStrategy(SimpleDataTypePsStrategy simpleDataTypeStrategy) {
            this.simpleDataTypeStrategy = simpleDataTypeStrategy;
            return this;
        }

        public Builder parameterizedDataTypeStrategy(ParameterizedDataTypePsStrategy parameterizedDataTypeStrategy) {
            this.parameterizedDataTypeStrategy = parameterizedDataTypeStrategy;
            return this;
        }

        public Builder primaryKeyDefinitionStrategy(PrimaryKeyPsStrategy primaryKeyDefinitionStrategy) {
            this.primaryKeyDefinitionStrategy = primaryKeyDefinitionStrategy;
            return this;
        }

        public Builder indexDefinitionStrategy(IndexDefinitionPsStrategy indexDefinitionStrategy) {
            this.indexDefinitionStrategy = indexDefinitionStrategy;
            return this;
        }

        public Builder notNullConstraintDefinitionStrategy(
                NotNullConstraintPsStrategy notNullConstraintDefinitionStrategy) {
            this.notNullConstraintDefinitionStrategy = notNullConstraintDefinitionStrategy;
            return this;
        }

        public Builder uniqueConstraintStrategy(UniqueConstraintPsStrategy uniqueConstraintStrategy) {
            this.uniqueConstraintStrategy = uniqueConstraintStrategy;
            return this;
        }

        public Builder foreignKeyConstraintStrategy(ForeignKeyConstraintPsStrategy foreignKeyConstraintStrategy) {
            this.foreignKeyConstraintStrategy = foreignKeyConstraintStrategy;
            return this;
        }

        public Builder checkConstraintStrategy(CheckConstraintPsStrategy checkConstraintStrategy) {
            this.checkConstraintStrategy = checkConstraintStrategy;
            return this;
        }

        public Builder defaultConstraintStrategy(DefaultConstraintPsStrategy defaultConstraintStrategy) {
            this.defaultConstraintStrategy = defaultConstraintStrategy;
            return this;
        }

        public Builder roundStrategy(RoundPsStrategy roundStrategy) {
            this.roundStrategy = roundStrategy;
            return this;
        }

        public Builder substringStrategy(SubstringPsStrategy substringStrategy) {
            this.substringStrategy = substringStrategy;
            return this;
        }

        public Builder trimStrategy(TrimPsStrategy trimStrategy) {
            this.trimStrategy = trimStrategy;
            return this;
        }

        public Builder unaryNumericStrategy(UnaryNumericPsStrategy unaryNumericStrategy) {
            this.unaryNumericStrategy = unaryNumericStrategy;
            return this;
        }

        public Builder unaryStringStrategy(UnaryStringPsStrategy unaryStringStrategy) {
            this.unaryStringStrategy = unaryStringStrategy;
            return this;
        }

        public Builder jsonExistsStrategy(JsonExistsPsStrategy jsonExistsStrategy) {
            this.jsonExistsStrategy = jsonExistsStrategy;
            return this;
        }

        public Builder jsonQueryStrategy(JsonQueryPsStrategy jsonQueryStrategy) {
            this.jsonQueryStrategy = jsonQueryStrategy;
            return this;
        }

        public Builder jsonValueStrategy(JsonValuePsStrategy jsonValueStrategy) {
            this.jsonValueStrategy = jsonValueStrategy;
            return this;
        }

        public Builder scalarSubqueryStrategy(ScalarSubqueryPsStrategy scalarSubqueryStrategy) {
            this.scalarSubqueryStrategy = scalarSubqueryStrategy;
            return this;
        }

        public Builder createTableStatementStrategy(CreateTableStatementPsStrategy createTableStatementStrategy) {
            this.createTableStatementStrategy = createTableStatementStrategy;
            return this;
        }

        public Builder createIndexStatementStrategy(CreateIndexStatementPsStrategy createIndexStatementStrategy) {
            this.createIndexStatementStrategy = createIndexStatementStrategy;
            return this;
        }

        public Builder charLengthStrategy(CharLengthPsStrategy charLengthStrategy) {
            this.charLengthStrategy = charLengthStrategy;
            return this;
        }

        public Builder characterLengthStrategy(CharacterLengthPsStrategy characterLengthStrategy) {
            this.characterLengthStrategy = characterLengthStrategy;
            return this;
        }

        public Builder inStrategy(InPsStrategy inStrategy) {
            this.inStrategy = inStrategy;
            return this;
        }

        public Builder asStrategy(AsPsStrategy asStrategy) {
            this.asStrategy = asStrategy;
            return this;
        }

        public Builder fromSubqueryStrategy(FromSubqueryPsStrategy fromSubqueryStrategy) {
            this.fromSubqueryStrategy = fromSubqueryStrategy;
            return this;
        }

        public Builder nullPredicateStrategy(NullPredicatePsStrategy nullPredicateStrategy) {
            this.nullPredicateStrategy = nullPredicateStrategy;
            return this;
        }

        public Builder updateItemStrategy(UpdateItemPsStrategy updateItemStrategy) {
            this.updateItemStrategy = updateItemStrategy;
            return this;
        }

        public Builder updateStatementStrategy(UpdateStatementPsStrategy updateStatementStrategy) {
            this.updateStatementStrategy = updateStatementStrategy;
            return this;
        }

        public Builder deleteStatementStrategy(DeleteStatementPsStrategy deleteStatementStrategy) {
            this.deleteStatementStrategy = deleteStatementStrategy;
            return this;
        }

        public Builder mergeStatementStrategy(MergeStatementPsStrategy mergeStatementStrategy) {
            this.mergeStatementStrategy = mergeStatementStrategy;
            return this;
        }

        public Builder truncateStatementStrategy(TruncateStatementPsStrategy truncateStatementStrategy) {
            this.truncateStatementStrategy = truncateStatementStrategy;
            return this;
        }

        public Builder mergeUsingStrategy(MergeUsingPsStrategy mergeUsingStrategy) {
            this.mergeUsingStrategy = mergeUsingStrategy;
            return this;
        }

        public Builder whenMatchedUpdateStrategy(WhenMatchedUpdatePsStrategy whenMatchedUpdateStrategy) {
            this.whenMatchedUpdateStrategy = whenMatchedUpdateStrategy;
            return this;
        }

        public Builder whenMatchedDeleteStrategy(WhenMatchedDeletePsStrategy whenMatchedDeleteStrategy) {
            this.whenMatchedDeleteStrategy = whenMatchedDeleteStrategy;
            return this;
        }

        public Builder whenNotMatchedInsertStrategy(WhenNotMatchedInsertPsStrategy whenNotMatchedInsertStrategy) {
            this.whenNotMatchedInsertStrategy = whenNotMatchedInsertStrategy;
            return this;
        }

        public Builder rowNumberStrategy(RowNumberPsStrategy rowNumberStrategy) {
            this.rowNumberStrategy = rowNumberStrategy;
            return this;
        }

        public Builder rankStrategy(RankPsStrategy rankStrategy) {
            this.rankStrategy = rankStrategy;
            return this;
        }

        public Builder denseRankStrategy(DenseRankPsStrategy denseRankStrategy) {
            this.denseRankStrategy = denseRankStrategy;
            return this;
        }

        public Builder ntileStrategy(NtilePsStrategy ntileStrategy) {
            this.ntileStrategy = ntileStrategy;
            return this;
        }

        public Builder lagStrategy(LagPsStrategy lagStrategy) {
            this.lagStrategy = lagStrategy;
            return this;
        }

        public Builder leadStrategy(LeadPsStrategy leadStrategy) {
            this.leadStrategy = leadStrategy;
            return this;
        }

        public Builder overClauseStrategy(OverClausePsStrategy overClauseStrategy) {
            this.overClauseStrategy = overClauseStrategy;
            return this;
        }

        public Builder aliasedTableExpressionStrategy(AliasedTableExpressionPsStrategy aliasedTableExpressionStrategy) {
            this.aliasedTableExpressionStrategy = aliasedTableExpressionStrategy;
            return this;
        }

        public AstToPreparedStatementSpecVisitor build() {
            return new AstToPreparedStatementSpecVisitor(this);
        }
    }
}
