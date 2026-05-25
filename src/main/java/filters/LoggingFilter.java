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

        // TODO: Insert these details into the database audit_log table
    }
}
