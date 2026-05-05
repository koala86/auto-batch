package com.example.autobatch.sql;

public class SqlScript {
    private final String name;
    private final String sql;

    public SqlScript(String name, String sql) {
        this.name = name;
        this.sql = sql;
    }

    public String getName() { return name; }
    public String getSql() { return sql; }
}
