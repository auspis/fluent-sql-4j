package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class NullPredicateUpdateConditionTest {

    private SqlCaptureHelper sqlCaptureHelper;
    private PreparedStatementSpecFactory specFactory;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
        specFactory = StandardSqlUtil.preparedStatementSpecFactory();
    }

    @Test
    void nullPredicateAsSoleConditionProducesNoWhereClause() throws SQLException {
        new UpdateBuilder(specFactory, "users")
                .set("name", "John")
                .addWhereCondition(new NullPredicate(), LogicalCombinator.AND)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("UPDATE \"users\" SET \"name\" = ?");
    }

    @Test
    void realConditionThenNullPredicateWithAndPreservesRealCondition() throws SQLException {
        new UpdateBuilder(specFactory, "users")
                .set("name", "John")
                .where()
                .column("id")
                .eq(1)
                .addWhereCondition(new NullPredicate(), LogicalCombinator.AND)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("UPDATE \"users\" SET \"name\" = ? WHERE \"id\" = ?");
    }

    @Test
    void realConditionThenNullPredicateWithOrPreservesRealCondition() throws SQLException {
        new UpdateBuilder(specFactory, "users")
                .set("name", "John")
                .where()
                .column("id")
                .eq(1)
                .addWhereCondition(new NullPredicate(), LogicalCombinator.OR)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("UPDATE \"users\" SET \"name\" = ? WHERE \"id\" = ?");
    }

    @Test
    void nullPredicateFirstThenRealConditionProducesOnlyRealCondition() throws SQLException {
        new UpdateBuilder(specFactory, "users")
                .set("name", "John")
                .addWhereCondition(new NullPredicate(), LogicalCombinator.AND)
                .where()
                .column("id")
                .eq(1)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("UPDATE \"users\" SET \"name\" = ? WHERE \"id\" = ?");
    }

    @Test
    void twoNullPredicatesProduceNoWhereClause() throws SQLException {
        new UpdateBuilder(specFactory, "users")
                .set("name", "John")
                .addWhereCondition(new NullPredicate(), LogicalCombinator.AND)
                .addWhereCondition(new NullPredicate(), LogicalCombinator.OR)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("UPDATE \"users\" SET \"name\" = ?");
    }

    @Test
    void twoRealConditionsThenNullPredicatePreservesBothRealConditions() throws SQLException {
        new UpdateBuilder(specFactory, "users")
                .set("name", "John")
                .where()
                .column("id")
                .eq(1)
                .and()
                .column("status")
                .eq("active")
                .addWhereCondition(new NullPredicate(), LogicalCombinator.AND)
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("UPDATE \"users\" SET \"name\" = ? WHERE (\"id\" = ?) AND (\"status\" = ?)");
    }
}
