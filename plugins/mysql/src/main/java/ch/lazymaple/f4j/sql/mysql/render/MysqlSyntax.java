package ch.lazymaple.f4j.sql.mysql.render;

import ch.lazymaple.f4j.sql.ast.SqlSyntax;

/** The pieces of SQL that only MySQL has, with the spaces and the parenthesis that go with them. */
enum MysqlSyntax implements SqlSyntax {
    CURDATE("CURDATE()"),
    NOW("NOW()"),
    DATE_ADD("DATE_ADD("),
    DATE_SUB("DATE_SUB("),
    LIMIT("LIMIT "),
    OFFSET(" OFFSET "),
    JSON_CONTAINS_PATH("JSON_CONTAINS_PATH("),
    ONE(", 'one', "),
    JSON_EXTRACT("JSON_EXTRACT("),
    JSON_UNQUOTE("JSON_UNQUOTE("),
    INDEX("INDEX "),
    NO_VALUES("() VALUES ()"),
    WHERE_NOT_EXISTS(" WHERE NOT EXISTS (SELECT 1 FROM "),
    ON_DUPLICATE_KEY_UPDATE("ON DUPLICATE KEY UPDATE "),
    PROPOSED_VALUE("VALUES("),
    SEPARATOR(" SEPARATOR ");

    private final String sql;

    MysqlSyntax(String sql) {
        this.sql = sql;
    }

    @Override
    public String sql() {
        return sql;
    }
}
