package ch.lazymaple.f4j.sql.ast;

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
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.StringQuoting;

public interface Visitor<T> {

    IdentifierQuoting getIdentifierQuoting();

    StringQuoting getStringQuoting();

    // statements
    T visit(SelectStatement clause, AstContext ctx);

    T visit(InsertStatement insertStatement, AstContext ctx);

    T visit(UpdateStatement updateStatement, AstContext ctx);

    T visit(DeleteStatement deleteStatement, AstContext ctx);

    T visit(MergeStatement mergeStatement, AstContext ctx);

    T visit(TruncateStatement truncateStatement, AstContext ctx);

    T visit(CreateTableStatement createTableStatement, AstContext ctx);

    // clause
    T visit(Select clause, AstContext ctx);

    T visit(AggregateExpressionProjection aggregateExpressionProjection, AstContext ctx);

    T visit(AggregateCallProjection aggregationFunctionProjection, AstContext ctx);

    T visit(ScalarExpressionProjection scalarExpressionProjection, AstContext ctx);

    T visit(From clause, AstContext ctx);

    T visit(OnJoin onJoin, AstContext ctx);

    T visit(FromSubquery fromSubquery, AstContext ctx);

    T visit(Where clause, AstContext ctx);

    T visit(GroupBy clause, AstContext ctx);

    T visit(Having clause, AstContext ctx);

    T visit(OrderBy clause, AstContext ctx);

    T visit(Sorting sorting, AstContext ctx);

    T visit(Fetch clause, AstContext ctx);

    // boolean expressions
    T visit(NullPredicate expression, AstContext ctx);

    T visit(Between expression, AstContext ctx);

    T visit(Comparison expression, AstContext ctx);

    T visit(In expression, AstContext ctx);

    T visit(IsNotNull expression, AstContext ctx);

    T visit(IsNull expression, AstContext ctx);

    T visit(Like expression, AstContext ctx);

    // boolean expressions - logical
    T visit(AndOr expression, AstContext ctx);

    T visit(Not expression, AstContext ctx);

    // ordering expressions
    // ...

    // scalar expressions
    T visit(AggregateCall expression, AstContext ctx);

    T visit(ColumnReference expression, AstContext ctx);

    T visit(Interval interval, AstContext ctx);

    T visit(Literal<?> expression, AstContext ctx);

    T visit(ScalarSubquery expression, AstContext ctx);

    // scalar expressions - arithmetic
    T visit(BinaryArithmeticExpression expression, AstContext ctx);

    T visit(UnaryArithmeticExpression expression, AstContext ctx);

    // scalar expressions - function calls
    T visit(Cast functionCall, AstContext ctx);

    T visit(Concat functionCall, AstContext ctx);

    T visit(CurrentDate functionCall, AstContext ctx);

    T visit(CurrentDateTime functionCall, AstContext ctx);

    T visit(DateArithmetic functionCall, AstContext ctx);

    T visit(ExtractDatePart functionCall, AstContext ctx);

    T visit(Left functionCall, AstContext ctx);

    T visit(Length functionCall, AstContext ctx);

    T visit(CharLength functionCall, AstContext ctx);

    T visit(CharacterLength functionCall, AstContext ctx);

    T visit(Mod functionCall, AstContext ctx);

    T visit(NullScalarExpression expression, AstContext ctx);

    T visit(Power functionCall, AstContext ctx);

    T visit(Replace functionCall, AstContext ctx);

    T visit(Round functionCall, AstContext ctx);

    T visit(Substring functionCall, AstContext ctx);

    T visit(Trim functionCall, AstContext ctx);

    T visit(UnaryNumeric functionCall, AstContext ctx);

    T visit(UnaryString functionCall, AstContext ctx);

    T visit(JsonExists functionCall, AstContext ctx);

    T visit(JsonQuery functionCall, AstContext ctx);

    T visit(JsonValue functionCall, AstContext ctx);

    // set expressions
    T visit(NullSetExpression expression, AstContext ctx);

    T visit(ExceptExpression expression, AstContext ctx);

    T visit(IntersectExpression expression, AstContext ctx);

    T visit(UnionExpression expression, AstContext ctx);

    // sql items
    T visit(TableIdentifier item, AstContext ctx);

    T visit(AliasedTableExpression item, AstContext ctx);

    T visit(Alias item, AstContext ctx);

    T visit(UpdateItem item, AstContext ctx);

    T visit(InsertValues item, AstContext ctx);

    T visit(InsertSource item, AstContext ctx);

    T visit(DefaultValues item, AstContext ctx);

    T visit(MergeUsing item, AstContext ctx);

    T visit(WhenMatchedUpdate item, AstContext ctx);

    T visit(WhenMatchedDelete item, AstContext ctx);

    T visit(WhenNotMatchedInsert item, AstContext ctx);

    T visit(ReferencesItem item, AstContext ctx);

    T visit(TableDefinition item, AstContext ctx);

    T visit(ColumnDefinition item, AstContext ctx);

    T visit(SimpleDataType type, AstContext ctx);

    T visit(ParameterizedDataType type, AstContext ctx);

    T visit(PrimaryKeyDefinition constraintDefinition, AstContext ctx);

    T visit(IndexDefinition constraintDefinition, AstContext ctx);

    T visit(NotNullConstraintDefinition constraintDefinition, AstContext ctx);

    T visit(UniqueConstraintDefinition constraintDefinition, AstContext ctx);

    T visit(ForeignKeyConstraintDefinition constraintDefinition, AstContext ctx);

    T visit(CheckConstraintDefinition constraintDefinition, AstContext ctx);

    T visit(DefaultConstraintDefinition constraintDefinition, AstContext ctx);

    // window functions
    T visit(RowNumber functionCall, AstContext ctx);

    T visit(Rank functionCall, AstContext ctx);

    T visit(DenseRank functionCall, AstContext ctx);

    T visit(Ntile functionCall, AstContext ctx);

    T visit(Lag functionCall, AstContext ctx);

    T visit(Lead functionCall, AstContext ctx);

    T visit(OverClause overClause, AstContext ctx);

    T visit(CustomFunctionCall functionCall, AstContext ctx);
}
