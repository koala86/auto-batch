package com.example.autobatch.config;

import java.nio.file.Path;

public class AppConfig {
    private String dbType;
    private String dbHost;
    private int dbPort;
    private String dbUser;
    private String dbPassword;
    private Path sqlitePath;
    private int queryTimeoutSeconds;
    private Path sqlDir;
    private Path customerCsvPath;
    private Path outputDir;
    private int parallelThreads;
    private boolean mailEnabled;
    private String mailSmtpHost;
    private int mailSmtpPort;
    private String mailFrom;
    private String mailTo;
    private boolean mailAuth;
    private String mailUsername;
    private String mailPassword;

    public String getDbType() { return dbType; }
    public void setDbType(String dbType) { this.dbType = dbType; }
    public String getDbHost() { return dbHost; }
    public void setDbHost(String dbHost) { this.dbHost = dbHost; }
    public int getDbPort() { return dbPort; }
    public void setDbPort(int dbPort) { this.dbPort = dbPort; }
    public String getDbUser() { return dbUser; }
    public void setDbUser(String dbUser) { this.dbUser = dbUser; }
    public String getDbPassword() { return dbPassword; }
    public void setDbPassword(String dbPassword) { this.dbPassword = dbPassword; }
    public Path getSqlitePath() { return sqlitePath; }
    public void setSqlitePath(Path sqlitePath) { this.sqlitePath = sqlitePath; }
    public int getQueryTimeoutSeconds() { return queryTimeoutSeconds; }
    public void setQueryTimeoutSeconds(int queryTimeoutSeconds) { this.queryTimeoutSeconds = queryTimeoutSeconds; }
    public Path getSqlDir() { return sqlDir; }
    public void setSqlDir(Path sqlDir) { this.sqlDir = sqlDir; }
    public Path getCustomerCsvPath() { return customerCsvPath; }
    public void setCustomerCsvPath(Path customerCsvPath) { this.customerCsvPath = customerCsvPath; }
    public Path getOutputDir() { return outputDir; }
    public void setOutputDir(Path outputDir) { this.outputDir = outputDir; }
    public int getParallelThreads() { return parallelThreads; }
    public void setParallelThreads(int parallelThreads) { this.parallelThreads = parallelThreads; }
    public boolean isMailEnabled() { return mailEnabled; }
    public void setMailEnabled(boolean mailEnabled) { this.mailEnabled = mailEnabled; }
    public String getMailSmtpHost() { return mailSmtpHost; }
    public void setMailSmtpHost(String mailSmtpHost) { this.mailSmtpHost = mailSmtpHost; }
    public int getMailSmtpPort() { return mailSmtpPort; }
    public void setMailSmtpPort(int mailSmtpPort) { this.mailSmtpPort = mailSmtpPort; }
    public String getMailFrom() { return mailFrom; }
    public void setMailFrom(String mailFrom) { this.mailFrom = mailFrom; }
    public String getMailTo() { return mailTo; }
    public void setMailTo(String mailTo) { this.mailTo = mailTo; }
    public boolean isMailAuth() { return mailAuth; }
    public void setMailAuth(boolean mailAuth) { this.mailAuth = mailAuth; }
    public String getMailUsername() { return mailUsername; }
    public void setMailUsername(String mailUsername) { this.mailUsername = mailUsername; }
    public String getMailPassword() { return mailPassword; }
    public void setMailPassword(String mailPassword) { this.mailPassword = mailPassword; }
}
