package com.example.autobatch.sql;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SqlFileLoader {
    private static final String DELIMITER = "-- //@";
    private static final String NAME_PREFIX = "-- name:";

    private SqlFileLoader() {
    }

    public static List<SqlScript> load(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("SQL file not found: " + path.toAbsolutePath());
        }
        String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        String[] parts = content.split("(?m)^\\s*--\\s*//@\\s*$");
        List<SqlScript> scripts = new ArrayList<SqlScript>();
        int index = 1;
        for (String part : parts) {
            String sql = part.trim();
            if (sql.isEmpty()) {
                continue;
            }
            String name = findName(sql);
            if (name == null || name.isEmpty()) {
                name = path.getFileName().toString() + "#" + index;
            }
            scripts.add(new SqlScript(name, sql));
            index++;
        }
        if (scripts.isEmpty()) {
            throw new IOException("SQL file has no executable SQL: " + path.toAbsolutePath());
        }
        return scripts;
    }

    private static String findName(String sql) {
        String[] lines = sql.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith(NAME_PREFIX)) {
                return trimmed.substring(NAME_PREFIX.length()).trim();
            }
            if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                return null;
            }
        }
        return null;
    }
}
