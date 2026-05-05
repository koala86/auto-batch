package com.example.autobatch.sql;

import com.example.autobatch.config.AppConfig;
import com.example.autobatch.model.CustomerResult;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Callable;

public class CustomerTask implements Callable<CustomerResult> {
    private final String customerCode;
    private final AppConfig config;
    private final List<SqlScript> sql1;
    private final List<SqlScript> sql2;
    private final List<SqlScript> sql3;

    public CustomerTask(String customerCode, AppConfig config, List<SqlScript> sql1, List<SqlScript> sql2, List<SqlScript> sql3) {
        this.customerCode = customerCode;
        this.config = config;
        this.sql1 = sql1;
        this.sql2 = sql2;
        this.sql3 = sql3;
    }

    public CustomerResult call() {
        CustomerResult result = new CustomerResult(customerCode);
        result.setStartedAt(LocalDateTime.now());
        SqlExecutor executor = new SqlExecutor(config);
        Connection connection = null;
        try {
            System.out.println("[" + customerCode + "] start");
            connection = executor.openConnection(customerCode);
            result.getBeforeResults().addAll(executor.executeAll(connection, sql1, true));
            executor.executeAll(connection, sql2, false);
            result.getAfterResults().addAll(executor.executeAll(connection, sql1, true));
            executor.executeAll(connection, sql3, false);
            result.setSuccess(true);
            System.out.println("[" + customerCode + "] success");
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            System.err.println("[" + customerCode + "] failed: " + e.getMessage());
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception ignored) {
                }
            }
            result.setEndedAt(LocalDateTime.now());
        }
        return result;
    }
}
