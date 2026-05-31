package servlets;

import dao.UserDAO;
import entity.User;
import org.springframework.security.crypto.bcrypt.BCrypt;
import util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("users", userDAO.findAll());
        request.getRequestDispatcher("/WEB-INF/jsp/admin.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("createUser".equals(action)) {
            String username = request.getParameter("username");
            String role = request.getParameter("role");
            if (username != null && !username.trim().isEmpty()) {
                if (userDAO.findByUsername(username.trim()) == null) {
                    User user = new User(
                            username.trim(),
                            BCrypt.hashpw("changeme", BCrypt.gensalt()),
                            role != null ? role : "VIEWER");
                    userDAO.save(user);
                    request.setAttribute("successMessage", "Utilisateur créé (mot de passe par défaut: changeme)");
                } else {
                    request.setAttribute("errorMessage", "Ce nom d'utilisateur existe déjà.");
                }
            }
        }

        request.setAttribute("users", userDAO.findAll());
        request.getRequestDispatcher("/WEB-INF/jsp/admin.jsp").forward(request, response);
    }
}
