package service;

import entity.LogEntry;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void exportToCSV(List<LogEntry> entries, OutputStream outputStream) throws Exception {
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
            writer.println("timestamp,level,source,message");
            for (LogEntry entry : entries) {
                writer.printf("%s,%s,%s,\"%s\"%n",
                        entry.getTimestamp() != null ? entry.getTimestamp().format(FORMATTER) : "",
                        escapeCsv(entry.getLevel()),
                        escapeCsv(entry.getSource()),
                        escapeCsv(entry.getMessage()));
            }
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\"", "\"\"");
    }
}
