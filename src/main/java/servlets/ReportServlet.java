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
            String format = request.getParameter("format");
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
                // Ignore date issues
            }

            dao.LogEntryDAO dao = new dao.LogEntryDAO();
            java.util.List<model.LogEntry> entries = dao.search(keyword, start, end, level, 10000, 0);

            service.ExportService exportService = new service.ExportService();

            if ("csv".equalsIgnoreCase(format)) {
                response.setContentType("text/csv");
                response.setHeader("Content-Disposition", "attachment; filename=\"report_" + System.currentTimeMillis() + ".csv\"");
                exportService.exportToCSV(entries, response.getOutputStream());
            } else if ("pdf".equalsIgnoreCase(format)) {
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=\"report_" + System.currentTimeMillis() + ".pdf\"");
                exportService.exportToPDF(entries, response.getOutputStream());
            } else if ("json".equalsIgnoreCase(format)) {
                response.setContentType("application/json");
                response.setHeader("Content-Disposition", "attachment; filename=\"report_" + System.currentTimeMillis() + ".json\"");
                exportService.exportToJSON(entries, response.getOutputStream());
            }
            return;
        }

        // Default: Forward to report management page
        model.User currentUser = util.SessionUtil.getCurrentUser(request);
        if (currentUser != null) {
            dao.ReportDAO reportDAO = new dao.ReportDAO();
            java.util.List<model.Report> reports = reportDAO.findByUserId(currentUser.getId());
            request.setAttribute("reports", reports);
        }
        request.getRequestDispatcher("/WEB-INF/jsp/reports.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        model.User currentUser = util.SessionUtil.getCurrentUser(request);

        if (currentUser != null) {
            dao.ReportDAO reportDAO = new dao.ReportDAO();
            if ("schedule".equals(action)) {
                String reportName = request.getParameter("reportName");
                String filtersJson = request.getParameter("filtersJson");

                model.Report newReport = new model.Report();
                newReport.setName(reportName);
                newReport.setCreatedBy(currentUser.getId());
                newReport.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
                newReport.setFiltersJson(filtersJson);
                newReport.setShared(true);
                newReport.setShareToken(java.util.UUID.randomUUID().toString());

                reportDAO.create(newReport);
            } else if ("delete".equals(action)) {
                String idStr = request.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    try {
                        int reportId = Integer.parseInt(idStr);
                        reportDAO.delete(reportId);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        response.sendRedirect(request.getContextPath() + "/reports");
    }
}
