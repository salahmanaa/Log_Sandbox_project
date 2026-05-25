package service;

import model.LogEntry;
import java.io.OutputStream;
import java.util.List;

public class ExportService {

    public ExportService() {}

    /**
     * Exports a list of log entries into a CSV document.
     */
    public void exportToCSV(List<LogEntry> entries, OutputStream outputStream) {
        // TODO: Implement CSV export using OpenCSV
    }

    /**
     * Exports a list of log entries into a PDF report document.
     */
    public void exportToPDF(List<LogEntry> entries, OutputStream outputStream) {
        // TODO: Implement PDF export using PDFBox/iText
    }

    /**
     * Exports a list of log entries into a JSON structure.
     */
    public void exportToJSON(List<LogEntry> entries, OutputStream outputStream) {
        // TODO: Implement JSON export using Jackson
    }
}
