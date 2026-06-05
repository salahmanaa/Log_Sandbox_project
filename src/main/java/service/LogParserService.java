package service;

import model.LogEntry;
import model.LogFile;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LogParserService {

    public LogParserService() {}

    /**
     * Parses an input stream of log file content and converts it into a list of LogEntry models.
     */
    public List<LogEntry> parse(InputStream inputStream, String formatPattern) {
        List<LogEntry> entries = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                LogEntry entry = parseLineToModel(line, formatPattern);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return entries;
    }

    private LogEntry parseLineToModel(String rawLine, String formatPattern) {
        String regex;
        String formatType = formatPattern;
        
        if ("apache".equalsIgnoreCase(formatPattern) || "nginx".equalsIgnoreCase(formatPattern)) {
            regex = "^(?<host>\\S+) (?:\\S+) (?:\\S+) \\[(?<timestamp>[^\\]]+)\\] \"(?<message>[^\"]+)\" (?<level>\\d{3}) (?:\\S+).*$";
        } else if ("log4j".equalsIgnoreCase(formatPattern)) {
            regex = "^(?<timestamp>\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}(?:[\\.,]\\d{3})?)\\s+\\[(?<host>[^\\]]+)\\]\\s+(?<level>\\w+)\\s+-\\s+(?<message>.*)$";
        } else {
            regex = formatPattern;
        }

        Map<String, String> parsed = util.RegexUtil.parseLine(rawLine, regex);
        LogEntry entry = new LogEntry();
        entry.setRawLine(rawLine);

        if (!parsed.isEmpty()) {
            // Host
            entry.setSourceHost(parsed.getOrDefault("host", "localhost"));
            
            // Timestamp
            String tsStr = parsed.get("timestamp");
            entry.setTimestamp(parseTimestamp(tsStr, formatType));
            
            // Level
            String lvl = parsed.get("level");
            if (lvl != null) {
                if ("apache".equalsIgnoreCase(formatType) || "nginx".equalsIgnoreCase(formatType)) {
                    try {
                        int code = Integer.parseInt(lvl);
                        if (code >= 500) {
                            entry.setLevel("FATAL");
                        } else if (code >= 400) {
                            entry.setLevel("ERROR");
                        } else if (code >= 300) {
                            entry.setLevel("WARN");
                        } else {
                            entry.setLevel("INFO");
                        }
                    } catch (NumberFormatException e) {
                        entry.setLevel("INFO");
                    }
                } else {
                    entry.setLevel(lvl.toUpperCase());
                }
            } else {
                entry.setLevel("INFO");
            }
            
            // Message
            entry.setMessage(parsed.getOrDefault("message", rawLine));
        } else {
            // Resilient fallback
            entry.setSourceHost("localhost");
            entry.setTimestamp(new Timestamp(System.currentTimeMillis()));
            entry.setLevel("INFO");
            entry.setMessage(rawLine);
        }
        
        return entry;
    }

    private Timestamp parseTimestamp(String val, String formatType) {
        if (val == null || val.trim().isEmpty()) {
            return new Timestamp(System.currentTimeMillis());
        }
        
        String[] dateFormats;
        if ("apache".equalsIgnoreCase(formatType) || "nginx".equalsIgnoreCase(formatType)) {
            dateFormats = new String[]{"dd/MMM/yyyy:HH:mm:ss Z", "dd/MMM/yyyy:HH:mm:ss"};
        } else {
            dateFormats = new String[]{
                "yyyy-MM-dd HH:mm:ss,SSS",
                "yyyy-MM-dd HH:mm:ss.SSS",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "dd/MMM/yyyy:HH:mm:ss Z"
            };
        }
        
        for (String fmt : dateFormats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(fmt, Locale.ENGLISH);
                Date d = sdf.parse(val.trim());
                return new Timestamp(d.getTime());
            } catch (Exception e) {
                // Ignore and try next
            }
        }
        
        return new Timestamp(System.currentTimeMillis());
    }

    /**
     * Detects log source format automatically.
     */
    public String detectFormat(String firstLines) {
        if (firstLines == null || firstLines.isEmpty()) {
            return "log4j";
        }
        if (firstLines.contains("GET ") || firstLines.contains("POST ") || firstLines.contains("HTTP/")) {
            return "apache";
        }
        if (firstLines.matches("(?s)^\\d{4}-\\d{2}-\\d{2}.*")) {
            return "log4j";
        }
        return "log4j";
    }
}
