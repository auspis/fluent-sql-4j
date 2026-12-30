package ch.lazymaple.f4j.sql.mysql.render;

import ch.lazymaple.f4j.sql.render.standard.FunctionCallNames;

public class MysqlFunctionCallNames extends FunctionCallNames {

    public static final String GROUP_CONCAT = "GROUP_CONCAT";
    public static final String IF = "IF";
    public static final String IFNULL = "IFNULL";
    public static final String DATE_FORMAT = "DATE_FORMAT";

    public static class Options extends FunctionCallNames.Options {

        private Options() {}
    }
}
