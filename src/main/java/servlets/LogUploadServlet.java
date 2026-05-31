package servlets;

import dao.LogEntryDAO;
import dao.LogFileDAO;
import entity.LogEntry;
import entity.LogFile;
import service.LogParserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.util.List;

@WebServlet("/upload")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,
    maxFileSize = 1024 * 1024 * 100,
    maxRequestSize = 1024 * 1024 * 110
)
public class LogUploadServlet extends HttpServlet {

    private final LogParserService parserService = new LogParserService();
    private final LogFileDAO logFileDAO = new LogFileDAO();
    private final LogEntryDAO logEntryDAO = new LogEntryDAO();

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
            if (filePart == null || filePart.getSize() == 0) {
                request.setAttribute("errorMessage", "Veuillez sélectionner un fichier.");
                request.getRequestDispatcher("/WEB-INF/jsp/upload.jsp").forward(request, response);
                return;
            }

            String fileName = filePart.getSubmittedFileName();
            String format = request.getParameter("format");
            if (format == null || format.isEmpty()) {
                format = "log4j";
            }

            List<LogEntry> entries = parserService.parse(filePart.getInputStream(), format);
            if (entries.isEmpty()) {
                request.setAttribute("errorMessage", "Aucune ligne de log valide trouvée dans le fichier.");
                request.getRequestDispatcher("/WEB-INF/jsp/upload.jsp").forward(request, response);
                return;
            }

            LogFile logFile = new LogFile(fileName, filePart.getSize(), format);
            logFile.setEntryCount(entries.size());
            logFileDAO.save(logFile);

            for (LogEntry entry : entries) {
                entry.setLogFile(logFile);
            }
            logEntryDAO.saveBatch(entries);

            response.sendRedirect(request.getContextPath() + "/dashboard?uploadSuccess=true&count=" + entries.size());
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Erreur lors de l'upload : " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/jsp/upload.jsp").forward(request, response);
        }
    }
}
