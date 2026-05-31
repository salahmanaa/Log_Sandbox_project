package service;

import entity.LogEntry;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParserService {

    private static final Pattern LOG4J_PATTERN = Pattern.compile(
            "^(\\d{4}-\\d{2}-\\d{2}[ T]\\d{2}:\\d{2}:\\d{2}(?:\\.\\d{1,3})?)\\s+" +
            "(TRACE|DEBUG|INFO|WARN|WARNING|ERROR|FATAL)\\s*" +
            "(?:\\[([^\\]]+)\\])?\\s*(?:[-–]\\s*)?(.*)$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern APACHE_PATTERN = Pattern.compile(
            "^(\\S+) \\S+ \\S+ \\[([^\\]]+)\\] \"(\\S+) (\\S+) \\S+\" (\\d{3})");

    private static final DateTimeFormatter[] DATE_FORMATS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    };

    public List<LogEntry> parse(InputStream inputStream, String format) throws Exception {
        List<LogEntry> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                LogEntry entry = parseLine(line, format);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }
        return entries;
    }

    private LogEntry parseLine(String line, String format) {
        if ("apache".equalsIgnoreCase(format) || "nginx".equalsIgnoreCase(format)) {
            return parseApacheLine(line);
        }
        LogEntry log4j = parseLog4jLine(line);
        if (log4j != null) {
            return log4j;
        }
        return parseGenericLine(line);
    }

    private LogEntry parseLog4jLine(String line) {
        Matcher matcher = LOG4J_PATTERN.matcher(line);
        if (!matcher.matches()) {
            return null;
        }
        LocalDateTime timestamp = parseTimestamp(matcher.group(1));
        String level = normalizeLevel(matcher.group(2));
        String source = matcher.group(3) != null ? matcher.group(3) : "app";
        String message = matcher.group(4);
        if (message == null || message.isEmpty()) {
            message = line;
        }
        return new LogEntry(level, message, source, line, timestamp);
    }

    private LogEntry parseApacheLine(String line) {
        Matcher matcher = APACHE_PATTERN.matcher(line);
        if (!matcher.find()) {
            return parseGenericLine(line);
        }
        String host = matcher.group(1);
        int statusCode = Integer.parseInt(matcher.group(5));
        String level = statusCode >= 500 ? "ERROR" : statusCode >= 400 ? "WARN" : "INFO";
        String message = "HTTP " + statusCode + " - " + matcher.group(3) + " " + matcher.group(4);
        return new LogEntry(level, message, host, line, LocalDateTime.now());
    }

    private LogEntry parseGenericLine(String line) {
        String level = detectLevel(line);
        return new LogEntry(level, line, "unknown", line, LocalDateTime.now());
    }

    private String detectLevel(String line) {
        String upper = line.toUpperCase();
        if (upper.contains(" FATAL") || upper.startsWith("FATAL")) return "FATAL";
        if (upper.contains(" ERROR") || upper.startsWith("ERROR")) return "ERROR";
        if (upper.contains(" WARN") || upper.startsWith("WARN")) return "WARN";
        if (upper.contains(" DEBUG") || upper.startsWith("DEBUG")) return "DEBUG";
        if (upper.contains(" INFO") || upper.startsWith("INFO")) return "INFO";
        return "INFO";
    }

    private String normalizeLevel(String level) {
        if (level == null) return "INFO";
        level = level.toUpperCase();
        if ("WARNING".equals(level)) return "WARN";
        return level;
    }

    private LocalDateTime parseTimestamp(String value) {
        if (value == null) {
            return LocalDateTime.now();
        }
        String normalized = value.replace('T', ' ');
        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                return LocalDateTime.parse(normalized, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        return LocalDateTime.now();
    }
}
