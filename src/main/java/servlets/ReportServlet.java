package servlets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("export".equals(action)) {
            String format = request.getParameter("format"); // "csv", "pdf", "json"
            // TODO: Call ExportService to export and write to response output stream
            return;
        }

        // Default: Forward to report management page
        request.getRequestDispatcher("/WEB-INF/jsp/reports.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // TODO: Handle report schedule creation or token generation for sharing
    }
}
