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

            // TODO: Call LogParserService.parse(filePart.getInputStream(), regexPattern)
            // TODO: Save file metadata via LogFileDAO and entries via LogEntryDAO
            
            response.sendRedirect(request.getContextPath() + "/dashboard?uploadSuccess=true");
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Error uploading file: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/jsp/upload.jsp").forward(request, response);
        }
    }
}
