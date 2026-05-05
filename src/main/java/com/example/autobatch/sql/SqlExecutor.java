package com.example.autobatch.sql;

import com.example.autobatch.config.AppConfig;
import com.example.autobatch.model.SqlResult;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class SqlExecutor {
    private final AppConfig config;

    public SqlExecutor(AppConfig config) {
        this.config = config;
    }

    public Connection openConnection(String databaseName) throws Exception {
        if ("sqlite".equals(config.getDbType())) {
            Class.forName("org.sqlite.JDBC");
            Connection connection = DriverManager.getConnection("jdbc:sqlite:" + config.getSqlitePath().toAbsolutePath());
            Statement statement = connection.createStatement();
            try {
                statement.execute("PRAGMA busy_timeout=30000");
                statement.execute("CREATE TEMP TABLE IF NOT EXISTS current_customer (code TEXT)");
                statement.execute("DELETE FROM current_customer");
                statement.execute("INSERT INTO current_customer(code) VALUES ('" + databaseName.replace("'", "''") + "')");
            } finally {
                statement.close();
            }
            return connection;
        }

        String url = "jdbc:sqlserver://" + config.getDbHost() + ":" + config.getDbPort()
                + ";databaseName=" + databaseName
                + ";encrypt=false";
        Properties props = new Properties();
        props.setProperty("user", config.getDbUser());
        props.setProperty("password", config.getDbPassword());
        return DriverManager.getConnection(url, props);
    }

    public List<SqlResult> executeAll(Connection connection, List<SqlScript> scripts, boolean collectResults) throws Exception {
        List<SqlResult> results = new ArrayList<SqlResult>();
        for (SqlScript script : scripts) {
            SqlResult result = execute(connection, script);
            if (collectResults) {
                results.add(result);
            }
        }
        return results;
    }

    private SqlResult execute(Connection connection, SqlScript script) throws Exception {
        Statement statement = connection.createStatement();
        try {
            if (config.getQueryTimeoutSeconds() > 0) {
                statement.setQueryTimeout(config.getQueryTimeoutSeconds());
            }
            boolean hasResultSet = statement.execute(script.getSql());
            SqlResult sqlResult = new SqlResult(script.getName());
            if (hasResultSet) {
                ResultSet rs = statement.getResultSet();
                try {
                    readResultSet(rs, sqlResult);
                } finally {
                    rs.close();
                }
            } else {
                sqlResult.setUpdateCount(statement.getUpdateCount());
            }
            return sqlResult;
        } finally {
            statement.close();
        }
    }

    private void readResultSet(ResultSet rs, SqlResult sqlResult) throws Exception {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        for (int i = 1; i <= columnCount; i++) {
            sqlResult.getColumns().add(metaData.getColumnLabel(i));
        }
        while (rs.next()) {
            List<String> row = new ArrayList<String>();
            for (int i = 1; i <= columnCount; i++) {
                Object value = rs.getObject(i);
                row.add(value == null ? "" : String.valueOf(value));
            }
            sqlResult.getRows().add(row);
        }
    }
}
