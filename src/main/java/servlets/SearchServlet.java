package servlets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/search")
public class SearchServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        String level = request.getParameter("level");
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");
        
        java.sql.Timestamp start = null;
        java.sql.Timestamp end = null;
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
        try {
            if (startDateStr != null && !startDateStr.isEmpty()) {
                start = new java.sql.Timestamp(sdf.parse(startDateStr).getTime());
            }
            if (endDateStr != null && !endDateStr.isEmpty()) {
                end = new java.sql.Timestamp(sdf.parse(endDateStr).getTime());
            }
        } catch (Exception e) {
            // Ignore date parsing issues
        }

        int pageNum = 1;
        try {
            String pageStr = request.getParameter("page");
            if (pageStr != null && !pageStr.isEmpty()) {
                pageNum = Integer.parseInt(pageStr);
            }
        } catch (NumberFormatException e) {
            // Default page 1
        }
        int pageSize = 25;
        int offset = (pageNum - 1) * pageSize;

        dao.LogEntryDAO dao = new dao.LogEntryDAO();
        java.util.List<model.LogEntry> entries = dao.search(keyword, start, end, level, pageSize, offset);
        int totalCount = dao.countSearch(keyword, start, end, level);
        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        if (totalPages == 0) {
            totalPages = 1;
        }

        request.setAttribute("entries", entries);
        request.setAttribute("currentPage", pageNum);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalCount", totalCount);
        
        request.getRequestDispatcher("/WEB-INF/jsp/search.jsp").forward(request, response);
    }
}
