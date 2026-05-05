package com.example.autobatch.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class ConfigLoader {
    private ConfigLoader() {
    }

    public static Path resolveBaseDir() throws URISyntaxException {
        File location = new File(ConfigLoader.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        if (location.isFile()) {
            return location.getParentFile().toPath();
        }
        return Paths.get("").toAbsolutePath();
    }

    public static AppConfig load(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("Config file not found: " + path.toAbsolutePath());
        }
        Properties props = new Properties();
        FileInputStream in = new FileInputStream(path.toFile());
        try {
            props.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
        } finally {
            in.close();
        }

        Path baseDir = path.getParent().getParent();
        AppConfig config = new AppConfig();
        config.setDbType(props.getProperty("db.type", "sqlserver").trim().toLowerCase());
        config.setDbHost(props.getProperty("db.host", "").trim());
        config.setDbPort(intValue(props, "db.port", 1433));
        config.setDbUser(props.getProperty("db.user", "").trim());
        config.setDbPassword(props.getProperty("db.password", "").trim());
        config.setSqlitePath(optionalPath(baseDir, props.getProperty("sqlite.path")));
        config.setQueryTimeoutSeconds(intValue(props, "db.queryTimeoutSeconds", 7200));
        config.setSqlDir(resolvePath(baseDir, props.getProperty("sql.dir", "config")));
        config.setCustomerCsvPath(resolvePath(baseDir, required(props, "customer.csv.path")));
        config.setOutputDir(resolvePath(baseDir, props.getProperty("output.dir", "output")));
        config.setParallelThreads(intValue(props, "parallel.threads", 0));
        config.setMailEnabled(booleanValue(props, "mail.enabled", true));
        config.setMailSmtpHost(props.getProperty("mail.smtp.host", "").trim());
        config.setMailSmtpPort(intValue(props, "mail.smtp.port", 25));
        config.setMailFrom(props.getProperty("mail.from", "").trim());
        config.setMailTo(props.getProperty("mail.to", "").trim());
        config.setMailAuth(booleanValue(props, "mail.auth", false));
        config.setMailUsername(props.getProperty("mail.username", ""));
        config.setMailPassword(props.getProperty("mail.password", ""));
        validate(config);
        return config;
    }

    private static void validate(AppConfig config) {
        if ("sqlite".equals(config.getDbType())) {
            if (config.getSqlitePath() == null) {
                throw new IllegalArgumentException("Required config is missing: sqlite.path");
            }
        } else if ("sqlserver".equals(config.getDbType())) {
            if (config.getDbHost().isEmpty()) {
                throw new IllegalArgumentException("Required config is missing: db.host");
            }
            if (config.getDbUser().isEmpty()) {
                throw new IllegalArgumentException("Required config is missing: db.user");
            }
            if (config.getDbPassword().isEmpty()) {
                throw new IllegalArgumentException("Required config is missing: db.password");
            }
        } else {
            throw new IllegalArgumentException("Unsupported db.type: " + config.getDbType());
        }

        if (config.isMailEnabled()) {
            if (config.getMailSmtpHost().isEmpty()) {
                throw new IllegalArgumentException("Required config is missing: mail.smtp.host");
            }
            if (config.getMailFrom().isEmpty()) {
                throw new IllegalArgumentException("Required config is missing: mail.from");
            }
            if (config.getMailTo().isEmpty()) {
                throw new IllegalArgumentException("Required config is missing: mail.to");
            }
        }
    }

    private static String required(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Required config is missing: " + key);
        }
        return value.trim();
    }

    private static int intValue(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return Integer.parseInt(value.trim());
    }

    private static boolean booleanValue(Properties props, String key, boolean defaultValue) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value.trim());
    }

    private static Path resolvePath(Path baseDir, String value) {
        Path path = Paths.get(value.trim());
        if (path.isAbsolute()) {
            return path;
        }
        return baseDir.resolve(path).normalize();
    }

    private static Path optionalPath(Path baseDir, String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return resolvePath(baseDir, value);
    }
}
