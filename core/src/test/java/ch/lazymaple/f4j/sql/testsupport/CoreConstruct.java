package ch.lazymaple.f4j.sql.testsupport;

import java.util.List;
import java.util.Map;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition.ColumnDefinitionBuilder;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.CheckConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.DefaultConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.ForeignKeyConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.NotNullConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.PrimaryKeyDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.UniqueConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.CreateIndexStatement;
import ch.lazymaple.f4j.sql.ast.ddl.CreateTableStatement;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.IndexDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ReferencesItem;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.ast.ddl.TableDefinition;
import ch.lazymaple.f4j.sql.ast.dml.DeleteStatement;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedUpdate;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.dml.MergeStatement;
import ch.lazymaple.f4j.sql.ast.dml.MergeUsing;
import ch.lazymaple.f4j.sql.ast.dml.TruncateStatement;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.dml.UpdateStatement;
import ch.lazymaple.f4j.sql.ast.expression.AliasedTableExpression;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ExceptExpression;
import ch.lazymaple.f4j.sql.ast.expression.IntersectExpression;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.expression.ScalarSubquery;
import ch.lazymaple.f4j.sql.ast.expression.UnionExpression;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.ast.function.AggregateCallImpl;
import ch.lazymaple.f4j.sql.ast.function.AggregateOperator;
import ch.lazymaple.f4j.sql.ast.function.BehaviorKind;
import ch.lazymaple.f4j.sql.ast.function.CharLength;
import ch.lazymaple.f4j.sql.ast.function.CharacterLength;
import ch.lazymaple.f4j.sql.ast.function.Concat;
import ch.lazymaple.f4j.sql.ast.function.CountDistinct;
import ch.lazymaple.f4j.sql.ast.function.CountStar;
import ch.lazymaple.f4j.sql.ast.function.CurrentDate;
import ch.lazymaple.f4j.sql.ast.function.CurrentDateTime;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.DateArithmetic;
import ch.lazymaple.f4j.sql.ast.function.DenseRank;
import ch.lazymaple.f4j.sql.ast.function.ExtractDatePart;
import ch.lazymaple.f4j.sql.ast.function.FunctionName;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.ast.function.Interval.IntervalUnit;
import ch.lazymaple.f4j.sql.ast.function.JsonExists;
import ch.lazymaple.f4j.sql.ast.function.JsonQuery;
import ch.lazymaple.f4j.sql.ast.function.JsonValue;
import ch.lazymaple.f4j.sql.ast.function.Lag;
import ch.lazymaple.f4j.sql.ast.function.Lead;
import ch.lazymaple.f4j.sql.ast.function.Left;
import ch.lazymaple.f4j.sql.ast.function.Length;
import ch.lazymaple.f4j.sql.ast.function.Mod;
import ch.lazymaple.f4j.sql.ast.function.Ntile;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.ast.function.OverClause;
import ch.lazymaple.f4j.sql.ast.function.Power;
import ch.lazymaple.f4j.sql.ast.function.Rank;
import ch.lazymaple.f4j.sql.ast.function.Replace;
import ch.lazymaple.f4j.sql.ast.function.Round;
import ch.lazymaple.f4j.sql.ast.function.RowNumber;
import ch.lazymaple.f4j.sql.ast.function.StandardFunction;
import ch.lazymaple.f4j.sql.ast.function.Substring;
import ch.lazymaple.f4j.sql.ast.function.Trim;
import ch.lazymaple.f4j.sql.ast.function.UnaryNumeric;
import ch.lazymaple.f4j.sql.ast.function.UnaryString;
import ch.lazymaple.f4j.sql.ast.function.WrapperBehavior;
import ch.lazymaple.f4j.sql.ast.predicate.AndOr;
import ch.lazymaple.f4j.sql.ast.predicate.Between;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.In;
import ch.lazymaple.f4j.sql.ast.predicate.IsNotNull;
import ch.lazymaple.f4j.sql.ast.predicate.IsNull;
import ch.lazymaple.f4j.sql.ast.predicate.Like;
import ch.lazymaple.f4j.sql.ast.predicate.Not;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;
import ch.lazymaple.f4j.sql.ast.query.AggregateCallProjection;
import ch.lazymaple.f4j.sql.ast.query.Fetch;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.FromSubquery;
import ch.lazymaple.f4j.sql.ast.query.GroupBy;
import ch.lazymaple.f4j.sql.ast.query.Having;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;
import ch.lazymaple.f4j.sql.ast.query.OnJoin.JoinType;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.ast.query.Sorting;
import ch.lazymaple.f4j.sql.ast.query.Where;

/** The constructs of SQL that core offers, each in a statement or a query on the tables of a small shop. */
public enum CoreConstruct {
    SELECT(select(Products.CODE)),
    SELECT_ALL(select()),
    ALIAS_OF_COLUMN(SelectStatement.builder()
            .select(Select.of(new ScalarExpressionProjection(Products.CODE, "product_code")))
            .from(From.fromTable("products"))
            .build()),
    ALIAS_OF_AGGREGATE(SelectStatement.builder()
            .select(Select.of(new AggregateCallProjection(new CountStar(), "total")))
            .from(From.fromTable("products"))
            .build()),
    ALIAS_OF_TABLE(SelectStatement.builder()
            .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("p", "code"))))
            .from(From.fromTable("products", "p"))
            .build()),
    WHERE_COMPARISONS(where(AndOr.and(
            Comparison.eq(Products.ID, Literal.of(1)),
            Comparison.ne(Products.ID, Literal.of(2)),
            Comparison.lt(Products.ID, Literal.of(2)),
            Comparison.lte(Products.ID, Literal.of(1)),
            Comparison.gt(Products.ID, Literal.of(0)),
            Comparison.gte(Products.ID, Literal.of(1))))),
    WHERE_OR(where(AndOr.or(new IsNull(Products.CODE), new IsNull(Products.PRICE)))),
    WHERE_NOT(where(new Not(Comparison.eq(Products.ID, Literal.of(1))))),
    WHERE_BETWEEN(where(new Between(Products.ID, Literal.of(1), Literal.of(2)))),
    WHERE_IN(where(new In(Products.ID, Literal.of(1), Literal.of(2)))),
    WHERE_LIKE(where(new Like(Products.CODE, "4%"))),
    WHERE_IS_NULL(where(new IsNull(Products.CODE))),
    WHERE_IS_NOT_NULL(where(new IsNotNull(Products.CODE))),
    GROUP_BY_HAVING(SelectStatement.builder()
            .select(Select.of(new ScalarExpressionProjection(Products.CODE)))
            .from(From.fromTable("products"))
            .groupBy(GroupBy.of(Products.CODE))
            .having(Having.of(
                    Comparison.gt(new AggregateCallImpl(AggregateOperator.COUNT, Products.ID), Literal.of(0))))
            .build()),
    ORDER_BY(orderedById().build()),
    OFFSET_FETCH(orderedById().fetch(new Fetch(1L, 2L)).build()),

    JOIN_INNER(join(JoinType.INNER, Products.IS_DELIVERED)),
    JOIN_LEFT(join(JoinType.LEFT, Products.IS_DELIVERED)),
    JOIN_RIGHT(join(JoinType.RIGHT, Products.IS_DELIVERED)),
    JOIN_FULL(join(JoinType.FULL, Products.IS_DELIVERED)),
    JOIN_CROSS(join(JoinType.CROSS, new NullPredicate())),
    FROM_SUBQUERY(SelectStatement.builder()
            .select(Select.of(new ScalarExpressionProjection(ColumnReference.of("cheap", "code"))))
            .from(From.of(FromSubquery.of(select(Products.CODE), "cheap")))
            .build()),
    SCALAR_SUBQUERY(select(ScalarSubquery.builder()
            .tableExpression(aggregate(new AggregateCallImpl(AggregateOperator.MAX, Products.ID)))
            .build())),
    UNION(UnionExpression.union(select(Products.ID), select(Products.ID))),
    UNION_ALL(UnionExpression.unionAll(select(Products.ID), select(Products.ID))),
    EXCEPT(ExceptExpression.except(select(Products.ID), select(Products.ID))),
    EXCEPT_ALL(ExceptExpression.exceptAll(select(Products.ID), select(Products.ID))),
    INTERSECT(IntersectExpression.intersect(select(Products.ID), select(Products.ID))),
    INTERSECT_ALL(IntersectExpression.intersectAll(select(Products.ID), select(Products.ID))),

    ADDITION(select(ArithmeticExpression.addition(Products.ID, Products.ID))),
    SUBTRACTION(select(ArithmeticExpression.subtraction(Products.ID, Products.ID))),
    MULTIPLICATION(select(ArithmeticExpression.multiplication(Products.ID, Products.ID))),
    DIVISION(select(ArithmeticExpression.division(Products.ID, Products.ID))),
    MODULO(select(ArithmeticExpression.modulo(Products.ID, Products.ID))),
    NEGATION(select(ArithmeticExpression.negation(Products.ID))),

    CAST_BIGINT(select(Cast.of(Products.CODE, DataType.of(StandardDataType.BIGINT)))),
    CAST_BOOLEAN(select(Cast.of(Products.ID, DataType.bool()))),
    CAST_CHAR(select(Cast.of(Products.ID, DataType.of(StandardDataType.CHAR)))),
    CAST_DATE(select(Cast.of(Products.MADE, DataType.date()))),
    CAST_DECIMAL(select(Cast.of(Products.CODE, DataType.decimal(10, 2)))),
    CAST_INTEGER(select(Cast.of(Products.CODE, DataType.integer()))),
    CAST_JSON(select(Cast.of(Products.CODE, DataType.of(StandardDataType.JSON)))),
    CAST_NUMERIC(select(Cast.of(Products.CODE, DataType.of(StandardDataType.NUMERIC)))),
    CAST_REAL(select(Cast.of(Products.CODE, DataType.of(StandardDataType.REAL)))),
    CAST_SMALLINT(select(Cast.of(Products.CODE, DataType.of(StandardDataType.SMALLINT)))),
    CAST_TIME(select(Cast.of(new CurrentDateTime(), DataType.of(StandardDataType.TIME)))),
    CAST_TIMESTAMP(select(Cast.of(Products.MADE, DataType.timestamp()))),
    CAST_VARCHAR(select(Cast.of(Products.ID, DataType.varchar(50)))),

    ABS(select(UnaryNumeric.abs(Products.PRICE))),
    CEIL(select(UnaryNumeric.ceil(Products.PRICE))),
    FLOOR(select(UnaryNumeric.floor(Products.PRICE))),
    SQRT(select(UnaryNumeric.sqrt(Products.PRICE))),
    MOD(select(Mod.of(Products.ID, 2))),
    POWER(select(Power.of(Products.ID, 2))),
    ROUND(select(Round.of(Products.PRICE))),
    ROUND_TO_DECIMALS(select(Round.of(Products.PRICE, 1))),

    CONCAT(select(Concat.concat(Products.CODE, Products.CODE))),
    CONCAT_WITH_SEPARATOR(select(Concat.concatWithSeparator("-", Products.CODE, Products.CODE))),
    LEFT(select(Left.of(Products.CODE, 1))),
    LENGTH(select(new Length(Products.CODE))),
    CHAR_LENGTH(select(new CharLength(Products.CODE))),
    CHARACTER_LENGTH(select(new CharacterLength(Products.CODE))),
    LOWER(select(UnaryString.lower(Products.CODE))),
    UPPER(select(UnaryString.upper(Products.CODE))),
    REPLACE(select(new Replace(Products.CODE, Literal.of("4"), Literal.of("5")))),
    SUBSTRING(select(Substring.of(Products.CODE, 2))),
    SUBSTRING_WITH_LENGTH(select(Substring.of(Products.CODE, 1, 1))),
    TRIM(select(Trim.trim(Products.CODE))),
    TRIM_BOTH(select(Trim.trimBoth(Products.CODE))),
    TRIM_LEADING(select(Trim.trimLeading(Products.CODE))),
    TRIM_TRAILING(select(Trim.trimTrailing(Products.CODE))),
    TRIM_CHARACTERS(select(Trim.trim(Literal.of("4"), Products.CODE))),
    TRIM_LEADING_CHARACTERS(select(Trim.trimLeading(Literal.of("4"), Products.CODE))),

    CURRENT_DATE(select(new CurrentDate())),
    CURRENT_DATE_TIME(select(new CurrentDateTime())),
    DATE_PLUS_YEARS(select(datePlus(IntervalUnit.YEAR))),
    DATE_PLUS_MONTHS(select(datePlus(IntervalUnit.MONTH))),
    DATE_PLUS_DAYS(select(datePlus(IntervalUnit.DAY))),
    DATE_PLUS_HOURS(select(datePlus(IntervalUnit.HOUR))),
    DATE_PLUS_MINUTES(select(datePlus(IntervalUnit.MINUTE))),
    DATE_PLUS_SECONDS(select(datePlus(IntervalUnit.SECOND))),
    DATE_MINUS_DAYS(select(DateArithmetic.subtraction(Products.MADE, new Interval(Literal.of(3), IntervalUnit.DAY)))),
    EXTRACT_YEAR(select(ExtractDatePart.year(Products.MADE))),
    EXTRACT_MONTH(select(ExtractDatePart.month(Products.MADE))),
    EXTRACT_DAY(select(ExtractDatePart.day(Products.MADE))),

    COALESCE(select(call(StandardFunction.COALESCE))),
    NULLIF(select(call(StandardFunction.NULLIF))),

    AVG(aggregate(new AggregateCallImpl(AggregateOperator.AVG, Products.ID))),
    COUNT(aggregate(new AggregateCallImpl(AggregateOperator.COUNT, Products.ID))),
    COUNT_DISTINCT(aggregate(new CountDistinct(Products.ID))),
    COUNT_STAR(aggregate(new CountStar())),
    MAX(aggregate(new AggregateCallImpl(AggregateOperator.MAX, Products.ID))),
    MIN(aggregate(new AggregateCallImpl(AggregateOperator.MIN, Products.ID))),
    SUM(aggregate(new AggregateCallImpl(AggregateOperator.SUM, Products.ID))),

    DENSE_RANK(select(new DenseRank(byCode()))),
    LAG(select(new Lag(Products.ID, 1, null, byCode()))),
    LAG_WITH_DEFAULT(select(new Lag(Products.ID, 1, Literal.of(0), byCode()))),
    LEAD(select(new Lead(Products.ID, 1, null, byCode()))),
    LEAD_WITH_DEFAULT(select(new Lead(Products.ID, 1, Literal.of(0), byCode()))),
    NTILE(select(new Ntile(2, byCode()))),
    RANK(select(new Rank(byCode()))),
    ROW_NUMBER(select(new RowNumber(byCode()))),

    JSON_EXISTS(select(new JsonExists(Products.DETAILS, Products.COLOR_PATH))),
    JSON_EXISTS_ON_ERROR(select(new JsonExists(Products.DETAILS, Products.COLOR_PATH, BehaviorKind.ERROR))),
    JSON_VALUE(select(new JsonValue(Products.DETAILS, Products.COLOR_PATH))),
    JSON_VALUE_WITH_OPTIONS(select(new JsonValue(
            Products.DETAILS,
            Products.COLOR_PATH,
            DataType.of(StandardDataType.CHAR, 10),
            OnEmptyBehavior.defaultValue("none"),
            BehaviorKind.ERROR))),
    JSON_QUERY(select(new JsonQuery(Products.DETAILS, Products.COLOR_PATH))),
    JSON_QUERY_WITH_OPTIONS(select(new JsonQuery(
            Products.DETAILS,
            Products.COLOR_PATH,
            DataType.of(StandardDataType.JSON),
            null,
            OnEmptyBehavior.defaultValue("[]"),
            BehaviorKind.ERROR))),
    JSON_QUERY_WITH_WRAPPER(select(
            new JsonQuery(Products.DETAILS, Products.COLOR_PATH, null, WrapperBehavior.WITH_WRAPPER, null, null))),

    INSERT_VALUES(insert(new InsertValues(List.of(Literal.of(9), Literal.of(1))))),
    INSERT_EXPRESSION(insert(
            new InsertValues(List.of(ArithmeticExpression.addition(Literal.of(8), Literal.of(1)), Literal.of(1))))),
    INSERT_DEFAULT_VALUES(new InsertStatement(new TableIdentifier("stock"), List.of(), new DefaultValues())),
    INSERT_FROM_QUERY(insert(new InsertSource(select(Products.ID, Products.ID)))),
    INSERT_FROM_UNION(insert(new InsertSource(
            UnionExpression.union(select(Products.ID, Products.ID), select(Products.ID, Products.ID))))),
    UPDATE(UpdateStatement.builder()
            .table(new TableIdentifier("stock"))
            .set(List.of(UpdateItem.of("quantity", Literal.of(3))))
            .where(Where.of(Comparison.eq(Stock.PRODUCT, Literal.of(1))))
            .build()),
    DELETE(DeleteStatement.builder()
            .table(new TableIdentifier("stock"))
            .where(Where.of(Comparison.eq(Stock.PRODUCT, Literal.of(1))))
            .build()),
    TRUNCATE(new TruncateStatement(new TableIdentifier("stock"))),
    MERGE_UPDATE(merge(updateQuantity(null))),
    MERGE_UPDATE_ON_CONDITION(merge(updateQuantity(Stock.IS_DELIVERED_MORE_THAN_ONCE))),
    MERGE_DELETE(merge(new WhenMatchedDelete(null))),
    MERGE_DELETE_ON_CONDITION(merge(new WhenMatchedDelete(Stock.IS_DELIVERED_MORE_THAN_ONCE))),
    MERGE_INSERT(merge(insertDelivery(null))),
    MERGE_INSERT_ON_CONDITION(merge(insertDelivery(Stock.IS_DELIVERED_MORE_THAN_ONCE))),
    MERGE_UPDATE_AND_INSERT(merge(updateQuantity(null), insertDelivery(null))),
    MERGE_FROM_QUERY(MergeStatement.builder()
            .targetTable(new TableIdentifier("stock"))
            .using(new MergeUsing(AliasedTableExpression.of(
                    SelectStatement.builder()
                            .select(Select.of(
                                    new ScalarExpressionProjection(Stock.DELIVERED_PRODUCT),
                                    new ScalarExpressionProjection(Stock.DELIVERED_QUANTITY)))
                            .from(From.fromTable("deliveries"))
                            .build(),
                    "deliveries")))
            .onCondition(Comparison.eq(Stock.PRODUCT, Stock.DELIVERED_PRODUCT))
            .actions(List.of(insertDelivery(null)))
            .build()),

    CREATE_TABLE_BIGINT(createTable(DataType.of(StandardDataType.BIGINT))),
    CREATE_TABLE_BOOLEAN(createTable(DataType.bool())),
    CREATE_TABLE_CHAR(createTable(DataType.of(StandardDataType.CHAR))),
    CREATE_TABLE_DATE(createTable(DataType.date())),
    CREATE_TABLE_DECIMAL(createTable(DataType.decimal(10, 2))),
    CREATE_TABLE_INTEGER(createTable(DataType.integer())),
    CREATE_TABLE_JSON(createTable(DataType.of(StandardDataType.JSON))),
    CREATE_TABLE_NUMERIC(createTable(DataType.of(StandardDataType.NUMERIC))),
    CREATE_TABLE_REAL(createTable(DataType.of(StandardDataType.REAL))),
    CREATE_TABLE_SMALLINT(createTable(DataType.of(StandardDataType.SMALLINT))),
    CREATE_TABLE_TIME(createTable(DataType.of(StandardDataType.TIME))),
    CREATE_TABLE_TIMESTAMP(createTable(DataType.timestamp())),
    CREATE_TABLE_VARCHAR(createTable(DataType.varchar(50))),
    CREATE_TABLE_NOT_NULL(createTable(ColumnDefinitionBuilder.integer("id")
            .notNullConstraint(new NotNullConstraintDefinition())
            .build())),
    CREATE_TABLE_DEFAULT(createTable(ColumnDefinitionBuilder.integer("id")
            .defaultConstraint(new DefaultConstraintDefinition(Literal.of(1)))
            .build())),
    CREATE_TABLE_PRIMARY_KEY(new CreateTableStatement(TableDefinition.builder()
            .name("created")
            .column(ColumnDefinitionBuilder.integer("id").build())
            .primaryKey(new PrimaryKeyDefinition("id"))
            .build())),
    CREATE_TABLE_UNIQUE(createTable(new UniqueConstraintDefinition("id"))),
    CREATE_TABLE_CHECK(
            createTable(new CheckConstraintDefinition(Comparison.gt(ColumnReference.of("", "id"), Literal.of(0))))),
    CREATE_TABLE_FOREIGN_KEY(
            createTable(new ForeignKeyConstraintDefinition(List.of("id"), new ReferencesItem("products", "id")))),
    CREATE_INDEX(new CreateIndexStatement(
            new IndexDefinition("idx_stock_quantity", "quantity"), new TableIdentifier("stock")));

    private final Visitable node;

    CoreConstruct(Visitable node) {
        this.node = node;
    }

    /** It reads {@code products} and {@code deliveries}, writes {@code stock} and creates {@code created}. */
    Visitable node() {
        return node;
    }

    private static SelectStatement select(ScalarExpression... expressions) {
        return SelectStatement.builder()
                .select(Select.of(List.of(expressions).stream()
                        .map(ScalarExpressionProjection::new)
                        .toArray(ScalarExpressionProjection[]::new)))
                .from(From.fromTable("products"))
                .build();
    }

    private static SelectStatement aggregate(AggregateCall aggregateCall) {
        return SelectStatement.builder()
                .select(Select.of(new AggregateCallProjection(aggregateCall)))
                .from(From.fromTable("products"))
                .build();
    }

    private static SelectStatement where(Predicate predicate) {
        return SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(Products.ID)))
                .from(From.fromTable("products"))
                .where(Where.of(predicate))
                .build();
    }

    private static SelectStatement.SelectStatementBuilder orderedById() {
        return SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(Products.ID)))
                .from(From.fromTable("products"))
                .orderBy(OrderBy.of(Sorting.desc(Products.ID)));
    }

    private static SelectStatement join(JoinType type, Predicate on) {
        return SelectStatement.builder()
                .select(Select.of(new ScalarExpressionProjection(Products.CODE)))
                .from(From.of(new OnJoin(new TableIdentifier("products"), type, new TableIdentifier("deliveries"), on)))
                .build();
    }

    private static DateArithmetic datePlus(IntervalUnit unit) {
        return DateArithmetic.addition(Products.MADE, new Interval(Literal.of(3), unit));
    }

    private static CustomFunctionCall call(StandardFunction function) {
        return new CustomFunctionCall(FunctionName.of(function), List.of(Products.CODE, Literal.of("none")), Map.of());
    }

    private static OverClause byCode() {
        return OverClause.builder()
                .partitionBy(Products.CODE)
                .orderBy(Sorting.asc(Products.ID))
                .build();
    }

    private static InsertStatement insert(InsertData insertData) {
        return new InsertStatement(new TableIdentifier("stock"), List.of(Stock.PRODUCT, Stock.QUANTITY), insertData);
    }

    private static WhenMatchedUpdate updateQuantity(Predicate condition) {
        return new WhenMatchedUpdate(condition, List.of(UpdateItem.of("quantity", Stock.DELIVERED_QUANTITY)));
    }

    private static WhenNotMatchedInsert insertDelivery(Predicate condition) {
        return new WhenNotMatchedInsert(
                condition,
                List.of(ColumnReference.of("", "product_id"), ColumnReference.of("", "quantity")),
                new InsertValues(List.of(Stock.DELIVERED_PRODUCT, Stock.DELIVERED_QUANTITY)));
    }

    private static MergeStatement merge(MergeAction... actions) {
        return MergeStatement.builder()
                .targetTable(new TableIdentifier("stock"))
                .using(new MergeUsing(new TableIdentifier("deliveries")))
                .onCondition(Comparison.eq(Stock.PRODUCT, Stock.DELIVERED_PRODUCT))
                .actions(List.of(actions))
                .build();
    }

    private static CreateTableStatement createTable(DataType type) {
        return createTable(ColumnDefinition.builder("id", type).build());
    }

    private static CreateTableStatement createTable(ColumnDefinition column) {
        return new CreateTableStatement(
                TableDefinition.builder().name("created").column(column).build());
    }

    private static CreateTableStatement createTable(ConstraintDefinition constraint) {
        return new CreateTableStatement(TableDefinition.builder()
                .name("created")
                .column(ColumnDefinitionBuilder.integer("id").build())
                .constraint(constraint)
                .build());
    }

    private static final class Products {

        static final ColumnReference ID = ColumnReference.of("products", "id");
        static final ColumnReference CODE = ColumnReference.of("products", "code");
        static final ColumnReference PRICE = ColumnReference.of("products", "price");
        static final ColumnReference MADE = ColumnReference.of("products", "made");
        static final ColumnReference DETAILS = ColumnReference.of("products", "details");
        static final Literal<String> COLOR_PATH = Literal.of("$.color");
        static final Predicate IS_DELIVERED = Comparison.eq(ID, Stock.DELIVERED_PRODUCT);

        private Products() {}
    }

    private static final class Stock {

        static final ColumnReference PRODUCT = ColumnReference.of("stock", "product_id");
        static final ColumnReference QUANTITY = ColumnReference.of("stock", "quantity");
        static final ColumnReference DELIVERED_PRODUCT = ColumnReference.of("deliveries", "product_id");
        static final ColumnReference DELIVERED_QUANTITY = ColumnReference.of("deliveries", "quantity");
        static final Predicate IS_DELIVERED_MORE_THAN_ONCE = Comparison.gt(DELIVERED_QUANTITY, Literal.of(1));

        private Stock() {}
    }
}
