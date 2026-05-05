package com.example.autobatch.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CustomerCsvReader {
    private CustomerCsvReader() {
    }

    public static List<String> read(Path path) throws IOException {
        List<String> customers = new ArrayList<String>();
        BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
        try {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) {
                    first = false;
                    continue;
                }
                String value = firstColumn(line).trim();
                if (!value.isEmpty()) {
                    customers.add(value);
                }
            }
        } finally {
            reader.close();
        }
        return customers;
    }

    private static String firstColumn(String line) {
        String value = line;
        int comma = line.indexOf(',');
        if (comma >= 0) {
            value = line.substring(0, comma);
        }
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1).replace("\"\"", "\"");
        }
        return value;
    }
}
