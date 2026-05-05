package com.example.autobatch.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustomerResult {
    private final String customerCode;
    private final List<SqlResult> beforeResults = new ArrayList<SqlResult>();
    private final List<SqlResult> afterResults = new ArrayList<SqlResult>();
    private boolean success;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    public CustomerResult(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getCustomerCode() { return customerCode; }
    public List<SqlResult> getBeforeResults() { return beforeResults; }
    public List<SqlResult> getAfterResults() { return afterResults; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }
}
