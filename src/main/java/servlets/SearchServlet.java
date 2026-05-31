package servlets;

import dao.LogEntryDAO;
import entity.LogEntry;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/search")
public class SearchServlet extends HttpServlet {

    private static final int PAGE_SIZE = 25;
    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final LogEntryDAO logEntryDAO = new LogEntryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        String level = request.getParameter("level");
        LocalDateTime start = parseDateTime(request.getParameter("startDate"));
        LocalDateTime end = parseDateTime(request.getParameter("endDate"));

        int page = parsePage(request.getParameter("page"));
        int offset = page * PAGE_SIZE;

        List<LogEntry> entries = logEntryDAO.search(keyword, level, start, end, PAGE_SIZE, offset);
        long totalCount = logEntryDAO.countSearch(keyword, level, start, end);
        int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

        request.setAttribute("entries", entries);
        request.setAttribute("totalCount", totalCount);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("pageSize", PAGE_SIZE);
        request.getRequestDispatcher("/WEB-INF/jsp/search.jsp").forward(request, response);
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

    private int parsePage(String value) {
        if (value == null || value.isEmpty()) {
            return 0;
        }
        try {
            int page = Integer.parseInt(value);
            return Math.max(page, 0);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
