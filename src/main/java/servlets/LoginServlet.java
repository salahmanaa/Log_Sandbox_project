package servlets;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Forward to the login JSP page inside WEB-INF
        request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Temporary Mock authentication for testing the UI
        model.User mockUser = null;
        if ("admin".equals(username) && "admin".equals(password)) {
            mockUser = new model.User(1, "admin", "admin@logsandbox.com", "", "ADMIN", new java.sql.Timestamp(System.currentTimeMillis()));
        } else if ("analyste".equals(username) && "analyste".equals(password)) {
            mockUser = new model.User(2, "analyste", "analyst@logsandbox.com", "", "ANALYST", new java.sql.Timestamp(System.currentTimeMillis()));
        } else if ("viewer".equals(username) && "viewer".equals(password)) {
            mockUser = new model.User(3, "viewer", "viewer@logsandbox.com", "", "VIEWER", new java.sql.Timestamp(System.currentTimeMillis()));
        }

        if (mockUser != null) {
            util.SessionUtil.loginUser(request, mockUser);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            request.setAttribute("errorMessage", "Identifiants invalides. Utilisez : admin/admin, analyste/analyste, ou viewer/viewer.");
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
        }
    }
}
