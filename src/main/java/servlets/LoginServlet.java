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

        System.out.println("[DEBUG] Login attempt for username: " + username);

        dao.UserDAO userDAO = new dao.UserDAO();
        model.User user = userDAO.findByUsername(username);

        boolean isAuthenticated = false;
        if (user != null) {
            System.out.println("[DEBUG] User found in database. Hashed password from DB: " + user.getPasswordHash());
            if (user.getPasswordHash() != null) {
                try {
                    boolean matches = org.springframework.security.crypto.bcrypt.BCrypt.checkpw(password, user.getPasswordHash());
                    System.out.println("[DEBUG] BCrypt check matches: " + matches);
                    if (matches) {
                        isAuthenticated = true;
                    }
                } catch (Exception e) {
                    System.out.println("[DEBUG] Exception during BCrypt check:");
                    e.printStackTrace();
                }
            } else {
                System.out.println("[DEBUG] User password hash is null!");
            }
        } else {
            System.out.println("[DEBUG] User NOT found in database for username: " + username);
        }

        if (isAuthenticated) {
            System.out.println("[DEBUG] User authenticated successfully: " + username);
            util.SessionUtil.loginUser(request, user);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            System.out.println("[DEBUG] Authentication failed for: " + username);
            request.setAttribute("errorMessage", "Identifiants invalides. Veuillez réessayer.");
            request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
        }
    }
}
