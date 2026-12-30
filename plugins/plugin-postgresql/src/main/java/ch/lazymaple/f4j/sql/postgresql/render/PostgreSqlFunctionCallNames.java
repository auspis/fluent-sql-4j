package ch.lazymaple.f4j.sql.postgresql.render;

import ch.lazymaple.f4j.sql.render.standard.FunctionCallNames;

public class PostgreSqlFunctionCallNames extends FunctionCallNames {

    public static final String STRING_AGG = "STRING_AGG";
    public static final String ARRAY_AGG = "ARRAY_AGG";
    public static final String JSONB_AGG = "JSONB_AGG";
    public static final String DATE_TRUNC = "DATE_TRUNC";
    public static final String AGE = "AGE";
    public static final String TO_CHAR = "TO_CHAR";

    public static class Options extends FunctionCallNames.Options {

        private Options() {}
    }
}
