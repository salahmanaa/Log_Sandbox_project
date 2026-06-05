package servlets;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;

@WebServlet("/upload")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 100,      // 100MB
    maxRequestSize = 1024 * 1024 * 110    // 110MB
)
public class LogUploadServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/jsp/upload.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Part filePart = request.getPart("logFile");
            String fileName = filePart.getSubmittedFileName();
            long fileSize = filePart.getSize();
            String format = request.getParameter("format");

            model.User user = util.SessionUtil.getCurrentUser(request);
            int userId = (user != null) ? user.getId() : 0;

            // 1. Create LogFile metadata record
            dao.LogFileDAO logFileDAO = new dao.LogFileDAO();
            model.LogFile logFile = new model.LogFile();
            logFile.setFilename(fileName);
            logFile.setSize(fileSize);
            logFile.setStatus("PARSING");
            logFile.setUploadedBy(userId);
            logFile.setUploadDate(new java.sql.Timestamp(System.currentTimeMillis()));
            logFile.setSourceId(0);
            
            boolean fileCreated = logFileDAO.create(logFile);
            if (!fileCreated) {
                throw new Exception("Impossible de créer l'enregistrement du fichier en base.");
            }

            // 2. Parse file content
            service.LogParserService parserService = new service.LogParserService();
            java.util.List<model.LogEntry> entries = parserService.parse(filePart.getInputStream(), format);

            // 3. Associate entries with the created file id
            for (model.LogEntry entry : entries) {
                entry.setFileId(logFile.getId());
            }

            // 4. Batch insert log entries
            dao.LogEntryDAO logEntryDAO = new dao.LogEntryDAO();
            boolean success = logEntryDAO.createBatch(entries);

            // 5. Update final status
            if (success) {
                logFileDAO.updateStatus(logFile.getId(), "DONE");
                response.sendRedirect(request.getContextPath() + "/dashboard?uploadSuccess=true");
            } else {
                logFileDAO.updateStatus(logFile.getId(), "FAILED");
                throw new Exception("L'ingestion en base de données a échoué.");
            }
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Erreur lors du traitement du fichier : " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/jsp/upload.jsp").forward(request, response);
        }
    }
}
