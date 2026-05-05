package com.example.autobatch.model;

import java.util.ArrayList;
import java.util.List;

public class SqlResult {
    private final String name;
    private final List<String> columns = new ArrayList<String>();
    private final List<List<String>> rows = new ArrayList<List<String>>();
    private Integer updateCount;

    public SqlResult(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public List<String> getColumns() { return columns; }
    public List<List<String>> getRows() { return rows; }
    public Integer getUpdateCount() { return updateCount; }
    public void setUpdateCount(Integer updateCount) { this.updateCount = updateCount; }
    public boolean hasResultSet() { return !columns.isEmpty(); }
}
