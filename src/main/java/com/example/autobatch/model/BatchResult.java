package com.example.autobatch.model;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BatchResult {
    private final List<CustomerResult> customerResults = new ArrayList<CustomerResult>();
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private File outputFile;
    private Throwable fatalError;

    public synchronized void addCustomerResult(CustomerResult result) {
        customerResults.add(result);
    }

    public List<CustomerResult> getCustomerResults() {
        return Collections.unmodifiableList(customerResults);
    }

    public int getSuccessCount() {
        int count = 0;
        for (CustomerResult result : customerResults) {
            if (result.isSuccess()) {
                count++;
            }
        }
        return count;
    }

    public int getFailureCount() {
        int count = 0;
        for (CustomerResult result : customerResults) {
            if (!result.isSuccess()) {
                count++;
            }
        }
        return count;
    }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }
    public File getOutputFile() { return outputFile; }
    public void setOutputFile(File outputFile) { this.outputFile = outputFile; }
    public Throwable getFatalError() { return fatalError; }
    public void setFatalError(Throwable fatalError) { this.fatalError = fatalError; }
}
