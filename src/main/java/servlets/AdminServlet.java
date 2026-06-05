package servlets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        java.util.List<java.util.Map<String, Object>> audits = new java.util.ArrayList<>();
        String sql = "SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 50";
        try (java.sql.Connection conn = util.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.util.Map<String, Object> log = new java.util.HashMap<>();
                log.put("timestamp", rs.getTimestamp("timestamp"));
                log.put("username", rs.getString("username"));
                log.put("action", rs.getString("method") + " " + rs.getString("url"));
                audits.add(log);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        request.setAttribute("audits", audits);
        
        request.getRequestDispatcher("/WEB-INF/jsp/admin.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("createUser".equals(action)) {
            String username = request.getParameter("username");
            String email = request.getParameter("email");
            String role = request.getParameter("role");
            
            // Generate a default password matching the username
            String passwordHash = org.springframework.security.crypto.bcrypt.BCrypt.hashpw(username, org.springframework.security.crypto.bcrypt.BCrypt.gensalt());
            model.User newUser = new model.User(0, username, email, passwordHash, role, new java.sql.Timestamp(System.currentTimeMillis()));
            
            dao.UserDAO userDAO = new dao.UserDAO();
            userDAO.create(newUser);
        } else if ("createParser".equals(action)) {
            String parserName = request.getParameter("parserName");
            String regexPattern = request.getParameter("regexPattern");
            model.User currentUser = util.SessionUtil.getCurrentUser(request);
            int userId = currentUser != null ? currentUser.getId() : 0;
            
            String insertSql = "INSERT INTO log_sources (name, type, format, regex_pattern, created_by) VALUES (?, ?, ?, ?, ?)";
            try (java.sql.Connection conn = util.DBConnection.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, parserName);
                ps.setString(2, "CUSTOM");
                ps.setString(3, "custom");
                ps.setString(4, regexPattern);
                if (userId > 0) {
                    ps.setInt(5, userId);
                } else {
                    ps.setNull(5, java.sql.Types.INTEGER);
                }
                ps.executeUpdate();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        response.sendRedirect(request.getContextPath() + "/admin");
    }
}
