package filters;

import javax.servlet.*;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.User;
import util.SessionUtil;
import java.io.IOException;

public class LoggingFilter extends HttpFilter {

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // Continue request chain
        chain.doFilter(request, response);

        // Audit log collection logic (method, URL, user, timestamp)
        String method = request.getMethod();
        String url = request.getRequestURI();
        User user = SessionUtil.getCurrentUser(request);
        String username = (user != null) ? user.getUsername() : "ANONYMOUS";
        String ipAddress = request.getRemoteAddr();

        // Insert these details into the database audit_log table
        String sql = "INSERT INTO audit_logs (method, url, username, ip_address, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (java.sql.Connection conn = util.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, method);
            ps.setString(2, url);
            ps.setString(3, username);
            ps.setString(4, ipAddress);
            ps.setTimestamp(5, new java.sql.Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
        } catch (Exception e) {
            // Gracefully ignore or log console exceptions to prevent blocking client requests
            e.printStackTrace();
        }
    }
}
