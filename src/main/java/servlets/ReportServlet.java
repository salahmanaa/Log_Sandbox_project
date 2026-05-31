package servlets;

import dao.LogEntryDAO;
import entity.LogEntry;
import service.ExportService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final LogEntryDAO logEntryDAO = new LogEntryDAO();
    private final ExportService exportService = new ExportService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("export".equals(action)) {
            exportCsv(request, response);
            return;
        }

        request.getRequestDispatcher("/WEB-INF/jsp/reports.jsp").forward(request, response);
    }

    private void exportCsv(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String keyword = request.getParameter("keyword");
            String level = request.getParameter("level");
            LocalDateTime start = parseDateTime(request.getParameter("startDate"));
            LocalDateTime end = parseDateTime(request.getParameter("endDate"));

            List<LogEntry> entries = logEntryDAO.findAllForExport(keyword, level, start, end);

            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"logs-export.csv\"");
            exportService.exportToCSV(entries, response.getOutputStream());
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, INPUT_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }
}
