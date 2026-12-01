package org.delcom.ifs25007springbootcashflow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Memuat file .env ke system properties sebelum Spring Boot start. */
public final class DotEnv {

    private DotEnv() {
    }

    public static void load() throws IOException {
        load(Path.of(".env"));
    }

    public static void load(Path file) throws IOException {
        if (!Files.exists(file)) {
            return;
        }
        for (String raw : Files.readAllLines(file)) {
            String line = raw.trim();
            int separator = line.indexOf('=');
            if (line.startsWith("#") || separator < 1) {
                continue;
            }
            String key = line.substring(0, separator).trim();
            if (System.getProperty(key) == null && System.getenv(key) == null) {
                System.setProperty(key, unquote(line.substring(separator + 1).trim()));
            }
        }
    }

    static String unquote(String value) {
        boolean quoted = value.length() >= 2
                && (value.charAt(0) == '"' || value.charAt(0) == '\'')
                && value.charAt(value.length() - 1) == value.charAt(0);
        return quoted ? value.substring(1, value.length() - 1) : value;
    }
}
