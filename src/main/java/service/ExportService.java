package service;

import model.LogEntry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVWriter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

public class ExportService {

    public ExportService() {}

    /**
     * Exports a list of log entries into a CSV document.
     */
    public void exportToCSV(List<LogEntry> entries, OutputStream outputStream) {
        try (OutputStreamWriter osw = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
             CSVWriter writer = new CSVWriter(osw)) {
            
            String[] header = {"ID", "File ID", "Timestamp", "Level", "Source Host", "Message", "Raw Line"};
            writer.writeNext(header);
            
            for (LogEntry entry : entries) {
                String[] row = {
                    String.valueOf(entry.getId()),
                    String.valueOf(entry.getFileId()),
                    String.valueOf(entry.getTimestamp()),
                    entry.getLevel(),
                    entry.getSourceHost(),
                    entry.getMessage(),
                    entry.getRawLine()
                };
                writer.writeNext(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Exports a list of log entries into a PDF report document.
     */
    public void exportToPDF(List<LogEntry> entries, OutputStream outputStream) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Title
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("LogSandbox - Rapport d'Anomalies");
                contentStream.endText();
                
                // Subtitle
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                contentStream.newLineAtOffset(50, 725);
                contentStream.showText("Généré le : " + new Date().toString());
                contentStream.endText();
                
                // Table header
                int yOffset = 680;
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 9);
                contentStream.newLineAtOffset(50, yOffset);
                contentStream.showText(String.format("%-25s  %-7s  %-15s  %s", "Date/Heure", "Niveau", "Hôte", "Message (tronqué)"));
                contentStream.endText();
                yOffset -= 15;
                
                // Draw dividing line
                contentStream.setLineWidth(1.0f);
                contentStream.moveTo(50, yOffset + 5);
                contentStream.lineTo(550, yOffset + 5);
                contentStream.stroke();
                
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.COURIER), 8);
                contentStream.newLineAtOffset(50, yOffset);
                
                for (LogEntry entry : entries) {
                    if (yOffset < 50) {
                        break; // Capped for A4 page bounds
                    }
                    
                    String ts = String.valueOf(entry.getTimestamp());
                    String lvl = entry.getLevel();
                    String host = entry.getSourceHost();
                    String msg = entry.getMessage();
                    if (msg.length() > 40) {
                        msg = msg.substring(0, 37) + "...";
                    }
                    
                    String lineText = String.format("%-22s  %-6s  %-12s  %s", ts, lvl, host, msg);
                    // Filter non-printable ASCII characters to avoid PDFBox rendering bugs
                    lineText = lineText.replaceAll("[^\\p{Print}]", " ");
                    
                    contentStream.showText(lineText);
                    contentStream.newLineAtOffset(0, -15);
                    yOffset -= 15;
                }
                contentStream.endText();
            }
            
            document.save(outputStream);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Exports a list of log entries into a JSON structure.
     */
    public void exportToJSON(List<LogEntry> entries, OutputStream outputStream) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(outputStream, entries);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
