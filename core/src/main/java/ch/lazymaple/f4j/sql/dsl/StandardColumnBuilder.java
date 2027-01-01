package ch.lazymaple.f4j.sql.dsl;

final class StandardColumnBuilder extends ColumnBuilder<StandardColumnBuilder, StandardCreateTableBuilder> {

    StandardColumnBuilder(StandardCreateTableBuilder tableBuilder, String columnName) {
        super(tableBuilder, columnName);
    }
}
