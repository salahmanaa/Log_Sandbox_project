package servlets;

import dao.LogEntryDAO;
import dao.ReportDAO;
import model.LogEntry;
import model.Report;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/share")
public class ShareServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = request.getParameter("token");
        if (token == null || token.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing share token.");
            return;
        }

        ReportDAO reportDAO = new ReportDAO();
        Report report = reportDAO.findByShareToken(token);

        if (report == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Shared report not found.");
            return;
        }

        // Parse filters from JSON
        String keyword = null;
        String level = null;
        Timestamp start = null;
        Timestamp end = null;

        String filtersJson = report.getFiltersJson();
        if (filtersJson != null && !filtersJson.trim().isEmpty()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> filters = mapper.readValue(filtersJson, new TypeReference<Map<String, Object>>() {});
                
                if (filters.containsKey("keyword")) {
                    keyword = (String) filters.get("keyword");
                }
                if (filters.containsKey("level")) {
                    level = (String) filters.get("level");
                }
                
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
                if (filters.containsKey("startDate")) {
                    String sdStr = (String) filters.get("startDate");
                    if (sdStr != null && !sdStr.trim().isEmpty()) {
                        start = new Timestamp(sdf.parse(sdStr).getTime());
                    }
                }
                if (filters.containsKey("endDate")) {
                    String edStr = (String) filters.get("endDate");
                    if (edStr != null && !edStr.trim().isEmpty()) {
                        end = new Timestamp(sdf.parse(edStr).getTime());
                    }
                }
            } catch (Exception e) {
                // If JSON parsing fails (e.g. if user entered plain text instead of JSON),
                // treat the entire filtersJson as a keyword filter for resilience
                keyword = filtersJson;
            }
        }

        LogEntryDAO logDAO = new LogEntryDAO();
        List<LogEntry> entries = logDAO.search(keyword, start, end, level, 100, 0);

        request.setAttribute("report", report);
        request.setAttribute("entries", entries);

        request.getRequestDispatcher("/WEB-INF/jsp/shared_report.jsp").forward(request, response);
    }
}
