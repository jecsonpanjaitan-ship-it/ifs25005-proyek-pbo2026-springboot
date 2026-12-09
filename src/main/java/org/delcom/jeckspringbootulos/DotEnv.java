package org.delcom.jeckspringbootulos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class DotEnv {

    private DotEnv() {
        throw new IllegalStateException("Kelas utilitas");
    }

    public static void load() {
        load(Path.of(".env"));
    }

    public static void load(Path path) {
        if (!Files.exists(path)) {
            return;
        }
        try {
            apply(Files.readAllLines(path));
        } catch (IOException ex) {
            throw new IllegalStateException("Gagal membaca berkas .env", ex);
        }
    }

    static void apply(List<String> lines) {
        for (String raw : lines) {
            applyLine(raw.trim());
        }
    }

    private static void applyLine(String line) {
        if (line.isEmpty() || line.startsWith("#")) {
            return;
        }
        int separator = line.indexOf('=');
        if (separator <= 0) {
            return;
        }
        String key = line.substring(0, separator).trim();
        String value = stripQuotes(line.substring(separator + 1).trim());
        System.setProperty(key, value);
    }

    static String stripQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}